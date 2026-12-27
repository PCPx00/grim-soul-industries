package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.item.ReapersLanternItem;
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

public class SpawnerMenu extends AbstractContainerMenu {
   public static final int WIDTH = 250;
   public static final int LANTERN_X = 12;
   public static final int LANTERN_Y = 22;
   public static final int CARDS_X = 12;
   public static final int CARDS_Y = 56;
   public static final int CARD_SPACING = 22;
   public static final int INV_Y = 228;
   private static final int INV_X = 44;
   public static final int CARD_START = 1;
   public static final int PLAYER_START = 1 + EssenceSpawnerBlockEntity.CARD_COUNT;
   public static final int PLAYER_END = PLAYER_START + 36;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public SpawnerMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ItemStackHandler(1), EssenceSpawnerBlockEntity.createCardHandler(() -> {
      }), new SimpleContainerData(EssenceSpawnerBlockEntity.DATA_COUNT));
   }

   public SpawnerMenu(int id, Inventory inv, EssenceSpawnerBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getLantern(), be.getCards(), be.getDataAccess());
   }

   private SpawnerMenu(int id, Inventory inv, BlockPos pos, IItemHandler lantern, IItemHandler cards, ContainerData data) {
      super((MenuType)Registration.SPAWNER_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);
      this.addSlot(new SlotItemHandler(lantern, 0, 12, 22) {
         public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof ReapersLanternItem;
         }
      });

      for (int i = 0; i < EssenceSpawnerBlockEntity.CARD_COUNT; i++) {
         this.addSlot(new CardSlot(cards, i, 12 + i * 22, 56));
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 44 + col * 18, 228 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 44 + col * 18, 286));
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
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof EssenceSpawnerBlockEntity be) {
         be.handleButton(id, player);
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
         if (index < PLAYER_START) {
            if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 0, PLAYER_START, false)) {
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
      return stillValid(this.access, player, (Block)Registration.ESSENCE_SPAWNER.get());
   }
}
