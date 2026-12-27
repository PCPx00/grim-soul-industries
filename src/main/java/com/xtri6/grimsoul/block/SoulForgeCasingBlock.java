package com.xtri6.grimsoul.block;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class SoulForgeCasingBlock extends Block {
   public static final BooleanProperty FORMED = BooleanProperty.create("formed");
   public static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);

   public SoulForgeCasingBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FORMED, false)).setValue(PART, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FORMED, PART});
   }

   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getValue(FORMED) ? 7 : 0;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!player.isShiftKeyDown() && (Boolean)state.getValue(FORMED)) {
         BlockPos forge = findFormedForge(level, pos);
         if (forge == null) {
            return InteractionResult.PASS;
         } else {
            if (!level.isClientSide && level.getBlockEntity(forge) instanceof SoulForgeBlockEntity be) {
               be.claimFor(player);
               player.openMenu(be, forge);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      if (!oldState.is(this)) {
         notifyForges(level, pos);
      }
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      super.onRemove(state, level, pos, newState, movedByPiston);
      if (!newState.is(this)) {
         notifyForges(level, pos);
      }
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
      // A casing changing its own look (joined / not joined) can't break the cube.
      if (neighbor != this) {
         notifyForges(level, pos);
      }
   }

   /** Tells every Soul Forge whose cube includes this spot to check itself again. */
   private static void notifyForges(Level level, BlockPos casing) {
      if (level.isClientSide) {
         return;
      }

      for (BlockPos candidate : BlockPos.betweenClosed(casing.offset(-1, -2, -1), casing.offset(1, 0, 1))) {
         if (level.isLoaded(candidate)
            && level.getBlockState(candidate).is(Registration.SOUL_FORGE.get())
            && level.getBlockEntity(candidate) instanceof SoulForgeBlockEntity forge) {
            forge.markStructureDirty();
         }
      }
   }

   public static BlockPos findFormedForge(Level level, BlockPos casing) {
      for (int dy = 0; dy <= 2; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               BlockPos candidate = casing.offset(-dx, -dy, -dz);
               if (level.getBlockState(candidate).is((Block)Registration.SOUL_FORGE.get())
                  && level.getBlockEntity(candidate) instanceof SoulForgeBlockEntity be
                  && be.isFormed()) {
                  return candidate;
               }
            }
         }
      }

      return null;
   }

   public float getExplosionResistance() {
      return BlockTuning.blastResistance(this);
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      float vanilla = super.getDestroyProgress(state, player, level, pos);
      float hardness = BlockTuning.hardness(this);
      return hardness <= 0.0F ? vanilla * 1000.0F : vanilla * (3.5F / hardness);
   }
}
