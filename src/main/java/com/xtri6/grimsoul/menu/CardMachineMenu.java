package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.CardMachineBlockEntity;
import com.xtri6.grimsoul.blockentity.MobFanBlockEntity;
import com.xtri6.grimsoul.blockentity.XpTankBlockEntity;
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

public class CardMachineMenu extends AbstractContainerMenu {
   public static final int WIDTH = 250;
   public static final int CARD_X = 12;
   public static final int FAN_CARD_Y = 22;
   public static final int FAN_INV_Y = 132;
   public static final int TANK_CARD_Y = 40;
   public static final int TANK_INV_Y = 176;
   private static final int INV_X = 44;
   private final ContainerLevelAccess access;
   private final Block block;
   private final BlockPos pos;
   private final ContainerData data;

   public static CardMachineMenu mobFan(int id, Inventory inv, MobFanBlockEntity be) {
      return new CardMachineMenu(
         (MenuType<?>)Registration.MOB_FAN_MENU.get(), id, inv, be.getBlockPos(), be.getCards(), be.getDataAccess(), (Block)Registration.MOB_FAN.get(), 22, 132
      );
   }

   public static CardMachineMenu mobFanClient(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      return new CardMachineMenu(
         (MenuType<?>)Registration.MOB_FAN_MENU.get(),
         id,
         inv,
         buf.readBlockPos(),
         CardMachineBlockEntity.clientCardHandler(),
         new SimpleContainerData(MobFanBlockEntity.DATA_COUNT),
         (Block)Registration.MOB_FAN.get(),
         22,
         132
      );
   }

   public static CardMachineMenu xpTank(int id, Inventory inv, XpTankBlockEntity be) {
      return new CardMachineMenu(
         (MenuType<?>)Registration.XP_TANK_MENU.get(), id, inv, be.getBlockPos(), be.getCards(), be.getDataAccess(), (Block)Registration.XP_TANK.get(), 40, 176
      );
   }

   public static CardMachineMenu xpTankClient(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      return new CardMachineMenu(
         (MenuType<?>)Registration.XP_TANK_MENU.get(),
         id,
         inv,
         buf.readBlockPos(),
         CardMachineBlockEntity.clientCardHandler(),
         new SimpleContainerData(12),
         (Block)Registration.XP_TANK.get(),
         40,
         176
      );
   }

   private CardMachineMenu(MenuType<?> type, int id, Inventory inv, BlockPos pos, IItemHandler cards, ContainerData data, Block block, int cardY, int invY) {
      super(type, id);
      this.pos = pos;
      this.block = block;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);
      this.addSlot(new CardSlot(cards, 0, 12, cardY));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 44 + col * 18, invY + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 44 + col * 18, invY + 58));
      }

      this.addDataSlots(data);
   }

   public int getData(int index) {
      return this.data.get(index);
   }

   public boolean clickMenuButton(Player player, int id) {
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof CardMachineBlockEntity be) {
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
         if (index == 0) {
            if (!this.moveItemStackTo(stack, 1, 37, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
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
      return stillValid(this.access, player, this.block);
   }
}
