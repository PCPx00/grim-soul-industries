package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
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

public class SoulForgeMenu extends AbstractContainerMenu {
   public static final int WIDTH = 200;
   public static final int HEIGHT = 180;
   public static final int WORK_X = 52;
   public static final int WORK_Y = 42;
   public static final int STEEL_X = 52;
   public static final int STEEL_Y = 62;
   public static final int OUTPUT_X = 128;
   public static final int OUTPUT_Y = 52;
   public static final int INV_X = 19;
   public static final int INV_Y = 96;
   public static final int HOTBAR_Y = 154;
   public static final int PLAYER_START = 3;
   public static final int PLAYER_END = 39;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public SoulForgeMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ItemStackHandler(3), new SimpleContainerData(SoulForgeBlockEntity.DATA_COUNT));
   }

   public SoulForgeMenu(int id, Inventory inv, SoulForgeBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getItems(), be.getDataAccess());
   }

   private SoulForgeMenu(int id, Inventory inv, BlockPos pos, IItemHandler items, ContainerData data) {
      super((MenuType)Registration.SOUL_FORGE_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);
      this.addSlot(new SlotItemHandler(items, 0, 52, 42));
      this.addSlot(new SlotItemHandler(items, 1, 52, 62) {
         public boolean mayPlace(ItemStack stack) {
            return SoulForgeRecipe.fitsSecondSlot(stack, inv.player.level().getRecipeManager());
         }
      });
      this.addSlot(new SlotItemHandler(items, 2, 128, 52) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 19 + col * 18, 96 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 19 + col * 18, 154));
      }

      this.addDataSlots(data);
   }

   public int getData(int index) {
      return this.data.get(index);
   }

   public int getSplit(int lowIndex) {
      return this.data.get(lowIndex) & 65535 | (this.data.get(lowIndex + 1) & 65535) << 16;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack stack = slot.getItem();
         ItemStack original = stack.copy();
         if (index == 2) {
            if (!this.moveItemStackTo(stack, 3, 39, true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(stack, original);
         } else if (index < 3) {
            if (!this.moveItemStackTo(stack, 3, 39, true)) {
               return ItemStack.EMPTY;
            }
         } else {
            // Soul Steel and catalysts go to their own slot, not into the work slot.
            boolean steel = SoulForgeRecipe.fitsSecondSlot(stack, player.level().getRecipeManager());
            boolean moved = steel ? this.moveItemStackTo(stack, 1, 2, false) : this.moveItemStackTo(stack, 0, 1, false);
            if (!moved) {
               return ItemStack.EMPTY;
            }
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
      return stillValid(this.access, player, (Block)Registration.SOUL_FORGE.get());
   }
}
