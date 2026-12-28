package com.xtri6.grimsoul.block;

import com.mojang.serialization.MapCodec;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class SoulForgeBlock extends MachineBlock {
   public static final MapCodec<SoulForgeBlock> CODEC = simpleCodec(SoulForgeBlock::new);
   public static final BooleanProperty FORMED = BooleanProperty.create("formed");

   public SoulForgeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FORMED, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FORMED});
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(FORMED)) {
         boolean forging = (Boolean)state.getValue(ACTIVE);
         if (random.nextInt(forging ? 2 : 5) == 0) {
            double x = (double)(pos.getX() - 1) + random.nextDouble() * 3.0;
            double z = (double)(pos.getZ() - 1) + random.nextDouble() * 3.0;
            double y = (double)pos.getY() + 1.0 + random.nextDouble() * 2.0;
            level.addParticle(forging ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL, x, y, z, 0.0, 0.03, 0.0);
         }

         if (random.nextInt(forging ? 30 : 110) == 0) {
            level.playLocalSound(pos, ModSounds.FORGE_HEARTBEAT.get(), SoundSource.BLOCKS, forging ? 0.9F : 0.5F, forging ? 1.2F : 0.9F, false);
         }
      }
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SoulForgeBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(
         type, Registration.SOUL_FORGE_ENTITY.get(), level.isClientSide ? SoulForgeBlockEntity::clientTick : SoulForgeBlockEntity::serverTick
      );
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof SoulForgeBlockEntity forge) {
         forge.claimFor(player);
         player.openMenu(forge, pos);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (placer instanceof Player player && level.getBlockEntity(pos) instanceof SoulForgeBlockEntity forge) {
         forge.claimFor(player);
      }
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
      if (level.getBlockEntity(pos) instanceof SoulForgeBlockEntity forge) {
         forge.markStructureDirty();
      }
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SoulForgeBlockEntity forge) {
         forge.dismantle(level, pos);
         forge.dropContents(level, pos);
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }
}
