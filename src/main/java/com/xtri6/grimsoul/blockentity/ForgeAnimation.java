package com.xtri6.grimsoul.blockentity;

import net.minecraft.util.Mth;

/** Where the finished Soul Forge is in its movements. It only runs on the client, one step per tick. */
public class ForgeAnimation {
   /** How long the machine takes to build itself. */
   public static final int BUILD_TICKS = 76;
   /** When the core lights up during the build. */
   public static final int IGNITE_TICK = 64;
   public static final int STRIKE_TICKS = 24;
   private int build = BUILD_TICKS;
   private boolean seen;
   private int age;
   private float spin;
   private float oldSpin;
   private float heat;
   private float oldHeat;
   private float rite;
   private float oldRite;
   private float shown;
   private float oldShown;
   private int flash;
   private int strike;

   /** Someone just placed the last block. A forge that loads with its chunk was finished long ago and skips this. */
   void startBuild() {
      if (this.seen) {
         this.build = 0;
      }
   }

   /** Moves everything on by one tick. */
   void tick(boolean working, boolean ritual, boolean holdsItem) {
      this.seen = true;
      this.age++;
      if (this.build < BUILD_TICKS) {
         this.build++;
         if (this.build == IGNITE_TICK) {
            this.flash = 20;
         }
      }

      this.oldHeat = this.heat;
      this.heat = Mth.clamp(this.heat + (working ? 0.05F : -0.03F), 0.0F, 1.0F);
      this.oldRite = this.rite;
      this.rite = Mth.clamp(this.rite + (ritual ? 0.015F : -0.04F), 0.0F, 1.0F);
      this.oldShown = this.shown;
      this.shown = Mth.clamp(this.shown + (holdsItem ? 0.08F : -0.08F), 0.0F, 1.0F);
      this.oldSpin = this.spin;
      this.spin += 1.0F + 5.0F * this.heat + 12.0F * this.rite;
      if (this.flash > 0) {
         this.flash--;
      }

      this.strike = working ? this.strike + 1 : 0;
   }

   /** False until the first tick, so joining a world doesn't replay old flashes. */
   boolean isRunning() {
      return this.seen;
   }

   void finishItem() {
      this.flash = 20;
   }

   public int buildTick() {
      return this.build;
   }

   /** True on the tick an arm hits the item. */
   public boolean isImpact() {
      return this.strike > 0 && this.strike % (STRIKE_TICKS / 2) == 0;
   }

   public float build(float partialTick) {
      return this.build >= BUILD_TICKS ? BUILD_TICKS : this.build + partialTick;
   }

   public float age(float partialTick) {
      return this.age + partialTick;
   }

   public float spin(float partialTick) {
      return Mth.lerp(partialTick, this.oldSpin, this.spin);
   }

   /** 0 when idle, 1 when working. */
   public float heat(float partialTick) {
      return Mth.lerp(partialTick, this.oldHeat, this.heat);
   }

   /** 0 without a ritual, 1 when it is about to finish. */
   public float rite(float partialTick) {
      return Mth.lerp(partialTick, this.oldRite, this.rite);
   }

   /** 0 when the core is closed, 1 when it has opened around an item. */
   public float shown(float partialTick) {
      return Mth.lerp(partialTick, this.oldShown, this.shown);
   }

   /** 1 right after something finished, then down to 0. */
   public float flash(float partialTick) {
      return Math.max(0.0F, this.flash - partialTick) / 20.0F;
   }

   /** How far an arm reaches for the item, from 0 to 1. Opposite arms hit together. */
   public float strike(int arm, float partialTick) {
      if (this.strike == 0) {
         return 0.0F;
      }

      float t = (this.strike + partialTick + (arm % 2) * (STRIKE_TICKS / 2.0F)) % STRIKE_TICKS / STRIKE_TICKS;
      // Slow pull back, fast hit at the end of the cycle.
      return t > 0.8F ? (t - 0.8F) / 0.2F : (t < 0.25F ? 1.0F - Mth.sin(t / 0.25F * Mth.HALF_PI) : -0.25F * Mth.sin((t - 0.25F) / 0.55F * Mth.PI));
   }
}
