package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Registration;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SettingsCardItem extends Item {
   public static final List<String> KEYS = List.of(
      "OffX",
      "OffY",
      "OffZ",
      "SizeX",
      "SizeY",
      "SizeZ",
      "Whitelist",
      "Void",
      "VoidWhenFull",
      "ShowArea",
      "AutoEject",
      "Magnet",
      "AutoArea",
      "Target",
      "Enabled",
      "Redstone",
      "Filter",
      "MobFilter",
      "MobFilterOnly"
   );
   private static final String BLOCK = "block";
   private static final String SETTINGS = "settings";

   public SettingsCardItem(Properties properties) {
      super(properties.stacksTo(1));
   }

   public InteractionResult useOnMachine(Level level, Player player, InteractionHand hand, ItemStack stack, BlockPos pos) {
      if (hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.SUCCESS;
      } else if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockEntity be = level.getBlockEntity(pos);
         BlockState state = level.getBlockState(pos);
         if (player.isShiftKeyDown()) {
            stack.remove((DataComponentType)Registration.SETTINGS_DATA.get());
            message(player, "message.grimsoul.settings.cleared");
            return InteractionResult.SUCCESS;
         } else if (be == null) {
            return InteractionResult.SUCCESS;
         } else {
            CompoundTag saved = (CompoundTag)stack.get((DataComponentType)Registration.SETTINGS_DATA.get());
            if (saved == null) {
               CompoundTag full = be.saveWithoutMetadata(level.registryAccess());
               CompoundTag settings = new CompoundTag();

               for (String key : KEYS) {
                  if (full.contains(key)) {
                     settings.put(key, full.get(key).copy());
                  }
               }

               if (settings.isEmpty()) {
                  message(player, "message.grimsoul.settings.none");
                  return InteractionResult.SUCCESS;
               } else {
                  CompoundTag card = new CompoundTag();
                  card.putString("block", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
                  card.put("settings", settings);
                  stack.set((DataComponentType)Registration.SETTINGS_DATA.get(), card);
                  message(player, "message.grimsoul.settings.copied");
                  return InteractionResult.SUCCESS;
               }
            } else {
               String kind = saved.getString("block");
               if (!kind.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) {
                  player.displayClientMessage(
                     Component.translatable("message.grimsoul.settings.wrong_machine", new Object[]{Component.translatable(blockKey(saved.getString("block")))}),
                     true
                  );
                  return InteractionResult.SUCCESS;
               } else {
                  CompoundTag current = be.saveWithoutMetadata(level.registryAccess());
                  CompoundTag settings = saved.getCompound("settings");

                  for (String keyx : settings.getAllKeys()) {
                     current.put(keyx, settings.get(keyx).copy());
                  }

                  be.loadWithComponents(current, level.registryAccess());
                  be.setChanged();
                  level.sendBlockUpdated(pos, state, state, 3);
                  message(player, "message.grimsoul.settings.pasted");
                  return InteractionResult.SUCCESS;
               }
            }
         }
      }
   }

   private static String blockKey(String id) {
      return "block." + id.replace(':', '.');
   }

   private static void message(Player player, String key) {
      player.displayClientMessage(Component.translatable(key), true);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.grimsoul.settings_card").withStyle(ChatFormatting.GRAY));
      CompoundTag saved = (CompoundTag)stack.get((DataComponentType)Registration.SETTINGS_DATA.get());
      if (saved != null) {
         tooltip.add(
            Component.translatable("tooltip.grimsoul.settings_card.holds", new Object[]{Component.translatable(blockKey(saved.getString("block")))})
               .withStyle(ChatFormatting.AQUA)
         );
      }
   }
}
