package com.xtri6.grimsoul.machine;

public enum RedstoneMode {
   IGNORE("ignore"),
   HIGH("high"),
   LOW("low");

   private final String id;

   private RedstoneMode(String id) {
      this.id = id;
   }

   public String id() {
      return this.id;
   }

   public boolean allows(boolean powered) {
      return switch (this) {
         case IGNORE -> true;
         case HIGH -> powered;
         case LOW -> !powered;
      };
   }

   public RedstoneMode next() {
      return values()[(this.ordinal() + 1) % values().length];
   }

   public static RedstoneMode byIndex(int index) {
      RedstoneMode[] all = values();
      return all[Math.floorMod(index, all.length)];
   }
}
