package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.OutputCrateBlockEntity;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class CrateMenu extends AbstractContainerMenu {
   public static final int WIDTH = 200;
   public static final int INV_Y = 160;
   private static final int X0 = 19;
   public static final int PLAYER_START = 54;
   public static final int PLAYER_END = 90;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public CrateMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ItemStackHandler(54), new SimpleContainerData(2));
   }

   public CrateMenu(int id, Inventory inv, OutputCrateBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getItems(), be.getDataAccess());
   }

   private CrateMenu(int id, Inventory inv, BlockPos pos, IItemHandler items, ContainerData data) {
      super((MenuType)Registration.CRATE_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);

      for (int row = 0; row < 6; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new SlotItemHandler(items, row * 9 + col, 19 + col * 18, 18 + row * 18));
         }
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 19 + col * 18, 160 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 19 + col * 18, 218));
      }

      this.addDataSlots(data);
   }

   public int getData(int index) {
      return this.data.get(index);
   }

   public boolean clickMenuButton(Player player, int id) {
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof OutputCrateBlockEntity be) {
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
         if (index < 54) {
            if (!this.moveItemStackTo(stack, 54, 90, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 0, 54, false)) {
            return ItemStack.EMPTY;
         }

         if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         return original;
      }
   }

   public boolean stillValid(Player player) {
      return stillValid(this.access, player, (Block)Registration.OUTPUT_CRATE.get());
   }
}
