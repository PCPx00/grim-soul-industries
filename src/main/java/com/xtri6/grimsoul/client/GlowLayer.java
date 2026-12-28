package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Draws a mob's glowing parts at full brightness, stronger and weaker over time. */
public class GlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   private final RenderType type;
   private final Strength<T> strength;

   public GlowLayer(RenderLayerParent<T, M> parent, ResourceLocation texture, Strength<T> strength) {
      super(parent);
      this.type = RenderType.eyes(texture);
      this.strength = strength;
   }

   @Override
   public void render(PoseStack poses, MultiBufferSource buffers, int light, T mob, float swing, float swingAmount, float partialTick, float age, float yaw, float pitch) {
      if (!mob.isInvisible()) {
         int color = gray(this.strength.at(mob, partialTick, age));
         this.getParentModel().renderToBuffer(poses, buffers.getBuffer(this.type), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
      }
   }

   /** A glow color for {@link RenderType#eyes}: 0 is off, 1 is the texture as painted. */
   public static int gray(float strength) {
      float value = Mth.clamp(strength, 0.0F, 1.0F);
      return FastColor.ARGB32.colorFromFloat(1.0F, value, value, value);
   }

   @FunctionalInterface
   public interface Strength<T> {
      float at(T mob, float partialTick, float age);
   }
}
