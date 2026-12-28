package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xtri6.grimsoul.client.model.ModelIds;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public class SoulWitherRenderer extends MobRenderer<WitherBoss, SoulWitherRenderer.Model> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/entity/soul_wither.png");
   private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/entity/soul_wither_glow.png");
   private static final ResourceLocation SHIELD = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_armor.png");

   public SoulWitherRenderer(EntityRendererProvider.Context context) {
      super(context, new Model(context.bakeLayer(ModelIds.SOUL_WITHER)), 1.2F);
      this.addLayer(new GlowLayer<>(this, GLOW, (mob, partialTick, age) -> 0.72F + 0.28F * Mth.sin(age * 0.13F)));
      Model shield = new Model(context.bakeLayer(ModelIds.SOUL_WITHER));
      this.addLayer(new EnergySwirlLayer<>(this) {
         @Override
         protected float xOffset(float age) {
            return Mth.cos(age * 0.02F) * 3.0F;
         }

         @Override
         protected ResourceLocation getTextureLocation() {
            return SHIELD;
         }

         @Override
         protected EntityModel<WitherBoss> model() {
            return shield;
         }
      });
   }

   @Override
   protected int getBlockLightLevel(WitherBoss mob, BlockPos pos) {
      return 12;
   }

   @Override
   public ResourceLocation getTextureLocation(WitherBoss mob) {
      return TEXTURE;
   }

   @Override
   protected void scale(WitherBoss mob, PoseStack poses, float partialTick) {
      poses.scale(2.0F, 2.0F, 2.0F);
   }

   /** The Wither's own movement, plus jaws that chatter, ribs that breathe and a tail that whips. */
   public static class Model extends WitherBossModel<WitherBoss> {
      private final ModelPart jaw;
      private final ModelPart rightJaw;
      private final ModelPart leftJaw;
      private final ModelPart core;
      private final ModelPart shroud;
      private final ModelPart tailMid;
      private final ModelPart tailBlade;
      private final ModelPart[] rightRibs = new ModelPart[3];
      private final ModelPart[] leftRibs = new ModelPart[3];

      public Model(ModelPart root) {
         super(root);
         ModelPart ribcage = root.getChild("ribcage");
         this.jaw = root.getChild("center_head").getChild("jaw");
         this.rightJaw = root.getChild("right_head").getChild("jaw_r");
         this.leftJaw = root.getChild("left_head").getChild("jaw_l");
         this.core = ribcage.getChild("soul_core");
         this.shroud = root.getChild("shroud");
         this.tailMid = root.getChild("tail").getChild("tail_mid");
         this.tailBlade = this.tailMid.getChild("tail_blade");

         for (int i = 0; i < 3; i++) {
            this.rightRibs[i] = ribcage.getChild("rib_r" + i);
            this.leftRibs[i] = ribcage.getChild("rib_l" + i);
         }
      }

      @Override
      public void setupAnim(WitherBoss mob, float swing, float swingAmount, float age, float yaw, float pitch) {
         super.setupAnim(mob, swing, swingAmount, age, yaw, pitch);
         open(this.jaw, gape(age, 0.0F, mob.getTarget() != null || mob.getAlternativeTarget(0) > 0));
         open(this.rightJaw, gape(age, 2.1F, mob.getAlternativeTarget(1) > 0));
         open(this.leftJaw, gape(age, 4.2F, mob.getAlternativeTarget(2) > 0));
         float breath = Mth.sin(age * 0.1F);

         for (int i = 0; i < 3; i++) {
            this.rightRibs[i].yRot = this.rightRibs[i].getInitialPose().yRot + 0.09F * breath;
            this.leftRibs[i].yRot = this.leftRibs[i].getInitialPose().yRot - 0.09F * breath;
         }

         this.core.xScale = this.core.yScale = this.core.zScale = 1.0F + 0.14F * Mth.sin(age * 0.26F);
         this.core.yRot = age * 0.08F;
         this.shroud.xRot = this.shroud.getInitialPose().xRot + 0.1F * Mth.sin(age * 0.08F);
         this.tailMid.xRot = this.tailMid.getInitialPose().xRot + 0.2F * Mth.sin(age * 0.1F - 0.8F);
         this.tailMid.zRot = 0.14F * Mth.sin(age * 0.07F);
         this.tailBlade.xRot = this.tailBlade.getInitialPose().xRot + 0.28F * Mth.sin(age * 0.1F - 1.6F);
      }

      private static float gape(float age, float offset, boolean angry) {
         float idle = 0.08F + 0.06F * Mth.sin(age * 0.09F + offset);
         return angry ? 0.3F + 0.14F * Mth.sin(age * 0.45F + offset) : idle;
      }

      private static void open(ModelPart jaw, float amount) {
         jaw.xRot = jaw.getInitialPose().xRot + amount;
      }
   }
}
