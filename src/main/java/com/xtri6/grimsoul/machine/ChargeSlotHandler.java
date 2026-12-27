package com.xtri6.grimsoul.machine;

import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ChargeSlotHandler extends ItemStackHandler {
   private final Runnable onChanged;

   public ChargeSlotHandler(Runnable onChanged) {
      super(1);
      this.onChanged = onChanged;
   }

   public static boolean isChargeable(ItemStack stack) {
      IEnergyStorage storage = energyOf(stack);
      return storage != null && storage.canReceive();
   }

   @Nullable
   private static IEnergyStorage energyOf(ItemStack stack) {
      return stack.isEmpty() ? null : (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
   }

   public ItemStack getItem() {
      return this.getStackInSlot(0);
   }

   public int chargePermille() {
      IEnergyStorage storage = energyOf(this.getItem());
      return storage != null && storage.getMaxEnergyStored() > 0 ? (int)((long)storage.getEnergyStored() * 1000L / (long)storage.getMaxEnergyStored()) : -1;
   }

   public int charge(int maxRate, int available, IntUnaryOperator take) {
      IEnergyStorage storage = energyOf(this.getItem());
      if (storage != null && storage.canReceive() && available > 0 && maxRate > 0) {
         int wanted = storage.receiveEnergy(Math.min(maxRate, available), true);
         if (wanted <= 0) {
            return 0;
         } else {
            int given = take.applyAsInt(wanted);
            if (given <= 0) {
               return 0;
            } else {
               int accepted = storage.receiveEnergy(given, false);
               this.onChanged.run();
               return accepted;
            }
         }
      } else {
         return 0;
      }
   }

   public boolean isItemValid(int slot, ItemStack stack) {
      return isChargeable(stack);
   }

   public int getSlotLimit(int slot) {
      return 1;
   }

   protected void onContentsChanged(int slot) {
      this.onChanged.run();
   }

   public void save(CompoundTag tag, Provider registries) {
      tag.put("Charge", this.serializeNBT(registries));
   }

   public void load(CompoundTag tag, Provider registries) {
      if (tag.contains("Charge")) {
         this.deserializeNBT(registries, tag.getCompound("Charge"));
      }
   }

   public void drop(Level level, BlockPos pos) {
      Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.getItem().copy());
      this.setStackInSlot(0, ItemStack.EMPTY);
   }
}
