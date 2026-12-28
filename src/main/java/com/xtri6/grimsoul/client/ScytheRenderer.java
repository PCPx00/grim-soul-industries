package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xtri6.grimsoul.client.model.ModelIds;
import com.xtri6.grimsoul.item.SoulScytheItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the scythes in 3D wherever they are held. The awakened one burns: runes, edge, aura and shards all pulse. */
public class ScytheRenderer extends BlockEntityWithoutLevelRenderer {
   /** The awakened blade's outline in model pixels, along the back to the tip and home along the edge. */
   private static final float[][] OUTLINE = {
      {1.31F, 14.30F}, {2.61F, 14.93F}, {3.97F, 15.41F}, {5.38F, 15.72F}, {6.81F, 15.88F}, {8.26F, 15.87F},
      {9.69F, 15.69F}, {11.09F, 15.35F}, {12.45F, 14.85F}, {13.73F, 14.20F}, {14.94F, 13.40F}, {16.04F, 12.47F},
      {17.03F, 11.42F}, {17.90F, 10.27F}, {18.62F, 9.02F}, {19.20F, 7.70F}, {19.09F, 5.99F}, {17.95F, 7.32F},
      {17.01F, 8.32F}, {15.83F, 9.07F}, {14.71F, 9.69F}, {13.61F, 10.18F}, {12.53F, 10.53F}, {11.46F, 10.75F},
      {10.43F, 10.85F}, {9.43F, 10.83F}, {8.48F, 10.70F}, {7.59F, 10.47F}, {6.78F, 10.20F}, {6.01F, 9.95F},
      {5.26F, 9.72F}, {4.52F, 9.52F}, {3.74F, 9.32F}
   };
   private final EntityModelSet models;
   private Scythe plain;
   private Scythe awakened;

   public ScytheRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      this.models = Minecraft.getInstance().getEntityModels();
   }

   @Override
   public void onResourceManagerReload(ResourceManager manager) {
      this.plain = null;
      this.awakened = null;
   }

   private Scythe scythe(boolean isAwakened) {
      if (this.plain == null) {
         this.plain = new Scythe(this.models.bakeLayer(ModelIds.SOUL_SCYTHE), "soul_scythe");
         this.awakened = new Scythe(this.models.bakeLayer(ModelIds.AWAKENED_SCYTHE), "awakened_soul_scythe");
      }

      return isAwakened ? this.awakened : this.plain;
   }

   @Override
   public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
      boolean isAwakened = stack.getItem() instanceof SoulScytheItem item && item.isAwakened();
      Scythe scythe = this.scythe(isAwakened);
      float time = AnimClock.time(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
      // A slow swell with a quick double beat on top, like a heart.
      float beat = (float)Math.pow(Math.max(0.0F, Mth.sin(time * 0.16F)), 6.0) + 0.6F * (float)Math.pow(Math.max(0.0F, Mth.sin(time * 0.16F - 0.9F)), 8.0);
      float glow = isAwakened ? 0.62F + 0.38F * Math.min(1.0F, beat) : 0.6F + 0.2F * Mth.sin(time * 0.08F);
      poses.pushPose();
      poses.translate(0.5F, 0.5F, 0.5F);
      if (isAwakened) {
         for (int i = 0; i < 3; i++) {
            ModelPart mote = scythe.root.getChild("mote_" + i);
            mote.resetPose();
            mote.y += 0.9F * Mth.sin(time * 0.09F + i * 2.0F);
            mote.yRot += time * 0.07F;
            mote.z = 1.6F * Mth.sin(time * 0.05F + i * 2.1F);
         }
      }

      scythe.root.render(poses, ItemRenderer.getFoilBufferDirect(buffers, RenderType.entityCutoutNoCull(scythe.texture), true, stack.hasFoil()), light, overlay);
      scythe.root.render(poses, buffers.getBuffer(RenderType.eyes(scythe.glow)), LightTexture.FULL_BRIGHT, overlay, GlowLayer.gray(glow));
      if (isAwakened) {
         aura(poses, Fx.additive(buffers), time, beat);
      }

      poses.popPose();
   }

   /** Light that spills off the blade: strongest at the metal, gone a few pixels out. */
   private static void aura(PoseStack poses, VertexConsumer light, float time, float beat) {
      PoseStack.Pose pose = poses.last();
      int n = OUTLINE.length;

      for (int ring = 0; ring < 2; ring++) {
         float strength = (ring == 0 ? 0.42F : 0.2F) + 0.3F * beat;
         float reach = (ring == 0 ? 1.1F : 2.6F) + 0.7F * beat;

         for (int i = 0; i < n; i++) {
            float[] a = OUTLINE[i];
            float[] b = OUTLINE[(i + 1) % n];
            float[] na = normal(i);
            float[] nb = normal((i + 1) % n);
            float ra = reach * (1.0F + 0.3F * Mth.sin(time * 0.22F + i * 0.9F));
            float rb = reach * (1.0F + 0.3F * Mth.sin(time * 0.22F + ((i + 1) % n) * 0.9F));
            // Violet along the back, cyan along the cutting edge.
            boolean back = i < n / 2;
            float red = (back ? 0.62F : 0.12F) * strength;
            float green = (back ? 0.22F : 0.8F) * strength;
            float blue = (back ? 1.0F : 0.9F) * strength;
            Fx.fade(
               light, pose,
               a[0] / 16.0F, a[1] / 16.0F, b[0] / 16.0F, b[1] / 16.0F,
               (b[0] + nb[0] * rb) / 16.0F, (b[1] + nb[1] * rb) / 16.0F, (a[0] + na[0] * ra) / 16.0F, (a[1] + na[1] * ra) / 16.0F,
               red, green, blue
            );
         }
      }
   }

   private static float[] normal(int i) {
      int n = OUTLINE.length;
      float[] before = OUTLINE[(i + n - 1) % n];
      float[] after = OUTLINE[(i + 1) % n];
      float dx = after[0] - before[0];
      float dy = after[1] - before[1];
      float length = Math.max(0.001F, Mth.sqrt(dx * dx + dy * dy));
      return new float[]{-dy / length, dx / length};
   }

   private static final class Scythe {
      private final ModelPart root;
      private final ResourceLocation texture;
      private final ResourceLocation glow;

      private Scythe(ModelPart root, String name) {
         this.root = root;
         this.texture = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/item/model/" + name + ".png");
         this.glow = ResourceLocation.fromNamespaceAndPath("grimsoul", "textures/item/model/" + name + "_glow.png");
      }
   }
}
