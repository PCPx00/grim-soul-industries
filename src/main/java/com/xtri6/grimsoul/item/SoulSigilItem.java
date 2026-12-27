package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.block.SoulForgeCasingBlock;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.ritual.SoulBoss;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Used on a finished Soul Forge to start a boss ritual. */
public class SoulSigilItem extends Item {
   private final Supplier<SoulBoss> boss;

   public SoulSigilItem(Supplier<SoulBoss> boss, Properties properties) {
      super(properties);
      this.boss = boss;
   }

   /** Runs before the forge opens its screen, so the sigil wins. */
   @Override
   public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
      Level level = context.getLevel();
      Player player = context.getPlayer();
      BlockPos pos = context.getClickedPos();
      if (player == null) {
         return InteractionResult.PASS;
      }

      BlockPos forgePos = level.getBlockEntity(pos) instanceof SoulForgeBlockEntity ? pos : SoulForgeCasingBlock.findFormedForge(level, pos);
      if (forgePos == null || !(level.getBlockEntity(forgePos) instanceof SoulForgeBlockEntity forge)) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         Component problem = forge.startRitual(this.boss.get());
         if (problem == null) {
            stack.consume(1, player);
         } else {
            player.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   @Override
   public boolean isFoil(ItemStack stack) {
      return true;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.grimsoul.sigil", Component.translatable("entity.grimsoul.soul_" + this.boss.get().id())).withStyle(ChatFormatting.GRAY));
      tooltip.add(
         Component.translatable("tooltip.grimsoul.sigil.cost", SoulForgeBlockEntity.ritualEssence(), SoulForgeBlockEntity.ritualEnergy())
            .withStyle(ChatFormatting.DARK_PURPLE)
      );
   }
}
