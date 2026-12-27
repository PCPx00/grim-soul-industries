package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.EnergyCellBlock;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.machine.ChargeSlotHandler;
import com.xtri6.grimsoul.machine.RelativeSide;
import com.xtri6.grimsoul.menu.CellMenu;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class EnergyCellBlockEntity extends BlockEntity implements MenuProvider {
   public static final int MODE_IN = 0;
   public static final int MODE_OUT = 1;
   public static final int MODE_OFF = 2;
   private static final int SIDES = RelativeSide.values().length;
   private static final int RATE_WINDOW = 20;
   public static final int BTN_SIDE = 0;
   public static final int DATA_ENERGY_LO = 0;
   public static final int DATA_ENERGY_HI = 1;
   public static final int DATA_CAPACITY_LO = 2;
   public static final int DATA_CAPACITY_HI = 3;
   public static final int DATA_IN_LO = 4;
   public static final int DATA_IN_HI = 5;
   public static final int DATA_OUT_LO = 6;
   public static final int DATA_OUT_HI = 7;
   public static final int DATA_SIDES = 8;
   public static final int DATA_CHARGE = 9;
   public static final int DATA_COUNT = 10;
   private final EnergyCellBlockEntity.CellEnergy energy = new EnergyCellBlockEntity.CellEnergy(
      (Integer)Config.CELL_CAPACITY.get(), (Integer)Config.CELL_TRANSFER.get()
   );
   private final ChargeSlotHandler chargeSlot = new ChargeSlotHandler(this::setChanged);
   private final int[] sideModes = new int[SIDES];
   private long inThisWindow;
   private long outThisWindow;
   private int inRate;
   private int outRate;
   private int windowTimer;
   private final IEnergyStorage inputOnly = new IEnergyStorage() {
      public int receiveEnergy(int toReceive, boolean simulate) {
         int received = EnergyCellBlockEntity.this.energy.receiveEnergy(toReceive, simulate);
         if (!simulate) {
            EnergyCellBlockEntity.this.inThisWindow += (long)received;
         }

         return received;
      }

      public int extractEnergy(int toExtract, boolean simulate) {
         return 0;
      }

      public int getEnergyStored() {
         return EnergyCellBlockEntity.this.energy.getEnergyStored();
      }

      public int getMaxEnergyStored() {
         return EnergyCellBlockEntity.this.energy.getMaxEnergyStored();
      }

      public boolean canExtract() {
         return false;
      }

      public boolean canReceive() {
         return true;
      }
   };
   private final IEnergyStorage outputOnly = new IEnergyStorage() {
      public int receiveEnergy(int toReceive, boolean simulate) {
         return 0;
      }

      public int extractEnergy(int toExtract, boolean simulate) {
         int extracted = EnergyCellBlockEntity.this.energy.extractEnergy(toExtract, simulate);
         if (!simulate) {
            EnergyCellBlockEntity.this.outThisWindow += (long)extracted;
         }

         return extracted;
      }

      public int getEnergyStored() {
         return EnergyCellBlockEntity.this.energy.getEnergyStored();
      }

      public int getMaxEnergyStored() {
         return EnergyCellBlockEntity.this.energy.getMaxEnergyStored();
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
            case 0 -> EnergyCellBlockEntity.this.energy.getEnergyStored() & 65535;
            case 1 -> EnergyCellBlockEntity.this.energy.getEnergyStored() >>> 16;
            case 2 -> EnergyCellBlockEntity.this.energy.getMaxEnergyStored() & 65535;
            case 3 -> EnergyCellBlockEntity.this.energy.getMaxEnergyStored() >>> 16;
            case 4 -> EnergyCellBlockEntity.this.inRate & 65535;
            case 5 -> EnergyCellBlockEntity.this.inRate >>> 16;
            case 6 -> EnergyCellBlockEntity.this.outRate & 65535;
            case 7 -> EnergyCellBlockEntity.this.outRate >>> 16;
            case 8 -> EnergyCellBlockEntity.this.packSides();
            case 9 -> EnergyCellBlockEntity.this.chargeSlot.chargePermille();
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 10;
      }
   };

   public EnergyCellBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.ENERGY_CELL_ENTITY.get(), pos, state);
      Arrays.fill(this.sideModes, 0);
      this.sideModes[RelativeSide.FRONT.ordinal()] = 1;
   }

   private int packSides() {
      int packed = 0;

      for (int i = 0; i < SIDES; i++) {
         packed |= this.sideModes[i] << i * 2;
      }

      return packed;
   }

   public static int unpackSide(int packed, RelativeSide side) {
      return Math.min(2, packed >> side.ordinal() * 2 & 3);
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyCellBlockEntity be) {
      Direction facing = (Direction)state.getValue(MachineBlock.FACING);
      int perSide = (Integer)Config.CELL_TRANSFER.get();

      for (RelativeSide side : RelativeSide.values()) {
         if (be.sideModes[side.ordinal()] == 1 && be.energy.getEnergyStored() > 0) {
            Direction dir = side.toDirection(facing);
            IEnergyStorage target = (IEnergyStorage)level.getCapability(EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (target != null && target.canReceive()) {
               int offer = Math.min(perSide, be.energy.getEnergyStored());
               int accepted = target.receiveEnergy(offer, false);
               if (accepted > 0) {
                  be.energy.extractEnergy(accepted, false);
                  be.outThisWindow += (long)accepted;
                  be.setChanged();
               }
            }
         }
      }

      be.chargeSlot.charge(perSide, be.energy.getEnergyStored(), wanted -> {
         int taken = be.energy.extractEnergy(wanted, false);
         be.outThisWindow += (long)taken;
         return taken;
      });
      if (++be.windowTimer >= 20) {
         be.windowTimer = 0;
         be.inRate = (int)Math.min(2147483647L, be.inThisWindow / 20L);
         be.outRate = (int)Math.min(2147483647L, be.outThisWindow / 20L);
         be.inThisWindow = 0L;
         be.outThisWindow = 0L;
         int fill = be.energy.getEnergyStored() <= 0
            ? 0
            : 1 + (int)((long)be.energy.getEnergyStored() * 7L / (long)Math.max(1, be.energy.getMaxEnergyStored()));
         if ((Integer)state.getValue(EnergyCellBlock.LEVEL) != fill) {
            level.setBlock(pos, (BlockState)state.setValue(EnergyCellBlock.LEVEL, fill), 2);
         }

         MachineBlock.setActive(level, pos, level.getBlockState(pos), be.inRate > 0 || be.outRate > 0);
      }
   }

   @Nullable
   public IEnergyStorage getEnergyHandler(@Nullable Direction side) {
      if (side == null) {
         return this.energy;
      } else {
         RelativeSide relative = RelativeSide.fromDirection((Direction)this.getBlockState().getValue(MachineBlock.FACING), side);

         return switch (this.sideModes[relative.ordinal()]) {
            case 0 -> this.inputOnly;
            case 1 -> this.outputOnly;
            default -> null;
         };
      }
   }

   public void handleButton(int id) {
      if (id >= 0 && id < 0 + SIDES) {
         int i = id - 0;
         this.sideModes[i] = (this.sideModes[i] + 1) % 3;
         this.setChanged();
         if (this.level != null && !this.level.isClientSide) {
            this.level.invalidateCapabilities(this.worldPosition);
         }
      }
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public ChargeSlotHandler getChargeSlot() {
      return this.chargeSlot;
   }

   public int getEnergy() {
      return this.energy.getEnergyStored();
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.energy_cell");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new CellMenu(containerId, playerInventory, this);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("Energy", this.energy.getEnergyStored());
      tag.putInt("Sides", this.packSides());
      this.chargeSlot.save(tag, registries);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.energy.set(tag.getInt("Energy"));
      this.chargeSlot.load(tag, registries);
      if (tag.contains("Sides")) {
         int packed = tag.getInt("Sides");

         for (RelativeSide side : RelativeSide.values()) {
            this.sideModes[side.ordinal()] = unpackSide(packed, side);
         }
      }
   }

   protected void collectImplicitComponents(Builder components) {
      super.collectImplicitComponents(components);
      if (this.energy.getEnergyStored() > 0) {
         components.set((DataComponentType)Registration.STORED_ENERGY.get(), this.energy.getEnergyStored());
      }
   }

   protected void applyImplicitComponents(DataComponentInput input) {
      super.applyImplicitComponents(input);
      this.energy.set((Integer)input.getOrDefault((DataComponentType)Registration.STORED_ENERGY.get(), 0));
   }

   public void removeComponentsFromTag(CompoundTag tag) {
      super.removeComponentsFromTag(tag);
      tag.remove("Energy");
      tag.remove("Charge");
   }

   private class CellEnergy extends net.neoforged.neoforge.energy.EnergyStorage {
      CellEnergy(int capacity, int transfer) {
         super(capacity, transfer, Integer.MAX_VALUE);
      }

      public int receiveEnergy(int toReceive, boolean simulate) {
         int received = super.receiveEnergy(toReceive, simulate);
         if (received > 0 && !simulate) {
            EnergyCellBlockEntity.this.setChanged();
         }

         return received;
      }

      public int extractEnergy(int toExtract, boolean simulate) {
         int extracted = super.extractEnergy(toExtract, simulate);
         if (extracted > 0 && !simulate) {
            EnergyCellBlockEntity.this.setChanged();
         }

         return extracted;
      }

      void set(int amount) {
         this.energy = Math.max(0, Math.min(this.capacity, amount));
      }
   }
}
