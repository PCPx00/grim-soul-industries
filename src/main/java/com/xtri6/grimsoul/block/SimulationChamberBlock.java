package com.xtri6.grimsoul.block;

import com.mojang.serialization.MapCodec;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class SimulationChamberBlock extends MachineBlock {
   public static final MapCodec<SimulationChamberBlock> CODEC = simpleCodec(SimulationChamberBlock::new);

   public SimulationChamberBlock(Properties properties) {
      super(properties);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SimulationChamberBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide
         ? null
         : createTickerHelper(type, (BlockEntityType)Registration.SIMULATION_CHAMBER_ENTITY.get(), SimulationChamberBlockEntity::serverTick);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof SimulationChamberBlockEntity chamber) {
         chamber.claimFor(player);
         player.openMenu(chamber, pos);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (placer instanceof Player player && level.getBlockEntity(pos) instanceof SimulationChamberBlockEntity chamber) {
         chamber.claimFor(player);
      }
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(ACTIVE)) {
         if (random.nextInt(2) == 0) {
            level.addParticle(
               ParticleTypes.PORTAL,
               (double)pos.getX() + random.nextDouble(),
               (double)pos.getY() + 1.0,
               (double)pos.getZ() + random.nextDouble(),
               0.0,
               -0.3,
               0.0
            );
         }

         if (random.nextInt(5) == 0) {
            level.addParticle(
               ParticleTypes.ENCHANT,
               (double)pos.getX() + 0.5,
               (double)pos.getY() + 1.2,
               (double)pos.getZ() + 0.5,
               random.nextGaussian() * 0.3,
               -0.5,
               random.nextGaussian() * 0.3
            );
         }
      }
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SimulationChamberBlockEntity chamber) {
         chamber.dropContents(level, pos);
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }
}
