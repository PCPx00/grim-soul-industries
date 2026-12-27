package com.xtri6.grimsoul.blockentity;

import com.mojang.authlib.GameProfile;
import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.compat.ApothCompat;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeCardItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.MachineControl;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.machine.TargetMode;
import com.xtri6.grimsoul.menu.ReaperMenu;
import com.xtri6.grimsoul.menu.UpgradeItemHandler;
import com.xtri6.grimsoul.ritual.SoulBoss;
import com.xtri6.grimsoul.stats.FarmStats;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.LongSupplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ReaperBlockEntity extends BlockEntity implements MenuProvider {
   public static final int MAX_SLOTS = 54;
   public static final int BASE_SLOTS = 9;
   public static final int SLOTS_PER_STORAGE_CARD = 9;
   public static final int UPGRADE_SLOTS = 10;
   public static final int FILTER_SLOTS = 9;
   public static final int MAX_RANGE = 20;
   public static final int BASE_MAX_SIZE = 3;
   public static final int BASE_MAX_OFFSET = 3;
   public static final int LIMIT_PER_RANGE_CARD = 2;
   private static final int EJECT_STACKS_PER_SWEEP = 4;
   public static final GameProfile FAKE_PLAYER_PROFILE = new GameProfile(UUID.fromString("5f1c0b7e-2d4a-4c6e-9b1a-7e3f0a9d2c41"), "[GrimSoul]");
   public static final UpgradeType[] CARD_SLOTS = new UpgradeType[]{
      UpgradeType.SPEED,
      UpgradeType.RANGE,
      UpgradeType.DAMAGE,
      UpgradeType.LOOTING,
      UpgradeType.PLAYER_KILL,
      UpgradeType.STORAGE,
      UpgradeType.VOID,
      UpgradeType.FIRE_ASPECT,
      UpgradeType.BEHEADING,
      UpgradeType.HARVEST
   };
   public static final EnumSet<UpgradeType> ACCEPTED_CARDS = EnumSet.copyOf(Arrays.asList(CARD_SLOTS));
   public static final int EVENT_LASER = 1;
   public static final int BEAM_TICKS = 26;
   public static LongSupplier clientClock = () -> 0L;
   private static final int MAX_BEAMS_PER_CYCLE = 8;
   private static final int HARVEST_COOLDOWN = 2400;
   private static final double BEHEADING_CHANCE_PER_CARD = 0.04;
   private final Map<UUID, Long> harvestReady = new HashMap<>();
   /** The Reaper whose attack is running right now, so its kills' loot can go straight in. Server thread only. */
   @Nullable
   private static ReaperBlockEntity attacking;
   public static final int BTN_OFFSET_BASE = 0;
   public static final int BTN_SIZE_BASE = 6;
   public static final int BTN_WHITELIST = 12;
   public static final int BTN_VOID = 13;
   public static final int BTN_VOID_WHEN_FULL = 14;
   public static final int BTN_SHOW_AREA = 15;
   public static final int BTN_AUTO_EJECT = 16;
   public static final int BTN_TAKE_XP = 17;
   public static final int BTN_AUTO_AREA = 18;
   public static final int BTN_POWER = 19;
   public static final int BTN_REDSTONE = 20;
   public static final int BTN_TARGET = 21;
   public static final int BTN_MAGNET = 22;
   public static final int BTN_MOB_MODE = 23;
   public static final int BTN_MOB_CLEAR = 24;
   /** Buttons from here up add or remove one mob: base + the entity type's registry number. */
   public static final int BTN_MOB_BASE = 1000;
   /** Sent once a second while the stats screen is open, so it stays fresh. */
   public static final int BTN_STATS_REFRESH = 25;
   public static final int BTN_STATS_RESET = 26;
   public static final int ESSENCE_CAPACITY = 16000;
   public static final int MAX_FILTERED_MOBS = 256;
   public static final int DATA_OFF_X = 0;
   public static final int DATA_OFF_Y = 1;
   public static final int DATA_OFF_Z = 2;
   public static final int DATA_SIZE_X = 3;
   public static final int DATA_SIZE_Y = 4;
   public static final int DATA_SIZE_Z = 5;
   public static final int DATA_WHITELIST = 6;
   public static final int DATA_VOID = 7;
   public static final int DATA_VOID_WHEN_FULL = 8;
   public static final int DATA_SHOW_AREA = 9;
   public static final int DATA_AUTO_EJECT = 10;
   public static final int DATA_XP_LOW = 11;
   public static final int DATA_XP_HIGH = 12;
   public static final int DATA_ACTIVE_SLOTS = 13;
   public static final int DATA_MAX_SIZE = 14;
   public static final int DATA_MAX_OFFSET = 15;
   public static final int DATA_HAS_VOID_CARD = 16;
   public static final int DATA_AUTO_AREA = 17;
   public static final int DATA_ENABLED = 18;
   public static final int DATA_REDSTONE = 19;
   public static final int DATA_TARGET = 20;
   public static final int DATA_MAGNET = 21;
   public static final int DATA_ATTACK_INTERVAL = 22;
   public static final int DATA_COUNT = 23;
   private final ItemStackHandler storage = new ItemStackHandler(54) {
      protected void onContentsChanged(int slot) {
         ReaperBlockEntity.this.setChanged();
      }
   };
   private final UpgradeItemHandler upgrades = createUpgradeHandler(this::onUpgradesChanged);
   private final ItemStackHandler filter = new ItemStackHandler(9) {
      public int getSlotLimit(int slot) {
         return 1;
      }

      protected void onContentsChanged(int slot) {
         ReaperBlockEntity.this.setChanged();
      }
   };
   private final ItemStackHandler coreSlot = new ItemStackHandler(1) {
      public boolean isItemValid(int slot, ItemStack stack) {
         return stack.getItem() instanceof DataCoreItem;
      }

      public int getSlotLimit(int slot) {
         return 1;
      }

      protected void onContentsChanged(int slot) {
         ReaperBlockEntity.this.setChanged();
      }
   };
   private final FarmStats stats = new FarmStats();
   /** What the server last told this client: see {@link FarmStats#summary}. */
   private CompoundTag clientStats = new CompoundTag();
   private final FluidTank essence = new FluidTank(ESSENCE_CAPACITY, stack -> stack.is(Registration.ESSENCE.get())) {
      protected void onContentsChanged() {
         ReaperBlockEntity.this.setChanged();
      }
   };
   private final IFluidHandler essenceOutput = new EssenceOutput();
   private final IItemHandler outputHandler = new ReaperBlockEntity.OutputOnlyHandler(this.storage);
   private int offX;
   private int offY;
   private int offZ;
   private int sizeX = 3;
   private int sizeY = 3;
   private int sizeZ = 3;
   private boolean whitelist = false;
   private boolean voidEnabled = false;
   private boolean voidWhenFull = false;
   private boolean showArea = false;
   private boolean autoEject = false;
   private boolean magnet = true;
   private int storedXp = 0;
   private boolean autoArea = true;
   private TargetMode targetMode = TargetMode.HOSTILE;
   private final Set<ResourceLocation> filteredMobs = new TreeSet<>();
   private boolean onlyFilteredMobs = false;
   private final MachineControl control = new MachineControl(RedstoneMode.IGNORE, false);
   private boolean overfillChecked = false;
   private int attackTimer = 0;
   private int collectTimer = 0;
   private final Map<Integer, Long> beamTargets = new HashMap<>();
   private final Map<Integer, Long> beamRefresh = new HashMap<>();
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> ReaperBlockEntity.this.offX;
            case 1 -> ReaperBlockEntity.this.offY;
            case 2 -> ReaperBlockEntity.this.offZ;
            case 3 -> ReaperBlockEntity.this.sizeX;
            case 4 -> ReaperBlockEntity.this.sizeY;
            case 5 -> ReaperBlockEntity.this.sizeZ;
            case 6 -> ReaperBlockEntity.this.whitelist ? 1 : 0;
            case 7 -> ReaperBlockEntity.this.voidEnabled ? 1 : 0;
            case 8 -> ReaperBlockEntity.this.voidWhenFull ? 1 : 0;
            case 9 -> ReaperBlockEntity.this.showArea ? 1 : 0;
            case 10 -> ReaperBlockEntity.this.autoEject ? 1 : 0;
            case 11 -> ReaperBlockEntity.this.storedXp & 65535;
            case 12 -> ReaperBlockEntity.this.storedXp >>> 16 & 65535;
            case 13 -> ReaperBlockEntity.this.getActiveSlots();
            case 14 -> ReaperBlockEntity.this.getMaxSize();
            case 15 -> ReaperBlockEntity.this.getMaxOffset();
            case 16 -> ReaperBlockEntity.this.upgrades.count(UpgradeType.VOID) > 0 ? 1 : 0;
            case 17 -> ReaperBlockEntity.this.autoArea ? 1 : 0;
            case 18 -> ReaperBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 19 -> ReaperBlockEntity.this.control.getRedstoneMode().ordinal();
            case 20 -> ReaperBlockEntity.this.targetMode.ordinal();
            case 21 -> ReaperBlockEntity.this.magnet ? 1 : 0;
            case 22 -> ReaperBlockEntity.this.getAttackInterval();
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 23;
      }
   };

   public static UpgradeItemHandler createUpgradeHandler(Runnable onChanged) {
      return new UpgradeItemHandler(10, ACCEPTED_CARDS, onChanged).dedicated(CARD_SLOTS);
   }

   public ReaperBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.REAPER_BLOCK_ENTITY.get(), pos, state);
      this.fitAreaToFront((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING));
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, ReaperBlockEntity be) {
      if (level instanceof ServerLevel serverLevel) {
         if (!be.overfillChecked) {
            be.overfillChecked = true;
            be.upgrades.dropExtraCards(level, pos);
         }

         boolean active = be.control.isActive(level, pos);
         MachineBlock.setActive(level, pos, state, active);
         if (active) {
            if (++be.collectTimer >= (Integer)Config.REAPER_COLLECT_INTERVAL.get()) {
               be.collectTimer = 0;
               if (be.magnet) {
                  be.collect(serverLevel);
               }

               if (be.autoEject) {
                  be.eject(serverLevel, state);
               }

               be.pushXpToTanks(serverLevel);
               be.pushEssence(serverLevel);
            }

            if (++be.attackTimer >= be.getAttackInterval()) {
               be.attackTimer = 0;
               be.attack(serverLevel, state);
            }
         }
      }
   }

   private int getAttackInterval() {
      int base = (Integer)Config.REAPER_BASE_INTERVAL.get();
      int fastest = Math.min(base, (Integer)Config.REAPER_MIN_INTERVAL.get());
      int cards = this.upgrades.count(UpgradeType.SPEED);
      int interval = base - Math.round((float)(base - fastest) * ((float)cards / (float)UpgradeType.SPEED.maxCards()));
      return Math.max(fastest, interval);
   }

   private void attack(ServerLevel level, BlockState state) {
      if (!this.magnet || this.hasRoom() || this.voidWhenFull && this.hasVoidCard()) {
         boolean harvest = this.upgrades.count(UpgradeType.HARVEST) > 0;
         List<LivingEntity> targets = level.getEntitiesOfClass(
            LivingEntity.class, this.getCollectionArea(), e -> this.canAttack(e) || harvest && this.isHarvestable(e)
         );
         if (!targets.isEmpty()) {
            float baseDamage = (float)(
               (Double)Config.REAPER_BASE_DAMAGE.get() + (double)this.upgrades.count(UpgradeType.DAMAGE) * (Double)Config.REAPER_DAMAGE_PER_CARD.get()
            );
            int fireAspect = this.upgrades.count(UpgradeType.FIRE_ASPECT);
            int beheading = this.upgrades.count(UpgradeType.BEHEADING);
            DamageSource mobSource = this.createDamageSource(level);
            DamageSource playerSource = level.damageSources().generic();
            long now = level.getGameTime();
            int beams = 0;

            for (LivingEntity mob : targets) {
               if (harvest && this.isHarvestable(mob)) {
                  this.harvestAnimal(level, mob, now);
               } else {
                  if (fireAspect > 0) {
                     mob.igniteForSeconds(4.0F * (float)fireAspect);
                  }

                  mob.invulnerableTime = 0;
                  attacking = this;

                  try {
                     mob.hurt(mob instanceof Player ? playerSource : mobSource, baseDamage);
                  } finally {
                     attacking = null;
                  }

                  if (mob.isDeadOrDying()) {
                     this.creditCore(mob.getType());
                     this.reap(mob);
                     if (beheading > 0) {
                        this.dropHead(level, mob, beheading);
                     }

                     if (!(mob instanceof Player)) {
                        Entity gear = mobSource.getEntity();
                        if (gear instanceof Player) {
                           Player killer = (Player)gear;
                           ItemStack gearx = ApothCompat.rollPlayerKillGear(level, mob, this.worldPosition, killer);
                           if (!gearx.isEmpty()) {
                              this.takeOrDrop(mob, gearx);
                           }
                        }
                     }
                  }

                  if (beams < 8) {
                     level.blockEvent(this.worldPosition, state.getBlock(), 1, mob.getId());
                     beams++;
                  }
               }
            }

            level.playSound(null, this.worldPosition, ModSounds.REAPER_STRIKE.get(), SoundSource.BLOCKS, 0.35F, 0.95F + level.random.nextFloat() * 0.1F);
         }
      }
   }

   /** Counts a kill and distils the mob's soul into essence. */
   private void reap(LivingEntity mob) {
      this.stats.kill(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), this.getLevel().getGameTime());
      int amount = (int)Math.round(mob.getMaxHealth() * Config.REAPER_ESSENCE_PER_HEALTH.get());
      if (!(mob instanceof Player) && amount > 0) {
         this.essence.fill(new FluidStack(Registration.ESSENCE.get(), amount), IFluidHandler.FluidAction.EXECUTE);
      }

      this.setChanged();
   }

   private void pushEssence(ServerLevel level) {
      for (Direction dir : Direction.values()) {
         if (this.essence.isEmpty()) {
            return;
         }

         IFluidHandler target = level.getCapability(FluidHandler.BLOCK, this.worldPosition.relative(dir), dir.getOpposite());
         if (target != null) {
            int moved = target.fill(this.essence.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
            this.essence.drain(moved, IFluidHandler.FluidAction.EXECUTE);
         }
      }
   }

   public FluidTank getEssence() {
      return this.essence;
   }

   public IFluidHandler getEssenceOutput() {
      return this.essenceOutput;
   }

   public FarmStats getStats() {
      return this.stats;
   }

   public CompoundTag getClientStats() {
      return this.clientStats;
   }

   private boolean isHarvestable(LivingEntity entity) {
      if (!entity.isAlive() || entity.isBaby()) {
         return false;
      } else if (entity instanceof Sheep sheep) {
         return !sheep.isSheared();
      } else {
         return !(entity instanceof Cow) && !(entity instanceof Chicken)
            ? false
            : this.harvestReady.getOrDefault(entity.getUUID(), 0L) <= this.getLevel().getGameTime();
      }
   }

   private void harvestAnimal(ServerLevel level, LivingEntity animal, long now) {
      ItemStack drop;
      if (animal instanceof Sheep sheep) {
         drop = new ItemStack(woolFor(sheep.getColor()), 1 + level.random.nextInt(3));
         sheep.setSheared(true);
      } else if (animal instanceof Cow) {
         drop = new ItemStack(Items.MILK_BUCKET);
         this.harvestReady.put(animal.getUUID(), now + 2400L);
      } else {
         drop = new ItemStack(Items.EGG);
         this.harvestReady.put(animal.getUUID(), now + 2400L);
      }

      this.takeOrDrop(animal, drop);
      if (this.harvestReady.size() > 512) {
         this.harvestReady.values().removeIf(t -> t <= now);
      }
   }

   private static Item woolFor(DyeColor color) {
      return switch (color) {
         case ORANGE -> Items.ORANGE_WOOL;
         case MAGENTA -> Items.MAGENTA_WOOL;
         case LIGHT_BLUE -> Items.LIGHT_BLUE_WOOL;
         case YELLOW -> Items.YELLOW_WOOL;
         case LIME -> Items.LIME_WOOL;
         case PINK -> Items.PINK_WOOL;
         case GRAY -> Items.GRAY_WOOL;
         case LIGHT_GRAY -> Items.LIGHT_GRAY_WOOL;
         case CYAN -> Items.CYAN_WOOL;
         case PURPLE -> Items.PURPLE_WOOL;
         case BLUE -> Items.BLUE_WOOL;
         case BROWN -> Items.BROWN_WOOL;
         case GREEN -> Items.GREEN_WOOL;
         case RED -> Items.RED_WOOL;
         case BLACK -> Items.BLACK_WOOL;
         default -> Items.WHITE_WOOL;
      };
   }

   private void dropHead(ServerLevel level, LivingEntity mob, int cards) {
      Item head;
      if (mob.getType() == EntityType.ZOMBIE) {
         head = Items.ZOMBIE_HEAD;
      } else if (mob.getType() == EntityType.SKELETON) {
         head = Items.SKELETON_SKULL;
      } else if (mob.getType() == EntityType.CREEPER) {
         head = Items.CREEPER_HEAD;
      } else {
         if (mob.getType() != EntityType.PIGLIN) {
            return;
         }

         head = Items.PIGLIN_HEAD;
      }

      if (level.random.nextDouble() < Math.min(1.0, (double)cards * 0.04)) {
         this.takeOrDrop(mob, new ItemStack(head));
      }
   }

   /** Takes the loot of a mob this Reaper just killed before it ever becomes items on the ground. */
   public static void onDrops(LivingDropsEvent event) {
      ReaperBlockEntity reaper = attacking;
      if (reaper != null && reaper.magnet && !(event.getEntity() instanceof Player)) {
         event.getDrops().removeIf(drop -> {
            ItemStack left = reaper.take(drop.getItem());
            drop.setItem(left);
            return left.isEmpty();
         });
      }
   }

   /** Same as {@link #onDrops}, for the XP. */
   public static void onExperience(LivingExperienceDropEvent event) {
      ReaperBlockEntity reaper = attacking;
      if (reaper != null && reaper.magnet && !(event.getEntity() instanceof Player) && event.getDroppedExperience() > 0) {
         reaper.addXp(event.getDroppedExperience());
         event.setDroppedExperience(0);
         reaper.setChanged();
      }
   }

   private void takeOrDrop(LivingEntity from, ItemStack stack) {
      ItemStack left = this.magnet ? this.take(stack) : stack;
      if (!left.isEmpty()) {
         from.spawnAtLocation(left);
      }
   }

   /** Stores or voids a stack by the block's filter and void rules. Returns what has to stay outside. */
   private ItemStack take(ItemStack stack) {
      if (!this.passesFilter(stack)) {
         return this.canVoid() ? ItemStack.EMPTY : stack;
      }

      ItemStack left = this.insertIntoActiveSlots(stack.copy());
      this.stats.add(FarmStats.Kind.ITEMS, stack.getCount() - left.getCount(), this.getLevel().getGameTime());
      this.setChanged();
      return this.voidWhenFull && this.hasVoidCard() ? ItemStack.EMPTY : left;
   }

   private void creditCore(EntityType<?> type) {
      ItemStack stack = this.coreSlot.getStackInSlot(0);
      if (DataCoreItem.isBoundTo(stack, type)) {
         ItemStack updated = stack.copy();
         DataCoreItem.addData(updated, 1);
         this.coreSlot.setStackInSlot(0, updated);
      }
   }

   public boolean triggerEvent(int id, int param) {
      if (id != 1) {
         return super.triggerEvent(id, param);
      } else {
         if (this.level != null && this.level.isClientSide) {
            Long previous = this.beamTargets.get(param);
            long now = clientClock.getAsLong();
            this.beamTargets.put(param, previous != null && now - previous < 26L ? now - Math.min(now - previous, 4L) : now);
            this.beamRefresh.put(param, now);
            Entity target = this.level.getEntity(param);
            if (target != null) {
               for (int i = 0; i < 4; i++) {
                  this.level.addParticle(ParticleTypes.WITCH, target.getRandomX(0.5), target.getRandomY(), target.getRandomZ(0.5), 0.0, 0.0, 0.0);
               }
            }
         }

         return true;
      }
   }

   public Map<Integer, Long> getBeamTargets() {
      return this.beamTargets;
   }

   public Map<Integer, Long> getBeamRefresh() {
      return this.beamRefresh;
   }

   private DamageSource createDamageSource(ServerLevel level) {
      if (this.upgrades.count(UpgradeType.PLAYER_KILL) <= 0) {
         return level.damageSources().generic();
      } else {
         FakePlayer player = FakePlayerFactory.get(level, FAKE_PLAYER_PROFILE);
         Vec3 center = Vec3.atCenterOf(this.worldPosition);
         player.setPos(center.x, center.y, center.z);
         ItemStack weapon = new ItemStack(Items.NETHERITE_SWORD);
         int looting = this.upgrades.count(UpgradeType.LOOTING);
         if (looting > 0) {
            weapon.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), looting);
         }

         player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
         return level.damageSources().playerAttack(player);
      }
   }

   private boolean canAttack(LivingEntity entity) {
      if (!entity.isAlive() || entity instanceof ArmorStand || entity instanceof FakePlayer || entity.getType().is(Registration.REAPER_IMMUNE) || SoulBoss.of(entity) != null) {
         return false;
      } else if (!(entity instanceof Player player)) {
         boolean hostile = entity instanceof Enemy;

         boolean matches = switch (this.targetMode) {
            case ALL -> true;
            case PLAYERS -> false;
            case FRIENDLY -> !hostile;
            case HOSTILE -> hostile;
         };
         if (!matches || !passesMobFilter(this.filteredMobs, this.onlyFilteredMobs, BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
            return false;
         } else if (!(Boolean)Config.REAPER_KILL_NAMED.get() && entity.hasCustomName()) {
            return false;
         } else {
            if (!(Boolean)Config.REAPER_KILL_PETS.get() && entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
               return false;
            }

            return true;
         }
      } else {
         return !player.isCreative() && !player.isSpectator() ? this.targetMode == TargetMode.ALL || this.targetMode == TargetMode.PLAYERS : false;
      }
   }

   /** An empty list lets every mob through, so switching modes on a new Reaper can't stop it working. */
   public static boolean passesMobFilter(Set<ResourceLocation> mobs, boolean only, ResourceLocation mob) {
      return mobs.isEmpty() || mobs.contains(mob) == only;
   }

   public Set<ResourceLocation> getFilteredMobs() {
      return this.filteredMobs;
   }

   /** True: attack only the listed mobs. False: attack everything except them. */
   public boolean isOnlyFilteredMobs() {
      return this.onlyFilteredMobs;
   }

   private void toggleFilteredMob(EntityType<?> type) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      if (!this.filteredMobs.remove(id) && this.filteredMobs.size() < MAX_FILTERED_MOBS) {
         this.filteredMobs.add(id);
      }
   }

   private void collect(ServerLevel level) {
      AABB area = this.getCollectionArea();

      for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && !e.getItem().isEmpty())) {
         ItemStack left = this.take(itemEntity.getItem());
         if (left.isEmpty()) {
            itemEntity.discard();
         } else if (left.getCount() != itemEntity.getItem().getCount()) {
            itemEntity.setItem(left);
         }
      }

      for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, area, Entity::isAlive)) {
         this.addXp(orbTotal(orb));
         orb.discard();
         this.setChanged();
      }
   }

   private static int orbTotal(ExperienceOrb orb) {
      CompoundTag tag = orb.saveWithoutId(new CompoundTag());
      int count = Math.max(1, tag.getInt("Count"));
      long total = (long)orb.getValue() * (long)count;
      return (int)Math.min(2147483647L, total);
   }

   private void addXp(int amount) {
      this.stats.add(FarmStats.Kind.XP, amount, this.getLevel().getGameTime());
      this.storedXp = (int)Math.min(2147483647L, (long)this.storedXp + (long)amount);
   }

   private void eject(ServerLevel level, BlockState state) {
      Direction facing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      Direction back = facing.getOpposite();
      IItemHandler target = (IItemHandler)level.getCapability(ItemHandler.BLOCK, this.worldPosition.relative(back), facing);
      if (target != null) {
         int moved = 0;

         for (int i = 0; i < this.storage.getSlots() && moved < 4; i++) {
            ItemStack simulated = this.storage.extractItem(i, 64, true);
            if (!simulated.isEmpty()) {
               ItemStack notAccepted = ItemHandlerHelper.insertItem(target, simulated, true);
               int amount = simulated.getCount() - notAccepted.getCount();
               if (amount > 0) {
                  ItemStack extracted = this.storage.extractItem(i, amount, false);
                  ItemStack leftover = ItemHandlerHelper.insertItem(target, extracted, false);
                  if (!leftover.isEmpty()) {
                     this.storage.insertItem(i, leftover, false);
                  }

                  moved++;
               }
            }
         }
      }
   }

   private void pushXpToTanks(ServerLevel level) {
      if (this.storedXp > 0) {
         for (Direction dir : Direction.values()) {
            BlockEntity before = level.getBlockEntity(this.worldPosition.relative(dir));
            if (before instanceof XpTankBlockEntity) {
               XpTankBlockEntity tank = (XpTankBlockEntity)before;
               int beforex = this.storedXp;
               this.storedXp = tank.addXp(this.storedXp);
               if (this.storedXp != beforex) {
                  this.setChanged();
               }

               if (this.storedXp <= 0) {
                  return;
               }
            }
         }
      }
   }

   public int getActiveSlots() {
      return Math.min(54, 9 + this.upgrades.count(UpgradeType.STORAGE) * 9);
   }

   private boolean hasRoom() {
      int active = this.getActiveSlots();

      for (int i = 0; i < active; i++) {
         ItemStack stack = this.storage.getStackInSlot(i);
         if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private ItemStack insertIntoActiveSlots(ItemStack stack) {
      int active = this.getActiveSlots();

      for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
         for (int i = 0; i < active && !stack.isEmpty(); i++) {
            boolean slotEmpty = this.storage.getStackInSlot(i).isEmpty();
            if (pass == 0 != slotEmpty) {
               stack = this.storage.insertItem(i, stack, false);
            }
         }
      }

      return stack;
   }

   private boolean passesFilter(ItemStack stack) {
      boolean listed = false;

      for (int i = 0; i < this.filter.getSlots(); i++) {
         ItemStack entry = this.filter.getStackInSlot(i);
         if (!entry.isEmpty() && ItemStack.isSameItem(entry, stack)) {
            listed = true;
            break;
         }
      }

      return this.whitelist == listed;
   }

   private boolean hasVoidCard() {
      return this.upgrades.count(UpgradeType.VOID) > 0;
   }

   private boolean canVoid() {
      return this.voidEnabled && this.hasVoidCard();
   }

   public int getMaxSize() {
      return Math.min(20, 3 + this.upgrades.count(UpgradeType.RANGE) * 2);
   }

   public int getMaxOffset() {
      return Math.min(20, 3 + this.upgrades.count(UpgradeType.RANGE) * 2);
   }

   private static int autoHeight(int range) {
      return 3 + 2 * (range / 2);
   }

   private void fitAreaToFront(Direction facing) {
      int range = this.upgrades.count(UpgradeType.RANGE);
      // Stay inside the area cap, or the area would be pushed out and leave a gap in front of the block.
      int maxSize = this.getMaxSize();
      int width = clampSize(3 + 2 * range, maxSize);
      int depth = clampSize(3 + 2 * range, maxSize);
      int height = clampSize(autoHeight(range), maxSize);
      int forward = (depth + 1) / 2;
      this.offX = facing.getStepX() * forward;
      this.offZ = facing.getStepZ() * forward;
      this.offY = (height - 1) / 2;
      boolean alongX = facing.getAxis() == Axis.X;
      this.sizeX = alongX ? depth : width;
      this.sizeZ = alongX ? width : depth;
      this.sizeY = height;
   }

   private Direction getFacing() {
      return (Direction)this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   public AABB getCollectionArea() {
      BlockPos center = this.worldPosition.offset(this.offX, this.offY, this.offZ);
      return new AABB(center).inflate((double)(this.sizeX - 1) / 2.0, (double)(this.sizeY - 1) / 2.0, (double)(this.sizeZ - 1) / 2.0);
   }

   public boolean isShowingArea() {
      return this.showArea;
   }

   private void clampArea() {
      int maxSize = this.getMaxSize();
      int maxOffset = this.getMaxOffset();
      this.sizeX = clampSize(this.sizeX, maxSize);
      this.sizeY = clampSize(this.sizeY, maxSize);
      this.sizeZ = clampSize(this.sizeZ, maxSize);
      this.offX = Mth.clamp(this.offX, -maxOffset, maxOffset);
      this.offY = Mth.clamp(this.offY, -maxOffset, maxOffset);
      this.offZ = Mth.clamp(this.offZ, -maxOffset, maxOffset);
   }

   private static int clampSize(int size, int max) {
      int clamped = Mth.clamp(size, 1, max);
      return clamped % 2 == 0 ? clamped - 1 : clamped;
   }

   public void handleButton(int id, Player player) {
      if (id == BTN_STATS_REFRESH || id == BTN_STATS_RESET) {
         if (id == BTN_STATS_RESET) {
            this.stats.clear();
            this.setChanged();
         }

         this.syncToClient();
         return;
      }

      boolean manualAreaChange = id >= 0 && id < 12;
      if (manualAreaChange) {
         this.autoArea = false;
      }

      if (id >= 0 && id < 6) {
         int axis = (id - 0) / 2;
         int delta = (id - 0) % 2 == 0 ? -1 : 1;
         switch (axis) {
            case 0:
               this.offX += delta;
               break;
            case 1:
               this.offY += delta;
               break;
            default:
               this.offZ += delta;
         }
      } else if (id >= 6 && id < 12) {
         int axis = (id - 6) / 2;
         int delta = (id - 6) % 2 == 0 ? -2 : 2;
         switch (axis) {
            case 0:
               this.sizeX += delta;
               break;
            case 1:
               this.sizeY += delta;
               break;
            default:
               this.sizeZ += delta;
         }
      } else if (id == 12) {
         this.whitelist = !this.whitelist;
      } else if (id == 13) {
         this.voidEnabled = !this.voidEnabled;
      } else if (id == 14) {
         this.voidWhenFull = !this.voidWhenFull;
      } else if (id == 15) {
         this.showArea = !this.showArea;
      } else if (id == 16) {
         this.autoEject = !this.autoEject;
      } else if (id == 22) {
         this.magnet = !this.magnet;
      } else if (id == 18) {
         this.autoArea = !this.autoArea;
         if (this.autoArea) {
            this.fitAreaToFront(this.getFacing());
         }
      } else if (id == 19) {
         this.control.togglePower();
      } else if (id == 20) {
         this.control.cycleRedstone();
      } else if (id == 21) {
         this.targetMode = this.targetMode.next();
      } else if (id == BTN_MOB_MODE) {
         this.onlyFilteredMobs = !this.onlyFilteredMobs;
      } else if (id == BTN_MOB_CLEAR) {
         this.filteredMobs.clear();
      } else if (id >= BTN_MOB_BASE && id - BTN_MOB_BASE < BuiltInRegistries.ENTITY_TYPE.size()) {
         this.toggleFilteredMob(BuiltInRegistries.ENTITY_TYPE.byId(id - BTN_MOB_BASE));
      } else if (id == 17 && this.storedXp > 0) {
         player.giveExperiencePoints(this.storedXp);
         this.storedXp = 0;
      }

      this.clampArea();
      this.setChanged();
      this.syncToClient();
   }

   private void onUpgradesChanged() {
      if (this.autoArea) {
         this.fitAreaToFront(this.getFacing());
      }

      this.clampArea();
      this.setChanged();
      this.syncToClient();
   }

   private void syncToClient() {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   public ItemStackHandler getStorage() {
      return this.storage;
   }

   public UpgradeItemHandler getUpgrades() {
      return this.upgrades;
   }

   public ItemStackHandler getFilter() {
      return this.filter;
   }

   public ItemStackHandler getCoreSlot() {
      return this.coreSlot;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public IItemHandler getOutputHandler(@Nullable Direction side) {
      return this.outputHandler;
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.reaper_block");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new ReaperMenu(containerId, playerInventory, this);
   }

   public void dropContents(Level level, BlockPos pos) {
      for (int i = 0; i < this.storage.getSlots(); i++) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.storage.getStackInSlot(i));
      }

      for (int i = 0; i < this.upgrades.getSlots(); i++) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.upgrades.getStackInSlot(i));
      }

      Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.coreSlot.getStackInSlot(0).copy());
      if (this.storedXp > 0 && level instanceof ServerLevel serverLevel) {
         ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), this.storedXp);
         this.storedXp = 0;
      }
   }

   private void writeSettings(CompoundTag tag) {
      tag.putInt("OffX", this.offX);
      tag.putInt("OffY", this.offY);
      tag.putInt("OffZ", this.offZ);
      tag.putInt("SizeX", this.sizeX);
      tag.putInt("SizeY", this.sizeY);
      tag.putInt("SizeZ", this.sizeZ);
      tag.putBoolean("Whitelist", this.whitelist);
      tag.putBoolean("Void", this.voidEnabled);
      tag.putBoolean("VoidWhenFull", this.voidWhenFull);
      tag.putBoolean("ShowArea", this.showArea);
      tag.putBoolean("AutoEject", this.autoEject);
      tag.putBoolean("Magnet", this.magnet);
      tag.putBoolean("AutoArea", this.autoArea);
      tag.putInt("Target", this.targetMode.ordinal());
      ListTag mobs = new ListTag();
      this.filteredMobs.forEach(id -> mobs.add(StringTag.valueOf(id.toString())));
      tag.put("MobFilter", mobs);
      tag.putBoolean("MobFilterOnly", this.onlyFilteredMobs);
      this.control.save(tag);
   }

   private void readSettings(CompoundTag tag) {
      this.control.load(tag);
      if (tag.contains("Target")) {
         this.targetMode = TargetMode.byIndex(tag.getInt("Target"));
      }

      if (tag.contains("MobFilter")) {
         this.filteredMobs.clear();

         for (Tag entry : tag.getList("MobFilter", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getAsString());
            if (id != null) {
               this.filteredMobs.add(id);
            }
         }

         this.onlyFilteredMobs = tag.getBoolean("MobFilterOnly");
      }

      if (tag.contains("SizeX")) {
         this.offX = tag.getInt("OffX");
         this.offY = tag.getInt("OffY");
         this.offZ = tag.getInt("OffZ");
         this.sizeX = tag.getInt("SizeX");
         this.sizeY = tag.getInt("SizeY");
         this.sizeZ = tag.getInt("SizeZ");
         this.whitelist = tag.getBoolean("Whitelist");
         this.voidEnabled = tag.getBoolean("Void");
         this.voidWhenFull = tag.getBoolean("VoidWhenFull");
         this.showArea = tag.getBoolean("ShowArea");
         this.autoEject = tag.getBoolean("AutoEject");
         this.magnet = !tag.contains("Magnet") || tag.getBoolean("Magnet");
         this.autoArea = tag.contains("AutoArea") && tag.getBoolean("AutoArea");
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Storage", this.storage.serializeNBT(registries));
      tag.put("Upgrades", this.upgrades.serializeNBT(registries));
      tag.put("Filter", this.filter.serializeNBT(registries));
      tag.put("DataCore", this.coreSlot.serializeNBT(registries));
      tag.putInt("Xp", this.storedXp);
      tag.put("Stats", this.stats.save());
      tag.put("Essence", this.essence.writeToNBT(registries, new CompoundTag()));
      this.writeSettings(tag);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Storage")) {
         this.storage.deserializeNBT(registries, tag.getCompound("Storage"));
      }

      if (tag.contains("DataCore")) {
         this.coreSlot.deserializeNBT(registries, tag.getCompound("DataCore"));
      }

      if (tag.contains("Upgrades")) {
         ItemStackHandler saved = new ItemStackHandler();
         saved.deserializeNBT(registries, tag.getCompound("Upgrades"));
         ItemStack[] sorted = new ItemStack[this.upgrades.getSlots()];
         Arrays.fill(sorted, ItemStack.EMPTY);

         for (int i = 0; i < saved.getSlots(); i++) {
            ItemStack stack = saved.getStackInSlot(i);
            Item slot = stack.getItem();
            if (slot instanceof UpgradeCardItem) {
               UpgradeCardItem card = (UpgradeCardItem)slot;
               int slotx = this.upgrades.slotFor(card.getUpgradeType());
               if (slotx >= 0) {
                  int count = Math.min(sorted[slotx].getCount() + stack.getCount(), stack.getMaxStackSize());
                  sorted[slotx] = stack.copyWithCount(count);
               }
            }
         }

         for (int ix = 0; ix < sorted.length; ix++) {
            this.upgrades.setStackInSlot(ix, sorted[ix]);
         }
      }

      if (tag.contains("Filter")) {
         this.filter.deserializeNBT(registries, tag.getCompound("Filter"));
      }

      if (tag.contains("Xp")) {
         this.storedXp = tag.getInt("Xp");
      }

      if (tag.contains("Stats")) {
         this.stats.load(tag.getCompound("Stats"));
      }

      if (tag.contains("Essence")) {
         this.essence.readFromNBT(registries, tag.getCompound("Essence"));
      }

      if (tag.contains("StatsSummary")) {
         this.clientStats = tag.getCompound("StatsSummary");
      }

      this.readSettings(tag);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.writeSettings(tag);
      if (this.level != null) {
         CompoundTag summary = this.stats.summary(this.level.getGameTime());
         summary.putInt("Essence", this.essence.getFluidAmount());
         tag.put("StatsSummary", summary);
      }

      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   /** Pipes can take essence out but not put any in. */
   private class EssenceOutput implements IFluidHandler {
      public int getTanks() {
         return 1;
      }

      public FluidStack getFluidInTank(int tank) {
         return ReaperBlockEntity.this.essence.getFluidInTank(tank);
      }

      public int getTankCapacity(int tank) {
         return ESSENCE_CAPACITY;
      }

      public boolean isFluidValid(int tank, FluidStack stack) {
         return false;
      }

      public int fill(FluidStack resource, FluidAction action) {
         return 0;
      }

      public FluidStack drain(FluidStack resource, FluidAction action) {
         return ReaperBlockEntity.this.essence.drain(resource, action);
      }

      public FluidStack drain(int maxDrain, FluidAction action) {
         return ReaperBlockEntity.this.essence.drain(maxDrain, action);
      }
   }

   private static record OutputOnlyHandler(IItemHandler inner) implements IItemHandler {
      public int getSlots() {
         return this.inner.getSlots();
      }

      public ItemStack getStackInSlot(int slot) {
         return this.inner.getStackInSlot(slot);
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         return stack;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return this.inner.extractItem(slot, amount, simulate);
      }

      public int getSlotLimit(int slot) {
         return this.inner.getSlotLimit(slot);
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return false;
      }
   }
}
