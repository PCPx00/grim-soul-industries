package com.xtri6.grimsoul.menu;

import com.xtri6.grimsoul.machine.ChargeSlotHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ChargeSlot extends SlotItemHandler {
   public ChargeSlot(IItemHandler handler, int x, int y) {
      super(handler, 0, x, y);
   }

   public boolean mayPlace(ItemStack stack) {
      return ChargeSlotHandler.isChargeable(stack);
   }

   public int getMaxStackSize() {
      return 1;
   }

   public int getMaxStackSize(ItemStack stack) {
      return 1;
   }
}
