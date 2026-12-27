package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.item.UpgradeCardItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class CardSlot extends SlotItemHandler {
   public CardSlot(IItemHandler handler, int index, int x, int y) {
      super(handler, index, x, y);
   }

   private int cardMax(ItemStack stack) {
      if (this.getItemHandler() instanceof UpgradeItemHandler cards) {
         return stack.getItem() instanceof UpgradeCardItem card
            ? Math.min(cards.maxFor(card.getUpgradeType()), stack.getMaxStackSize())
            : cards.getSlotLimit(this.getSlotIndex());
      } else {
         return stack.isEmpty() ? 64 : stack.getMaxStackSize();
      }
   }

   public int getMaxStackSize() {
      return this.getItemHandler() instanceof UpgradeItemHandler cards ? cards.getSlotLimit(this.getSlotIndex()) : super.getMaxStackSize();
   }

   public int getMaxStackSize(ItemStack stack) {
      return Math.min(this.cardMax(stack), super.getMaxStackSize(stack));
   }
}
