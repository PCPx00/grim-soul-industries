package com.xtri6.grimsoul.machine;

public enum TargetMode {
   ALL("all"),
   PLAYERS("players"),
   FRIENDLY("friendly"),
   HOSTILE("hostile");

   private final String id;

   private TargetMode(String id) {
      this.id = id;
   }

   public String id() {
      return this.id;
   }

   public TargetMode next() {
      return values()[(this.ordinal() + 1) % values().length];
   }

   public static TargetMode byIndex(int index) {
      TargetMode[] all = values();
      return all[Math.floorMod(index, all.length)];
   }
}
