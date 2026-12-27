package com.xtri6.grimsoul.stats;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;

public class PlayerStats {
   public static final String KILLS = "kills";
   public static final String MACHINES_PLACED = "machines_placed";
   public static final String CHAMBER_RUNS = "chamber_runs";
   public static final String FORGE_CRAFTS = "forge_crafts";
   public static final String SOUL_BOSSES = "soul_bosses";
   public static final Codec<PlayerStats> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(map -> {
      PlayerStats stats = new PlayerStats();
      stats.counts.putAll(map);
      return stats;
   }, stats -> Map.copyOf(stats.counts));
   private final Map<String, Integer> counts = new HashMap<>();

   public int get(String stat) {
      return this.counts.getOrDefault(stat, 0);
   }

   public int increment(String stat) {
      return this.counts.merge(stat, 1, Integer::sum);
   }
}
