package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xtri6.grimsoul.item.SoulArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The burning parts of the Soul Steel armor, at full brightness and slowly pulsing. */
public class SoulArmorGlowLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public SoulArmorGlowLayer(RenderLayerParent<T, M> parent) {
      super(parent);
   }

   /** Adds the glow to players, armor stands and every other mob that is built like a player. */
   public static void addTo(EntityRenderersEvent.AddLayers event) {
      for (PlayerSkin.Model skin : event.getSkins()) {
         addTo(event.getSkin(skin));
      }

      for (EntityType<?> type : event.getEntityTypes()) {
         addTo(event.getRenderer(type));
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void addTo(Object renderer) {
      if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
         living.addLayer(new SoulArmorGlowLayer(living));
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   @Override
   public void render(PoseStack poses, MultiBufferSource buffers, int light, T mob, float swing, float swingAmount, float partialTick, float age, float yaw, float pitch) {
      for (EquipmentSlot slot : SLOTS) {
         ItemStack stack = mob.getItemBySlot(slot);
         if (stack.getItem() instanceof SoulArmorItem armor && armor.getEquipmentSlot() == slot) {
            SoulArmorModel model = SoulArmorModel.get(slot);
            ((HumanoidModel)this.getParentModel()).copyPropertiesTo(model);
            model.setAllVisible(true);
            model.hang(this.getParentModel(), mob);
            // The same slow double beat as the Awakened Soul Scythe.
            float time = age * 0.13F;
            float beat = (float)Math.pow(Math.max(0.0F, Mth.sin(time)), 6.0) + 0.5F * (float)Math.pow(Math.max(0.0F, Mth.sin(time - 0.9F)), 8.0);
            int color = GlowLayer.gray(0.74F + 0.26F * Math.min(1.0F, beat));
            model.renderToBuffer(poses, buffers.getBuffer(ArmorGlow.of(armor.glowTexture())), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
         }
      }
   }
}
