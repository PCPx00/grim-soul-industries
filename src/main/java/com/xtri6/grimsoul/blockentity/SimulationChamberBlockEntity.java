package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.compat.ApothCompat;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeCardItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.MachineControl;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.SimulationMenu;
import com.xtri6.grimsoul.menu.UpgradeItemHandler;
import com.xtri6.grimsoul.stats.PlayerStats;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SimulationChamberBlockEntity extends BlockEntity implements MenuProvider {
   public static final UpgradeType[] CARD_SLOTS = new UpgradeType[]{
      UpgradeType.SPEED, UpgradeType.LOOTING, UpgradeType.EFFICIENCY, UpgradeType.PLAYER_KILL, UpgradeType.BOSS_CORE, UpgradeType.PARALLEL
   };
   public static final int CARD_COUNT = CARD_SLOTS.length;
   public static final int OUTPUT_SLOTS = 18;
   private static final int PUSH_INTERVAL = 10;
   public static final int STATUS_RUNNING = 0;
   public static final int STATUS_NO_CORE = 1;
   public static final int STATUS_UNBOUND = 2;
   public static final int STATUS_NO_POWER = 3;
   public static final int STATUS_FULL = 4;
   public static final int STATUS_OFF = 5;
   public static final int STATUS_BLOCKED = 6;
   public static final int BTN_POWER = 0;
   public static final int BTN_REDSTONE = 1;
   public static final int BTN_EJECT = 2;
   public static final int BTN_TAKE_XP = 3;
   public static final int BTN_DOSSIER = 4;
   public static final int DOSSIER_SAMPLES = 200;
   public static final int DATA_STATUS = 0;
   public static final int DATA_PROGRESS = 1;
   public static final int DATA_INTERVAL = 2;
   public static final int DATA_ENERGY_LO = 3;
   public static final int DATA_ENERGY_HI = 4;
   public static final int DATA_CAPACITY_LO = 5;
   public static final int DATA_CAPACITY_HI = 6;
   public static final int DATA_COST_LO = 7;
   public static final int DATA_COST_HI = 8;
   public static final int DATA_CHANCE = 9;
   public static final int DATA_XP_LO = 10;
   public static final int DATA_XP_HI = 11;
   public static final int DATA_ENABLED = 12;
   public static final int DATA_REDSTONE = 13;
   public static final int DATA_EJECT = 14;
   public static final int DATA_RUNS_LO = 15;
   public static final int DATA_RUNS_HI = 16;
   public static final int DATA_COUNT = 17;
   private final ItemStackHandler core = new ItemStackHandler(1) {
      public boolean isItemValid(int slot, ItemStack stack) {
         return stack.getItem() instanceof DataCoreItem;
      }

      public int getSlotLimit(int slot) {
         return 1;
      }

      protected void onContentsChanged(int slot) {
         SimulationChamberBlockEntity.this.progress = 0;
         SimulationChamberBlockEntity.this.setChanged();
         SimulationChamberBlockEntity.this.syncToClient();
      }
   };
   private final UpgradeItemHandler cards = createCardHandler(this::setChanged);
   private final ItemStackHandler output = new ItemStackHandler(18) {
      protected void onContentsChanged(int slot) {
         SimulationChamberBlockEntity.this.setChanged();
      }
   };
   private final SimulationChamberBlockEntity.ChamberEnergy energy = new SimulationChamberBlockEntity.ChamberEnergy((Integer)Config.SIM_CAPACITY.get());
   private final MachineControl control = new MachineControl(RedstoneMode.IGNORE);
   private boolean autoEject = true;
   private int progress = 0;
   private int storedXp = 0;
   private int status = 1;
   private int runs = 0;
   private CompoundTag dossier = new CompoundTag();
   private int pushTimer = 0;
   /** Drops that didn't fit in the output. The chamber pauses until they do. */
   private final List<ItemStack> waiting = new ArrayList<>();
   @Nullable
   private UUID owner;
   private boolean overfillChecked = false;
   @Nullable
   private LivingEntity simEntity;
   @Nullable
   private ResourceLocation clientMobId;
   @Nullable
   private Entity displayEntity;
   private final IItemHandler outputHandler = new IItemHandler() {
      public int getSlots() {
         return 18;
      }

      public ItemStack getStackInSlot(int slot) {
         return SimulationChamberBlockEntity.this.output.getStackInSlot(slot);
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         return stack;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return SimulationChamberBlockEntity.this.output.extractItem(slot, amount, simulate);
      }

      public int getSlotLimit(int slot) {
         return SimulationChamberBlockEntity.this.output.getSlotLimit(slot);
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return false;
      }
   };
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> SimulationChamberBlockEntity.this.status;
            case 1 -> Math.min(SimulationChamberBlockEntity.this.progress, 32767);
            case 2 -> Math.min(SimulationChamberBlockEntity.this.getInterval(), 32767);
            case 3 -> SimulationChamberBlockEntity.this.energy.getEnergyStored() & 65535;
            case 4 -> SimulationChamberBlockEntity.this.energy.getEnergyStored() >>> 16;
            case 5 -> SimulationChamberBlockEntity.this.energy.getMaxEnergyStored() & 65535;
            case 6 -> SimulationChamberBlockEntity.this.energy.getMaxEnergyStored() >>> 16;
            case 7 -> SimulationChamberBlockEntity.this.getRunCost() & 65535;
            case 8 -> SimulationChamberBlockEntity.this.getRunCost() >>> 16;
            case 9 -> DataCoreItem.chance(DataCoreItem.getTier(SimulationChamberBlockEntity.this.core.getStackInSlot(0)));
            case 10 -> SimulationChamberBlockEntity.this.storedXp & 65535;
            case 11 -> SimulationChamberBlockEntity.this.storedXp >>> 16;
            case 12 -> SimulationChamberBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 13 -> SimulationChamberBlockEntity.this.control.getRedstoneMode().ordinal();
            case 14 -> SimulationChamberBlockEntity.this.autoEject ? 1 : 0;
            case 15 -> SimulationChamberBlockEntity.this.runs & 65535;
            case 16 -> SimulationChamberBlockEntity.this.runs >>> 16;
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 17;
      }
   };

   public SimulationChamberBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.SIMULATION_CHAMBER_ENTITY.get(), pos, state);
   }

   public static UpgradeItemHandler createCardHandler(Runnable onChanged) {
      return new UpgradeItemHandler(CARD_COUNT, EnumSet.copyOf(Arrays.asList(CARD_SLOTS)), onChanged).dedicated(CARD_SLOTS);
   }

   public int getInterval() {
      int base = (Integer)Config.SIM_BASE_INTERVAL.get();
      int fastest = Math.min(base, (Integer)Config.SIM_MIN_INTERVAL.get());
      int speed = this.cards.count(UpgradeType.SPEED);
      return Math.max(fastest, base - Math.round((float)(base - fastest) * ((float)speed / (float)UpgradeType.SPEED.maxCards())));
   }

   public Optional<EntityType<?>> getCoreMob() {
      return DataCoreItem.getMob(this.core.getStackInSlot(0));
   }

   public int getRunCost() {
      Optional<EntityType<?>> mob = this.getCoreMob();
      if (mob.isEmpty()) {
         return 0;
      } else {
         double health = 20.0;
         if (this.level instanceof ServerLevel serverLevel) {
            LivingEntity entity = this.getSimEntity(serverLevel, mob.get());
            if (entity != null) {
               health = (double)entity.getMaxHealth();
            }
         }

         double factor = Math.max(1.0, health / 20.0);
         double efficiency = (Double)Config.SIM_MAX_EFFICIENCY.get()
            * (double)this.cards.count(UpgradeType.EFFICIENCY)
            / (double)UpgradeType.EFFICIENCY.maxCards();
         double bossDiscount = this.cards.count(UpgradeType.BOSS_CORE) > 0 && DataCoreItem.isBoss(mob.get()) ? 0.5 : 1.0;
         return (int)Math.min(2147483647L, Math.round((double)Config.SIM_BASE_COST.get() * factor * (1.0 - efficiency) * bossDiscount * this.getRunsAtOnce()));
      }
   }

   private int costPerTick() {
      return (int)Math.ceil((double)this.getRunCost() / (double)Math.max(1, this.getInterval()));
   }

   @Nullable
   private LivingEntity getSimEntity(ServerLevel level, EntityType<?> type) {
      if (this.simEntity == null || this.simEntity.getType() != type) {
         Entity created = type.create(level);
         this.simEntity = created instanceof LivingEntity living ? living : null;
         if (created != null && this.simEntity == null) {
            created.discard();
         }
      }

      return this.simEntity;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, SimulationChamberBlockEntity be) {
      if (level instanceof ServerLevel serverLevel) {
         if (!be.overfillChecked) {
            be.overfillChecked = true;
            be.cards.dropExtraCards(level, pos);
         }

         if (++be.pushTimer >= 10) {
            be.pushTimer = 0;
            if (be.autoEject) {
               be.pushOutput(serverLevel);
            }

            be.storeWaiting();
            be.pushXpToTanks(serverLevel);
         }

         if (level.getGameTime() % 20L == 0L && !be.dossierKey().equals(be.dossier.getString("Key"))) {
            be.sampleDossier(serverLevel);
         }

         ItemStack coreStack = be.core.getStackInSlot(0);
         Optional<EntityType<?>> mob = be.getCoreMob();
         int newStatus;
         if (!be.control.isActive(level, pos)) {
            newStatus = 5;
         } else if (coreStack.isEmpty()) {
            newStatus = 1;
         } else if (mob.isEmpty()) {
            newStatus = 2;
         } else if (!DataCoreItem.canBind(mob.get()) || be.getSimEntity(serverLevel, mob.get()) == null) {
            newStatus = 6;
         } else if (!be.waiting.isEmpty() || !be.hasRoom()) {
            newStatus = 4;
         } else if (be.energy.getEnergyStored() < be.costPerTick()) {
            newStatus = 3;
         } else {
            newStatus = 0;
         }

         be.status = newStatus;
         MachineBlock.setActive(level, pos, state, newStatus == 0);
         if (newStatus == 0) {
            be.energy.use(be.costPerTick());
            be.setChanged();
            if (++be.progress >= be.getInterval()) {
               be.progress = 0;
               be.simulate(serverLevel, mob.get());
            }
         } else {
            if (newStatus == 1 || newStatus == 2 || newStatus == 5) {
               be.progress = 0;
            }
         }
      }
   }

   /** How many kills one run rolls: 1, plus 1 per Parallel card. */
   public int getRunsAtOnce() {
      return 1 + this.cards.count(UpgradeType.PARALLEL);
   }

   /** Looting cards plus the bonus from the Soul Card's tier. */
   private int getLooting() {
      return this.cards.count(UpgradeType.LOOTING) + DataCoreItem.lootingBonus(DataCoreItem.getTier(this.core.getStackInSlot(0)));
   }

   private void simulate(ServerLevel level, EntityType<?> type) {
      LivingEntity entity = this.getSimEntity(level, type);
      if (entity == null) {
         return;
      }

      boolean succeeded = false;

      for (int i = 0; i < this.getRunsAtOnce(); i++) {
         // Read the tier again for every kill: the one before may have leveled the card up.
         if (level.random.nextInt(100) < DataCoreItem.chance(DataCoreItem.getTier(this.core.getStackInSlot(0)))) {
            this.simulateKill(level, type, entity);
            succeeded = true;
         }
      }

      if (succeeded) {
         level.playSound(null, this.worldPosition, ModSounds.CHAMBER_RUN.get(), SoundSource.BLOCKS, 0.3F, 0.95F + level.random.nextFloat() * 0.1F);
         this.setChanged();
      }
   }

   private void simulateKill(ServerLevel level, EntityType<?> type, LivingEntity entity) {
      this.runs++;
      GrimSoul.bumpOwnerStat(level, this.owner, PlayerStats.CHAMBER_RUNS);
      FakePlayer player = FakePlayerFactory.get(level, ReaperBlockEntity.FAKE_PLAYER_PROFILE);
      Vec3 center = Vec3.atCenterOf(this.worldPosition);
      player.setPos(center.x, center.y, center.z);
      entity.setPos(center.x, center.y + 1.0, center.z);
      ItemStack weapon = new ItemStack(Items.NETHERITE_SWORD);
      int looting = this.getLooting();
      if (looting > 0) {
         weapon.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), looting);
      }

      player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
      DamageSource source = level.damageSources().playerAttack(player);
      boolean playerKill = this.cards.count(UpgradeType.PLAYER_KILL) > 0;
      Entity created = type.create(level);
      if (created instanceof LivingEntity victim) {
         victim.setPos(center.x, center.y + 1.0, center.z);
         victim.lastHurtByPlayer = playerKill ? player : null;
         victim.lastHurtByPlayerTime = playerKill ? 100 : 0;
         victim.skipDropExperience();
         List<ItemStack> drops = SimDrops.capture(victim, () -> SimDrops.dropAllDeathLoot(victim, level, source));
         int tier = DataCoreItem.getTier(this.core.getStackInSlot(0));
         boolean twice = level.random.nextInt(100) < DataCoreItem.doubleDropChance(tier);

         for (ItemStack stack : drops) {
            this.store(stack.copy());
            if (twice) {
               this.store(stack.copy());
            }
         }

         if (playerKill) {
            this.store(ApothCompat.rollPlayerKillGear(level, victim, this.worldPosition, player));
         }

         victim.discard();
      } else if (created != null) {
         created.discard();
      }

      player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      int xp = playerKill ? entity.getExperienceReward(level, player) : 0;
      if (playerKill && entity instanceof EnderDragon) {
         xp = 500;
      }

      if (xp > 0) {
         this.storedXp = (int)Math.min(2147483647L, (long)this.storedXp + (long)xp);
      }

      ItemStack coreStack = this.core.getStackInSlot(0);
      int dataPerRun = Config.SIM_DATA_PER_RUN.get();
      if (dataPerRun > 0 && DataCoreItem.getTier(coreStack) < DataCoreItem.MAX_TIER) {
         ItemStack updated = coreStack.copy();
         DataCoreItem.addData(updated, dataPerRun);
         this.core.setStackInSlot(0, updated);
      }
   }

   /** Puts a drop in the output, or holds on to it until there's room. */
   private void store(ItemStack stack) {
      if (!stack.isEmpty()) {
         ItemStack left = ItemHandlerHelper.insertItemStacked(this.output, stack, false);
         if (!left.isEmpty()) {
            this.waiting.add(left);
         }
      }
   }

   private void storeWaiting() {
      if (!this.waiting.isEmpty()) {
         List<ItemStack> stacks = List.copyOf(this.waiting);
         this.waiting.clear();
         stacks.forEach(this::store);
         this.setChanged();
      }
   }

   /** The first player to place or open the chamber gets the credit for its runs. */
   public void claimFor(Player player) {
      if (this.owner == null) {
         this.owner = player.getUUID();
         this.setChanged();
      }
   }

   private boolean hasRoom() {
      for (int i = 0; i < this.output.getSlots(); i++) {
         if (this.output.getStackInSlot(i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private void pushOutput(ServerLevel level) {
      for (Direction dir : Direction.values()) {
         IItemHandler target = (IItemHandler)level.getCapability(ItemHandler.BLOCK, this.worldPosition.relative(dir), dir.getOpposite());
         if (target != null) {
            for (int i = 0; i < this.output.getSlots(); i++) {
               ItemStack stack = this.output.getStackInSlot(i);
               if (!stack.isEmpty()) {
                  ItemStack left = ItemHandlerHelper.insertItemStacked(target, stack.copy(), false);
                  if (left.getCount() != stack.getCount()) {
                     this.output.setStackInSlot(i, left);
                  }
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

   public void handleButton(int id, Player player) {
      switch (id) {
         case 0:
            this.control.togglePower();
            break;
         case 1:
            this.control.cycleRedstone();
            break;
         case 2:
            this.autoEject = !this.autoEject;
            break;
         case 3:
            if (this.storedXp > 0) {
               player.giveExperiencePoints(this.storedXp);
               this.storedXp = 0;
            }
            break;
         case 4:
            if (this.level instanceof ServerLevel serverLevel) {
               this.sampleDossier(serverLevel);
            }

            return;
         default:
            return;
      }

      this.setChanged();
   }

   public CompoundTag getDossier() {
      return this.dossier;
   }

   private String dossierKey() {
      String mob = this.getCoreMob().map(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()).orElse("");
      return mob
         + "|"
         + DataCoreItem.chance(DataCoreItem.getTier(this.core.getStackInSlot(0)))
         + "|"
         + this.getLooting()
         + "|"
         + DataCoreItem.doubleDropChance(DataCoreItem.getTier(this.core.getStackInSlot(0)))
         + "|"
         + (this.cards.count(UpgradeType.PLAYER_KILL) > 0);
   }

   private void sampleDossier(ServerLevel level) {
      CompoundTag fresh;
      try {
         fresh = this.getCoreMob().map(type -> this.buildDossier(level, (EntityType<?>)type)).orElseGet(CompoundTag::new);
      } catch (RuntimeException var4) {
         GrimSoul.LOGGER.error("Loot dossier failed for the Reaper Virtualization Chamber at {}", this.worldPosition, var4);
         fresh = new CompoundTag();
      }

      fresh.putString("Key", this.dossierKey());
      this.dossier = fresh;
      this.setChanged();
      level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
   }

   private CompoundTag buildDossier(ServerLevel level, EntityType<?> type) {
      CompoundTag result = new CompoundTag();
      LivingEntity probe = this.getSimEntity(level, type);
      if (probe == null) {
         return result;
      } else {
         int chance = DataCoreItem.chance(DataCoreItem.getTier(this.core.getStackInSlot(0)));
         int looting = this.getLooting();
         int twice = DataCoreItem.doubleDropChance(DataCoreItem.getTier(this.core.getStackInSlot(0)));
         boolean playerKill = this.cards.count(UpgradeType.PLAYER_KILL) > 0;
         Vec3 center = Vec3.atCenterOf(this.worldPosition);
         FakePlayer player = FakePlayerFactory.get(level, ReaperBlockEntity.FAKE_PLAYER_PROFILE);
         player.setPos(center.x, center.y, center.z);
         ItemStack weapon = new ItemStack(Items.NETHERITE_SWORD);
         if (looting > 0) {
            weapon.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), looting);
         }

         player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
         DamageSource source = level.damageSources().playerAttack(player);
         // Counted in hundredths of an item, so the average can include the double-drop chance.
         Map<ResourceLocation, Long> totals = new HashMap<>();
         long xpTotal = 0L;
         int samples = 0;
         int xpEach = playerKill ? (probe instanceof EnderDragon ? 500 : probe.getExperienceReward(level, player)) : 0;

         for (int i = 0; i < 200; i++) {
            Entity created = type.create(level);
            if (created instanceof LivingEntity) {
               LivingEntity victim = (LivingEntity)created;
               samples++;
               victim.setPos(center.x, center.y + 1.0, center.z);
               victim.lastHurtByPlayer = playerKill ? player : null;
               victim.lastHurtByPlayerTime = playerKill ? 100 : 0;
               victim.skipDropExperience();

               for (ItemStack stack : SimDrops.capture(victim, () -> SimDrops.dropAllDeathLoot(victim, level, source))) {
                  if (!stack.isEmpty()) {
                     totals.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()), (long)stack.getCount() * (100 + twice), Long::sum);
                  }
               }

               if (playerKill) {
                  ItemStack gear = ApothCompat.rollPlayerKillGear(level, victim, this.worldPosition, player);
                  if (!gear.isEmpty()) {
                     totals.merge(BuiltInRegistries.ITEM.getKey(gear.getItem()), (long)gear.getCount() * 100, Long::sum);
                  }

                  xpTotal += (long)xpEach;
               }

               victim.discard();
            } else if (created != null) {
               created.discard();
               break;
            }
         }

         player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         if (samples == 0) {
            return result;
         } else {
            double scale = (double)chance / 100.0 / (double)samples;
            result.putString("Mob", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
            result.putInt("Samples", samples);
            result.putInt("Chance", chance);
            result.putInt("Looting", looting);
            result.putInt("Double", twice);
            result.putBoolean("PlayerKill", playerKill);
            result.putInt("Xp", (int)Math.round((double)xpTotal * scale));
            ListTag items = new ListTag();
            totals.entrySet().stream().sorted(Entry.<ResourceLocation, Long>comparingByValue().reversed()).limit(60L).forEach(entry -> {
               CompoundTag item = new CompoundTag();
               item.putString("Id", entry.getKey().toString());
               item.putDouble("Avg", (double)entry.getValue() / 100.0 * scale);
               items.add(item);
            });
            result.put("Items", items);
            return result;
         }
      }
   }

   public ItemStackHandler getCore() {
      return this.core;
   }

   public UpgradeItemHandler getCards() {
      return this.cards;
   }

   public ItemStackHandler getOutput() {
      return this.output;
   }

   public IItemHandler getOutputHandler() {
      return this.outputHandler;
   }

   public IEnergyStorage getEnergyHandler() {
      return this.energy;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public void dropContents(Level level, BlockPos pos) {
      for (ItemStackHandler handler : new ItemStackHandler[]{this.core, this.cards, this.output}) {
         for (int i = 0; i < handler.getSlots(); i++) {
            Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), handler.getStackInSlot(i).copy());
         }
      }

      for (ItemStack stack : this.waiting) {
         Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
      }
   }

   public List<ItemStack> getWaitingDrops() {
      return List.copyOf(this.waiting);
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.simulation_chamber");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new SimulationMenu(containerId, playerInventory, this);
   }

   private void syncToClient() {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   @Nullable
   public Entity getDisplayEntity(Level level) {
      if (this.clientMobId == null) {
         this.displayEntity = null;
         return null;
      } else {
         if (this.displayEntity == null || !BuiltInRegistries.ENTITY_TYPE.getKey(this.displayEntity.getType()).equals(this.clientMobId)) {
            this.displayEntity = BuiltInRegistries.ENTITY_TYPE.getOptional(this.clientMobId).map(t -> t.create(level)).orElse(null);
         }

         return this.displayEntity;
      }
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.getCoreMob().ifPresent(type -> tag.putString("Mob", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
      tag.put("Dossier", this.dossier);
      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Core", this.core.serializeNBT(registries));
      tag.put("Cards", this.cards.serializeNBT(registries));
      tag.put("Output", this.output.serializeNBT(registries));
      tag.putInt("Energy", this.energy.getEnergyStored());
      tag.putInt("Progress", this.progress);
      tag.putInt("Xp", this.storedXp);
      tag.putInt("Runs", this.runs);
      tag.put("Dossier", this.dossier);
      tag.putBoolean("AutoEject", this.autoEject);
      if (!this.waiting.isEmpty()) {
         ListTag held = new ListTag();
         this.waiting.forEach(stack -> held.add(stack.save(registries)));
         tag.put("Waiting", held);
      }

      if (this.owner != null) {
         tag.putUUID("Owner", this.owner);
      }

      this.control.save(tag);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Core")) {
         this.core.deserializeNBT(registries, tag.getCompound("Core"));
      }

      if (tag.contains("Cards")) {
         ItemStackHandler saved = new ItemStackHandler();
         saved.deserializeNBT(registries, tag.getCompound("Cards"));

         for (int i = 0; i < this.cards.getSlots(); i++) {
            this.cards.setStackInSlot(i, ItemStack.EMPTY);
         }

         for (int i = 0; i < saved.getSlots(); i++) {
            ItemStack stack = saved.getStackInSlot(i);
            Item slot = stack.getItem();
            if (slot instanceof UpgradeCardItem) {
               UpgradeCardItem card = (UpgradeCardItem)slot;
               int slotx = this.cards.slotFor(card.getUpgradeType());
               if (slotx >= 0) {
                  this.cards.setStackInSlot(slotx, stack);
               }
            }
         }
      }

      if (tag.contains("Output")) {
         this.output.deserializeNBT(registries, tag.getCompound("Output"));
      }

      this.waiting.clear();
      ListTag held = tag.getList("Waiting", Tag.TAG_COMPOUND);
      for (int i = 0; i < held.size(); i++) {
         ItemStack.parse(registries, held.getCompound(i)).ifPresent(this.waiting::add);
      }

      this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
      this.energy.set(tag.getInt("Energy"));
      this.progress = tag.getInt("Progress");
      this.storedXp = tag.getInt("Xp");
      this.runs = tag.getInt("Runs");
      this.dossier = tag.getCompound("Dossier");
      if (tag.contains("AutoEject")) {
         this.autoEject = tag.getBoolean("AutoEject");
      }

      this.control.load(tag);
      this.clientMobId = tag.contains("Mob") ? ResourceLocation.tryParse(tag.getString("Mob")) : null;
   }

   public void handleUpdateTag(CompoundTag tag, Provider registries) {
      this.dossier = tag.getCompound("Dossier");
      this.clientMobId = tag.contains("Mob") ? ResourceLocation.tryParse(tag.getString("Mob")) : null;
   }

   private class ChamberEnergy extends EnergyStorage {
      ChamberEnergy(int capacity) {
         super(capacity, Integer.MAX_VALUE, 0);
      }

      public int receiveEnergy(int toReceive, boolean simulate) {
         int received = super.receiveEnergy(toReceive, simulate);
         if (received > 0 && !simulate) {
            SimulationChamberBlockEntity.this.setChanged();
         }

         return received;
      }

      void use(int amount) {
         this.energy = Math.max(0, this.energy - amount);
      }

      void set(int amount) {
         this.energy = Math.max(0, Math.min(this.capacity, amount));
      }
   }
}
