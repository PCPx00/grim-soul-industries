package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Registration;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** Soul Steel armor. The full set shrugs off Wither and Darkness. */
public class SoulArmorItem extends ArmorItem {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private final ResourceLocation texture;
   private final ResourceLocation glowTexture;

   public SoulArmorItem(Type type, Properties properties) {
      super(Registration.SOUL_ARMOR_MATERIAL, type, properties.durability(type.getDurability(42)));
      this.texture = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/models/armor/soul_" + type.getName() + ".png");
      this.glowTexture = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/models/armor/soul_" + type.getName() + "_glow.png");
   }

   /** Every piece has its own 3D model and texture. */
   @Override
   public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
      return this.texture;
   }

   public ResourceLocation glowTexture() {
      return this.glowTexture;
   }

   /** Smithing trims are drawn for the flat vanilla armor and do not fit the 3D pieces, so a trim from an older version is taken off. */
   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      if (!level.isClientSide && stack.has(DataComponents.TRIM)) {
         stack.remove(DataComponents.TRIM);
      }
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
