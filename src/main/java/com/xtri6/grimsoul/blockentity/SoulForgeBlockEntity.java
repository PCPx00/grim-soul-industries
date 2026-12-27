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
import com.xtri6.grimsoul.stats.PlayerStats;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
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
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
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
   public static final int DATA_FORMED = 0;
   public static final int DATA_MISSING = 1;
   public static final int DATA_PROGRESS = 2;
   public static final int DATA_MAX = 3;
   public static final int DATA_STATUS = 4;
   public static final int DATA_ENERGY_LO = 5;
   public static final int DATA_ENERGY_HI = 6;
   public static final int DATA_COUNT = 7;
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
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 7;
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

   /** Looks the recipe up again only when a slot changed, or once a second in case data packs were reloaded. */
   @Nullable
   private SoulForgeRecipe currentRecipe(Level level, ItemStack work) {
      if (this.recipeDirty || ++this.recipeTimer >= 20) {
         SoulForgeRecipe.Kind before = this.recipe == null ? null : this.recipe.kind();
         ItemStack beforeResult = this.recipe == null ? ItemStack.EMPTY : this.recipe.custom();
         this.recipeDirty = false;
         this.recipeTimer = 0;
         this.recipe = SoulForgeRecipe.find(work, level.getRecipeManager());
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
      } else if (this.items.getStackInSlot(SLOT_STEEL).getCount() < recipe.steel()) {
         return STATUS_NO_STEEL;
      } else if (!this.outputAccepts(recipe.result(work))) {
         return STATUS_OUTPUT_FULL;
      } else {
         return this.energy.getEnergyStored() < recipe.perTick() ? STATUS_NO_POWER : STATUS_CRAFTING;
      }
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
      level.playSound(null, pos, joined ? ModSounds.FORGE_ASSEMBLE.get() : ModSounds.FORGE_COLLAPSE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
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
            server.sendParticles(ParticleTypes.END_ROD, (double)pos.getX() + 0.5, (double)pos.getY() + 2.5, (double)pos.getZ() + 0.5, 50, 1.4, 1.0, 1.4, 0.05);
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

      if (this.items.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
         this.items.setStackInSlot(SLOT_OUTPUT, result);
      } else {
         this.items.getStackInSlot(SLOT_OUTPUT).grow(result.getCount());
      }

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
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Items", this.items.serializeNBT(registries));
      tag.putInt("Energy", this.energy.getEnergyStored());
      tag.putInt("Progress", this.progress);
      tag.putBoolean("Formed", this.formed);
      if (this.owner != null) {
         tag.putUUID("Owner", this.owner);
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.items.deserializeNBT(registries, tag.getCompound("Items"));
      this.energy.setStored(tag.getInt("Energy"));
      this.progress = tag.getInt("Progress");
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
            return stack.is(Registration.SOUL_STEEL.get());
         } else if (slot != SLOT_WORK || SoulForgeBlockEntity.this.level == null) {
            return false;
         } else {
            SoulForgeRecipe found = SoulForgeRecipe.find(stack, SoulForgeBlockEntity.this.level.getRecipeManager());
            return found != null && (found.kind() == SoulForgeRecipe.Kind.CUSTOM || stack.getItem() instanceof DataCoreItem);
         }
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
