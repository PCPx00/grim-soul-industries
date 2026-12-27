package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.MachineControl;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.UpgradeItemHandler;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CardMachineBlockEntity extends BlockEntity implements MenuProvider {
   public static final int MAX_RANGE_CARDS = UpgradeType.RANGE.maxCards();
   protected final UpgradeItemHandler cards = new UpgradeItemHandler(1, EnumSet.of(UpgradeType.RANGE), this::onCardsChanged);
   protected final MachineControl control;
   private boolean overfillChecked = false;

   protected CardMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RedstoneMode defaultRedstone) {
      super(type, pos, state);
      this.control = new MachineControl(defaultRedstone);
   }

   public static UpgradeItemHandler clientCardHandler() {
      return new UpgradeItemHandler(1, EnumSet.of(UpgradeType.RANGE), () -> {
      });
   }

   protected void checkOverfill(Level level, BlockPos pos) {
      if (!this.overfillChecked && !level.isClientSide) {
         this.overfillChecked = true;
         this.cards.dropExtraCards(level, pos);
      }
   }

   public UpgradeItemHandler getCards() {
      return this.cards;
   }

   public int getRangeCards() {
      return this.cards.count(UpgradeType.RANGE);
   }

   public abstract ContainerData getDataAccess();

   public abstract void handleButton(int var1, Player var2);

   protected void onCardsChanged() {
      this.setChanged();
      this.syncToClient();
   }

   protected void syncToClient() {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   public void dropContents(Level level, BlockPos pos) {
      ItemStack stack = this.cards.getStackInSlot(0);
      if (!stack.isEmpty()) {
         Containers.dropItemStack(level, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), stack.copy());
         this.cards.setStackInSlot(0, ItemStack.EMPTY);
      }
   }

   protected abstract void writeClientData(CompoundTag var1);

   protected abstract void readClientData(CompoundTag var1);

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Cards", this.cards.serializeNBT(registries));
      this.control.save(tag);
      this.writeClientData(tag);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Cards")) {
         this.cards.deserializeNBT(registries, tag.getCompound("Cards"));
      } else if (tag.contains("RangeCards")) {
         int old = tag.getInt("RangeCards");
         if (old > 0) {
            this.cards.setStackInSlot(0, new ItemStack((ItemLike)Registration.CARDS.get(UpgradeType.RANGE).get(), old));
         }
      }

      this.control.load(tag);
      this.readClientData(tag);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.writeClientData(tag);
      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
