package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.menu.CrateMenu;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class OutputCrateBlockEntity extends BlockEntity implements MenuProvider {
   public static final int SLOTS = 54;
   public static final int BTN_VOID = 0;
   public static final int DATA_VOID = 0;
   public static final int DATA_USED = 1;
   public static final int DATA_COUNT = 2;
   private final ItemStackHandler items = new ItemStackHandler(54) {
      protected void onContentsChanged(int slot) {
         OutputCrateBlockEntity.this.setChanged();
      }
   };
   private boolean voidOverflow = false;
   private final IItemHandler pipeHandler = new IItemHandler() {
      public int getSlots() {
         return 55;
      }

      public ItemStack getStackInSlot(int slot) {
         return slot < 54 ? OutputCrateBlockEntity.this.items.getStackInSlot(slot) : ItemStack.EMPTY;
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         if (slot < 54) {
            return OutputCrateBlockEntity.this.items.insertItem(slot, stack, simulate);
         } else {
            return OutputCrateBlockEntity.this.voidOverflow ? ItemStack.EMPTY : stack;
         }
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return slot < 54 ? OutputCrateBlockEntity.this.items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
      }

      public int getSlotLimit(int slot) {
         return 64;
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return slot < 54 || OutputCrateBlockEntity.this.voidOverflow;
      }
   };
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> OutputCrateBlockEntity.this.voidOverflow ? 1 : 0;
            case 1 -> OutputCrateBlockEntity.this.usedSlots();
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 2;
      }
   };

   public OutputCrateBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)Registration.OUTPUT_CRATE_ENTITY.get(), pos, state);
   }

   private int usedSlots() {
      int used = 0;

      for (int i = 0; i < 54; i++) {
         if (!this.items.getStackInSlot(i).isEmpty()) {
            used++;
         }
      }

      return used;
   }

   public void handleButton(int id) {
      if (id == 0) {
         this.voidOverflow = !this.voidOverflow;
         this.setChanged();
      }
   }

   public ItemStackHandler getItems() {
      return this.items;
   }

   public IItemHandler getPipeHandler() {
      return this.pipeHandler;
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public void dropContents(Level level, BlockPos pos) {
      for (int i = 0; i < 54; i++) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), this.items.getStackInSlot(i).copy());
      }
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.output_crate");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new CrateMenu(containerId, playerInventory, this);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Items", this.items.serializeNBT(registries));
      tag.putBoolean("VoidOverflow", this.voidOverflow);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Items")) {
         this.items.deserializeNBT(registries, tag.getCompound("Items"));
      }

      this.voidOverflow = tag.getBoolean("VoidOverflow");
   }
}
