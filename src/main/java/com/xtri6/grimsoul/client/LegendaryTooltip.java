package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.item.SoulScytheItem;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Gives the Awakened Soul Scythe a name that shimmers and a tooltip border that pulses. */
public final class LegendaryTooltip {
   private static final int CYAN = 0xFF4FF5E6;
   private static final int VIOLET = 0xFFC06BFF;
   private static final int GOLD = 0xFFFFD166;

   private LegendaryTooltip() {
   }

   private static boolean isLegendary(ItemStack stack) {
      return stack.getItem() instanceof SoulScytheItem scythe && scythe.isAwakened();
   }

   public static void onTooltip(ItemTooltipEvent event) {
      if (isLegendary(event.getItemStack()) && !event.getToolTip().isEmpty()) {
         String name = event.getToolTip().getFirst().getString();
         MutableComponent shimmering = Component.empty();
         float time = AnimClock.time(0.0F);
         int[] letters = name.codePoints().toArray();

         for (int i = 0; i < letters.length; i++) {
            float wave = 0.5F + 0.5F * Mth.sin(time * 0.14F - i * 0.42F);
            int color = wave < 0.5F ? FastColor.ARGB32.lerp(wave * 2.0F, VIOLET, CYAN) : FastColor.ARGB32.lerp(wave * 2.0F - 1.0F, CYAN, GOLD);
            shimmering.append(Component.literal(Character.toString(letters[i])).withStyle(style -> style.withColor(color & 0xFFFFFF).withBold(true)));
         }

         event.getToolTip().set(0, shimmering);
      }
   }

   public static void onColor(RenderTooltipEvent.Color event) {
      if (isLegendary(event.getItemStack())) {
         float beat = 0.5F + 0.5F * Mth.sin(AnimClock.time(0.0F) * 0.12F);
         event.setBorderStart(FastColor.ARGB32.lerp(beat, GOLD, CYAN));
         event.setBorderEnd(FastColor.ARGB32.lerp(beat, VIOLET, GOLD));
         event.setBackground(0xF0100618);
      }
   }
}
