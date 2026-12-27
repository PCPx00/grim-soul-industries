package com.xtri6.grimsoul.block;

import com.mojang.serialization.MapCodec;
import com.xtri6.grimsoul.blockentity.OutputCrateBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class OutputCrateBlock extends BaseEntityBlock {
   public static final MapCodec<OutputCrateBlock> CODEC = simpleCodec(OutputCrateBlock::new);

   public OutputCrateBlock(Properties properties) {
      super(properties);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new OutputCrateBlockEntity(pos, state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof OutputCrateBlockEntity crate) {
         player.openMenu(crate, pos);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof OutputCrateBlockEntity crate) {
         crate.dropContents(level, pos);
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof OutputCrateBlockEntity crate) {
         int used = crate.getDataAccess().get(1);
         return used == 0 ? 0 : 1 + used * 14 / 54;
      } else {
         return 0;
      }
   }
}
