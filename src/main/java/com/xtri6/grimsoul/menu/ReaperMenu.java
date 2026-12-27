package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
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

public class ReaperMenu extends AbstractContainerMenu {
   public static final int STORAGE_START = 0;
   public static final int UPGRADE_START = 54;
   public static final int FILTER_START = 64;
   public static final int CORE_SLOT = 73;
   public static final int PLAYER_START = 74;
   public static final int CORE_X = 322;
   public static final int CORE_Y = 29;
   public static final int PLAYER_END = 110;
   public static final int STORAGE_X = 8;
   public static final int STORAGE_Y = 18;
   public static final int PLAYER_INV_Y = 140;
   public static final int HOTBAR_Y = 198;
   public static final int SIDE_X = 188;
   public static final int CARD_SPACING = 22;
   public static final int UPGRADE_Y = 18;
   public static final int FILTER_Y = 68;
   public static final int UPGRADES_PER_ROW = 5;
   private final ContainerLevelAccess access;
   private final ContainerData data;
   private final BlockPos pos;

   public ReaperMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
      this(containerId, playerInventory, buf.readBlockPos(), new ItemStackHandler(54), ReaperBlockEntity.createUpgradeHandler(() -> {
      }), new ItemStackHandler(9), new ItemStackHandler(1), new SimpleContainerData(23));
   }

   public ReaperMenu(int containerId, Inventory playerInventory, ReaperBlockEntity be) {
      this(containerId, playerInventory, be.getBlockPos(), be.getStorage(), be.getUpgrades(), be.getFilter(), be.getCoreSlot(), be.getDataAccess());
   }

   private ReaperMenu(
      int containerId,
      Inventory playerInventory,
      BlockPos pos,
      IItemHandler storage,
      IItemHandler upgrades,
      IItemHandler filter,
      IItemHandler core,
      ContainerData data
   ) {
      super((MenuType)Registration.REAPER_MENU.get(), containerId);
      this.pos = pos;
      this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
      this.data = data;

      for (int row = 0; row < 6; row++) {
         for (int col = 0; col < 9; col++) {
            int index = row * 9 + col;
            this.addSlot(new ReaperMenu.StorageSlot(storage, index, 8 + col * 18, 18 + row * 18));
         }
      }

      for (int i = 0; i < 10; i++) {
         this.addSlot(new CardSlot(upgrades, i, 188 + i % 5 * 22, 18 + i / 5 * 22));
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 3; col++) {
            this.addSlot(new ReaperMenu.FilterSlot(filter, row * 3 + col, 188 + col * 18, 68 + row * 18));
         }
      }

      this.addSlot(new SlotItemHandler(core, 0, 322, 29) {
         public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof DataCoreItem;
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 198));
      }

      this.addDataSlots(data);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public int getData(int index) {
      return this.data.get(index);
   }

   public int getStoredXp() {
      return this.data.get(11) & 65535 | (this.data.get(12) & 65535) << 16;
   }

   public int getActiveSlots() {
      return this.data.get(13);
   }

   public boolean clickMenuButton(Player player, int id) {
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof ReaperBlockEntity be) {
         be.handleButton(id, player);
      }

      return true;
   }

   public void clicked(int slotId, int button, ClickType clickType, Player player) {
      if (slotId >= 64 && slotId < 73) {
         Slot slot = (Slot)this.slots.get(slotId);
         if (clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) {
            ItemStack carried = this.getCarried();
            slot.set(carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
         }
      } else {
         super.clicked(slotId, button, clickType, player);
      }
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack stack = slot.getItem();
         ItemStack original = stack.copy();
         if (index >= 64 && index != 73) {
            if (index < 74) {
               return ItemStack.EMPTY;
            }

            boolean isCore = stack.getItem() instanceof DataCoreItem;
            if (isCore ? !this.moveItemStackTo(stack, 73, 74, false) : !this.moveItemStackTo(stack, 54, 64, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 74, 110, true)) {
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
      return stillValid(this.access, player, (Block)Registration.REAPER_BLOCK.get());
   }

   private static class FilterSlot extends SlotItemHandler {
      FilterSlot(IItemHandler handler, int index, int x, int y) {
         super(handler, index, x, y);
      }

      public boolean mayPlace(ItemStack stack) {
         return false;
      }

      public boolean mayPickup(Player player) {
         return false;
      }
   }

   private static class StorageSlot extends SlotItemHandler {
      StorageSlot(IItemHandler handler, int index, int x, int y) {
         super(handler, index, x, y);
      }

      public boolean mayPlace(ItemStack stack) {
         return false;
      }
   }
}
