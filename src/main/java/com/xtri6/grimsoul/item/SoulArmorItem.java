package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Registration;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** Soul Steel armor. The full set shrugs off Wither and Darkness. */
public class SoulArmorItem extends ArmorItem {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public SoulArmorItem(Type type, Properties properties) {
      super(Registration.SOUL_ARMOR_MATERIAL, type, properties.durability(type.getDurability(42)));
   }

   public static boolean hasFullSet(LivingEntity entity) {
      for (EquipmentSlot slot : SLOTS) {
         if (!(entity.getItemBySlot(slot).getItem() instanceof SoulArmorItem)) {
            return false;
         }
      }

      return true;
   }

   public static void onEffect(MobEffectEvent.Applicable event) {
      if (event.getEffectInstance() != null
         && (event.getEffectInstance().is(MobEffects.WITHER) || event.getEffectInstance().is(MobEffects.DARKNESS))
         && hasFullSet(event.getEntity())) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.grimsoul.soul_armor").withStyle(ChatFormatting.DARK_PURPLE));
   }
}
