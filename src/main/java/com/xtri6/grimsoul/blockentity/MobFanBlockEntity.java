package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.link.MachineLink;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.CardMachineMenu;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MobFanBlockEntity extends CardMachineBlockEntity implements MachineLink.Holder {
   public static final int BTN_LENGTH = 0;
   public static final int BTN_WIDTH = 2;
   public static final int BTN_HEIGHT = 4;
   public static final int BTN_SHOW_AREA = 6;
   public static final int BTN_POWER = 7;
   public static final int BTN_REDSTONE = 8;
   public static final int BTN_MAX = 9;
   public static final int DATA_LENGTH = 0;
   public static final int DATA_WIDTH = 1;
   public static final int DATA_HEIGHT = 2;
   public static final int DATA_MAX_LENGTH = 3;
   public static final int DATA_MAX_WIDTH = 4;
   public static final int DATA_MAX_HEIGHT = 5;
   public static final int DATA_SHOW_AREA = 6;
   public static final int DATA_ENABLED = 7;
   public static final int DATA_REDSTONE = 8;
   public static final int DATA_CARDS = 9;
   public static final int DATA_LINKED = 10;
   public static final int DATA_COUNT = 11;
   private final MachineLink link = new MachineLink();
   private int length = 4;
   private int width = 3;
   private int height = 2;
   private boolean showArea = false;
   private float bladeSpin = 0.0F;
   private float bladeAngle = 0.0F;
   private double lastBladeTime = -1.0;
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> MobFanBlockEntity.this.length;
            case 1 -> MobFanBlockEntity.this.width;
            case 2 -> MobFanBlockEntity.this.height;
            case 3 -> MobFanBlockEntity.this.getMaxLength();
            case 4 -> MobFanBlockEntity.this.getMaxWidth();
            case 5 -> MobFanBlockEntity.this.getMaxHeight();
            case 6 -> MobFanBlockEntity.this.showArea ? 1 : 0;
            case 7 -> MobFanBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 8 -> MobFanBlockEntity.this.control.getRedstoneMode().ordinal();
            case 9 -> MobFanBlockEntity.this.getRangeCards();
            case DATA_LINKED -> MobFanBlockEntity.this.linkedArea() != null ? 1 : 0;
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return DATA_COUNT;
      }
   };

   public float bladeAngle(float animTime, boolean running) {
      double now = (double)animTime;
      double dt = this.lastBladeTime < 0.0 ? 0.0 : Math.max(0.0, Math.min(5.0, now - this.lastBladeTime));
      this.lastBladeTime = now;
      this.bladeSpin = this.bladeSpin + ((running ? 1.0F : 0.0F) - this.bladeSpin) * (float)Math.min(1.0, dt * 0.04);
      this.bladeAngle = (float)(((double)this.bladeAngle + dt * (double)this.bladeSpin * 50.0) % 360.0);
      return this.bladeAngle;
   }

   public MobFanBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)Registration.MOB_FAN_ENTITY.get(), pos, state, RedstoneMode.LOW);
   }

   public int getMaxLength() {
      return (Integer)Config.FAN_BASE_RANGE.get() + this.getRangeCards() * (Integer)Config.FAN_RANGE_PER_CARD.get();
   }

   public int getMaxWidth() {
      return 3 + 2 * (this.getRangeCards() / 2);
   }

   public int getMaxHeight() {
      return 2 + this.getRangeCards();
   }

   private void clampSize() {
      this.length = Mth.clamp(this.length, 1, this.getMaxLength());
      this.width = Mth.clamp(this.width, 1, this.getMaxWidth());
      if (this.width % 2 == 0) {
         this.width--;
      }

      this.height = Mth.clamp(this.height, 1, this.getMaxHeight());
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, MobFanBlockEntity be) {
      be.checkOverfill(level, pos);
      boolean active = be.control.isActive(level, pos);
      MachineBlock.setActive(level, pos, state, active);
      if (active) {
         Direction facing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
         AABB area = be.getPushArea(facing);
         double strength = (Double)Config.FAN_PUSH_STRENGTH.get();
         double maxSpeed = (Double)Config.FAN_MAX_SPEED.get();

         for (Entity entity : level.getEntitiesOfClass(Entity.class, area, e -> !(e instanceof Player) && !e.isSpectator() && e.isAlive())) {
            Vec3 motion = entity.getDeltaMovement();
            double x = facing.getStepX() == 0 ? motion.x : clampTowards(motion.x + (double)facing.getStepX() * strength, facing.getStepX(), maxSpeed);
            double z = facing.getStepZ() == 0 ? motion.z : clampTowards(motion.z + (double)facing.getStepZ() * strength, facing.getStepZ(), maxSpeed);
            entity.setDeltaMovement(x, motion.y, z);
            entity.hasImpulse = true;
         }
      }
   }

   private static double clampTowards(double value, int step, double maxSpeed) {
      return step > 0 ? Math.min(value, maxSpeed) : Math.max(value, -maxSpeed);
   }

   @Nullable
   private AABB linkedArea() {
      return this.link.area(this.level, this.worldPosition);
   }

   @Override
   public MachineLink link() {
      return this.link;
   }

   @Override
   public void linkChanged() {
      this.setChanged();
      this.syncToClient();
   }

   public AABB getPushArea(Direction facing) {
      AABB linked = this.linkedArea();
      if (linked != null) {
         return linked;
      }

      BlockPos start = this.worldPosition.relative(facing);
      BlockPos end = this.worldPosition.relative(facing, this.length);
      double half = (double)(this.width - 1) / 2.0;
      double minX = (double)Math.min(start.getX(), end.getX());
      double minZ = (double)Math.min(start.getZ(), end.getZ());
      double maxX = (double)(Math.max(start.getX(), end.getX()) + 1);
      double maxZ = (double)(Math.max(start.getZ(), end.getZ()) + 1);
      if (facing.getAxis() == Axis.X) {
         minZ -= half;
         maxZ += half;
      } else {
         minX -= half;
         maxX += half;
      }

      double minY = (double)this.worldPosition.getY();
      return new AABB(minX, minY, minZ, maxX, minY + (double)this.height, maxZ);
   }

   public boolean isShowingArea() {
      return this.showArea;
   }

   @Override
   public void handleButton(int id, Player player) {
      if ((id < BTN_SHOW_AREA || id == BTN_MAX) && this.linkedArea() != null) {
         return;
      }

      switch (id) {
         case 0:
            this.length--;
            break;
         case 1:
            this.length++;
            break;
         case 2:
            this.width -= 2;
            break;
         case 3:
            this.width += 2;
            break;
         case 4:
            this.height--;
            break;
         case 5:
            this.height++;
            break;
         case 6:
            this.showArea = !this.showArea;
            break;
         case 7:
            this.control.togglePower();
            break;
         case 8:
            this.control.cycleRedstone();
            break;
         case 9:
            this.length = this.getMaxLength();
            this.width = this.getMaxWidth();
            this.height = this.getMaxHeight();
            break;
         default:
            return;
      }

      this.clampSize();
      this.setChanged();
      this.syncToClient();
   }

   @Override
   protected void onCardsChanged() {
      this.clampSize();
      super.onCardsChanged();
   }

   @Override
   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.mob_fan");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return CardMachineMenu.mobFan(containerId, playerInventory, this);
   }

   @Override
   protected void writeClientData(CompoundTag tag) {
      this.link.save(tag);
      tag.putInt("Length", this.length);
      tag.putInt("Width", this.width);
      tag.putInt("Height", this.height);
      tag.putBoolean("ShowArea", this.showArea);
   }

   @Override
   protected void readClientData(CompoundTag tag) {
      this.link.load(tag);
      if (tag.contains("Length")) {
         this.length = tag.getInt("Length");
         this.width = tag.getInt("Width");
         this.height = tag.getInt("Height");
      }

      this.showArea = tag.getBoolean("ShowArea");
   }
}
