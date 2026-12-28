package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class Fx {
   public static final ModelResourceLocation FAN_BLADES = part("fan_blades");
   public static final ModelResourceLocation REAPER_CRYSTAL = part("reaper_crystal");
   public static final ModelResourceLocation GENERATOR_RING = part("generator_ring");
   private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/misc/glow.png");

   private Fx() {
   }

   private static ModelResourceLocation part(String name) {
      return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("grimsoul", "block/part/" + name));
   }

   public static void registerModels(RegisterAdditional event) {
      event.register(FAN_BLADES);
      event.register(REAPER_CRYSTAL);
      event.register(GENERATOR_RING);
   }

   public static void part(PoseStack poseStack, MultiBufferSource buffers, ModelResourceLocation id, RenderType type, int light) {
      BakedModel model = Minecraft.getInstance().getModelManager().getModel(id);
      Minecraft.getInstance()
         .getBlockRenderer()
         .getModelRenderer()
         .renderModel(poseStack.last(), buffers.getBuffer(type), null, model, 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
   }

   public static VertexConsumer glow(MultiBufferSource buffers) {
      return new Fx.GlowConsumer(buffers.getBuffer(RenderType.entityTranslucentEmissive(WHITE)));
   }

   /** Light that only ever makes things brighter. Colors are premultiplied: black is invisible. */
   public static VertexConsumer additive(MultiBufferSource buffers) {
      return new Fx.GlowConsumer(buffers.getBuffer(RenderType.eyes(WHITE)));
   }

   /** A flat strip at z = 0 that shines in color at its first two corners and fades to nothing at the other two, seen from both sides. */
   public static void fade(VertexConsumer c, Pose pose, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, float r, float g, float b) {
      c.addVertex(pose, x0, y0, 0.0F).setColor(r, g, b, 1.0F);
      c.addVertex(pose, x1, y1, 0.0F).setColor(r, g, b, 1.0F);
      c.addVertex(pose, x2, y2, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      c.addVertex(pose, x3, y3, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      c.addVertex(pose, x3, y3, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      c.addVertex(pose, x2, y2, 0.0F).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      c.addVertex(pose, x1, y1, 0.0F).setColor(r, g, b, 1.0F);
      c.addVertex(pose, x0, y0, 0.0F).setColor(r, g, b, 1.0F);
   }

   public static int fullBright() {
      return 15728880;
   }

   public static void face(PoseStack poseStack, Direction facing) {
      poseStack.translate(0.5F, 0.5F, 0.5F);
      poseStack.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180.0F)));
      poseStack.translate(-0.5F, -0.5F, -0.5F);
   }

   public static void ring(
      VertexConsumer c,
      Pose pose,
      float cx,
      float y,
      float cz,
      float radius,
      float width,
      int segments,
      float phase,
      float r,
      float g,
      float b,
      float a,
      boolean dashed
   ) {
      for (int i = 0; i < segments; i++) {
         if (!dashed || i % 2 != 1) {
            float a0 = phase + (float)((double)i * Math.PI * 2.0 / (double)segments);
            float a1 = phase + (float)((double)(i + 1) * Math.PI * 2.0 / (double)segments);
            float ri = radius - width / 2.0F;
            float ro = radius + width / 2.0F;
            float x0i = cx + (float)Math.cos((double)a0) * ri;
            float z0i = cz + (float)Math.sin((double)a0) * ri;
            float x0o = cx + (float)Math.cos((double)a0) * ro;
            float z0o = cz + (float)Math.sin((double)a0) * ro;
            float x1i = cx + (float)Math.cos((double)a1) * ri;
            float z1i = cz + (float)Math.sin((double)a1) * ri;
            float x1o = cx + (float)Math.cos((double)a1) * ro;
            float z1o = cz + (float)Math.sin((double)a1) * ro;
            quad(c, pose, x0i, y, z0i, x0o, y, z0o, x1o, y, z1o, x1i, y, z1i, r, g, b, a);
         }
      }
   }

   public static void quad(
      VertexConsumer c,
      Pose pose,
      float x0,
      float y0,
      float z0,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float r,
      float g,
      float b,
      float a
   ) {
      c.addVertex(pose, x0, y0, z0).setColor(r, g, b, a);
      c.addVertex(pose, x1, y1, z1).setColor(r, g, b, a);
      c.addVertex(pose, x2, y2, z2).setColor(r, g, b, a);
      c.addVertex(pose, x3, y3, z3).setColor(r, g, b, a);
      c.addVertex(pose, x3, y3, z3).setColor(r, g, b, a);
      c.addVertex(pose, x2, y2, z2).setColor(r, g, b, a);
      c.addVertex(pose, x1, y1, z1).setColor(r, g, b, a);
      c.addVertex(pose, x0, y0, z0).setColor(r, g, b, a);
   }

   public static void box(VertexConsumer c, Pose pose, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a) {
      quad(c, pose, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, r, g, b, a);
      quad(c, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, a);
      quad(c, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, a);
      quad(c, pose, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, r, g, b, a);
      quad(c, pose, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, r, g, b, a);
      quad(c, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a);
   }

   public static void arc(
      VertexConsumer c, Pose pose, float x0, float y0, float z0, float x1, float y1, float z1, long seed, float r, float g, float b, float a
   ) {
      Random random = new Random(seed);
      int steps = 9;
      float px = x0;
      float py = y0;
      float pz = z0;

      for (int i = 1; i <= steps; i++) {
         float t = (float)i / (float)steps;
         float jitter = i == steps ? 0.0F : 0.11F;
         float nx = x0 + (x1 - x0) * t + (random.nextFloat() - 0.5F) * jitter;
         float ny = y0 + (y1 - y0) * t + (float)Math.sin((double)t * Math.PI) * 0.05F + (random.nextFloat() - 0.5F) * jitter;
         float nz = z0 + (z1 - z0) * t + (random.nextFloat() - 0.5F) * jitter;
         float w = 0.007F;
         box(
            c,
            pose,
            Math.min(px, nx) - w,
            Math.min(py, ny) - w,
            Math.min(pz, nz) - w,
            Math.max(px, nx) + w,
            Math.max(py, ny) + w,
            Math.max(pz, nz) + w,
            r,
            g,
            b,
            a
         );
         px = nx;
         py = ny;
         pz = nz;
      }
   }

   private static record GlowConsumer(VertexConsumer delegate) implements VertexConsumer {
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         return this;
      }

      public VertexConsumer setColor(int r, int g, int b, int a) {
         this.delegate.setColor(r, g, b, a).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0.0F, 1.0F, 0.0F);
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }
}
