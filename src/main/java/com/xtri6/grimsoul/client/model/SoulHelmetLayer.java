package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The hood and skull mask of the Soul Steel armor. */
public final class SoulHelmetLayer {
   private SoulHelmetLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition headPart = root.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
            .texOffs(32, 12)
            .addBox(-5.4F, -9.6F, -6.2F, 10.8F, 1.8F, 4.0F)
            .texOffs(32, 0)
            .addBox(-5.5F, -8.2F, -6.0F, 1.2F, 8.4F, 3.0F)
            .texOffs(42, 0)
            .addBox(4.3F, -8.2F, -6.0F, 1.2F, 8.4F, 3.0F)
            .texOffs(76, 0)
            .addBox(-4.5F, -8.0F, -5.7F, 9.0F, 6.0F, 1.2F)
            .texOffs(8, 16)
            .addBox(-3.0F, -2.0F, -5.6F, 6.0F, 2.2F, 1.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition peakPart = headPart.addOrReplaceChild(
         "peak",
         CubeListBuilder.create()
            .texOffs(52, 0)
            .addBox(-3.5F, -1.6F, 0.0F, 7.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -8.0F, 3.0F, -0.6632F, 0.0F, 0.0F)
      );
      peakPart.addOrReplaceChild(
         "peak_tip",
         CubeListBuilder.create()
            .texOffs(98, 0)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 3.4F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.6F, 4.6F, -0.5934F, 0.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "jaw_mask",
         CubeListBuilder.create()
            .texOffs(22, 18)
            .addBox(-3.5F, 0.0F, -1.0F, 7.0F, 1.4F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 0.2F, -4.6F, 0.1396F, 0.0F, 0.0F)
      );
      PartDefinition hornR0Part = headPart.addOrReplaceChild(
         "horn_r0",
         CubeListBuilder.create()
            .texOffs(114, 0)
            .addBox(-1.4F, -3.6F, -1.4F, 2.8F, 4.0F, 2.8F)
            .texOffs(108, 14)
            .addBox(-1.7F, -0.9F, -1.7F, 3.4F, 1.0F, 3.4F),
         PartPose.offsetAndRotation(-4.6F, -7.4F, -1.0F, 0.0F, 0.0F, -1.0821F)
      );
      PartDefinition hornR1Part = hornR0Part.addOrReplaceChild(
         "horn_r1",
         CubeListBuilder.create()
            .texOffs(114, 7)
            .addBox(-1.1F, -3.6F, -1.1F, 2.2F, 4.0F, 2.2F),
         PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, -0.1396F, 0.0F, 0.5934F)
      );
      PartDefinition hornR2Part = hornR1Part.addOrReplaceChild(
         "horn_r2",
         CubeListBuilder.create()
            .texOffs(100, 8)
            .addBox(-0.8F, -3.4F, -0.8F, 1.6F, 3.8F, 1.6F),
         PartPose.offsetAndRotation(0.0F, -3.3F, 0.0F, -0.1396F, 0.0F, 0.5236F)
      );
      hornR2Part.addOrReplaceChild(
         "horn_r3",
         CubeListBuilder.create()
            .texOffs(124, 14)
            .addBox(-0.45F, -2.6F, -0.45F, 0.9F, 2.9F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -3.1F, 0.0F, 0.0F, 0.0F, 0.3142F)
      );
      PartDefinition hornL0Part = headPart.addOrReplaceChild(
         "horn_l0",
         CubeListBuilder.create()
            .texOffs(76, 8)
            .addBox(-1.4F, -3.6F, -1.4F, 2.8F, 4.0F, 2.8F)
            .texOffs(70, 15)
            .addBox(-1.7F, -0.9F, -1.7F, 3.4F, 1.0F, 3.4F),
         PartPose.offsetAndRotation(4.6F, -7.4F, -1.0F, 0.0F, 0.0F, 1.0821F)
      );
      PartDefinition hornL1Part = hornL0Part.addOrReplaceChild(
         "horn_l1",
         CubeListBuilder.create()
            .texOffs(88, 8)
            .addBox(-1.1F, -3.6F, -1.1F, 2.2F, 4.0F, 2.2F),
         PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, -0.1396F, 0.0F, -0.5934F)
      );
      PartDefinition hornL2Part = hornL1Part.addOrReplaceChild(
         "horn_l2",
         CubeListBuilder.create()
            .texOffs(62, 10)
            .addBox(-0.8F, -3.4F, -0.8F, 1.6F, 3.8F, 1.6F),
         PartPose.offsetAndRotation(0.0F, -3.3F, 0.0F, -0.1396F, 0.0F, -0.5236F)
      );
      hornL2Part.addOrReplaceChild(
         "horn_l3",
         CubeListBuilder.create()
            .texOffs(94, 15)
            .addBox(-0.45F, -2.6F, -0.45F, 0.9F, 2.9F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -3.1F, 0.0F, 0.0F, 0.0F, -0.3142F)
      );
      headPart.addOrReplaceChild(
         "shard_0",
         CubeListBuilder.create()
            .texOffs(86, 15)
            .addBox(-0.6F, -2.4F, -0.6F, 1.2F, 2.8F, 1.2F),
         PartPose.offsetAndRotation(-2.2F, -9.4F, -4.8F, -0.2094F, 0.0F, -0.2688F)
      );
      headPart.addOrReplaceChild(
         "shard_1",
         CubeListBuilder.create()
            .texOffs(100, 14)
            .addBox(-0.6F, -3.6F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(0.0F, -9.4F, -4.8F, -0.2094F, 0.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "shard_2",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-0.6F, -2.4F, -0.6F, 1.2F, 2.8F, 1.2F),
         PartPose.offsetAndRotation(2.2F, -9.4F, -4.8F, -0.2094F, 0.0F, 0.2688F)
      );
      root.addOrReplaceChild(
         "hat",
         CubeListBuilder.create(),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "body",
         CubeListBuilder.create(),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create(),
         PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create(),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create(),
         PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create(),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 128, 64);
   }
}
