package com.xtri6.grimsoul.stats;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/** What a Reaper Block collected: totals since it was placed or reset, and the last hour minute by minute. */
public final class FarmStats {
   private static final int MINUTES = 60;
   private static final long TICKS_PER_MINUTE = 1200L;
   private static final int TOP = 5;

   public enum Kind {
      KILLS,
      ITEMS,
      XP
   }

   private final int[][] minutes = new int[Kind.values().length][MINUTES];
   private final long[] totals = new long[Kind.values().length];
   private final Map<ResourceLocation, Long> mobs = new TreeMap<>();
   private long minute = -1;
   private int minutesSeen;

   private void advance(long gameTime) {
      long now = gameTime / TICKS_PER_MINUTE;
      if (this.minute < 0 || now < this.minute) {
         this.minute = now;
         this.minutesSeen = Math.max(1, this.minutesSeen);
      }

      for (long m = Math.max(this.minute + 1, now - MINUTES + 1); m <= now; m++) {
         for (int[] kind : this.minutes) {
            kind[(int)(m % MINUTES)] = 0;
         }
      }

      this.minutesSeen = (int)Math.min(MINUTES, this.minutesSeen + (now - this.minute));
      this.minute = now;
   }

   public void add(Kind kind, int amount, long gameTime) {
      if (amount > 0) {
         this.advance(gameTime);
         this.minutes[kind.ordinal()][(int)(this.minute % MINUTES)] += amount;
         this.totals[kind.ordinal()] += amount;
      }
   }

   public void kill(ResourceLocation mob, long gameTime) {
      this.add(Kind.KILLS, 1, gameTime);
      this.mobs.merge(mob, 1L, Long::sum);
   }

   public void clear() {
      for (int[] kind : this.minutes) {
         java.util.Arrays.fill(kind, 0);
      }

      java.util.Arrays.fill(this.totals, 0L);
      this.mobs.clear();
      this.minute = -1;
      this.minutesSeen = 0;
   }

   public long total(Kind kind) {
      return this.totals[kind.ordinal()];
   }

   /** The last hour. A farm younger than an hour is scaled up from the minutes it has. */
   public long perHour(Kind kind, long gameTime) {
      this.advance(gameTime);
      long sum = 0;

      for (int value : this.minutes[kind.ordinal()]) {
         sum += value;
      }

      return sum * MINUTES / Math.max(1, this.minutesSeen);
   }

   public Map<ResourceLocation, Long> topMobs() {
      List<Map.Entry<ResourceLocation, Long>> sorted = this.mobs.entrySet().stream()
         .sorted(Map.Entry.<ResourceLocation, Long>comparingByValue(Comparator.reverseOrder()))
         .limit(TOP)
         .toList();
      Map<ResourceLocation, Long> top = new LinkedHashMap<>();
      sorted.forEach(e -> top.put(e.getKey(), e.getValue()));
      return top;
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putLong("Minute", this.minute);
      tag.putInt("Seen", this.minutesSeen);

      for (Kind kind : Kind.values()) {
         tag.putIntArray(kind.name(), this.minutes[kind.ordinal()]);
         tag.putLong(kind.name() + "Total", this.totals[kind.ordinal()]);
      }

      CompoundTag killed = new CompoundTag();
      this.mobs.forEach((id, count) -> killed.putLong(id.toString(), count));
      tag.put("Mobs", killed);
      return tag;
   }

   public void load(CompoundTag tag) {
      this.clear();
      this.minute = tag.contains("Minute") ? tag.getLong("Minute") : -1;
      this.minutesSeen = tag.getInt("Seen");

      for (Kind kind : Kind.values()) {
         int[] saved = tag.getIntArray(kind.name());
         System.arraycopy(saved, 0, this.minutes[kind.ordinal()], 0, Math.min(saved.length, MINUTES));
         this.totals[kind.ordinal()] = tag.getLong(kind.name() + "Total");
      }

      CompoundTag killed = tag.getCompound("Mobs");

      for (String key : killed.getAllKeys()) {
         ResourceLocation id = ResourceLocation.tryParse(key);
         if (id != null) {
            this.mobs.put(id, killed.getLong(key));
         }
      }
   }

   /** The small summary the client screen shows. */
   public CompoundTag summary(long gameTime) {
      CompoundTag tag = new CompoundTag();

      for (Kind kind : Kind.values()) {
         tag.putLong(kind.name() + "Hour", this.perHour(kind, gameTime));
         tag.putLong(kind.name() + "Total", this.total(kind));
      }

      CompoundTag top = new CompoundTag();
      this.topMobs().forEach((id, count) -> top.putLong(id.toString(), count));
      tag.put("Top", top);
      return tag;
   }
}
