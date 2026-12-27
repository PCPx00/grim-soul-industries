package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class SoulForgeRenderer implements BlockEntityRenderer<SoulForgeBlockEntity> {
   private static final ItemStack SKULL = new ItemStack(Items.SKELETON_SKULL);
   private static final ItemStack TOTEM = new ItemStack(Items.TOTEM_OF_UNDYING);
   private static final ItemStack CHAIN = new ItemStack(Items.CHAIN);
   private static final double CORE_Y = 1.5;
   private final ItemRenderer items;

   public SoulForgeRenderer(Context context) {
      this.items = context.getItemRenderer();
   }

   public void render(SoulForgeBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      Level level = be.getLevel();
      if (level != null && be.isFormed()) {
         float t = AnimClock.time(partialTick);
         float speed = be.isForging() ? 2.5F : 1.0F;
         int bright = 15728880;
         poseStack.pushPose();
         poseStack.translate(0.5, 1.5 + 0.08 * Math.sin((double)(t * 0.07F * speed)), 0.5);
         poseStack.mulPose(Axis.YP.rotationDegrees(t * 2.0F * speed));
         poseStack.scale(1.2F, 1.2F, 1.2F);
         this.items.renderStatic(SKULL, ItemDisplayContext.FIXED, bright, packedOverlay, poseStack, buffers, level, 0);
         poseStack.popPose();

         for (int k = 0; k < 2; k++) {
            float angle = t * 0.05F * speed + (float)k * (float) Math.PI;
            this.orbit(poseStack, buffers, level, TOTEM, angle, 0.95, 0.5F, bright, packedOverlay, t, k, 0.06F);
         }

         for (int k = 0; k < 2; k++) {
            float angle = -t * 0.035F * speed + (float)k * (float) Math.PI + 0.5F;
            this.orbit(poseStack, buffers, level, CHAIN, angle, 0.7, 0.5F, bright, packedOverlay, t, k, -0.1F);
         }
      }
   }

   private void orbit(
      PoseStack poseStack,
      MultiBufferSource buffers,
      Level level,
      ItemStack stack,
      float angle,
      double radius,
      float scale,
      int bright,
      int overlay,
      float t,
      int k,
      float tilt
   ) {
      double x = 0.5 + radius * Math.cos((double)angle);
      double z = 0.5 + radius * Math.sin((double)angle);
      double y = 1.3 + 0.05 * Math.sin((double)(t * 0.1F + (float)k * 2.0F));
      poseStack.pushPose();
      poseStack.translate(x, y, z);
      poseStack.mulPose(Axis.YP.rotationDegrees(-angle * (float) (180.0 / Math.PI) + 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(tilt * (float) (180.0 / Math.PI) + t * 3.0F));
      poseStack.scale(scale, scale, scale);
      this.items.renderStatic(stack, ItemDisplayContext.FIXED, bright, overlay, poseStack, buffers, level, k);
      poseStack.popPose();
   }

   public AABB getRenderBoundingBox(SoulForgeBlockEntity be) {
      return new AABB(be.getBlockPos()).expandTowards(0.0, 2.0, 0.0);
   }
}
