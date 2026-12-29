package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.block.SoulForgeBlock;
import com.xtri6.grimsoul.block.SoulForgeCasingBlock;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.menu.SoulForgeMenu;
import com.xtri6.grimsoul.ritual.SoulBoss;
import com.xtri6.grimsoul.stats.PlayerStats;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.Difficulty;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SoulForgeBlockEntity extends BlockEntity implements MenuProvider {
   public static final int SLOT_WORK = 0;
   public static final int SLOT_STEEL = 1;
   public static final int SLOT_OUTPUT = 2;
   public static final int STATUS_CRAFTING = 0;
   public static final int STATUS_INCOMPLETE = 1;
   public static final int STATUS_NO_WORK = 2;
   public static final int STATUS_NO_STEEL = 3;
   public static final int STATUS_NO_POWER = 4;
   public static final int STATUS_OUTPUT_FULL = 5;
   public static final int STATUS_NO_RECIPE = 6;
   public static final int STATUS_IDLE = 7;
   public static final int STATUS_NEED_MORE = 8;
   public static final int STATUS_NO_ESSENCE = 9;
   public static final int STATUS_RITUAL = 10;
   public static final int DATA_FORMED = 0;
   public static final int DATA_MISSING = 1;
   public static final int DATA_PROGRESS = 2;
   public static final int DATA_MAX = 3;
   public static final int DATA_STATUS = 4;
   public static final int DATA_ENERGY_LO = 5;
   public static final int DATA_ENERGY_HI = 6;
   public static final int DATA_ESSENCE = 7;
   public static final int DATA_COUNT = 8;
   public static final int ESSENCE_CAPACITY = 16000;
   public static final int RITUAL_TICKS = 200;
   public static final int CUBE_SPOTS = 26;
   private static final double MESSAGE_RANGE_SQR = 576.0;
   private final ItemStackHandler items = new ItemStackHandler(3) {
      protected void onContentsChanged(int slot) {
         SoulForgeBlockEntity.this.recipeDirty = true;
         SoulForgeBlockEntity.this.setChanged();
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return slot != 2;
      }
   };
   private final FluidTank essence = new FluidTank(ESSENCE_CAPACITY, stack -> stack.is(Registration.ESSENCE.get())) {
      protected void onContentsChanged() {
         SoulForgeBlockEntity.this.setChanged();
      }
   };
   private final IFluidHandler essenceInput = new EssenceInput();
   @Nullable
   private SoulBoss ritual;
   private int ritualTicks;
   private final SoulForgeBlockEntity.ForgeEnergy energy = new SoulForgeBlockEntity.ForgeEnergy();
   /** How often the cube is re-checked even when nothing nearby reported a change. */
   private static final int SAFETY_CHECK_INTERVAL = 100;
   private boolean structureDirty = true;
   private boolean recipeDirty = true;
   private int recipeTimer;
   @Nullable
   private SoulForgeRecipe recipe;
   @Nullable
   private UUID owner;
   private final IItemHandler pipeHandler = new PipeHandler();
   private int safetyTimer;
   private boolean formed;
   private int missing = 26;
   private int progress;
   private int maxProgress;
   private int status = 7;
   /** What players near the forge see. The server sends it when it changes, at most every {@link #VIEW_INTERVAL} ticks. */
   private static final int VIEW_INTERVAL = 4;
   private static final int FILL_STEPS = 32;
   private int crafts;
   private int viewTimer;
   private int sentView;
   private ItemStack shownItem = ItemStack.EMPTY;
   private float shownFill;
   private boolean shownRitual;
   private final ForgeAnimation animation = new ForgeAnimation();
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> SoulForgeBlockEntity.this.formed ? 1 : 0;
            case 1 -> SoulForgeBlockEntity.this.missing;
            case 2 -> SoulForgeBlockEntity.this.progress;
            case 3 -> SoulForgeBlockEntity.this.maxProgress;
            case 4 -> SoulForgeBlockEntity.this.status;
            case 5 -> SoulForgeBlockEntity.this.energy.getEnergyStored() & 65535;
            case 6 -> SoulForgeBlockEntity.this.energy.getEnergyStored() >>> 16;
            case DATA_ESSENCE -> SoulForgeBlockEntity.this.essence.getFluidAmount();
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return DATA_COUNT;
      }
   };

   public SoulForgeBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.SOUL_FORGE_ENTITY.get(), pos, state);
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, SoulForgeBlockEntity be) {
      if (be.structureDirty || ++be.safetyTimer >= SAFETY_CHECK_INTERVAL) {
         be.structureDirty = false;
         be.safetyTimer = 0;
         be.checkStructure(level, pos);
      }

      be.updateView(level, pos);
      if (be.ritual != null && level instanceof ServerLevel server) {
         be.tickRitual(server, pos);
         return;
      }

      ItemStack work = be.items.getStackInSlot(SLOT_WORK);
      SoulForgeRecipe recipe = be.currentRecipe(level, work);
      be.status = be.nextStatus(work, recipe);
      boolean crafting = be.status == STATUS_CRAFTING;
      if (crafting) {
         be.energy.drain(recipe.perTick());
         be.maxProgress = recipe.time();
         be.progress++;
         if (be.progress >= recipe.time()) {
            be.finish(level, pos, recipe);
            be.progress = 0;
         }

         if (be.progress % 20 == 0) {
            be.setChanged();
         }
      } else if (be.status != STATUS_NO_POWER) {
         be.progress = 0;
         be.maxProgress = 0;
      }

      MachineBlock.setActive(level, pos, level.getBlockState(pos), crafting);
   }

   private void updateView(Level level, BlockPos pos) {
      if (++this.viewTimer >= VIEW_INTERVAL && level instanceof ServerLevel server) {
         ItemStack work = this.items.getStackInSlot(SLOT_WORK);
         int view = Objects.hash(
            this.formed, this.status == STATUS_CRAFTING, this.ritual, this.crafts, this.fillStep(), ItemStack.hashItemAndComponents(work)
         );
         if (view != this.sentView) {
            this.sentView = view;
            this.viewTimer = 0;
            server.getChunkSource().blockChanged(pos);
         }
      }
   }

   private int fillStep() {
      return Mth.ceil((float)this.essence.getFluidAmount() * FILL_STEPS / ESSENCE_CAPACITY);
   }

   @Override
   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag view = new CompoundTag();
      view.putBoolean("Formed", this.formed);
      view.putBoolean("Working", this.status == STATUS_CRAFTING);
      view.putBoolean("Ritual", this.ritual != null);
      view.putInt("Crafts", this.crafts);
      view.putInt("Fill", this.fillStep());
      ItemStack work = this.items.getStackInSlot(SLOT_WORK);
      if (!work.isEmpty()) {
         view.put("Item", work.copyWithCount(1).save(registries));
      }

      CompoundTag tag = new CompoundTag();
      tag.put("View", view);
      return tag;
   }

   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   private void readView(CompoundTag view, Provider registries) {
      this.formed = view.getBoolean("Formed");
      this.status = view.getBoolean("Working") ? STATUS_CRAFTING : STATUS_IDLE;
      this.shownRitual = view.getBoolean("Ritual");
      this.shownFill = (float)view.getInt("Fill") / FILL_STEPS;
      this.shownItem = ItemStack.parseOptional(registries, view.getCompound("Item"));
      if (view.getInt("Crafts") > this.crafts && this.animation.isRunning()) {
         this.animation.finishItem();
      }

      this.crafts = view.getInt("Crafts");
   }

   /** Moves the machine and adds its sparks and hammering. */
   public static void clientTick(Level level, BlockPos pos, BlockState state, SoulForgeBlockEntity be) {
      boolean formed = state.getValue(SoulForgeBlock.FORMED);
      ForgeAnimation animation = be.animation;
      animation.tick(formed && be.isForging(), formed && be.shownRitual, !be.shownItem.isEmpty());
      if (!formed) {
         return;
      }

      double x = pos.getX() + 0.5;
      double y = pos.getY() + 1.9;
      double z = pos.getZ() + 0.5;
      RandomSource random = level.random;
      int build = animation.buildTick();
      if (build < 30 && build % 2 == 0) {
         level.addParticle(ParticleTypes.REVERSE_PORTAL, x, pos.getY() + 1.2, z, random.nextGaussian() * 0.1, 0.05, random.nextGaussian() * 0.1);
      } else if (build == ForgeAnimation.IGNITE_TICK) {
         for (int i = 0; i < 60; i++) {
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, random.nextGaussian() * 0.16, random.nextGaussian() * 0.16, random.nextGaussian() * 0.16);
         }
      }

      if (animation.isImpact()) {
         level.playLocalSound(pos, ModSounds.FORGE_STRIKE.get(), SoundSource.BLOCKS, 0.35F, 0.9F + random.nextFloat() * 0.2F, false);

         for (int i = 0; i < 9; i++) {
            level.addParticle(
               i % 3 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK, x, y, z, random.nextGaussian() * 0.12, 0.05 + random.nextDouble() * 0.1, random.nextGaussian() * 0.12
            );
         }
      }
   }

   @Override
   public void setBlockState(BlockState state) {
      boolean before = this.getBlockState().getValue(SoulForgeBlock.FORMED);
      super.setBlockState(state);
      if (!before && state.getValue(SoulForgeBlock.FORMED)) {
         this.animation.startBuild();
      }
   }

   public ForgeAnimation getAnimation() {
      return this.animation;
   }

   /** The item in the core, as last sent by the server. */
   public ItemStack getShownItem() {
      return this.shownItem;
   }

   public float getEssenceFill() {
      return this.shownFill;
   }

   /** Looks the recipe up again only when a slot changed, or once a second in case data packs were reloaded. */
   @Nullable
   private SoulForgeRecipe currentRecipe(Level level, ItemStack work) {
      if (this.recipeDirty || ++this.recipeTimer >= 20) {
         SoulForgeRecipe.Kind before = this.recipe == null ? null : this.recipe.kind();
         ItemStack beforeResult = this.recipe == null ? ItemStack.EMPTY : this.recipe.custom();
         this.recipeDirty = false;
         this.recipeTimer = 0;
         this.recipe = SoulForgeRecipe.find(work, this.items.getStackInSlot(SLOT_STEEL), level.getRecipeManager());
         boolean same = this.recipe != null && this.recipe.kind() == before && ItemStack.matches(this.recipe.custom(), beforeResult);
         if (!same && before != null) {
            this.progress = 0;
         }
      }

      return this.recipe;
   }

   private int nextStatus(ItemStack work, @Nullable SoulForgeRecipe recipe) {
      if (!this.formed) {
         return STATUS_INCOMPLETE;
      } else if (work.isEmpty()) {
         return STATUS_NO_WORK;
      } else if (recipe == null) {
         return STATUS_NO_RECIPE;
      } else if (work.getCount() < recipe.count()) {
         return STATUS_NEED_MORE;
      } else if (!this.hasSecond(recipe)) {
         return STATUS_NO_STEEL;
      } else if (this.essence.getFluidAmount() < recipe.essence()) {
         return STATUS_NO_ESSENCE;
      } else if (!this.outputAccepts(recipe.result(work))) {
         return STATUS_OUTPUT_FULL;
      } else {
         return this.energy.getEnergyStored() < recipe.perTick() ? STATUS_NO_POWER : STATUS_CRAFTING;
      }
   }

   private boolean hasSecond(SoulForgeRecipe recipe) {
      ItemStack second = this.items.getStackInSlot(SLOT_STEEL);
      return recipe.steel() == 0 || second.getCount() >= recipe.steel() && recipe.acceptsSecond(second);
   }

   public static int ritualEssence() {
      return Config.RITUAL_ESSENCE.get();
   }

   public static int ritualEnergy() {
      return Math.min(Config.RITUAL_ENERGY.get(), Config.FORGE_ENERGY_CAPACITY.get());
   }

   /** Starts a boss ritual and pays for it. Returns what is wrong, or null if it started. */
   @Nullable
   public Component startRitual(SoulBoss boss) {
      if (!(this.level instanceof ServerLevel server) || !Config.RITUALS_ENABLED.get()) {
         return Component.translatable("message.grimsoul.ritual.disabled");
      } else if (!this.formed) {
         return Component.translatable("message.grimsoul.ritual.not_formed");
      } else if (this.ritual != null) {
         return Component.translatable("message.grimsoul.ritual.busy");
      } else if (server.getDifficulty() == Difficulty.PEACEFUL) {
         return Component.translatable("message.grimsoul.ritual.peaceful");
      } else if (this.essence.getFluidAmount() < ritualEssence()) {
         return Component.translatable("message.grimsoul.ritual.no_essence", ritualEssence(), this.essence.getFluidAmount());
      } else if (this.energy.getEnergyStored() < ritualEnergy()) {
         return Component.translatable("message.grimsoul.ritual.no_power", ritualEnergy(), this.energy.getEnergyStored());
      } else if (this.summonSpot(server, boss) == null) {
         return Component.translatable("message.grimsoul.ritual.no_room");
      }

      this.essence.drain(ritualEssence(), IFluidHandler.FluidAction.EXECUTE);
      this.energy.drain(ritualEnergy());
      this.ritual = boss;
      this.ritualTicks = 0;
      this.progress = 0;
      this.setChanged();
      server.playSound(null, this.worldPosition, ModSounds.RITUAL_START.get(), SoundSource.BLOCKS, 2.0F, 1.0F);
      return null;
   }

   /** The Wither appears in the air. The Warden needs a floor, so it gets one of the casings around the shaft. */
   @Nullable
   private BlockPos summonSpot(ServerLevel level, SoulBoss boss) {
      if (boss == SoulBoss.WITHER) {
         BlockPos above = this.worldPosition.above(4);
         return boss.fits(level, above) ? above : null;
      }

      for (Direction dir : Direction.Plane.HORIZONTAL) {
         BlockPos spot = this.worldPosition.above(3).relative(dir);
         if (boss.fits(level, spot)) {
            return spot;
         }
      }

      return null;
   }

   private void tickRitual(ServerLevel level, BlockPos pos) {
      if (!this.formed) {
         Block.popResource(level, pos.above(), this.ritual.sigil());
         this.ritual = null;
         this.setChanged();
         return;
      }

      this.status = STATUS_RITUAL;
      this.progress = ++this.ritualTicks;
      this.maxProgress = RITUAL_TICKS;
      MachineBlock.setActive(level, pos, level.getBlockState(pos), true);
      double done = (double)this.ritualTicks / RITUAL_TICKS;
      Vec3 center = Vec3.atBottomCenterOf(pos);

      // Two strands of souls climb around the cube while a pillar rises out of the shaft.
      for (int strand = 0; strand < 2; strand++) {
         double angle = this.ritualTicks * 0.2 + strand * Math.PI;
         double radius = 2.4 - done;
         level.sendParticles(
            ParticleTypes.SOUL_FIRE_FLAME, center.x + Math.cos(angle) * radius, center.y + done * 5.0, center.z + Math.sin(angle) * radius, 2, 0.05, 0.05, 0.05, 0.005
         );
      }

      if (this.ritualTicks % 4 == 0) {
         level.sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y + 2.0 + done * 3.0, center.z, 6, 0.25, 0.8, 0.25, 0.03);
      }

      if (this.ritualTicks % 40 == 0) {
         level.playSound(null, pos, ModSounds.FORGE_HEARTBEAT.get(), SoundSource.BLOCKS, 2.0F, (float)(0.7 + done * 0.6));
         this.setChanged();
      }

      if (this.ritualTicks >= RITUAL_TICKS) {
         SoulBoss boss = this.ritual;
         BlockPos spot = this.summonSpot(level, boss);
         if (spot == null) {
            // Someone built over the forge during the ritual: wait for the space instead of losing the boss.
            this.ritualTicks = RITUAL_TICKS - 1;
            return;
         }

         this.ritual = null;
         this.progress = 0;
         this.maxProgress = 0;
         this.setChanged();
         boss.summon(level, spot);
         level.playSound(null, spot, ModSounds.RITUAL_SUMMON.get(), SoundSource.HOSTILE, 4.0F, 1.0F);
         level.sendParticles(ParticleTypes.SOUL, spot.getX() + 0.5, spot.getY() + 1.0, spot.getZ() + 0.5, 150, 0.8, 1.2, 0.8, 0.15);
      }
   }

   public boolean isRitualRunning() {
      return this.ritual != null;
   }

   public FluidTank getEssence() {
      return this.essence;
   }

   public IFluidHandler getEssenceInput() {
      return this.essenceInput;
   }

   /** The first player to place or open the forge gets the credit for what it makes. */
   public void claimFor(Player player) {
      if (this.owner == null) {
         this.owner = player.getUUID();
         this.setChanged();
      }
   }

   /** Called by the forge and its casings when a block in or around the cube changes. */
   public void markStructureDirty() {
      this.structureDirty = true;
   }

   private void checkStructure(Level level, BlockPos pos) {
      int bad = 0;

      for (int dy = 0; dy <= 2; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (!isForge(dx, dy, dz)) {
                  BlockState here = level.getBlockState(pos.offset(dx, dy, dz));
                  boolean ok = isAccessSpot(dx, dy, dz) ? here.isAir() : here.is((Block)Registration.SOUL_FORGE_CASING.get());
                  if (!ok) {
                     bad++;
                  }
               }
            }
         }
      }

      this.missing = bad;
      boolean nowFormed = bad == 0;
      if (nowFormed != this.formed) {
         this.formed = nowFormed;
         this.setChanged();
         this.announce(level, pos);
      }

      BlockState self = level.getBlockState(pos);
      if (self.hasProperty(SoulForgeBlock.FORMED) && (Boolean)self.getValue(SoulForgeBlock.FORMED) != this.formed) {
         level.setBlock(pos, (BlockState)self.setValue(SoulForgeBlock.FORMED, this.formed), 3);
      }

      syncCasings(level, pos, this.formed);
   }

   private static int partOf(int dx, int dy, int dz) {
      int sides = (Math.abs(dx) == 1 ? 1 : 0) + (Math.abs(dz) == 1 ? 1 : 0) + (dy != 0 && dy != 2 ? 0 : 1);
      return sides >= 3 ? 2 : (sides == 2 ? 1 : 0);
   }

   private static boolean isForge(int dx, int dy, int dz) {
      return dx == 0 && dy == 0 && dz == 0;
   }

   private static boolean isAccessSpot(int dx, int dy, int dz) {
      return dx == 0 && dz == 0 && dy >= 1;
   }

   private static void syncCasings(Level level, BlockPos pos, boolean joined) {
      for (int dy = 0; dy <= 2; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (!isForge(dx, dy, dz) && !isAccessSpot(dx, dy, dz)) {
                  BlockPos spot = pos.offset(dx, dy, dz);
                  BlockState here = level.getBlockState(spot);
                  int part = partOf(dx, dy, dz);
                  if (here.is((Block)Registration.SOUL_FORGE_CASING.get())
                     && ((Boolean)here.getValue(SoulForgeCasingBlock.FORMED) != joined || (Integer)here.getValue(SoulForgeCasingBlock.PART) != part)) {
                     level.setBlock(
                        spot, (BlockState)((BlockState)here.setValue(SoulForgeCasingBlock.FORMED, joined)).setValue(SoulForgeCasingBlock.PART, part), 3
                     );
                     // Cables remember "no power here" until told otherwise.
                     level.invalidateCapabilities(spot);
                  }
               }
            }
         }
      }
   }

   public void dismantle(Level level, BlockPos pos) {
      this.formed = false;
      syncCasings(level, pos, false);
   }

   private void announce(Level level, BlockPos pos) {
      boolean joined = this.formed;
      level.playSound(null, pos, joined ? ModSounds.FORGE_ASSEMBLE.get() : ModSounds.FORGE_COLLAPSE.get(), SoundSource.BLOCKS, 2.0F, 1.0F);
      if (level instanceof ServerLevel server) {
         for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (!isForge(dx, dy, dz) && !isAccessSpot(dx, dy, dz)) {
                     server.sendParticles(
                        joined ? ParticleTypes.PORTAL : ParticleTypes.SMOKE,
                        (double)(pos.getX() + dx) + 0.5,
                        (double)(pos.getY() + dy) + 0.5,
                        (double)(pos.getZ() + dz) + 0.5,
                        joined ? 8 : 4,
                        0.25,
                        0.4,
                        0.25,
                        joined ? 0.25 : 0.02
                     );
                  }
               }
            }
         }

         if (joined) {
            server.sendParticles(ParticleTypes.SCULK_SOUL, (double)pos.getX() + 0.5, (double)pos.getY() + 2.5, (double)pos.getZ() + 0.5, 16, 1.4, 1.0, 1.4, 0.05);
         }
      }

      Component message = Component.translatable(joined ? "message.grimsoul.soul_forge.formed" : "message.grimsoul.soul_forge.broken");

      for (Player player : level.players()) {
         if (player.distanceToSqr((double)pos.getX() + 0.5, (double)pos.getY() + 1.5, (double)pos.getZ() + 0.5) < 576.0) {
            player.displayClientMessage(message, true);
         }
      }
   }

   private boolean outputAccepts(ItemStack result) {
      ItemStack out = this.items.getStackInSlot(2);
      return out.isEmpty() || ItemStack.isSameItemSameComponents(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize();
   }

   private void finish(Level level, BlockPos pos, SoulForgeRecipe recipe) {
      ItemStack result = recipe.result(this.items.getStackInSlot(SLOT_WORK));
      this.items.extractItem(SLOT_WORK, recipe.count(), false);
      if (recipe.steel() > 0) {
         this.items.extractItem(SLOT_STEEL, recipe.steel(), false);
      }

      this.essence.drain(recipe.essence(), IFluidHandler.FluidAction.EXECUTE);

      if (this.items.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
         this.items.setStackInSlot(SLOT_OUTPUT, result);
      } else {
         this.items.getStackInSlot(SLOT_OUTPUT).grow(result.getCount());
      }

      this.crafts++;
      level.playSound(null, pos, ModSounds.FORGE_COMPLETE.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
      if (level instanceof ServerLevel server) {
         GrimSoul.bumpOwnerStat(server, this.owner, PlayerStats.FORGE_CRAFTS);
      }

      this.setChanged();
   }

   public boolean isFormed() {
      return this.formed;
   }

   public boolean isForging() {
      return this.status == 0;
   }

   public IItemHandler getItems() {
      return this.items;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public IItemHandler getPipeHandler() {
      return this.pipeHandler;
   }

   public IEnergyStorage getEnergyHandler() {
      return this.energy;
   }

   public void dropContents(Level level, BlockPos pos) {
      for (int i = 0; i < this.items.getSlots(); i++) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.items.getStackInSlot(i).copy());
      }

      if (this.ritual != null) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.ritual.sigil());
         this.ritual = null;
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Items", this.items.serializeNBT(registries));
      tag.putInt("Energy", this.energy.getEnergyStored());
      tag.putInt("Progress", this.progress);
      tag.put("Essence", this.essence.writeToNBT(registries, new CompoundTag()));
      if (this.ritual != null) {
         tag.putString("Ritual", this.ritual.id());
         tag.putInt("RitualTicks", this.ritualTicks);
      }

      tag.putBoolean("Formed", this.formed);
      if (this.owner != null) {
         tag.putUUID("Owner", this.owner);
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("View")) {
         this.readView(tag.getCompound("View"), registries);
         return;
      }

      this.items.deserializeNBT(registries, tag.getCompound("Items"));
      this.energy.setStored(tag.getInt("Energy"));
      this.progress = tag.getInt("Progress");
      this.essence.readFromNBT(registries, tag.getCompound("Essence"));
      this.ritual = SoulBoss.byId(tag.getString("Ritual"));
      this.ritualTicks = tag.getInt("RitualTicks");
      this.formed = tag.getBoolean("Formed");
      this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.soul_forge");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new SoulForgeMenu(id, inventory, this);
   }

   /**
    * What pipes and hoppers see. They can add Soul Steel, Data Cores and data pack recipe items, and take results out.
    * Other items are refused, so a pipe can't fill the forge with things to make soulbound.
    */
   private class PipeHandler implements IItemHandler {
      public int getSlots() {
         return SoulForgeBlockEntity.this.items.getSlots();
      }

      public ItemStack getStackInSlot(int slot) {
         return SoulForgeBlockEntity.this.items.getStackInSlot(slot);
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         return this.isItemValid(slot, stack) ? SoulForgeBlockEntity.this.items.insertItem(slot, stack, simulate) : stack;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return slot == SLOT_OUTPUT ? SoulForgeBlockEntity.this.items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
      }

      public int getSlotLimit(int slot) {
         return SoulForgeBlockEntity.this.items.getSlotLimit(slot);
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         if (slot == SLOT_STEEL) {
            return SoulForgeBlockEntity.this.level != null && SoulForgeRecipe.fitsSecondSlot(stack, SoulForgeBlockEntity.this.level.getRecipeManager());
         } else if (slot != SLOT_WORK || SoulForgeBlockEntity.this.level == null) {
            return false;
         } else {
            SoulForgeRecipe found = SoulForgeRecipe.find(
               stack, SoulForgeBlockEntity.this.items.getStackInSlot(SLOT_STEEL), SoulForgeBlockEntity.this.level.getRecipeManager()
            );
            return found != null && (found.kind() == SoulForgeRecipe.Kind.CUSTOM || stack.getItem() instanceof DataCoreItem);
         }
      }
   }

   /** Pipes can fill the forge with essence but not drain it again. */
   private class EssenceInput implements IFluidHandler {
      public int getTanks() {
         return 1;
      }

      public FluidStack getFluidInTank(int tank) {
         return SoulForgeBlockEntity.this.essence.getFluidInTank(tank);
      }

      public int getTankCapacity(int tank) {
         return ESSENCE_CAPACITY;
      }

      public boolean isFluidValid(int tank, FluidStack stack) {
         return SoulForgeBlockEntity.this.essence.isFluidValid(stack);
      }

      public int fill(FluidStack resource, FluidAction action) {
         return SoulForgeBlockEntity.this.essence.fill(resource, action);
      }

      public FluidStack drain(FluidStack resource, FluidAction action) {
         return FluidStack.EMPTY;
      }

      public FluidStack drain(int maxDrain, FluidAction action) {
         return FluidStack.EMPTY;
      }
   }

   private static class ForgeEnergy extends EnergyStorage {
      ForgeEnergy() {
         super((Integer)Config.FORGE_ENERGY_CAPACITY.get(), (Integer)Config.FORGE_MAX_INPUT.get(), 0);
      }

      void setStored(int value) {
         this.energy = Math.max(0, Math.min(this.capacity, value));
      }

      void drain(int amount) {
         this.energy = Math.max(0, this.energy - amount);
      }
   }
}
