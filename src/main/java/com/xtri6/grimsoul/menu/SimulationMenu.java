package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeCardItem;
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

public class SimulationMenu extends AbstractContainerMenu {
   public static final int WIDTH = 260;
   public static final int CORE_X = 12;
   public static final int CORE_Y = 22;
   public static final int CARDS_X = 12;
   public static final int CARDS_Y = 56;
   public static final int CARD_SPACING = 18;
   public static final int OUTPUT_X = 49;
   public static final int OUTPUT_Y = 114;
   public static final int INV_Y = 198;
   private static final int INV_X = 49;
   public static final int CARD_START = 1;
   public static final int OUTPUT_START = 1 + SimulationChamberBlockEntity.CARD_COUNT;
   public static final int PLAYER_START = OUTPUT_START + 18;
   public static final int PLAYER_END = PLAYER_START + 36;
   private final ContainerLevelAccess access;
   private final BlockPos pos;
   private final ContainerData data;

   public BlockPos getPos() {
      return this.pos;
   }

   public SimulationMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
      this(id, inv, buf.readBlockPos(), new ItemStackHandler(1), SimulationChamberBlockEntity.createCardHandler(() -> {
      }), new ItemStackHandler(18), new SimpleContainerData(17));
   }

   public SimulationMenu(int id, Inventory inv, SimulationChamberBlockEntity be) {
      this(id, inv, be.getBlockPos(), be.getCore(), be.getCards(), be.getOutput(), be.getDataAccess());
   }

   private SimulationMenu(int id, Inventory inv, BlockPos pos, IItemHandler core, IItemHandler cards, IItemHandler output, ContainerData data) {
      super((MenuType)Registration.SIMULATION_MENU.get(), id);
      this.pos = pos;
      this.data = data;
      this.access = ContainerLevelAccess.create(inv.player.level(), pos);
      this.addSlot(new SlotItemHandler(core, 0, 12, 22) {
         public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof DataCoreItem;
         }

         public int getMaxStackSize() {
            return 1;
         }
      });

      for (int i = 0; i < SimulationChamberBlockEntity.CARD_COUNT; i++) {
         this.addSlot(new CardSlot(cards, i, 12 + i * 18, 56));
      }

      for (int row = 0; row < 2; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new SlotItemHandler(output, row * 9 + col, 49 + col * 18, 114 + row * 18) {
               public boolean mayPlace(ItemStack stack) {
                  return false;
               }
            });
         }
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col + row * 9 + 9, 49 + col * 18, 198 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col, 49 + col * 18, 256));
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
      if (!player.level().isClientSide && player.level().getBlockEntity(this.pos) instanceof SimulationChamberBlockEntity be) {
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
         } else if (stack.getItem() instanceof DataCoreItem) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
               return ItemStack.EMPTY;
            }
         } else {
            if (!(stack.getItem() instanceof UpgradeCardItem)) {
               return ItemStack.EMPTY;
            }

            if (!this.moveItemStackTo(stack, 1, OUTPUT_START, false)) {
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
      return stillValid(this.access, player, (Block)Registration.SIMULATION_CHAMBER.get());
   }
}
