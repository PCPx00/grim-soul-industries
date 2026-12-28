package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.client.model.ModelIds;
import net.minecraft.client.model.WardenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.warden.Warden;

public class SoulWardenRenderer extends MobRenderer<Warden, SoulWardenRenderer.Model> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/entity/soul_warden.png");
   private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/entity/soul_warden_glow.png");

   public SoulWardenRenderer(EntityRendererProvider.Context context) {
      super(context, new Model(context.bakeLayer(ModelIds.SOUL_WARDEN)), 1.1F);
      // The glow jumps with every heartbeat, and the heart beats faster the angrier it gets.
      this.addLayer(
         new GlowLayer<>(
            this, GLOW, (mob, partialTick, age) -> 0.5F + 0.12F * Mth.sin(age * 0.05F) + 0.4F * Math.max(mob.getHeartAnimation(partialTick), mob.getTendrilAnimation(partialTick))
         )
      );
   }

   @Override
   public ResourceLocation getTextureLocation(Warden mob) {
      return TEXTURE;
   }

   /** The Warden's own movement, plus a jaw that drops for roars and attacks and claws that flex. */
   public static class Model extends WardenModel<Warden> {
      private final ModelPart jaw;
      private final ModelPart[] claws = new ModelPart[6];

      public Model(ModelPart root) {
         super(root);
         this.jaw = this.head.getChild("jaw");

         for (int i = 0; i < 3; i++) {
            this.claws[i] = this.rightArm.getChild("claw_r" + i);
            this.claws[i + 3] = this.leftArm.getChild("claw_l" + i);
         }
      }

      @Override
      public void setupAnim(Warden mob, float swing, float swingAmount, float age, float yaw, float pitch) {
         super.setupAnim(mob, swing, swingAmount, age, yaw, pitch);
         boolean screaming = mob.roarAnimationState.isStarted() || mob.sonicBoomAnimationState.isStarted();
         boolean attacking = mob.attackAnimationState.isStarted() && mob.attackAnimationState.getAccumulatedTime() < 700L;
         this.jaw.xRot += screaming ? 0.6F + 0.05F * Mth.sin(age * 1.9F) : (attacking ? 0.4F : 0.08F + 0.07F * Mth.sin(age * 0.08F));

         for (int i = 0; i < this.claws.length; i++) {
            this.claws[i].xRot += 0.14F * Mth.sin(age * 0.12F + i * 0.9F);
         }
      }
   }
}
