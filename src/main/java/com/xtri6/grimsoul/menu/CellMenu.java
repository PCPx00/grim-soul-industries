package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.EnergyCellBlockEntity;
import com.xtri6.grimsoul.machine.ChargeSlotHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.IItemHandler;

public class CellMenu extends AbstractContainerMenu {
   public static final int WIDTH = 232;
   public static final int CHARGE_X = 42;
   public static final int CHARGE_Y = 80;
   public static final int INV_Y = 132;
   private static final int INV_X = 35;
   public static final int PLAYER_START = 1;
   public static final int PLAYER_END = 37;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public CellMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ChargeSlotHandler(() -> {
      }), new SimpleContainerData(10));
   }

   public CellMenu(int id, Inventory inv, EnergyCellBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getChargeSlot(), be.getDataAccess());
   }

   private CellMenu(int id, Inventory inv, BlockPos pos, IItemHandler charge, ContainerData data) {
      super((MenuType)Registration.CELL_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);
      this.addSlot(new ChargeSlot(charge, 42, 80));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 35 + col * 18, 132 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 35 + col * 18, 190));
      }

      this.addDataSlots(data);
   }

   public int getData(int index) {
      return this.data.get(index);
   }

   public int getSplit(int lowIndex) {
      return this.data.get(lowIndex) & 65535 | (this.data.get(lowIndex + 1) & 65535) << 16;
   }

   public boolean clickMenuButton(Player player, int id) {
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof EnergyCellBlockEntity be) {
         be.handleButton(id);
      }

      return true;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack stack = slot.getItem();
         ItemStack original = stack.copy();
         if (index < 1) {
            if (!this.moveItemStackTo(stack, 1, 37, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!ChargeSlotHandler.isChargeable(stack) || !this.moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
         }

         if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
         } else {
            slot.onTake(player, stack);
            return original;
         }
      }
   }

   public boolean stillValid(Player player) {
      return stillValid(this.access, player, (Block)Registration.ENERGY_CELL.get());
   }
}
