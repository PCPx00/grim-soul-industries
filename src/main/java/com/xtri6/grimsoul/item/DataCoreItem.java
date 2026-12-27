package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.neoforge.common.Tags.EntityTypes;

public class DataCoreItem extends Item {
   public static final int MAX_TIER = 4;
   private static final String[] TIER_NAMES = new String[]{"hollow", "whispering", "restless", "wraithbound", "soulforged"};
   private static final ChatFormatting[] TIER_COLORS = new ChatFormatting[]{
      ChatFormatting.GRAY, ChatFormatting.AQUA, ChatFormatting.DARK_PURPLE, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD
   };

   public DataCoreItem(Properties properties) {
      super(properties.stacksTo(1));
   }

   public static Optional<EntityType<?>> getMob(ItemStack stack) {
      ResourceLocation id = (ResourceLocation)stack.get((DataComponentType)Registration.DATA_CORE_MOB.get());
      return id == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(id);
   }

   public static boolean isBoundTo(ItemStack stack, EntityType<?> type) {
      return stack.getItem() instanceof DataCoreItem && getMob(stack).map(t -> t == type).orElse(false);
   }

   public static int getData(ItemStack stack) {
      return (Integer)stack.getOrDefault((DataComponentType)Registration.DATA_CORE_DATA.get(), 0);
   }

   public static boolean addData(ItemStack stack, int amount) {
      if (amount <= 0) {
         return false;
      } else {
         int before = getTier(stack);
         int max = threshold(4);
         stack.set((DataComponentType)Registration.DATA_CORE_DATA.get(), Math.min(max, getData(stack) + amount));
         return getTier(stack) > before;
      }
   }

   public static int threshold(int tier) {
      if (tier <= 0) {
         return 0;
      } else {
         List<? extends Integer> list = (List<? extends Integer>)Config.CORE_TIER_DATA.get();
         int index = Math.min(tier, list.size()) - 1;
         return index < 0 ? 0 : list.get(index);
      }
   }

   public static int getTier(ItemStack stack) {
      int data = getData(stack);
      int tier = 0;

      while (tier < 4 && data >= threshold(tier + 1)) {
         tier++;
      }

      return tier;
   }

   public static int chance(int tier) {
      return forTier(Config.CORE_TIER_CHANCE.get(), tier, 100);
   }

   /** Extra Looting levels the chamber gives a core of this tier. */
   public static int lootingBonus(int tier) {
      return forTier(Config.CORE_TIER_LOOTING.get(), tier, 0);
   }

   /** Chance in percent that a chamber run with a core of this tier drops everything twice. */
   public static int doubleDropChance(int tier) {
      return forTier(Config.CORE_TIER_DOUBLE.get(), tier, 0);
   }

   private static int forTier(List<? extends Integer> list, int tier, int fallback) {
      return list.isEmpty() ? fallback : list.get(Math.max(0, Math.min(tier, list.size() - 1)));
   }

   public static Component tierName(int tier) {
      int t = Math.max(0, Math.min(4, tier));
      return Component.translatable("tier.grimsoul." + TIER_NAMES[t]).withStyle(TIER_COLORS[t]);
   }

   public static boolean isBoss(EntityType<?> type) {
      return type == EntityType.ENDER_DRAGON || type == EntityType.WITHER || type.is(EntityTypes.BOSSES);
   }

   public static boolean canBind(EntityType<?> type) {
      if (type.is(Registration.SIMULATION_BLACKLIST)) {
         return false;
      } else {
         return type != EntityType.ENDER_DRAGON && type != EntityType.WITHER ? (Boolean)Config.CORE_ALLOW_BOSSES.get() || !type.is(EntityTypes.BOSSES) : true;
      }
   }

   public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
      if (getMob(stack).isPresent()) {
         return InteractionResult.PASS;
      } else if (target instanceof Mob && target.isAlive() && canBind(target.getType())) {
         if (!player.level().isClientSide) {
            ItemStack bound = stack.copy();
            bound.set((DataComponentType)Registration.DATA_CORE_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()));
            bound.set((DataComponentType)Registration.DATA_CORE_DATA.get(), 0);
            player.setItemInHand(hand, bound);
            player.level().playSound(null, target.blockPosition(), ModSounds.SOUL_BIND.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
            player.displayClientMessage(Component.translatable("message.grimsoul.data_core.bound", new Object[]{target.getType().getDescription()}), true);
         }

         return InteractionResult.sidedSuccess(player.level().isClientSide);
      } else {
         if (!player.level().isClientSide) {
            player.displayClientMessage(Component.translatable("message.grimsoul.data_core.cannot_bind").withStyle(ChatFormatting.RED), true);
         }

         return InteractionResult.FAIL;
      }
   }

   public boolean isFoil(ItemStack stack) {
      return getTier(stack) >= 4;
   }

   public Component getName(ItemStack stack) {
      Optional<EntityType<?>> mob = getMob(stack);
      return mob.<Component>map(type -> Component.translatable("item.grimsoul.data_core.bound", new Object[]{type.getDescription()}))
         .orElseGet(() -> super.getName(stack));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Optional<EntityType<?>> mob = getMob(stack);
      if (mob.isEmpty()) {
         tooltip.add(Component.translatable("tooltip.grimsoul.data_core.unbound").withStyle(ChatFormatting.GRAY));
      } else {
         int tier = getTier(stack);
         int data = getData(stack);
         tooltip.add(Component.translatable("tooltip.grimsoul.data_core.tier", new Object[]{tierName(tier)}));
         if (tier < 4) {
            tooltip.add(
               Component.translatable("tooltip.grimsoul.data_core.data", new Object[]{data, threshold(tier + 1), tierName(tier + 1)})
                  .withStyle(ChatFormatting.GRAY)
            );
         }

         tooltip.add(Component.translatable("tooltip.grimsoul.data_core.chance", new Object[]{chance(tier)}).withStyle(ChatFormatting.DARK_PURPLE));
         if (lootingBonus(tier) > 0) {
            tooltip.add(Component.translatable("tooltip.grimsoul.data_core.looting", lootingBonus(tier)).withStyle(ChatFormatting.DARK_PURPLE));
         }

         if (doubleDropChance(tier) > 0) {
            tooltip.add(Component.translatable("tooltip.grimsoul.data_core.double", doubleDropChance(tier)).withStyle(ChatFormatting.DARK_PURPLE));
         }

         tooltip.add(Component.translatable("tooltip.grimsoul.data_core.how").withStyle(ChatFormatting.DARK_GRAY));
      }
   }
}
