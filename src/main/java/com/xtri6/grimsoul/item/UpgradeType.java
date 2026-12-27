package com.xtri6.grimsoul.item;

public enum UpgradeType {
   SPEED("speed", 30),
   RANGE("range", 10),
   DAMAGE("damage", 35),
   LOOTING("looting", 10),
   PLAYER_KILL("player_kill", 1),
   STORAGE("storage", 5),
   VOID("void", 1),
   FIRE_ASPECT("fire_aspect", 10),
   BEHEADING("beheading", 10),
   HARVEST("harvest", 1),
   COUNT("count", 19),
   NO_PLAYER_NEEDED("no_player_needed", 1),
   IGNORE_LIGHT("ignore_light", 1),
   IGNORE_SPAWN_CONDITIONS("ignore_spawn_conditions", 1),
   NO_AI("no_ai", 1),
   EFFICIENCY("efficiency", 20),
   BOSS_CORE("boss_core", 1),
   PARALLEL("parallel", 4);

   private final String id;
   private final int maxCards;

   private UpgradeType(String id, int maxCards) {
      this.id = id;
      this.maxCards = maxCards;
   }

   public String id() {
      return this.id;
   }

   public int maxCards() {
      return this.maxCards;
   }

   public String itemName() {
      return this.id + "_card";
   }
}
