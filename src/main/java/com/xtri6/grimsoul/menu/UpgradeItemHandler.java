package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.item.UpgradeCardItem;
import com.xtri6.grimsoul.item.UpgradeType;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

public class UpgradeItemHandler extends ItemStackHandler {
   private final Set<UpgradeType> accepted;
   private final Runnable onChanged;
   private final Map<UpgradeType, Integer> maxOverrides = new EnumMap<>(UpgradeType.class);
   private UpgradeType[] slotTypes = null;

   public UpgradeItemHandler(int slots, Set<UpgradeType> accepted, Runnable onChanged) {
      super(slots);
      this.accepted = accepted;
      this.onChanged = onChanged;
   }

   public boolean isItemValid(int slot, ItemStack stack) {
      if (!(stack.getItem() instanceof UpgradeCardItem card) || !this.accepted.contains(card.getUpgradeType())) {
         return false;
      }

      if (this.slotTypes == null) {
         for (int i = 0; i < this.getSlots(); i++) {
            if (i != slot && this.getStackInSlot(i).is(stack.getItem())) {
               return false;
            }
         }

         return true;
      } else {
         return slot < this.slotTypes.length && this.slotTypes[slot] == card.getUpgradeType();
      }
   }

   public UpgradeItemHandler dedicated(UpgradeType... types) {
      this.slotTypes = (UpgradeType[])types.clone();
      return this;
   }

   public UpgradeType getSlotType(int slot) {
      return this.slotTypes != null && slot < this.slotTypes.length ? this.slotTypes[slot] : null;
   }

   public int slotFor(UpgradeType type) {
      if (this.slotTypes != null) {
         for (int i = 0; i < this.slotTypes.length; i++) {
            if (this.slotTypes[i] == type) {
               return i;
            }
         }
      }

      return -1;
   }

   public UpgradeItemHandler withMax(UpgradeType type, int max) {
      this.maxOverrides.put(type, max);
      return this;
   }

   public int maxFor(UpgradeType type) {
      return this.maxOverrides.getOrDefault(type, type.maxCards());
   }

   public int getSlotLimit(int slot) {
      UpgradeType type = this.getSlotType(slot);
      if (type == null && this.accepted.size() == 1) {
         type = this.accepted.iterator().next();
      }

      return type != null ? this.maxFor(type) : super.getSlotLimit(slot);
   }

   protected int getStackLimit(int slot, ItemStack stack) {
      return stack.getItem() instanceof UpgradeCardItem card
         ? Math.min(this.maxFor(card.getUpgradeType()), stack.getMaxStackSize())
         : super.getStackLimit(slot, stack);
   }

   protected void onContentsChanged(int slot) {
      this.onChanged.run();
   }

   public void dropExtraCards(Level level, BlockPos pos) {
      for (int i = 0; i < this.getSlots(); i++) {
         ItemStack stack = this.getStackInSlot(i);
         int max = this.getSlotLimit(i);
         if (stack.getItem() instanceof UpgradeCardItem card) {
            max = Math.min(max, this.maxFor(card.getUpgradeType()));
         }

         if (stack.getCount() > max) {
            ItemStack extra = stack.copyWithCount(stack.getCount() - max);
            this.setStackInSlot(i, stack.copyWithCount(max));
            Containers.dropItemStack(level, (double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5, extra);
         }
      }
   }

   public void deserializeNBT(Provider provider, CompoundTag nbt) {
      int size = this.getSlots();
      super.deserializeNBT(provider, nbt);
      if (this.stacks.size() != size) {
         NonNullList<ItemStack> loaded = this.stacks;
         this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);

         for (int i = 0; i < Math.min(size, loaded.size()); i++) {
            this.stacks.set(i, (ItemStack)loaded.get(i));
         }
      }
   }

   public int count(UpgradeType type) {
      int total = 0;

      for (int i = 0; i < this.getSlots(); i++) {
         ItemStack stack = this.getStackInSlot(i);
         Item var6 = stack.getItem();
         if (var6 instanceof UpgradeCardItem) {
            UpgradeCardItem card = (UpgradeCardItem)var6;
            if (card.getUpgradeType() == type) {
               total += stack.getCount();
            }
         }
      }

      return Math.min(total, this.maxFor(type));
   }
}
