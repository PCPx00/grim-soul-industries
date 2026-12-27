package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.link.MachineLink;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Click a Reaper Block, then Spawners and Fans: they all work in the Reaper's area from then on. */
public class SoulTetherItem extends Item {
   public SoulTetherItem(Properties properties) {
      super(properties);
   }

   public static boolean isMachine(Level level, BlockPos pos) {
      BlockEntity be = level.getBlockEntity(pos);
      return be instanceof ReaperBlockEntity || be instanceof MachineLink.Holder;
   }

   public InteractionResult useOnMachine(Level level, Player player, ItemStack stack, BlockPos pos) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      BlockEntity be = level.getBlockEntity(pos);
      if (be instanceof ReaperBlockEntity) {
         stack.set(Registration.TETHER_TARGET.get(), GlobalPos.of(level.dimension(), pos));
         done(level, player, pos, Component.translatable("message.grimsoul.tether.picked"));
      } else if (be instanceof MachineLink.Holder machine) {
         GlobalPos target = stack.get(Registration.TETHER_TARGET.get());
         if (player.isShiftKeyDown()) {
            machine.link().set(null);
            machine.linkChanged();
            done(level, player, pos, Component.translatable("message.grimsoul.tether.unlinked"));
         } else if (target == null) {
            fail(player, Component.translatable("message.grimsoul.tether.no_reaper"));
         } else if (!target.dimension().equals(level.dimension()) || !pos.closerThan(target.pos(), MachineLink.MAX_DISTANCE + 0.5)) {
            fail(player, Component.translatable("message.grimsoul.tether.too_far", MachineLink.MAX_DISTANCE));
         } else if (!(level.getBlockEntity(target.pos()) instanceof ReaperBlockEntity)) {
            fail(player, Component.translatable("message.grimsoul.tether.gone"));
         } else {
            machine.link().set(target.pos());
            machine.linkChanged();
            done(level, player, pos, Component.translatable("message.grimsoul.tether.linked"));
         }
      }

      return InteractionResult.SUCCESS;
   }

   private static void done(Level level, Player player, BlockPos pos, Component message) {
      level.playSound(null, pos, ModSounds.SOUL_BIND.get(), SoundSource.BLOCKS, 0.7F, 1.3F);
      player.displayClientMessage(message, true);
   }

   private static void fail(Player player, Component message) {
      player.displayClientMessage(message.copy().withStyle(ChatFormatting.RED), true);
   }

   @Override
   public boolean isFoil(ItemStack stack) {
      return stack.has(Registration.TETHER_TARGET.get());
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.grimsoul.soul_tether").withStyle(ChatFormatting.GRAY));
      GlobalPos target = stack.get(Registration.TETHER_TARGET.get());
      if (target != null) {
         tooltip.add(Component.translatable("tooltip.grimsoul.soul_tether.holds", target.pos().toShortString()).withStyle(ChatFormatting.AQUA));
      }
   }
}
