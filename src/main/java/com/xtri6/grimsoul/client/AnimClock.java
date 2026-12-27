package com.xtri6.grimsoul.client;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.common.NeoForge;

public final class AnimClock {
   private static long ticks;

   private AnimClock() {
   }

   public static void init() {
      NeoForge.EVENT_BUS.addListener(AnimClock::tick);
   }

   private static void tick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !mc.isPaused()) {
         ticks++;
      }
   }

   public static long ticks() {
      return ticks;
   }

   public static float time(float partialTick) {
      return (float)(ticks % 1000000L) + partialTick;
   }
}
