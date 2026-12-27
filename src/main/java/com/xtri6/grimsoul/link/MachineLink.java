package com.xtri6.grimsoul.link;

import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Lets a machine work in a Reaper Block's area instead of its own. Made with the Soul Tether. */
public final class MachineLink {
   /** How far apart a machine and its Reaper can be, in blocks. */
   public static final int MAX_DISTANCE = 32;
   private static final String KEY = "Link";
   @Nullable
   private BlockPos reaper;

   /** A machine that can follow a Reaper's area. */
   public interface Holder {
      MachineLink link();

      /** Called after the link changed: save and tell clients. */
      void linkChanged();
   }

   @Nullable
   public BlockPos target() {
      return this.reaper;
   }

   public void set(@Nullable BlockPos pos) {
      this.reaper = pos == null ? null : pos.immutable();
   }

   /** The linked Reaper's area, or null when there is no link or the Reaper is gone, too far or not loaded. */
   @Nullable
   public AABB area(@Nullable Level level, BlockPos self) {
      return this.reaper != null
            && level != null
            && self.closerThan(this.reaper, MAX_DISTANCE + 0.5)
            && level.isLoaded(this.reaper)
            && level.getBlockEntity(this.reaper) instanceof ReaperBlockEntity be
         ? be.getCollectionArea()
         : null;
   }

   public void save(CompoundTag tag) {
      if (this.reaper != null) {
         tag.putLong(KEY, this.reaper.asLong());
      }
   }

   public void load(CompoundTag tag) {
      this.reaper = tag.contains(KEY) ? BlockPos.of(tag.getLong(KEY)) : null;
   }
}
