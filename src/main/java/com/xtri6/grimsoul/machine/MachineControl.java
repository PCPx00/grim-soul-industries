package com.xtri6.grimsoul.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class MachineControl {
   private static final int SIGNAL_CHECK_INTERVAL = 10;
   private boolean enabled = true;
   private RedstoneMode redstoneMode;
   private long lastSignalCheck = Long.MIN_VALUE;
   private boolean powered = false;

   public MachineControl(RedstoneMode defaultMode) {
      this(defaultMode, true);
   }

   public MachineControl(RedstoneMode defaultMode, boolean enabledByDefault) {
      this.redstoneMode = defaultMode;
      this.enabled = enabledByDefault;
   }

   public boolean isActive(Level level, BlockPos pos) {
      long now = level.getGameTime();
      if (now - this.lastSignalCheck >= 10L || now < this.lastSignalCheck) {
         this.powered = level.hasNeighborSignal(pos);
         this.lastSignalCheck = now;
      }

      return this.enabled && this.redstoneMode.allows(this.powered);
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public RedstoneMode getRedstoneMode() {
      return this.redstoneMode;
   }

   public void togglePower() {
      this.enabled = !this.enabled;
      this.lastSignalCheck = Long.MIN_VALUE;
   }

   public void cycleRedstone() {
      this.redstoneMode = this.redstoneMode.next();
      this.lastSignalCheck = Long.MIN_VALUE;
   }

   public void save(CompoundTag tag) {
      tag.putBoolean("Enabled", this.enabled);
      tag.putInt("Redstone", this.redstoneMode.ordinal());
   }

   public void load(CompoundTag tag) {
      if (tag.contains("Enabled")) {
         this.enabled = tag.getBoolean("Enabled");
      }

      if (tag.contains("Redstone")) {
         this.redstoneMode = RedstoneMode.byIndex(tag.getInt("Redstone"));
      }
   }
}
