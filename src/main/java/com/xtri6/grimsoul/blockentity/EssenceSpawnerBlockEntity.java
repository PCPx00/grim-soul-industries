package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.item.ReapersLanternItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.link.MachineLink;
import com.xtri6.grimsoul.machine.MachineControl;
import com.xtri6.grimsoul.machine.NoAiMobs;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.SpawnerMenu;
import com.xtri6.grimsoul.menu.UpgradeItemHandler;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.items.ItemStackHandler;

public class EssenceSpawnerBlockEntity extends BlockEntity implements MenuProvider, MachineLink.Holder {
   public static final UpgradeType[] CARD_SLOTS = new UpgradeType[]{
      UpgradeType.SPEED,
      UpgradeType.COUNT,
      UpgradeType.RANGE,
      UpgradeType.NO_PLAYER_NEEDED,
      UpgradeType.IGNORE_LIGHT,
      UpgradeType.IGNORE_SPAWN_CONDITIONS,
      UpgradeType.NO_AI
   };
   public static final int CARD_COUNT = CARD_SLOTS.length;
   private static final int TRIES_PER_MOB = 4;
   public static final int STATUS_RUNNING = 0;
   public static final int STATUS_NO_LANTERN = 1;
   public static final int STATUS_EMPTY_LANTERN = 2;
   public static final int STATUS_NO_PLAYER = 3;
   public static final int STATUS_CAP = 4;
   public static final int STATUS_OFF = 5;
   public static final int STATUS_NO_SPACE = 6;
   public static final int STATUS_NO_POWER = 7;
   public static final int BTN_SHOW_AREA = 0;
   public static final int BTN_POWER = 1;
   public static final int BTN_REDSTONE = 2;
   public static final int BTN_OFFSET_BASE = 3;
   public static final int BTN_SIZE_BASE = 9;
   public static final int DATA_STATUS = 0;
   public static final int DATA_INTERVAL = 1;
   public static final int DATA_PROGRESS = 2;
   public static final int DATA_PER_SPAWN = 3;
   public static final int DATA_RADIUS = 4;
   public static final int DATA_NEARBY = 5;
   public static final int DATA_CAP = 6;
   public static final int DATA_SHOW_AREA = 7;
   public static final int DATA_ENABLED = 8;
   public static final int DATA_REDSTONE = 9;
   public static final int DATA_ENERGY_LO = 10;
   public static final int DATA_ENERGY_HI = 11;
   public static final int DATA_CAPACITY_LO = 12;
   public static final int DATA_CAPACITY_HI = 13;
   public static final int DATA_COST_LO = 14;
   public static final int DATA_COST_HI = 15;
   public static final int DATA_OFF_X = 16;
   public static final int DATA_OFF_Y = 17;
   public static final int DATA_OFF_Z = 18;
   public static final int DATA_SIZE_X = 19;
   public static final int DATA_SIZE_Y = 20;
   public static final int DATA_SIZE_Z = 21;
   public static final int DATA_MAX_SIZE = 22;
   public static final int DATA_MAX_OFFSET = 23;
   public static final int DATA_LINKED = 24;
   public static final int DATA_COUNT = 25;
   private final MachineLink link = new MachineLink();
   private static final int CAP_MARGIN = 4;
   private final ItemStackHandler lantern = new ItemStackHandler(1) {
      public boolean isItemValid(int slot, ItemStack stack) {
         return stack.getItem() instanceof ReapersLanternItem;
      }

      public int getSlotLimit(int slot) {
         return 1;
      }

      protected void onContentsChanged(int slot) {
         EssenceSpawnerBlockEntity.this.onSetupChanged();
      }
   };
   private final UpgradeItemHandler cards = createCardHandler(this::onSetupChanged);
   private boolean overfillChecked = false;
   private final MachineControl control = new MachineControl(RedstoneMode.IGNORE);
   private final EssenceSpawnerBlockEntity.SpawnerEnergy energy = new EssenceSpawnerBlockEntity.SpawnerEnergy((Integer)Config.SPAWNER_ENERGY_CAPACITY.get());
   private boolean showArea = false;
   private int offX = 0;
   private int offY = 0;
   private int offZ = 0;
   private int sizeX = -1;
   private int sizeY = 3;
   private int sizeZ = -1;
   private int timer = 0;
   private int status = 1;
   private int nearby = 0;
   @Nullable
   private ResourceLocation clientMobId;
   @Nullable
   private Entity displayEntity;
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> EssenceSpawnerBlockEntity.this.status;
            case 1 -> EssenceSpawnerBlockEntity.this.getInterval();
            case 2 -> EssenceSpawnerBlockEntity.this.timer;
            case 3 -> EssenceSpawnerBlockEntity.this.getPerSpawn();
            case 4 -> EssenceSpawnerBlockEntity.this.getRadius();
            case 5 -> EssenceSpawnerBlockEntity.this.nearby;
            case 6 -> Config.SPAWNER_ENTITY_CAP.get();
            case 7 -> EssenceSpawnerBlockEntity.this.showArea ? 1 : 0;
            case 8 -> EssenceSpawnerBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 9 -> EssenceSpawnerBlockEntity.this.control.getRedstoneMode().ordinal();
            case 10 -> EssenceSpawnerBlockEntity.this.energy.getEnergyStored() & 65535;
            case 11 -> EssenceSpawnerBlockEntity.this.energy.getEnergyStored() >>> 16;
            case 12 -> EssenceSpawnerBlockEntity.this.energy.getMaxEnergyStored() & 65535;
            case 13 -> EssenceSpawnerBlockEntity.this.energy.getMaxEnergyStored() >>> 16;
            case 14 -> EssenceSpawnerBlockEntity.this.spawnCost() & 65535;
            case 15 -> EssenceSpawnerBlockEntity.this.spawnCost() >>> 16;
            case 16 -> EssenceSpawnerBlockEntity.this.offX;
            case 17 -> EssenceSpawnerBlockEntity.this.offY;
            case 18 -> EssenceSpawnerBlockEntity.this.offZ;
            case 19 -> EssenceSpawnerBlockEntity.this.areaSizeX();
            case 20 -> EssenceSpawnerBlockEntity.this.sizeY;
            case 21 -> EssenceSpawnerBlockEntity.this.areaSizeZ();
            case 22 -> EssenceSpawnerBlockEntity.this.getMaxSize();
            case 23 -> EssenceSpawnerBlockEntity.this.getMaxOffset();
            case DATA_LINKED -> EssenceSpawnerBlockEntity.this.linkedArea() != null ? 1 : 0;
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return DATA_COUNT;
      }
   };
   private int[] clientArea = new int[]{0, 0, 0, 9, 3, 9};

   public EssenceSpawnerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.ESSENCE_SPAWNER_ENTITY.get(), pos, state);
   }

   public static UpgradeItemHandler createCardHandler(Runnable onChanged) {
      return new UpgradeItemHandler(CARD_COUNT, EnumSet.copyOf(Arrays.asList(CARD_SLOTS)), onChanged).dedicated(CARD_SLOTS);
   }

   public int getInterval() {
      int base = (Integer)Config.SPAWNER_BASE_INTERVAL.get();
      int fastest = Math.min(base, (Integer)Config.SPAWNER_MIN_INTERVAL.get());
      int cards = this.cards.count(UpgradeType.SPEED);
      int interval = base - Math.round((float)(base - fastest) * ((float)cards / (float)UpgradeType.SPEED.maxCards()));
      return Math.max(fastest, interval);
   }

   public int getPerSpawn() {
      return 1 + this.cards.count(UpgradeType.COUNT);
   }

   public int getRadius() {
      return Math.min(20, (Integer)Config.SPAWNER_BASE_RADIUS.get() + this.cards.count(UpgradeType.RANGE));
   }

   public int getMaxSize() {
      return Math.min(20, this.getRadius() * 2 + 1);
   }

   public int getMaxOffset() {
      return Math.min(20, this.getRadius());
   }

   private int areaSizeX() {
      return this.sizeX < 0 ? this.getMaxSize() : this.sizeX;
   }

   private int areaSizeZ() {
      return this.sizeZ < 0 ? this.getMaxSize() : this.sizeZ;
   }

   @Nullable
   private AABB linkedArea() {
      return this.link.area(this.level, this.worldPosition);
   }

   @Override
   public MachineLink link() {
      return this.link;
   }

   @Override
   public void linkChanged() {
      this.onAreaChanged();
   }

   public AABB getSpawnArea() {
      AABB linked = this.linkedArea();
      return linked != null ? linked : areaBox(this.worldPosition, this.offX, this.offY, this.offZ, this.areaSizeX(), this.sizeY, this.areaSizeZ());
   }

   private static AABB areaBox(BlockPos pos, int ox, int oy, int oz, int sx, int sy, int sz) {
      BlockPos center = pos.offset(ox, oy, oz);
      return new AABB(center).inflate((double)(sx - 1) / 2.0, (double)(sy - 1) / 2.0, (double)(sz - 1) / 2.0);
   }

   private void clampArea() {
      int maxSize = this.getMaxSize();
      int maxOffset = this.getMaxOffset();
      if (this.sizeX >= 0) {
         this.sizeX = clampSize(this.sizeX, maxSize);
      }

      if (this.sizeZ >= 0) {
         this.sizeZ = clampSize(this.sizeZ, maxSize);
      }

      this.sizeY = clampSize(this.sizeY, maxSize);
      this.offX = Math.max(-maxOffset, Math.min(maxOffset, this.offX));
      this.offY = Math.max(-maxOffset, Math.min(maxOffset, this.offY));
      this.offZ = Math.max(-maxOffset, Math.min(maxOffset, this.offZ));
   }

   private static int clampSize(int size, int max) {
      int clamped = Math.max(1, Math.min(max, size));
      return clamped % 2 == 0 ? clamped - 1 : clamped;
   }

   public boolean isShowingArea() {
      return this.showArea;
   }

   public Optional<EntityType<?>> getCapturedMob() {
      return ReapersLanternItem.getCaptured(this.lantern.getStackInSlot(0));
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, EssenceSpawnerBlockEntity be) {
      if (level instanceof ServerLevel serverLevel) {
         if (!be.overfillChecked) {
            be.overfillChecked = true;
            be.cards.dropExtraCards(level, pos);
         }

         boolean enabled = be.control.isActive(level, pos);
         Optional<EntityType<?>> mob = be.getCapturedMob();
         int interval = be.getInterval();
         boolean charged = be.timer >= interval;
         if (!enabled) {
            be.status = 5;
         } else if (be.lantern.getStackInSlot(0).isEmpty()) {
            be.status = 1;
         } else if (mob.isEmpty()) {
            be.status = 2;
         } else if (be.cards.count(UpgradeType.NO_PLAYER_NEEDED) <= 0
            && !level.hasNearbyAlivePlayer(
               (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, (double)((Integer)Config.SPAWNER_PLAYER_RANGE.get()).intValue()
            )) {
            be.status = 3;
         } else if (!charged && !be.hasPowerFor(be.chargePerTick())) {
            be.status = 7;
         } else if (be.status != 4 && be.status != 6) {
            be.status = 0;
         }

         boolean running = be.status == 0 || be.status == 4 || be.status == 6;
         MachineBlock.setActive(level, pos, state, running);
         if (running) {
            if (!charged) {
               be.usePower(be.chargePerTick());
               be.timer++;
               be.setChanged();
               if (be.timer < interval) {
                  return;
               }
            } else if (be.status != 0 && level.getGameTime() % 20L != 0L) {
               return;
            }

            if (be.trySpawn(serverLevel, mob.get())) {
               be.timer = 0;
            } else {
               be.timer = interval;
            }
         }
      }
   }

   private boolean trySpawn(ServerLevel level, EntityType<?> type) {
      this.clampArea();
      AABB area = this.getSpawnArea();
      this.nearby = level.getEntitiesOfClass(Entity.class, area.inflate(4.0), e -> e.getType() == type && e.isAlive()).size();
      int cap = (Integer)Config.SPAWNER_ENTITY_CAP.get();
      if (this.nearby >= cap) {
         this.status = 4;
         return false;
      } else {
         boolean ignoreRules = this.cards.count(UpgradeType.IGNORE_SPAWN_CONDITIONS) > 0;
         boolean ignoreLight = this.cards.count(UpgradeType.IGNORE_LIGHT) > 0;
         boolean noAi = this.cards.count(UpgradeType.NO_AI) > 0;
         RandomSource random = level.getRandom();
         int minX = (int)Math.round(area.minX);
         int minY = (int)Math.round(area.minY);
         int minZ = (int)Math.round(area.minZ);
         int spanX = (int)Math.round(area.getXsize());
         int spanY = (int)Math.round(area.getYsize());
         int spanZ = (int)Math.round(area.getZsize());
         int toSpawn = Math.min(this.getPerSpawn(), cap - this.nearby);
         int spawned = 0;

         for (int i = 0; i < toSpawn; i++) {
            for (int attempt = 0; attempt < 4; attempt++) {
               double x = (double)(minX + random.nextInt(spanX)) + 0.5;
               double y = (double)(minY + random.nextInt(spanY));
               double z = (double)(minZ + random.nextInt(spanZ)) + 0.5;
               if (this.spawnOne(level, type, x, y, z, ignoreRules, ignoreLight, noAi)) {
                  spawned++;
                  break;
               }
            }
         }

         if (spawned > 0) {
            this.nearby += spawned;
            this.status = 0;
            level.levelEvent(2004, this.worldPosition, 0);
            level.playSound(null, this.worldPosition, ModSounds.SPAWNER_SUMMON.get(), SoundSource.BLOCKS, 0.5F, 0.95F + level.random.nextFloat() * 0.1F);
            return true;
         } else {
            this.status = 6;
            return false;
         }
      }
   }

   private static boolean requiresPower() {
      return (Boolean)Config.SPAWNER_REQUIRE_POWER.get();
   }

   public int spawnCost() {
      if (!requiresPower()) {
         return 0;
      } else {
         long cost = (long)((Integer)Config.SPAWNER_ENERGY_PER_SPAWN.get()).intValue()
            + (long)((Integer)Config.SPAWNER_ENERGY_PER_MOB.get()).intValue() * (long)this.getPerSpawn();
         return (int)Math.min(2147483647L, cost);
      }
   }

   private int chargePerTick() {
      return (int)Math.ceil((double)this.spawnCost() / (double)Math.max(1, this.getInterval()));
   }

   private boolean hasPowerFor(int amount) {
      return !requiresPower() || this.energy.getEnergyStored() > 0 && this.energy.getEnergyStored() >= amount;
   }

   private void usePower(int amount) {
      if (amount > 0) {
         this.energy.use(amount);
         this.setChanged();
      }
   }

   public IEnergyStorage getEnergyHandler() {
      return this.energy;
   }

   private static boolean hasSolidGround(ServerLevel level, BlockPos at) {
      BlockPos below = at.below();
      BlockState state = level.getBlockState(below);
      return !state.isAir() && state.getFluidState().isEmpty() && state.isFaceSturdy(level, below, Direction.UP);
   }

   private boolean spawnOne(ServerLevel level, EntityType<?> type, double x, double y, double z, boolean ignoreRules, boolean ignoreLight, boolean noAi) {
      BlockPos at = BlockPos.containing(x, y, z);
      if (!level.noCollision(type.getSpawnAABB(x, y, z))) {
         return false;
      } else if (!hasSolidGround(level, at)) {
         return false;
      } else {
         Entity entity = type.create(level);
         if (entity == null) {
            return false;
         } else {
            entity.moveTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
            if (entity instanceof Mob mob) {
               if (!ignoreRules) {
                  if (ignoreLight) {
                     BlockPos below = at.below();
                     if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) || !mob.checkSpawnObstruction(level)) {
                        entity.discard();
                        return false;
                     }
                  } else if (!EventHooks.checkSpawnPosition(mob, level, MobSpawnType.SPAWNER)) {
                     entity.discard();
                     return false;
                  }
               }

               EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(at), MobSpawnType.SPAWNER, null);
               if (noAi) {
                  NoAiMobs.apply(mob);
               }

               mob.spawnAnim();
            }

            return level.tryAddFreshEntityWithPassengers(entity);
         }
      }
   }

   private void onSetupChanged() {
      this.clampArea();
      if (this.status == 4 || this.status == 6) {
         this.status = 0;
      }

      this.setChanged();
      this.syncToClient();
   }

   public void handleButton(int id, Player player) {
      if (id >= 3 && id < 15 && this.linkedArea() != null) {
         return;
      }

      if (id >= 3 && id < 9) {
         int axis = (id - 3) / 2;
         int delta = (id - 3) % 2 == 0 ? -1 : 1;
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

         this.onAreaChanged();
      } else if (id >= 9 && id < 15) {
         int axis = (id - 9) / 2;
         int delta = (id - 9) % 2 == 0 ? -2 : 2;
         switch (axis) {
            case 0:
               this.sizeX = this.areaSizeX() + delta;
               break;
            case 1:
               this.sizeY += delta;
               break;
            default:
               this.sizeZ = this.areaSizeZ() + delta;
         }

         this.onAreaChanged();
      } else {
         switch (id) {
            case 0:
               this.showArea = !this.showArea;
               break;
            case 1:
               this.control.togglePower();
               break;
            case 2:
               this.control.cycleRedstone();
               break;
            default:
               return;
         }

         this.setChanged();
         this.syncToClient();
      }
   }

   private void onAreaChanged() {
      this.clampArea();
      if (this.status == 4 || this.status == 6) {
         this.status = 0;
      }

      this.setChanged();
      this.syncToClient();
   }

   private void syncToClient() {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   public ItemStackHandler getLantern() {
      return this.lantern;
   }

   public UpgradeItemHandler getCards() {
      return this.cards;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public void dropContents(Level level, BlockPos pos) {
      Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.lantern.getStackInSlot(0).copy());

      for (int i = 0; i < this.cards.getSlots(); i++) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.cards.getStackInSlot(i).copy());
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

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.essence_spawner");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new SpawnerMenu(containerId, playerInventory, this);
   }

   private void writeClientData(CompoundTag tag) {
      this.link.save(tag);
      tag.putBoolean("ShowArea", this.showArea);
      tag.putIntArray("Area", new int[]{this.offX, this.offY, this.offZ, this.areaSizeX(), this.sizeY, this.areaSizeZ()});
      this.getCapturedMob().ifPresent(type -> tag.putString("Mob", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Lantern", this.lantern.serializeNBT(registries));
      tag.put("Cards", this.cards.serializeNBT(registries));
      tag.putBoolean("ShowArea", this.showArea);
      tag.putInt("Energy", this.energy.getEnergyStored());
      this.link.save(tag);
      tag.putIntArray("SpawnArea", new int[]{this.offX, this.offY, this.offZ, this.sizeX, this.sizeY, this.sizeZ});
      this.control.save(tag);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Lantern")) {
         this.lantern.deserializeNBT(registries, tag.getCompound("Lantern"));
      }

      if (tag.contains("Cards")) {
         this.cards.deserializeNBT(registries, tag.getCompound("Cards"));
      }

      this.showArea = tag.getBoolean("ShowArea");
      this.link.load(tag);
      if (tag.contains("Energy")) {
         this.energy.set(tag.getInt("Energy"));
      }

      this.control.load(tag);
      int[] saved = tag.getIntArray("SpawnArea");
      if (saved.length == 6) {
         this.offX = saved[0];
         this.offY = saved[1];
         this.offZ = saved[2];
         this.sizeX = saved[3];
         this.sizeY = saved[4];
         this.sizeZ = saved[5];
      }

      this.clientMobId = tag.contains("Mob") ? ResourceLocation.tryParse(tag.getString("Mob")) : null;
      int[] area = tag.getIntArray("Area");
      if (area.length == 6) {
         this.clientArea = area;
      }
   }

   public AABB getClientSpawnArea() {
      AABB linked = this.linkedArea();
      return linked != null ? linked : areaBox(this.worldPosition, this.clientArea[0], this.clientArea[1], this.clientArea[2], this.clientArea[3], this.clientArea[4], this.clientArea[5]);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.writeClientData(tag);
      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   private class SpawnerEnergy extends EnergyStorage {
      SpawnerEnergy(int capacity) {
         super(capacity, Integer.MAX_VALUE, 0);
      }

      public int receiveEnergy(int toReceive, boolean simulate) {
         int received = super.receiveEnergy(toReceive, simulate);
         if (received > 0 && !simulate) {
            EssenceSpawnerBlockEntity.this.setChanged();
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
