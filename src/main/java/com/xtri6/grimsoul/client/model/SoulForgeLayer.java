package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The pieces of the finished Soul Forge. {@link com.xtri6.grimsoul.client.SoulForgeRenderer} puts them together and moves them. */
public final class SoulForgeLayer {
   private SoulForgeLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(
         "plinth",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-22.0F, 0.0F, -22.0F, 44.0F, 4.0F, 44.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "step",
         CubeListBuilder.create()
            .texOffs(0, 48)
            .addBox(-18.0F, 0.0F, -18.0F, 36.0F, 3.0F, 36.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "side_module",
         CubeListBuilder.create()
            .texOffs(144, 54)
            .addBox(-9.0F, 0.0F, -2.5F, 18.0F, 7.0F, 5.0F)
            .texOffs(190, 54)
            .addBox(-7.0F, 1.0F, -3.5F, 14.0F, 5.0F, 7.0F)
            .texOffs(234, 18)
            .addBox(-10.0F, 0.0F, -3.0F, 2.0F, 9.0F, 6.0F)
            .texOffs(234, 33)
            .addBox(8.0F, 0.0F, -3.0F, 2.0F, 9.0F, 6.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "foot",
         CubeListBuilder.create()
            .texOffs(176, 38)
            .addBox(-5.0F, 0.0F, -5.0F, 10.0F, 6.0F, 10.0F)
            .texOffs(210, 72)
            .addBox(-4.0F, 6.0F, -4.0F, 8.0F, 2.0F, 8.0F)
            .texOffs(144, 78)
            .addBox(-6.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(162, 78)
            .addBox(2.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(196, 82)
            .addBox(-1.5F, 0.0F, 4.0F, 3.0F, 3.0F, 6.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "basin",
         CubeListBuilder.create()
            .texOffs(0, 87)
            .addBox(-10.0F, 0.0F, -10.0F, 20.0F, 5.0F, 3.0F)
            .texOffs(46, 87)
            .addBox(-10.0F, 0.0F, 7.0F, 20.0F, 5.0F, 3.0F)
            .texOffs(200, 0)
            .addBox(-10.0F, 0.0F, -7.0F, 3.0F, 5.0F, 14.0F)
            .texOffs(200, 19)
            .addBox(7.0F, 0.0F, -7.0F, 3.0F, 5.0F, 14.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "arm_lower",
         CubeListBuilder.create()
            .texOffs(176, 0)
            .addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F)
            .texOffs(144, 66)
            .addBox(-4.2F, -1.0F, -4.2F, 8.4F, 3.0F, 8.4F)
            .texOffs(214, 82)
            .addBox(-4.0F, 12.0F, -2.0F, 8.0F, 4.0F, 4.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "arm_mid",
         CubeListBuilder.create()
            .texOffs(234, 0)
            .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 13.0F, 5.0F)
            .texOffs(180, 66)
            .addBox(-3.5F, 2.0F, 1.6F, 7.0F, 9.0F, 2.0F)
            .texOffs(148, 87)
            .addBox(-1.0F, 4.0F, 3.4F, 2.0F, 5.0F, 2.0F)
            .texOffs(168, 87)
            .addBox(-3.5F, 11.5F, -1.5F, 7.0F, 3.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "arm_upper",
         CubeListBuilder.create()
            .texOffs(180, 77)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
            .texOffs(214, 90)
            .addBox(-2.6F, 1.0F, 1.2F, 5.2F, 4.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "claw",
         CubeListBuilder.create()
            .texOffs(156, 87)
            .addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(230, 90)
            .addBox(-1.8F, 2.5F, -1.8F, 3.6F, 1.5F, 3.6F)
            .texOffs(178, 93)
            .addBox(-0.8F, 4.0F, -0.8F, 1.6F, 3.0F, 1.6F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear",
         CubeListBuilder.create()
            .texOffs(92, 87)
            .addBox(-2.0F, -2.0F, -1.7F, 4.0F, 4.0F, 3.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear_tooth",
         CubeListBuilder.create()
            .texOffs(0, 95)
            .addBox(-6.5F, -1.3F, -0.9F, 13.0F, 2.6F, 1.8F)
            .texOffs(108, 87)
            .addBox(-5.0F, -2.89F, -0.7F, 10.0F, 5.78F, 1.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear_axle",
         CubeListBuilder.create()
            .texOffs(232, 48)
            .addBox(-0.8F, -0.8F, -4.7F, 1.6F, 1.6F, 9.2F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear_mount",
         CubeListBuilder.create()
            .texOffs(216, 38)
            .addBox(-1.5F, 0.0F, -3.7F, 3.0F, 10.3F, 1.4F)
            .texOffs(30, 95)
            .addBox(-3.0F, -0.1F, -4.1F, 6.0F, 1.6F, 2.2F)
            .texOffs(188, 91)
            .addBox(-2.0F, 7.0F, -4.0F, 4.0F, 3.8F, 2.0F)
            .texOffs(244, 60)
            .addBox(-1.5F, 1.5F, 2.1F, 3.0F, 8.8F, 1.3F)
            .texOffs(112, 95)
            .addBox(-3.0F, 1.6F, 1.9F, 6.0F, 1.5F, 1.8F)
            .texOffs(200, 91)
            .addBox(-2.0F, 7.0F, 1.9F, 4.0F, 3.8F, 1.8F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_0",
         CubeListBuilder.create()
            .texOffs(48, 95)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_1",
         CubeListBuilder.create()
            .texOffs(64, 95)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_2",
         CubeListBuilder.create()
            .texOffs(80, 95)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_3",
         CubeListBuilder.create()
            .texOffs(96, 95)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "small_ring",
         CubeListBuilder.create()
            .texOffs(128, 95)
            .addBox(-2.7F, -1.0F, -1.0F, 5.4F, 2.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "crown",
         CubeListBuilder.create()
            .texOffs(148, 94)
            .addBox(-4.0F, -1.5F, -1.5F, 8.0F, 3.0F, 3.0F)
            .texOffs(246, 90)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(144, 95)
            .addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(170, 93)
            .addBox(-1.0F, 1.5F, -1.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_0",
         CubeListBuilder.create()
            .texOffs(198, 66)
            .addBox(-1.5F, -4.0F, -1.5F, 3.0F, 8.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_1",
         CubeListBuilder.create()
            .texOffs(242, 81)
            .addBox(-1.2F, -3.0F, -1.2F, 2.4F, 6.0F, 2.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_2",
         CubeListBuilder.create()
            .texOffs(244, 71)
            .addBox(-1.5F, -3.5F, -1.2F, 3.0F, 7.0F, 2.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_3",
         CubeListBuilder.create()
            .texOffs(232, 60)
            .addBox(-1.1F, -4.5F, -1.1F, 2.2F, 9.0F, 2.2F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "heart",
         CubeListBuilder.create()
            .texOffs(132, 87)
            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 256, 128);
   }
}
