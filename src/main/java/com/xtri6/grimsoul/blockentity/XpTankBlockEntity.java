package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.CardMachineMenu;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public class XpTankBlockEntity extends CardMachineBlockEntity {
   private static final int ABSORB_INTERVAL = 10;
   private static final int FILL_STEPS = 48;
   public static final int BTN_MAGNET = 0;
   public static final int BTN_POWER = 1;
   public static final int BTN_REDSTONE = 2;
   public static final int BTN_TAKE_ALL = 3;
   public static final int BTN_TAKE_LEVEL = 4;
   public static final int BTN_AREA_BASE = 5;
   public static final int BTN_SHOW_AREA = 11;
   public static final int BTN_AREA_MAX = 12;
   public static final int DATA_XP_LOW = 0;
   public static final int DATA_XP_HIGH = 1;
   public static final int DATA_FILL = 2;
   public static final int DATA_MAGNET = 3;
   public static final int DATA_ENABLED = 4;
   public static final int DATA_REDSTONE = 5;
   public static final int DATA_RADIUS = 6;
   public static final int DATA_CARDS = 7;
   public static final int DATA_AREA_X = 8;
   public static final int DATA_AREA_Y = 9;
   public static final int DATA_AREA_Z = 10;
   public static final int DATA_SHOW_AREA = 11;
   public static final int DATA_COUNT = 12;
   private int storedXp = 0;
   private boolean magnet = true;
   private boolean showArea = false;
   private int areaX = 3;
   private int areaY = 3;
   private int areaZ = 3;
   private int timer = 0;
   private int lastSyncedFill = -1;
   private int clientCapacity = 1;
   private final IFluidHandler fluidHandler = new XpTankBlockEntity.XpFluidHandler();
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> XpTankBlockEntity.this.storedXp & 65535;
            case 1 -> XpTankBlockEntity.this.storedXp >>> 16 & 65535;
            case 2 -> (int)(1000L * (long)XpTankBlockEntity.this.storedXp / (long)Math.max(1, XpTankBlockEntity.this.getCapacity()));
            case 3 -> XpTankBlockEntity.this.magnet ? 1 : 0;
            case 4 -> XpTankBlockEntity.this.control.isEnabled() ? 1 : 0;
            case 5 -> XpTankBlockEntity.this.control.getRedstoneMode().ordinal();
            case 6 -> XpTankBlockEntity.this.getRadius();
            case 7 -> XpTankBlockEntity.this.getRangeCards();
            case 8 -> XpTankBlockEntity.this.areaX;
            case 9 -> XpTankBlockEntity.this.areaY;
            case 10 -> XpTankBlockEntity.this.areaZ;
            case 11 -> XpTankBlockEntity.this.showArea ? 1 : 0;
            default -> 0;
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return 12;
      }
   };

   public XpTankBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)Registration.XP_TANK_ENTITY.get(), pos, state, RedstoneMode.IGNORE);
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, XpTankBlockEntity be) {
      be.checkOverfill(level, pos);
      if (level instanceof ServerLevel serverLevel && ++be.timer >= 10) {
         be.timer = 0;
         boolean active = be.control.isActive(level, pos) && be.magnet;
         MachineBlock.setActive(level, pos, state, active);
         if (active && be.storedXp < be.getCapacity()) {
            for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, be.getMagnetArea(), Entity::isAlive)) {
               CompoundTag tag = orb.saveWithoutId(new CompoundTag());
               long total = (long)orb.getValue() * (long)Math.max(1, tag.getInt("Count"));
               int leftover = be.addXp((int)Math.min(2147483647L, total));
               if (leftover > 0) {
                  break;
               }

               orb.discard();
            }

            return;
         }

         return;
      }
   }

   public int getRadius() {
      return (Integer)Config.TANK_BASE_RADIUS.get() + this.getRangeCards() * (Integer)Config.TANK_RADIUS_PER_CARD.get();
   }

   public AABB getMagnetArea() {
      return new AABB(this.worldPosition).inflate((double)this.areaX, (double)this.areaY, (double)this.areaZ);
   }

   public boolean isShowingArea() {
      return this.showArea;
   }

   private void clampArea() {
      int max = this.getRadius();
      this.areaX = Mth.clamp(this.areaX, 0, max);
      this.areaY = Mth.clamp(this.areaY, 0, max);
      this.areaZ = Mth.clamp(this.areaZ, 0, max);
   }

   @Override
   protected void onCardsChanged() {
      this.clampArea();
      super.onCardsChanged();
   }

   public int getCapacity() {
      return this.level != null && this.level.isClientSide ? this.clientCapacity : (Integer)Config.TANK_CAPACITY.get();
   }

   public float getFillFraction() {
      return Math.min(1.0F, (float)this.storedXp / (float)Math.max(1, this.getCapacity()));
   }

   public int addXp(int amount) {
      if (amount <= 0) {
         return 0;
      } else {
         int space = this.getCapacity() - this.storedXp;
         int accepted = Math.max(0, Math.min(space, amount));
         if (accepted > 0) {
            this.storedXp += accepted;
            this.onXpChanged();
         }

         return amount - accepted;
      }
   }

   private int take(int amount) {
      int taken = Math.max(0, Math.min(amount, this.storedXp));
      if (taken > 0) {
         this.storedXp -= taken;
         this.onXpChanged();
      }

      return taken;
   }

   public int takeAll() {
      return this.take(this.storedXp);
   }

   private void onXpChanged() {
      this.setChanged();
      int fill = (int)((long)this.storedXp * 48L / (long)Math.max(1, this.getCapacity()));
      if (fill != this.lastSyncedFill) {
         this.lastSyncedFill = fill;
         this.syncToClient();
      }
   }

   public IFluidHandler getFluidHandler() {
      return this.fluidHandler;
   }

   private static boolean isXpFluid(FluidStack stack) {
      return !stack.isEmpty()
         && (stack.is(Fluids.EXPERIENCE) || stack.getFluid() == Registration.XP_FLUID.get() || stack.getFluid() == Registration.XP_FLUID_FLOWING.get());
   }

   @Override
   public void handleButton(int id, Player player) {
      if (id >= 5 && id < 11) {
         int axis = (id - 5) / 2;
         int delta = (id - 5) % 2 == 0 ? -1 : 1;
         switch (axis) {
            case 0:
               this.areaX += delta;
               break;
            case 1:
               this.areaY += delta;
               break;
            default:
               this.areaZ += delta;
         }
      } else {
         switch (id) {
            case 0:
               this.magnet = !this.magnet;
               break;
            case 1:
               this.control.togglePower();
               break;
            case 2:
               this.control.cycleRedstone();
               break;
            case 3:
               this.giveXp(player, this.takeAll());
               break;
            case 4:
               int needed = player.getXpNeededForNextLevel();
               int progress = (int)(player.experienceProgress * (float)needed);
               this.giveXp(player, this.take(Math.max(1, needed - progress)));
               break;
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            default:
               return;
            case 11:
               this.showArea = !this.showArea;
               break;
            case 12:
               int max = this.getRadius();
               this.areaX = max;
               this.areaY = max;
               this.areaZ = max;
         }
      }

      this.clampArea();
      this.setChanged();
      this.syncToClient();
   }

   private void giveXp(Player player, int amount) {
      if (amount > 0) {
         player.giveExperiencePoints(amount);
         if (this.level != null) {
            this.level.playSound(null, this.worldPosition, ModSounds.TANK_DRAIN.get(), SoundSource.BLOCKS, 0.6F, 1.0F);
         }
      }
   }

   @Override
   public void dropContents(Level level, BlockPos pos) {
      super.dropContents(level, pos);
      if (this.storedXp > 0 && level instanceof ServerLevel serverLevel) {
         ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), this.storedXp);
         this.storedXp = 0;
      }
   }

   @Override
   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public Component getDisplayName() {
      return Component.translatable("block.grimsoul.xp_tank");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return CardMachineMenu.xpTank(containerId, playerInventory, this);
   }

   @Override
   protected void writeClientData(CompoundTag tag) {
      tag.putInt("Xp", this.storedXp);
      tag.putInt("Capacity", (Integer)Config.TANK_CAPACITY.get());
      tag.putBoolean("Magnet", this.magnet);
      tag.putBoolean("ShowArea", this.showArea);
      tag.putInt("AreaX", this.areaX);
      tag.putInt("AreaY", this.areaY);
      tag.putInt("AreaZ", this.areaZ);
   }

   @Override
   protected void readClientData(CompoundTag tag) {
      this.storedXp = tag.getInt("Xp");
      this.clientCapacity = Math.max(1, tag.getInt("Capacity"));
      if (tag.contains("Magnet")) {
         this.magnet = tag.getBoolean("Magnet");
      }

      this.showArea = tag.getBoolean("ShowArea");
      if (tag.contains("AreaX")) {
         this.areaX = tag.getInt("AreaX");
         this.areaY = tag.getInt("AreaY");
         this.areaZ = tag.getInt("AreaZ");
      }
   }

   private class XpFluidHandler implements IFluidHandler {
      private static final int MB = 20;

      public int getTanks() {
         return 1;
      }

      public FluidStack getFluidInTank(int tank) {
         return XpTankBlockEntity.this.storedXp <= 0
            ? FluidStack.EMPTY
            : new FluidStack((Fluid)Registration.XP_FLUID.get(), (int)Math.min(2147483647L, (long)XpTankBlockEntity.this.storedXp * 20L));
      }

      public int getTankCapacity(int tank) {
         return (int)Math.min(2147483647L, (long)XpTankBlockEntity.this.getCapacity() * 20L);
      }

      public boolean isFluidValid(int tank, FluidStack stack) {
         return XpTankBlockEntity.isXpFluid(stack);
      }

      public int fill(FluidStack resource, FluidAction action) {
         if (!XpTankBlockEntity.isXpFluid(resource)) {
            return 0;
         } else {
            int points = Math.min(resource.getAmount() / 20, XpTankBlockEntity.this.getCapacity() - XpTankBlockEntity.this.storedXp);
            if (points <= 0) {
               return 0;
            } else {
               if (action.execute()) {
                  XpTankBlockEntity.this.addXp(points);
               }

               return points * 20;
            }
         }
      }

      public FluidStack drain(FluidStack resource, FluidAction action) {
         return !XpTankBlockEntity.isXpFluid(resource) ? FluidStack.EMPTY : this.drain(resource.getAmount(), action);
      }

      public FluidStack drain(int maxDrain, FluidAction action) {
         int points = Math.min(maxDrain / 20, XpTankBlockEntity.this.storedXp);
         if (points <= 0) {
            return FluidStack.EMPTY;
         } else {
            if (action.execute()) {
               XpTankBlockEntity.this.take(points);
            }

            return new FluidStack((Fluid)Registration.XP_FLUID.get(), points * 20);
         }
      }
   }
}
