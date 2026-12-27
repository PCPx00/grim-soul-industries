package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperGeneratorBlockEntity;
import com.xtri6.grimsoul.generator.GeneratorFuel;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class GeneratorMenu extends AbstractContainerMenu {
   public static final int WIDTH = 260;
   public static final int FUEL_X = 12;
   public static final int FUEL_Y = 22;
   public static final int OUTPUT_X = 49;
   public static final int OUTPUT_Y = 96;
   public static final int INV_Y = 192;
   private static final int INV_X = 49;
   public static final int OUTPUT_START = 9;
   public static final int CHARGE_SLOT = 18;
   public static final int CHARGE_X = 222;
   public static final int CHARGE_Y = 36;
   public static final int PLAYER_START = 19;
   public static final int PLAYER_END = 55;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public GeneratorMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ItemStackHandler(9), new ItemStackHandler(9), new ChargeSlotHandler(() -> {
      }), new SimpleContainerData(15));
   }

   public GeneratorMenu(int id, Inventory inv, ReaperGeneratorBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getFuel(), be.getOutput(), be.getChargeSlot(), be.getDataAccess());
   }

   private GeneratorMenu(int id, Inventory inv, BlockPos pos, IItemHandler fuel, IItemHandler output, IItemHandler charge, ContainerData data) {
      super((MenuType)Registration.GENERATOR_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 3; col++) {
            this.addSlot(new SlotItemHandler(fuel, row * 3 + col, 12 + col * 18, 22 + row * 18) {
               public boolean mayPlace(ItemStack stack) {
                  return GeneratorFuel.of(stack) != null;
               }
            });
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new SlotItemHandler(output, col, 49 + col * 18, 96) {
            public boolean mayPlace(ItemStack stack) {
               return false;
            }
         });
      }

      this.addSlot(new ChargeSlot(charge, 222, 36));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 49 + col * 18, 192 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 49 + col * 18, 250));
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
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof ReaperGeneratorBlockEntity be) {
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
         if (index < 19) {
            if (!this.moveItemStackTo(stack, 19, 55, true)) {
               return ItemStack.EMPTY;
            }
         } else if (ChargeSlotHandler.isChargeable(stack)) {
            if (!this.moveItemStackTo(stack, 18, 19, false)) {
               return ItemStack.EMPTY;
            }
         } else if (GeneratorFuel.of(stack) == null || !this.moveItemStackTo(stack, 0, 9, false)) {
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
      return stillValid(this.access, player, (Block)Registration.REAPER_GENERATOR.get());
   }
}
