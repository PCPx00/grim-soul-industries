package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import com.xtri6.grimsoul.machine.ChargeSlotHandler;
import com.xtri6.grimsoul.machine.ItemSideMode;
import com.xtri6.grimsoul.machine.MachineControl;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.machine.RelativeSide;
import com.xtri6.grimsoul.menu.GeneratorMenu;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ReaperGeneratorBlockEntity extends BlockEntity implements MenuProvider {
   public static final int FUEL_SLOTS = 9;
   public static final int OUTPUT_SLOTS = 9;
   private static final int EJECT_INTERVAL = 10;
   private static final int SIDES = RelativeSide.values().length;
   public static final int BTN_ITEM_SIDE = 0;
   public static final int BTN_ENERGY_SIDE = 6;
   public static final int BTN_POWER = 12;
   public static final int BTN_REDSTONE = 13;
   public static final int BTN_EJECT = 14;
   public static final int BTN_PASS = 15;
   public static final int DATA_ENERGY_LO = 0;
   public static final int DATA_ENERGY_HI = 1;
   public static final int DATA_CAPACITY_LO = 2;
   public static final int DATA_CAPACITY_HI = 3;
   public static final int DATA_RATE_LO = 4;
   public static final int DATA_RATE_HI = 5;
   public static final int DATA_BURN = 6;
   public static final int DATA_BURN_TOTAL = 7;
   public static final int DATA_ITEM_SIDES = 8;
   public static final int DATA_ENERGY_SIDES = 9;
   public static final int DATA_ENABLED = 10;
   public static final int DATA_REDSTONE = 11;
   public static final int DATA_EJECT = 12;
   public static final int DATA_PASS = 13;
   public static final int DATA_CHARGE = 14;
   public static final int DATA_COUNT = 15;
   private final ItemStackHandler fuel = new ItemStackHandler(9) {
      public boolean isItemValid(int slot, ItemStack stack) {
         return GeneratorFuel.of(stack) != null;
      }

      protected void onContentsChanged(int slot) {
         ReaperGeneratorBlockEntity.this.setChanged();
      }
   };
   private final ItemStackHandler output = new ItemStackHandler(9) {
      protected void onContentsChanged(int slot) {
         ReaperGeneratorBlockEntity.this.setChanged();
      }
   };
   private final ReaperGeneratorBlockEntity.GeneratorEnergy energy = new ReaperGeneratorBlockEntity.GeneratorEnergy((Integer)Config.GENERATOR_CAPACITY.get());
   private final ChargeSlotHandler chargeSlot = new ChargeSlotHandler(this::setChanged);
   private final MachineControl control = new MachineControl(RedstoneMode.IGNORE);
   private final ItemSideMode[] itemSides = new ItemSideMode[SIDES];
   private final boolean[] energySides = new boolean[SIDES];
   private boolean autoEject = true;
   private boolean passThrough = true;
   private int burnTime = 0;
   private int burnTotal = 0;
   private int burnRate = 0;
   private int lastRate = 0;
   private int ejectTimer = 0;
   private final IEnergyStorage outputOnlyEnergy = new IEnergyStorage() {
      public int receiveEnergy(int toReceive, boolean simulate) {
         return 0;
      }

      public int extractEnergy(int toExtract, boolean simulate) {
         int extracted = ReaperGeneratorBlockEntity.this.energy.extractEnergy(Math.min(toExtract, (Integer)Config.GENERATOR_MAX_OUTPUT.get()), simulate);
         if (extracted > 0 && !simulate) {
            ReaperGeneratorBlockEntity.this.setChanged();
         }

         return extracted;
      }

      public int getEnergyStored() {
         return ReaperGeneratorBlockEntity.this.energy.getEnergyStored();
      }

      public int getMaxEnergyStored() {
         return ReaperGeneratorBlockEntity.this.energy.getMaxEnergyStored();
      }

      public boolean canExtract() {
         return true;
      }

      public boolean canReceive() {
         return false;
      }
   };
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> ReaperGeneratorBlockEntity.this.energy.getEnergyStored() & 65535;
            case 1 -> ReaperGeneratorBlockEntity.this.energy.getEnergyStored() >>> 16;
            case 2 -> ReaperGeneratorBlockEntity.this.energy.getMaxEnergyStored() & 65535;
            case 3 -> ReaperGeneratorBlockEntity.this.energy.getMaxEnergyStored() >>> 16;
            case 4 -> ReaperGeneratorBlockEntity.this.lastRate & 65535;
            case 5 -> ReaperGeneratorBlockEntity.this.lastRate >>> 16;
            case 6 -> Math.min(ReaperGeneratorBlockEntity.this.burnTime, 32767);
            case 7 -> Math.min(ReaperGeneratorBlockEntity.this.burnTotal, 32767);
            case 8 -> ReaperGeneratorBlockEntity.this.packItemSides();
            case 9 -> ReaperGeneratorBlockEntity.this.packEnergySides();
            case 10 -> ReaperGeneratorBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 11 -> ReaperGeneratorBlockEntity.this.control.getRedstoneMode().ordinal();
            case 12 -> ReaperGeneratorBlockEntity.this.autoEject ? 1 : 0;
            case 13 -> ReaperGeneratorBlockEntity.this.passThrough ? 1 : 0;
            case 14 -> ReaperGeneratorBlockEntity.this.chargeSlot.chargePermille();
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 15;
      }
   };

   public ReaperGeneratorBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.REAPER_GENERATOR_ENTITY.get(), pos, state);
      Arrays.fill(this.itemSides, ItemSideMode.BOTH);
      Arrays.fill(this.energySides, true);
      this.energySides[RelativeSide.FRONT.ordinal()] = false;
   }

   public static ItemSideMode unpackItemSide(int packed, RelativeSide side) {
      return ItemSideMode.byIndex(packed >> side.ordinal() * 2 & 3);
   }

   public static boolean unpackEnergySide(int packed, RelativeSide side) {
      return (packed >> side.ordinal() & 1) != 0;
   }

   private int packItemSides() {
      int packed = 0;

      for (int i = 0; i < SIDES; i++) {
         packed |= this.itemSides[i].ordinal() << i * 2;
      }

      return packed;
   }

   private int packEnergySides() {
      int packed = 0;

      for (int i = 0; i < SIDES; i++) {
         if (this.energySides[i]) {
            packed |= 1 << i;
         }
      }

      return packed;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, ReaperGeneratorBlockEntity be) {
      boolean enabled = be.control.isActive(level, pos);
      boolean burning = enabled && be.burn();
      MachineBlock.setActive(level, pos, state, burning);
      be.chargeSlot.charge((Integer)Config.GENERATOR_MAX_OUTPUT.get(), be.energy.getEnergyStored(), wanted -> be.energy.extractEnergy(wanted, false));
      be.pushEnergy(level, pos, state);
      if (be.autoEject && ++be.ejectTimer >= 10) {
         be.ejectTimer = 0;
         be.ejectItems(level, pos, state);
      }
   }

   private boolean burn() {
      int space = this.energy.getMaxEnergyStored() - this.energy.getEnergyStored();
      if (this.burnTime <= 0) {
         this.lastRate = 0;
         if (space <= 0 || !this.startNextFuel()) {
            return false;
         }
      }

      if (space < this.burnRate) {
         this.lastRate = 0;
         return false;
      } else {
         this.energy.generate(this.burnRate);
         this.lastRate = this.burnRate;
         this.burnTime--;
         this.setChanged();
         return true;
      }
   }

   private boolean startNextFuel() {
      for (int i = 0; i < this.fuel.getSlots(); i++) {
         ItemStack stack = this.fuel.getStackInSlot(i);
         GeneratorFuel value = GeneratorFuel.of(stack);
         if (value != null) {
            this.fuel.extractItem(i, 1, false);
            this.burnRate = (int)Math.min(2147483647L, Math.round((double)value.fePerTick() * (Double)Config.GENERATOR_FUEL_MULTIPLIER.get()));
            this.burnTime = value.burnTime();
            this.burnTotal = value.burnTime();
            return this.burnRate > 0;
         }
      }

      return false;
   }

   private void pushEnergy(Level level, BlockPos pos, BlockState state) {
      if (this.energy.getEnergyStored() > 0) {
         Direction facing = (Direction)state.getValue(MachineBlock.FACING);
         int perSide = (Integer)Config.GENERATOR_MAX_OUTPUT.get();

         for (RelativeSide side : RelativeSide.values()) {
            if (this.energySides[side.ordinal()]) {
               Direction dir = side.toDirection(facing);
               IEnergyStorage target = (IEnergyStorage)level.getCapability(EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
               if (target != null && target.canReceive()) {
                  int offer = Math.min(perSide, this.energy.getEnergyStored());
                  int accepted = target.receiveEnergy(offer, false);
                  if (accepted > 0) {
                     this.energy.extractEnergy(accepted, false);
                     this.setChanged();
                  }

                  if (this.energy.getEnergyStored() <= 0) {
                     return;
                  }
               }
            }
         }
      }
   }

   private void ejectItems(Level level, BlockPos pos, BlockState state) {
      Direction facing = (Direction)state.getValue(MachineBlock.FACING);

      for (RelativeSide side : RelativeSide.values()) {
         if (this.itemSides[side.ordinal()].canOutput()) {
            Direction dir = side.toDirection(facing);
            IItemHandler target = (IItemHandler)level.getCapability(ItemHandler.BLOCK, pos.relative(dir), dir.getOpposite());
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
   }

   @Nullable
   public IEnergyStorage getEnergyHandler(@Nullable Direction side) {
      if (side == null) {
         return this.outputOnlyEnergy;
      } else {
         RelativeSide relative = RelativeSide.fromDirection((Direction)this.getBlockState().getValue(MachineBlock.FACING), side);
         return this.energySides[relative.ordinal()] ? this.outputOnlyEnergy : null;
      }
   }

   @Nullable
   public IItemHandler getItemHandler(@Nullable Direction side) {
      ItemSideMode mode = ItemSideMode.BOTH;
      if (side != null) {
         mode = this.itemSides[RelativeSide.fromDirection((Direction)this.getBlockState().getValue(MachineBlock.FACING), side).ordinal()];
      }

      return mode == ItemSideMode.OFF ? null : new ReaperGeneratorBlockEntity.SideItemHandler(mode);
   }

   public void handleButton(int id, Player player) {
      if (id >= 0 && id < 0 + SIDES) {
         int i = id - 0;
         this.itemSides[i] = this.itemSides[i].next();
      } else if (id >= 6 && id < 6 + SIDES) {
         int i = id - 6;
         this.energySides[i] = !this.energySides[i];
      } else {
         switch (id) {
            case 12:
               this.control.togglePower();
               break;
            case 13:
               this.control.cycleRedstone();
               break;
            case 14:
               this.autoEject = !this.autoEject;
               break;
            case 15:
               this.passThrough = !this.passThrough;
               break;
            default:
               return;
         }
      }

      this.setChanged();
      if (this.level != null && !this.level.isClientSide) {
         this.level.invalidateCapabilities(this.worldPosition);
      }
   }

   public ItemStackHandler getFuel() {
      return this.fuel;
   }

   public ItemStackHandler getOutput() {
      return this.output;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public ChargeSlotHandler getChargeSlot() {
      return this.chargeSlot;
   }

   public void dropContents(Level level, BlockPos pos) {
      for (ItemStackHandler handler : new ItemStackHandler[]{this.fuel, this.output}) {
         for (int i = 0; i < handler.getSlots(); i++) {
            Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), handler.getStackInSlot(i).copy());
         }
      }

      this.chargeSlot.drop(level, pos);
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.reaper_generator");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new GeneratorMenu(containerId, playerInventory, this);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Fuel", this.fuel.serializeNBT(registries));
      tag.put("Output", this.output.serializeNBT(registries));
      tag.putInt("Energy", this.energy.getEnergyStored());
      tag.putInt("BurnTime", this.burnTime);
      tag.putInt("BurnTotal", this.burnTotal);
      tag.putInt("BurnRate", this.burnRate);
      tag.putInt("ItemSides", this.packItemSides());
      tag.putInt("EnergySides", this.packEnergySides());
      tag.putBoolean("AutoEject", this.autoEject);
      tag.putBoolean("PassThrough", this.passThrough);
      this.control.save(tag);
      this.chargeSlot.save(tag, registries);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Fuel")) {
         this.fuel.deserializeNBT(registries, tag.getCompound("Fuel"));
      }

      if (tag.contains("Output")) {
         this.output.deserializeNBT(registries, tag.getCompound("Output"));
      }

      this.energy.setEnergy(tag.getInt("Energy"));
      this.burnTime = tag.getInt("BurnTime");
      this.burnTotal = tag.getInt("BurnTotal");
      this.burnRate = tag.getInt("BurnRate");
      if (tag.contains("ItemSides")) {
         int packed = tag.getInt("ItemSides");

         for (RelativeSide side : RelativeSide.values()) {
            this.itemSides[side.ordinal()] = unpackItemSide(packed, side);
         }
      }

      if (tag.contains("EnergySides")) {
         int packed = tag.getInt("EnergySides");

         for (RelativeSide side : RelativeSide.values()) {
            this.energySides[side.ordinal()] = unpackEnergySide(packed, side);
         }
      }

      if (tag.contains("AutoEject")) {
         this.autoEject = tag.getBoolean("AutoEject");
      }

      if (tag.contains("PassThrough")) {
         this.passThrough = tag.getBoolean("PassThrough");
      }

      this.control.load(tag);
      this.chargeSlot.load(tag, registries);
   }

   private static class GeneratorEnergy extends net.neoforged.neoforge.energy.EnergyStorage {
      GeneratorEnergy(int capacity) {
         super(capacity, 0, Integer.MAX_VALUE);
      }

      void generate(int amount) {
         this.energy = Math.min(this.capacity, this.energy + amount);
      }

      void setEnergy(int amount) {
         this.energy = Math.max(0, Math.min(this.capacity, amount));
      }
   }

   private class SideItemHandler implements IItemHandler {
      private final ItemSideMode mode;

      SideItemHandler(ItemSideMode mode) {
         this.mode = mode;
      }

      public int getSlots() {
         return 18;
      }

      public ItemStack getStackInSlot(int slot) {
         return slot < 9 ? ReaperGeneratorBlockEntity.this.fuel.getStackInSlot(slot) : ReaperGeneratorBlockEntity.this.output.getStackInSlot(slot - 9);
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         if (this.mode.canInput() && !stack.isEmpty()) {
            boolean isFuel = GeneratorFuel.of(stack) != null;
            if (slot < 9) {
               return isFuel ? ReaperGeneratorBlockEntity.this.fuel.insertItem(slot, stack, simulate) : stack;
            } else {
               return !isFuel && ReaperGeneratorBlockEntity.this.passThrough
                  ? ReaperGeneratorBlockEntity.this.output.insertItem(slot - 9, stack, simulate)
                  : stack;
            }
         } else {
            return stack;
         }
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return this.mode.canOutput() && slot >= 9 ? ReaperGeneratorBlockEntity.this.output.extractItem(slot - 9, amount, simulate) : ItemStack.EMPTY;
      }

      public int getSlotLimit(int slot) {
         return 64;
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         boolean isFuel = GeneratorFuel.of(stack) != null;
         return slot < 9 ? isFuel : ReaperGeneratorBlockEntity.this.passThrough && !isFuel;
      }
   }
}
