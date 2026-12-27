package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.blockentity.XpTankBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

public class XpTankRenderer implements BlockEntityRenderer<XpTankBlockEntity> {
   private static final ResourceLocation LIQUID = ResourceLocation.fromNamespaceAndPath("grimsoul", "block/xp_tank_liquid");
   private static final float MIN = 0.1875F;
   private static final float MAX = 0.8125F;
   private static final float BOTTOM = 0.125F;
   private static final float TOP = 0.875F;

   public XpTankRenderer(Context context) {
   }

   public void render(XpTankBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      if (be.getLevel() != null && (Boolean)be.getBlockState().getValue(MachineBlock.ACTIVE)) {
         float t = AnimClock.time(partialTick);
         VertexConsumer glow = Fx.glow(buffers);

         for (int i = 0; i < 6; i++) {
            double a = (double)t * 0.06 + (double)i * Math.PI / 3.0;
            float x = 0.5F + (float)Math.cos(a) * 0.62F;
            float z = 0.5F + (float)Math.sin(a) * 0.62F;
            float y = 0.3F + (t * 0.01F + (float)i * 0.17F) % 1.0F * 0.6F;
            float s = 0.025F + 0.01F * (float)Math.sin((double)t * 0.3 + (double)i);
            Fx.box(glow, poseStack.last(), x - s, y - s, z - s, x + s, y + s, z + s, 0.5F, 1.0F, 0.3F, 0.8F);
         }
      }

      if (be.isShowingArea()) {
         BlockPos pos = be.getBlockPos();
         AABB area = be.getMagnetArea().move((double)(-pos.getX()), (double)(-pos.getY()), (double)(-pos.getZ())).deflate(0.01);
         LevelRenderer.renderLineBox(poseStack, buffers.getBuffer(RenderType.lines()), area, 0.4F, 1.0F, 0.55F, 1.0F);
      }

      float fill = be.getFillFraction();
      if (!(fill <= 0.0F)) {
         float height = 0.125F + 0.75F * Math.max(fill, 0.04F);
         TextureAtlasSprite sprite = (TextureAtlasSprite)Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LIQUID);
         VertexConsumer consumer = buffers.getBuffer(Sheets.solidBlockSheet());
         Pose pose = poseStack.last();
         int light = 15728880;
         float u0 = sprite.getU0();
         float u1 = sprite.getU1();
         float v0 = sprite.getV0();
         float v1 = sprite.getV1();
         float vTop = v0 + (v1 - v0) * (1.0F - (height - 0.125F) / 0.75F);
         quad(consumer, pose, 0.1875F, 0.125F, 0.1875F, 0.8125F, height, 0.1875F, u0, vTop, u1, v1, light, 0.0F, 0.0F, -1.0F);
         quad(consumer, pose, 0.8125F, 0.125F, 0.8125F, 0.1875F, height, 0.8125F, u0, vTop, u1, v1, light, 0.0F, 0.0F, 1.0F);
         quad(consumer, pose, 0.1875F, 0.125F, 0.8125F, 0.1875F, height, 0.1875F, u0, vTop, u1, v1, light, -1.0F, 0.0F, 0.0F);
         quad(consumer, pose, 0.8125F, 0.125F, 0.1875F, 0.8125F, height, 0.8125F, u0, vTop, u1, v1, light, 1.0F, 0.0F, 0.0F);
         top(consumer, pose, height, u0, v0, u1, v1, light);
      }
   }

   public boolean shouldRenderOffScreen(XpTankBlockEntity be) {
      return be.isShowingArea();
   }

   public AABB getRenderBoundingBox(XpTankBlockEntity be) {
      return be.isShowingArea() ? AABB.INFINITE : new AABB(be.getBlockPos()).inflate(0.5);
   }

   private static void quad(
      VertexConsumer c,
      Pose pose,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float u0,
      float v0,
      float u1,
      float v1,
      int light,
      float nx,
      float ny,
      float nz
   ) {
      vertex(c, pose, x1, y1, z1, u0, v1, light, nx, ny, nz);
      vertex(c, pose, x2, y1, z2, u1, v1, light, nx, ny, nz);
      vertex(c, pose, x2, y2, z2, u1, v0, light, nx, ny, nz);
      vertex(c, pose, x1, y2, z1, u0, v0, light, nx, ny, nz);
      vertex(c, pose, x1, y2, z1, u0, v0, light, nx, ny, nz);
      vertex(c, pose, x2, y2, z2, u1, v0, light, nx, ny, nz);
      vertex(c, pose, x2, y1, z2, u1, v1, light, nx, ny, nz);
      vertex(c, pose, x1, y1, z1, u0, v1, light, nx, ny, nz);
   }

   private static void top(VertexConsumer c, Pose pose, float y, float u0, float v0, float u1, float v1, int light) {
      vertex(c, pose, 0.1875F, y, 0.1875F, u0, v0, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.1875F, y, 0.8125F, u0, v1, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.8125F, y, 0.8125F, u1, v1, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.8125F, y, 0.1875F, u1, v0, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.8125F, y, 0.1875F, u1, v0, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.8125F, y, 0.8125F, u1, v1, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.1875F, y, 0.8125F, u0, v1, light, 0.0F, 1.0F, 0.0F);
      vertex(c, pose, 0.1875F, y, 0.1875F, u0, v0, light, 0.0F, 1.0F, 0.0F);
   }

   private static void vertex(VertexConsumer c, Pose pose, float x, float y, float z, float u, float v, int light, float nx, float ny, float nz) {
      c.addVertex(pose, x, y, z).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
   }
}
