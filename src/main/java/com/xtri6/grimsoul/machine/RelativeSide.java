package com.xtri6.grimsoul.machine;

import net.minecraft.core.Direction;

public enum RelativeSide {
   FRONT("front"),
   BACK("back"),
   LEFT("left"),
   RIGHT("right"),
   TOP("top"),
   BOTTOM("bottom");

   private final String id;

   private RelativeSide(String id) {
      this.id = id;
   }

   public String id() {
      return this.id;
   }

   public Direction toDirection(Direction facing) {
      return switch (this) {
         case FRONT -> facing;
         case BACK -> facing.getOpposite();
         case LEFT -> facing.getClockWise();
         case RIGHT -> facing.getCounterClockWise();
         case TOP -> Direction.UP;
         case BOTTOM -> Direction.DOWN;
      };
   }

   public static RelativeSide fromDirection(Direction facing, Direction side) {
      for (RelativeSide relative : values()) {
         if (relative.toDirection(facing) == side) {
            return relative;
         }
      }

      return FRONT;
   }
}
