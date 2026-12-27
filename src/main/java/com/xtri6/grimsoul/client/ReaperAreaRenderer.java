package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.xtri6.grimsoul.block.MachineBlock;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ReaperAreaRenderer implements BlockEntityRenderer<ReaperBlockEntity> {
   private static final float OUTER_WIDTH = 0.09F;
   private static final float CORE_WIDTH = 0.035F;
   private static final ResourceLocation LASER = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/misc/laser.png");
   private static final float FIRE_TICKS = 2.5F;
   private static final float FADE_TICKS = 6.0F;

   public ReaperAreaRenderer(Context context) {
   }

   public void render(ReaperBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      BlockPos pos = be.getBlockPos();
      this.renderBeams(be, partialTick, poseStack, buffers, pos);
      this.renderCrystal(be, partialTick, poseStack, buffers);
      if (be.isShowingArea()) {
         VertexConsumer lines = buffers.getBuffer(RenderType.lines());
         AABB area = be.getCollectionArea().move((double)(-pos.getX()), (double)(-pos.getY()), (double)(-pos.getZ())).deflate(0.01);
         LevelRenderer.renderLineBox(poseStack, lines, area, 0.75F, 0.3F, 1.0F, 1.0F);
      }
   }

   private void renderCrystal(ReaperBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
      Level level = be.getLevel();
      if (level != null) {
         boolean active = (Boolean)be.getBlockState().getValue(MachineBlock.ACTIVE);
         float time = AnimClock.time(partialTick);
         float bob = (float)Math.sin((double)(time * 0.08F)) * 0.04F;
         poseStack.pushPose();
         poseStack.translate(0.5F, 1.18F + bob, 0.5F);
         poseStack.mulPose(Axis.YP.rotationDegrees(time * (active ? 4.0F : 0.8F)));
         poseStack.scale(0.42F, 0.42F, 0.42F);
         poseStack.translate(-0.5F, -0.5F, -0.5F);
         Fx.part(poseStack, buffers, Fx.REAPER_CRYSTAL, RenderType.cutout(), Fx.fullBright());
         poseStack.popPose();
         if (active) {
            VertexConsumer glow = Fx.glow(buffers);
            float pulse = 0.5F + 0.5F * (float)Math.sin((double)(time * 0.25F));
            Fx.ring(glow, poseStack.last(), 0.5F, 1.02F, 0.5F, 0.26F + pulse * 0.04F, 0.035F, 24, time * 0.05F, 0.6F, 0.3F, 1.0F, 0.55F, true);
            Fx.ring(glow, poseStack.last(), 0.5F, 1.18F + bob, 0.5F, 0.34F, 0.02F, 24, -time * 0.08F, 0.85F, 0.6F, 1.0F, 0.35F * pulse, true);
         }
      }
   }

   private void renderBeams(ReaperBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffers, BlockPos pos) {
      Level level = be.getLevel();
      Map<Integer, Long> beams = be.getBeamTargets();
      if (level != null && !beams.isEmpty()) {
         Direction facing = (Direction)be.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
         Vec3 start = new Vec3(0.5 + (double)facing.getStepX() * 0.62, 0.5, 0.5 + (double)facing.getStepZ() * 0.62);
         float now = AnimClock.time(partialTick);
         VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(LASER));
         Pose pose = poseStack.last();
         Map<Integer, Long> refresh = be.getBeamRefresh();
         Iterator<Entry<Integer, Long>> it = beams.entrySet().iterator();

         while (it.hasNext()) {
            Entry<Integer, Long> entry = it.next();
            Entity target = level.getEntity(entry.getKey());
            float age = now - (float)entry.getValue().longValue();
            float sinceHit = now - (float)refresh.getOrDefault(entry.getKey(), entry.getValue()).longValue();
            if (target != null && !(sinceHit > 26.0F) && !(age < -1.0F)) {
               float fadeStart = 20.0F;
               float fade = sinceHit <= fadeStart ? 1.0F : Math.max(0.0F, 1.0F - (sinceHit - fadeStart) / 6.0F);
               Vec3 end = target.getPosition(partialTick)
                  .add(0.0, (double)target.getBbHeight() * 0.5, 0.0)
                  .subtract((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
               float reach = Math.min(1.0F, Math.max(0.0F, age / 2.5F));
               end = start.add(end.subtract(start).scale((double)reach));
               float flicker = 0.9F + 0.1F * (float)Math.sin((double)(now * 1.7F + (float)entry.getKey().intValue()));
               float scroll = -now * 0.12F;
               drawBeam(consumer, pose, start, end, 0.14400001F, scroll, 0.62F, 0.28F, 1.0F, 0.75F * fade * flicker);
               drawBeam(consumer, pose, start, end, 0.049F, scroll * 1.7F, 1.0F, 0.88F, 1.0F, 1.0F * fade);
               if (reach >= 1.0F) {
                  float s = 0.12F + 0.04F * (float)Math.sin((double)(now * 0.9F));
                  drawBeam(consumer, pose, end.add((double)(-s), 0.0, 0.0), end.add((double)s, 0.0, 0.0), s, 0.0F, 0.9F, 0.7F, 1.0F, 0.8F * fade);
                  drawBeam(consumer, pose, end.add(0.0, (double)(-s), 0.0), end.add(0.0, (double)s, 0.0), s, 0.0F, 0.9F, 0.7F, 1.0F, 0.8F * fade);
               }
            } else {
               it.remove();
               refresh.remove(entry.getKey());
            }
         }
      }
   }

   private static void drawBeam(VertexConsumer consumer, Pose pose, Vec3 start, Vec3 end, float width, float scroll, float r, float g, float b, float a) {
      Vector3f dir = new Vector3f((float)(end.x - start.x), (float)(end.y - start.y), (float)(end.z - start.z));
      float length = dir.length();
      if (!(length < 0.001F) && !(a <= 0.01F)) {
         dir.normalize();
         Vector3f side1 = new Vector3f(dir).cross(0.0F, 1.0F, 0.0F);
         if (side1.lengthSquared() < 1.0E-4F) {
            side1 = new Vector3f(dir).cross(1.0F, 0.0F, 0.0F);
         }

         side1.normalize().mul(width);
         Vector3f side2 = new Vector3f(dir).cross(side1).normalize().mul(width);
         float u1 = scroll + length * 0.6F;
         strip(consumer, pose, start, end, side1, scroll, u1, r, g, b, a);
         strip(consumer, pose, start, end, side2, scroll, u1, r, g, b, a);
      }
   }

   private static void strip(VertexConsumer consumer, Pose pose, Vec3 start, Vec3 end, Vector3f side, float u0, float u1, float r, float g, float b, float a) {
      float sx = (float)start.x;
      float sy = (float)start.y;
      float sz = (float)start.z;
      float ex = (float)end.x;
      float ey = (float)end.y;
      float ez = (float)end.z;
      vertex(consumer, pose, sx - side.x, sy - side.y, sz - side.z, u0, 0.0F, r, g, b, a);
      vertex(consumer, pose, sx + side.x, sy + side.y, sz + side.z, u0, 1.0F, r, g, b, a);
      vertex(consumer, pose, ex + side.x, ey + side.y, ez + side.z, u1, 1.0F, r, g, b, a);
      vertex(consumer, pose, ex - side.x, ey - side.y, ez - side.z, u1, 0.0F, r, g, b, a);
   }

   private static void vertex(VertexConsumer consumer, Pose pose, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
      consumer.addVertex(pose, x, y, z)
         .setColor(r, g, b, a)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }

   public boolean shouldRenderOffScreen(ReaperBlockEntity be) {
      return be.isShowingArea() || !be.getBeamTargets().isEmpty();
   }

   public AABB getRenderBoundingBox(ReaperBlockEntity be) {
      return !be.isShowingArea() && be.getBeamTargets().isEmpty() ? new AABB(be.getBlockPos()).expandTowards(0.0, 1.0, 0.0).inflate(0.5) : AABB.INFINITE;
   }
}
