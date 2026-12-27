package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class SimulationChamberRenderer implements BlockEntityRenderer<SimulationChamberBlockEntity> {
   private final EntityRenderDispatcher entityRenderer;

   public SimulationChamberRenderer(Context context) {
      this.entityRenderer = context.getEntityRenderer();
   }

   public void render(SimulationChamberBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      Level level = be.getLevel();
      if (level != null) {
         Entity entity = be.getDisplayEntity(level);
         if (entity != null) {
            boolean active = (Boolean)be.getBlockState().getValue(MachineBlock.ACTIVE);
            float time = AnimClock.time(partialTick);
            float spin = time * (active ? 6.0F : 1.5F);
            float scale = 0.53125F;
            float size = Math.max(entity.getBbWidth(), entity.getBbHeight());
            if (size > 1.0F) {
               scale /= size;
            }

            poseStack.pushPose();
            poseStack.translate(0.5F, 0.45F + (active ? (float)Math.sin((double)(time * 0.1F)) * 0.05F : 0.0F), 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(spin));
            poseStack.translate(0.0F, -0.2F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-30.0F));
            poseStack.scale(scale, scale, scale);
            this.entityRenderer.render(entity, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, buffers, packedLight);
            poseStack.popPose();
         }

         if ((Boolean)be.getBlockState().getValue(MachineBlock.ACTIVE)) {
            float t = AnimClock.time(partialTick);
            VertexConsumer glow = Fx.glow(buffers);
            float y = 0.22F + (0.5F + 0.5F * (float)Math.sin((double)(t * 0.09F))) * 0.56F;
            float lo = 0.15625F;
            float hi = 0.84375F;
            Fx.quad(glow, poseStack.last(), lo, y, lo, hi, y, lo, hi, y, hi, lo, y, hi, 0.25F, 0.85F, 1.0F, 0.22F);
            Fx.ring(glow, poseStack.last(), 0.5F, y, 0.5F, 0.4F, 0.015F, 4, (float) (Math.PI / 4), 0.5F, 0.95F, 1.0F, 0.6F, false);
            Fx.box(glow, poseStack.last(), 0.47F, 0.78F, 0.47F, 0.53F, 1.0F, 0.53F, 0.4F, 0.9F, 1.0F, 0.35F);
         }
      }
   }

   public AABB getRenderBoundingBox(SimulationChamberBlockEntity be) {
      return new AABB(be.getBlockPos()).inflate(0.5);
   }
}
