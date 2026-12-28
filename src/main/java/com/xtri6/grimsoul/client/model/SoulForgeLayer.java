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
            .texOffs(188, 66)
            .addBox(-4.0F, 6.0F, -4.0F, 8.0F, 2.0F, 8.0F)
            .texOffs(188, 76)
            .addBox(-6.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(144, 77)
            .addBox(2.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(162, 77)
            .addBox(-1.5F, 0.0F, 4.0F, 3.0F, 3.0F, 6.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "basin",
         CubeListBuilder.create()
            .texOffs(180, 85)
            .addBox(-10.0F, 0.0F, -10.0F, 20.0F, 5.0F, 3.0F)
            .texOffs(0, 87)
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
            .addBox(-4.0F, -1.0F, -4.0F, 8.0F, 3.0F, 8.0F)
            .texOffs(226, 81)
            .addBox(-4.0F, 12.0F, -2.0F, 8.0F, 4.0F, 4.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "arm_mid",
         CubeListBuilder.create()
            .texOffs(234, 0)
            .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 13.0F, 5.0F)
            .texOffs(232, 60)
            .addBox(-3.5F, 2.0F, 1.6F, 7.0F, 9.0F, 2.0F)
            .texOffs(46, 87)
            .addBox(-1.0F, 4.0F, 3.4F, 2.0F, 5.0F, 2.0F)
            .texOffs(66, 87)
            .addBox(-3.5F, 11.5F, -1.5F, 7.0F, 3.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "arm_upper",
         CubeListBuilder.create()
            .texOffs(220, 71)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
            .texOffs(86, 87)
            .addBox(-2.6F, 1.0F, 1.2F, 5.2F, 4.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "claw",
         CubeListBuilder.create()
            .texOffs(54, 87)
            .addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(102, 87)
            .addBox(-1.8F, 2.5F, -1.8F, 3.6F, 1.5F, 3.6F)
            .texOffs(242, 89)
            .addBox(-0.8F, 4.0F, -0.8F, 1.6F, 3.0F, 1.6F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear",
         CubeListBuilder.create()
            .texOffs(144, 86)
            .addBox(-2.5F, -2.5F, -1.5F, 5.0F, 5.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "gear_tooth",
         CubeListBuilder.create()
            .texOffs(66, 93)
            .addBox(-7.0F, -1.3F, -1.0F, 14.0F, 2.6F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_0",
         CubeListBuilder.create()
            .texOffs(98, 93)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_1",
         CubeListBuilder.create()
            .texOffs(114, 93)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_2",
         CubeListBuilder.create()
            .texOffs(176, 93)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "ring_3",
         CubeListBuilder.create()
            .texOffs(192, 93)
            .addBox(-3.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "small_ring",
         CubeListBuilder.create()
            .texOffs(208, 93)
            .addBox(-2.7F, -1.0F, -1.0F, 5.4F, 2.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "crown",
         CubeListBuilder.create()
            .texOffs(118, 87)
            .addBox(-4.0F, -1.5F, -1.5F, 8.0F, 3.0F, 3.0F)
            .texOffs(226, 89)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(250, 18)
            .addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(234, 89)
            .addBox(-1.0F, 1.5F, -1.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_0",
         CubeListBuilder.create()
            .texOffs(176, 66)
            .addBox(-1.5F, -4.0F, -1.5F, 3.0F, 8.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_1",
         CubeListBuilder.create()
            .texOffs(206, 76)
            .addBox(-1.2F, -3.0F, -1.2F, 2.4F, 6.0F, 2.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_2",
         CubeListBuilder.create()
            .texOffs(236, 71)
            .addBox(-1.5F, -3.5F, -1.2F, 3.0F, 7.0F, 2.4F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shard_3",
         CubeListBuilder.create()
            .texOffs(232, 48)
            .addBox(-1.1F, -4.5F, -1.1F, 2.2F, 9.0F, 2.2F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "heart",
         CubeListBuilder.create()
            .texOffs(160, 86)
            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 256, 128);
   }
}
