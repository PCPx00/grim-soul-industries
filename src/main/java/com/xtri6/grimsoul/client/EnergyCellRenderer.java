package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xtri6.grimsoul.block.EnergyCellBlock;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.blockentity.EnergyCellBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class EnergyCellRenderer implements BlockEntityRenderer<EnergyCellBlockEntity> {
   public EnergyCellRenderer(Context context) {
   }

   public void render(EnergyCellBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      Level level = be.getLevel();
      if (level != null) {
         float t = AnimClock.time(partialTick);
         int fill = (Integer)be.getBlockState().getValue(EnergyCellBlock.LEVEL);
         VertexConsumer glow = Fx.glow(buffers);
         if ((Boolean)be.getBlockState().getValue(MachineBlock.ACTIVE)) {
            long seed = (long)t;
            Fx.arc(glow, poseStack.last(), 0.28125F, 1.0125F, 0.5F, 0.71875F, 1.0125F, 0.5F, seed, 1.0F, 0.85F, 0.3F, 0.8F);
            Fx.arc(glow, poseStack.last(), 0.28125F, 1.0125F, 0.5F, 0.71875F, 1.0125F, 0.5F, seed * 31L + 7L, 0.6F, 0.8F, 1.0F, 0.5F);
         }

         if (fill > 0) {
            float pulse = 0.6F + 0.4F * (float)Math.sin((double)(t * 0.1F));
            float y = 0.09375F + (float)fill * 0.71875F / 8.0F;
            Fx.ring(glow, poseStack.last(), 0.5F, y, 0.5F, 0.47F, 0.02F, 4, (float) (Math.PI / 4), 1.0F, 0.85F, 0.3F, 0.4F * pulse, false);
         }
      }
   }

   public AABB getRenderBoundingBox(EnergyCellBlockEntity be) {
      return new AABB(be.getBlockPos()).expandTowards(0.0, 0.5, 0.0);
   }
}
