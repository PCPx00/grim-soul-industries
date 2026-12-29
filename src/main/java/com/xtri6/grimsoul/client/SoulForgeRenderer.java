package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.block.SoulForgeBlock;
import com.xtri6.grimsoul.blockentity.ForgeAnimation;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.client.model.ModelIds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The finished Soul Forge: one machine in place of the 25 blocks. It builds itself out of the casings, idles, hammers the item in its
 * core with four arms, and spins up for rituals. All lengths are in pixels, 16 to a block, measured from the bottom center of the forge.
 */
public class SoulForgeRenderer implements BlockEntityRenderer<SoulForgeBlockEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/block/soul_forge_machine.png");
   private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/block/soul_forge_machine_glow.png");
   private static final ResourceLocation ESSENCE = ResourceLocation.fromNamespaceAndPath("grimsoul", "block/soul_essence");
   private static final float CORE_Y = 30.0F;
   private final ItemRenderer items;
   private final Map<String, ModelPart> parts = new HashMap<>();

   public SoulForgeRenderer(Context context) {
      this.items = context.getItemRenderer();
      ModelPart root = context.bakeLayer(ModelIds.SOUL_FORGE);

      for (String name : new String[]{
         "plinth", "step", "side_module", "foot", "basin", "arm_lower", "arm_mid", "arm_upper", "claw", "gear", "gear_tooth", "gear_axle", "gear_mount",
         "ring_0", "ring_1", "ring_2", "ring_3", "small_ring", "crown", "shard_0", "shard_1", "shard_2", "shard_3", "heart"
      }) {
         this.parts.put(name, root.getChild(name));
      }
   }

   public void render(SoulForgeBlockEntity be, float partialTick, PoseStack poses, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      if (be.getLevel() == null || !be.getBlockState().getValue(SoulForgeBlock.FORMED)) {
         return;
      }

      ForgeAnimation animation = be.getAnimation();
      Frame frame = new Frame(animation, partialTick);
      int light = brightest(be);
      poses.pushPose();
      poses.translate(0.5F, 0.0F, 0.5F);
      if (frame.build < 30.0F) {
         this.casings(frame.build, poses, buffers, light);
      }

      this.machine(frame, new Painter(poses, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, false));
      this.machine(frame, new Painter(poses, buffers.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, true));
      if (frame.build >= 30.0F) {
         this.fluid(be.getEssenceFill() * step(frame.build, 30.0F, 30.0F), frame, poses, buffers);
      }

      this.item(be, frame, poses, buffers);
      this.lights(frame, poses, Fx.additive(buffers));
      poses.popPose();
   }

   /** The machine's own blocks can be dark, and so can a ceiling right on top of it, so look all around for light. */
   private static int brightest(SoulForgeBlockEntity be) {
      BlockPos pos = be.getBlockPos();
      int block = 7;
      int sky = 0;

      for (BlockPos spot : new BlockPos[]{pos.above(), pos.above(3), pos.offset(2, 1, 0), pos.offset(-2, 1, 0), pos.offset(0, 1, 2), pos.offset(0, 1, -2)}) {
         int light = LevelRenderer.getLightColor(be.getLevel(), spot);
         block = Math.max(block, LightTexture.block(light));
         sky = Math.max(sky, LightTexture.sky(light));
      }

      return LightTexture.pack(block, sky);
   }

   /** The 25 casings tumble into the middle, melt down, and become the machine. */
   private void casings(float build, PoseStack poses, MultiBufferSource buffers, int light) {
      BlockState casing = Registration.SOUL_FORGE_CASING.get().defaultBlockState();

      for (int i = 0; i < 27; i++) {
         int dx = i % 3 - 1;
         int dz = i / 3 % 3 - 1;
         int dy = i / 9;
         if (dx != 0 || dz != 0) {
            float t = step(build, 2.0F + (2 - dy) * 4.0F + (i * 7 % 5), 17.0F);
            float pull = t * t * t;
            float size = 1.0F - pull;
            if (size > 0.01F) {
               float lift = Mth.sin(t * Mth.PI) * 0.5F;
               poses.pushPose();
               poses.mulPose(Axis.YP.rotationDegrees(pull * 200.0F));
               poses.translate(dx * (1.0F - pull) * (1.0F + lift * 0.6F), Mth.lerp(pull, dy + 0.5F, 1.2F) + lift, dz * (1.0F - pull) * (1.0F + lift * 0.6F));
               poses.mulPose(Axis.XP.rotationDegrees(pull * 170.0F * (dz == 0 ? 1 : dz)));
               poses.mulPose(Axis.ZP.rotationDegrees(pull * 170.0F * (dx == 0 ? 1 : dx)));
               poses.scale(size, size, size);
               poses.translate(-0.5F, -0.5F, -0.5F);
               Minecraft.getInstance().getBlockRenderer().renderSingleBlock(casing, poses, buffers, light, OverlayTexture.NO_OVERLAY);
               poses.popPose();
            }
         }
      }
   }

   private void machine(Frame f, Painter p) {
      PoseStack poses = p.poses;
      float power = f.power;
      // Base: the plinth swells out of the ground, then everything else locks onto it.
      float plinth = pop(f.build, 8.0F, 14.0F);
      if (plinth > 0.01F) {
         poses.pushPose();
         poses.scale(plinth, Math.min(1.0F, plinth), plinth);
         this.draw(p, "plinth", power * (0.75F + 0.25F * f.heat));
         poses.popPose();
      }

      float stair = pop(f.build, 16.0F, 12.0F);
      if (stair > 0.01F) {
         poses.pushPose();
         move(poses, 0.0F, 4.0F - 4.0F * (1.0F - stair), 0.0F);
         poses.scale(Math.min(1.0F, stair), 1.0F, Math.min(1.0F, stair));
         this.draw(p, "step", power * (0.7F + 0.3F * Mth.sin(f.age * 0.12F)));
         poses.popPose();
      }

      float basin = pop(f.build, 22.0F, 10.0F);
      if (basin > 0.01F) {
         poses.pushPose();
         move(poses, 0.0F, 7.0F, 0.0F);
         poses.scale(1.0F, basin, 1.0F);
         this.draw(p, "basin", power * 0.85F);
         poses.popPose();
      }

      for (int k = 0; k < 4; k++) {
         this.side(f, p, k, power);
         this.arm(f, p, k, power);
      }

      this.rings(f, p, power);
      this.core(f, p, power);
   }

   private void side(Frame f, Painter p, int k, float power) {
      PoseStack poses = p.poses;
      float slide = step(f.build, 18.0F + k * 2.0F, 9.0F);
      if (slide > 0.0F) {
         poses.pushPose();
         poses.mulPose(Axis.YP.rotationDegrees(90.0F * k));
         poses.pushPose();
         move(poses, 0.0F, 2.0F, 21.5F - 12.0F * (1.0F - easeOut(slide)));
         this.draw(p, "side_module", power * (0.65F + 0.35F * Mth.sin(f.age * (0.1F + 0.25F * f.heat) + k * 1.6F)));
         poses.popPose();
         // The brackets grow out of the machine first, then the gear snaps onto its axle between them.
         float mount = pop(f.build, 25.0F + k * 2.0F, 7.0F);
         if (mount > 0.01F) {
            poses.pushPose();
            move(poses, 0.0F, 7.0F, 20.0F);
            poses.scale(1.0F, mount, 1.0F);
            this.draw(p, "gear_mount", power);
            poses.popPose();
         }

         float gear = pop(f.build, 30.0F + k * 2.0F, 9.0F);
         if (gear > 0.01F) {
            move(poses, 0.0F, 16.0F, 20.0F);
            poses.scale(gear, gear, gear);
            poses.mulPose(Axis.ZP.rotationDegrees((k % 2 == 0 ? 1.0F : -1.0F) * f.spin * 1.5F));
            this.draw(p, "gear", power);
            this.draw(p, "gear_axle", power);

            for (int tooth = 0; tooth < 3; tooth++) {
               poses.pushPose();
               poses.mulPose(Axis.ZP.rotationDegrees(60.0F * tooth + 15.0F));
               // A hair thicker each time, so the overlapping bars never flicker.
               poses.scale(1.0F, 1.0F, 1.0F + 0.03F * tooth);
               this.draw(p, "gear_tooth", power);
               poses.popPose();
            }
         }

         poses.popPose();
      }
   }

   /** Three joints and a claw. The arms start folded, swing up past their place, and settle. */
   private void arm(Frame f, Painter p, int k, float power) {
      PoseStack poses = p.poses;
      float drop = step(f.build, 20.0F + k * 2.0F, 8.0F);
      if (drop <= 0.0F) {
         return;
      }

      poses.pushPose();
      poses.mulPose(Axis.YP.rotationDegrees(90.0F * k + 45.0F));
      poses.pushPose();
      move(poses, 0.0F, 14.0F * (1.0F - drop * drop), 25.0F);
      this.draw(p, "foot", power);
      poses.popPose();
      float size = pop(f.build, 26.0F + k * 2.0F, 6.0F);
      if (size > 0.01F) {
         float open = back(step(f.build, 30.0F + k * 3.0F, 18.0F));
         float hit = f.strike(k) * f.heat;
         float sway = 1.6F * Mth.sin(f.age * 0.05F + k * 1.57F) - 9.0F * f.rite;
         float hum = f.rite * 1.2F * Mth.sin(f.age * 2.1F + k);
         move(poses, 0.0F, 7.0F, 24.0F);
         poses.scale(size, size, size);
         poses.mulPose(Axis.XP.rotationDegrees(Mth.lerp(open, -62.0F, 12.0F) - sway - hit * 4.0F + hum));
         this.draw(p, "arm_lower", power * (0.7F + 0.3F * f.heat));
         move(poses, 0.0F, 14.0F, 0.0F);
         poses.mulPose(Axis.XP.rotationDegrees(Mth.lerp(open, 142.0F, -35.0F) + sway * 0.6F - hit * 6.0F));
         this.draw(p, "arm_mid", power * (0.7F + 0.3F * f.heat));
         move(poses, 0.0F, 13.0F, 0.0F);
         poses.mulPose(Axis.XP.rotationDegrees(Mth.lerp(open, -140.0F, -42.0F) + sway * 0.6F - hit * 8.0F));
         this.draw(p, "arm_upper", power);
         move(poses, 0.0F, 6.0F, 0.0F);
         poses.mulPose(Axis.XP.rotationDegrees(Mth.lerp(open, 0.0F, -50.0F) + hit * 10.0F));
         this.draw(p, "claw", power * (0.6F + 0.4F * Math.max(Math.max(0.0F, hit), f.rite)));
      }

      poses.popPose();
   }

   private void rings(Frame f, Painter p, float power) {
      PoseStack poses = p.poses;

      for (int i = 0; i < 12; i++) {
         float in = step(f.build, 40.0F + i, 9.0F);
         if (in > 0.0F) {
            float far = 1.0F - easeOut(in);
            poses.pushPose();
            move(poses, 0.0F, CORE_Y, 0.0F);
            poses.mulPose(Axis.YP.rotationDegrees(f.spin * 0.9F));
            poses.mulPose(Axis.XP.rotationDegrees(65.0F + 12.0F * Mth.sin(f.age * 0.03F) - 50.0F * f.rite));
            poses.mulPose(Axis.ZP.rotationDegrees(30.0F * i + f.spin * 0.7F));
            move(poses, 0.0F, 11.0F + 26.0F * far + 1.5F * f.rite, 0.0F);
            poses.mulPose(Axis.XP.rotationDegrees(280.0F * far));
            poses.scale(1.0F, 1.0F, 1.0F + 0.02F * (i % 2)); // neighbors overlap, so they must not be flush
            this.draw(p, "ring_" + i % 4, power * (0.6F + 0.4F * Mth.sin(f.age * 0.16F - i * 0.52F)));
            poses.popPose();
         }
      }

      for (int i = 0; i < 9; i++) {
         float in = step(f.build, 46.0F + i, 9.0F);
         if (in > 0.0F) {
            float far = 1.0F - easeOut(in);
            poses.pushPose();
            move(poses, 0.0F, CORE_Y, 0.0F);
            poses.mulPose(Axis.YP.rotationDegrees(50.0F - f.spin * 1.3F));
            poses.mulPose(Axis.XP.rotationDegrees(20.0F + 10.0F * Mth.sin(f.age * 0.04F + 2.0F)));
            poses.mulPose(Axis.ZP.rotationDegrees(40.0F * i - f.spin * 1.1F));
            move(poses, 0.0F, 7.6F + 22.0F * far, 0.0F);
            poses.scale(1.0F, 1.0F, 1.0F + 0.02F * (i % 3));
            this.draw(p, "small_ring", power * 0.85F);
            poses.popPose();
         }
      }

      // The crown presses down on every hit and rises for a ritual.
      for (int i = 0; i < 8; i++) {
         float in = step(f.build, 48.0F + i, 12.0F);
         if (in > 0.0F) {
            float far = 1.0F - back(in);
            float press = 2.5F * f.heat * Math.max(f.strike(0), f.strike(1));
            poses.pushPose();
            poses.mulPose(Axis.YP.rotationDegrees(45.0F * i - f.spin * 0.4F));
            move(poses, 0.0F, 45.0F + 24.0F * far - press + 6.0F * f.rite + 0.8F * Mth.sin(f.age * 0.07F + i * 0.785F), 17.0F - 3.0F * f.heat);
            this.draw(p, "crown", power * (0.7F + 0.3F * f.heat));
            poses.popPose();
         }
      }
   }

   private void core(Frame f, Painter p, float power) {
      float grow = pop(f.build, 52.0F, 12.0F);
      if (grow <= 0.01F) {
         return;
      }

      PoseStack poses = p.poses;
      float shine = Math.min(1.0F, power * (0.6F + 0.25F * Mth.sin(f.age * 0.12F) + 0.4F * f.heat));
      float bob = 0.5F * Mth.sin(f.age * 0.06F);

      for (int i = 0; i < 6; i++) {
         poses.pushPose();
         move(poses, 0.0F, CORE_Y + bob, 0.0F);
         poses.mulPose(Axis.YP.rotationDegrees(60.0F * i + f.spin * 0.6F));
         poses.mulPose(Axis.ZP.rotationDegrees(14.0F + 16.0F * f.open));
         move(poses, 0.0F, (i % 2) * 1.5F + Mth.sin(f.age * 0.1F + i) * 0.7F * f.open, 2.0F + 4.2F * f.open);
         float size = grow * (1.0F - 0.3F * f.open);
         poses.scale(size, size, size);
         this.draw(p, "shard_" + i % 4, shine);
         poses.popPose();
      }

      if (f.open < 0.5F) {
         poses.pushPose();
         move(poses, 0.0F, CORE_Y + bob, 0.0F);
         poses.mulPose(Axis.YP.rotationDegrees(f.spin));
         float size = grow * (1.0F - 2.0F * f.open);
         poses.scale(size, size, size);
         this.draw(p, "heart", shine);
         poses.popPose();
      }
   }

   private void draw(Painter p, String name, float glow) {
      if (p.glowing) {
         if (glow > 0.01F) {
            this.parts.get(name).render(p.poses, p.consumer, p.light, OverlayTexture.NO_OVERLAY, GlowLayer.gray(glow));
         }
      } else {
         this.parts.get(name).render(p.poses, p.consumer, p.light, OverlayTexture.NO_OVERLAY);
      }
   }

   private void fluid(float fill, Frame f, PoseStack poses, MultiBufferSource buffers) {
      if (fill > 0.0F) {
         TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ESSENCE);
         VertexConsumer c = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
         float y = (7.3F + 4.2F * fill + 0.12F * Mth.sin(f.age * 0.1F)) / 16.0F;
         float r = 7.05F / 16.0F;
         PoseStack.Pose pose = poses.last();
         vertex(c, pose, -r, y, -r, sprite.getU0(), sprite.getV0());
         vertex(c, pose, -r, y, r, sprite.getU0(), sprite.getV1());
         vertex(c, pose, r, y, r, sprite.getU1(), sprite.getV1());
         vertex(c, pose, r, y, -r, sprite.getU1(), sprite.getV0());
      }
   }

   private static void vertex(VertexConsumer c, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
      c.addVertex(pose, x, y, z)
         .setColor(255, 255, 255, 235)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(LightTexture.FULL_BRIGHT)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }

   /** What is being forged floats in the open core. */
   private void item(SoulForgeBlockEntity be, Frame f, PoseStack poses, MultiBufferSource buffers) {
      ItemStack stack = be.getShownItem();
      if (!stack.isEmpty() && f.build >= ForgeAnimation.BUILD_TICKS) {
         float shake = f.heat * 0.012F * Math.max(0.0F, Math.max(f.strike(0), f.strike(1)));
         poses.pushPose();
         poses.translate(shake * Mth.sin(f.age * 9.0F), CORE_Y / 16.0F + 0.03F * Mth.sin(f.age * 0.08F), shake * Mth.cos(f.age * 7.0F));
         poses.mulPose(Axis.YP.rotationDegrees(f.age * 2.0F));
         poses.scale(0.55F, 0.55F, 0.55F);
         this.items.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poses, buffers, be.getLevel(), 0);
         poses.popPose();
      }
   }

   /** Beams, sparks and shock waves. */
   private void lights(Frame f, PoseStack poses, VertexConsumer c) {
      PoseStack.Pose pose = poses.last();
      float core = CORE_Y / 16.0F;
      float busy = Math.max(f.heat, f.rite) * f.power;
      if (busy > 0.02F) {
         // A column of soul light rises from the basin into the core.
         for (int i = 0; i < 3; i++) {
            float w = (0.05F + 0.055F * i) * (1.0F + 0.2F * Mth.sin(f.age * 0.7F + i));
            float a = busy * (0.34F - 0.1F * i);
            float top = Mth.lerp(f.rite, core, 5.5F);
            Fx.box(c, pose, -w, 0.55F, -w, w, top, w, 0.55F * a, 0.3F * a, a, 1.0F);
         }
      }

      for (int k = 0; k < 4; k++) {
         float hit = Math.max(f.heat * Math.max(0.0F, f.strike(k) - 0.35F) * 1.5F, f.rite * 0.8F);
         if (hit > 0.05F) {
            float angle = (90.0F * k + 45.0F) * Mth.DEG_TO_RAD;
            float x = Mth.sin(angle);
            float z = Mth.cos(angle);
            float a = Math.min(1.0F, hit);
            Fx.arc(c, pose, x * 0.62F, 2.06F, z * 0.62F, x * 0.1F, core, z * 0.1F, (long)(f.age / 2.0F) * 31L + k, 0.75F * a, 0.5F * a, a, 1.0F);
            Fx.arc(c, pose, x * 0.62F, 2.06F, z * 0.62F, x * 0.1F, core, z * 0.1F, (long)(f.age / 2.0F) * 17L + k, 0.2F * a, 0.8F * a, 0.8F * a, 1.0F);
         }
      }

      if (f.flash > 0.0F) {
         float out = 1.0F - f.flash;
         float a = f.flash * f.flash;
         float ball = 0.25F + 0.55F * easeOut(out);
         Fx.box(c, pose, -ball, core - ball, -ball, ball, core + ball, ball, 0.35F * a, 0.2F * a, 0.5F * a, 1.0F);
         Fx.ring(c, pose, 0.0F, core, 0.0F, 0.4F + 3.4F * easeOut(out), 0.5F * f.flash, 40, 0.0F, 0.8F * a, 0.5F * a, a, 1.0F, false);
         Fx.ring(c, pose, 0.0F, 0.3F, 0.0F, 1.0F + 3.0F * easeOut(out), 0.35F * f.flash, 40, 0.0F, 0.2F * a, 0.8F * a, 0.8F * a, 1.0F, false);
      }

      if (f.rite > 0.02F) {
         for (int i = 0; i < 3; i++) {
            float up = (f.age * 0.03F + i / 3.0F) % 1.0F;
            float a = f.rite * Mth.sin(up * Mth.PI) * 0.6F;
            Fx.ring(c, pose, 0.0F, 0.6F + up * 4.4F, 0.0F, 1.7F - up * 1.1F, 0.06F, 36, f.age * 0.05F, 0.9F * a, 0.25F * a, 0.7F * a, 1.0F, true);
         }
      }
   }

   private static void move(PoseStack poses, float x, float y, float z) {
      poses.translate(x / 16.0F, y / 16.0F, z / 16.0F);
   }

   private static float step(float time, float start, float length) {
      return Mth.clamp((time - start) / length, 0.0F, 1.0F);
   }

   private static float easeOut(float t) {
      float u = 1.0F - t;
      return 1.0F - u * u * u;
   }

   /** Ends at 1 after shooting a little past it. */
   private static float back(float t) {
      float u = t - 1.0F;
      return 1.0F + 2.7F * u * u * u + 1.7F * u * u;
   }

   private static float pop(float time, float start, float length) {
      float t = step(time, start, length);
      return t <= 0.0F ? 0.0F : back(t);
   }

   @Override
   public AABB getRenderBoundingBox(SoulForgeBlockEntity be) {
      return be.getBlockState().getValue(SoulForgeBlock.FORMED) ? new AABB(be.getBlockPos()).inflate(3.0, 0.0, 3.0).expandTowards(0.0, 6.0, 0.0) : new AABB(be.getBlockPos());
   }

   private record Painter(PoseStack poses, VertexConsumer consumer, int light, boolean glowing) {
   }

   /** Everything about this moment that the drawing code needs. */
   private static final class Frame {
      private final ForgeAnimation animation;
      private final float partialTick;
      private final float build;
      private final float age;
      private final float spin;
      private final float heat;
      private final float rite;
      private final float flash;
      private final float power;
      private final float open;

      private Frame(ForgeAnimation animation, float partialTick) {
         this.animation = animation;
         this.partialTick = partialTick;
         this.build = animation.build(partialTick);
         this.age = animation.age(partialTick) % 100000.0F;
         this.spin = animation.spin(partialTick) % 36000.0F;
         this.heat = animation.heat(partialTick);
         this.rite = animation.rite(partialTick);
         this.flash = animation.flash(partialTick);
         // Dark until the core ignites.
         this.power = step(this.build, ForgeAnimation.IGNITE_TICK - 2.0F, 4.0F);
         this.open = Math.max(animation.shown(partialTick), this.rite);
      }

      private float strike(int arm) {
         return this.animation.strike(arm, this.partialTick);
      }
   }
}
