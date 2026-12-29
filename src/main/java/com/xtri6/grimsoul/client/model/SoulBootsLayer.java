package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The clawed Soul Steel boots. */
public final class SoulBootsLayer {
   private SoulBootsLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(
         "head",
         CubeListBuilder.create(),
         PartPose.offset(0.0F, 0.0F, 0.0F)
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
      PartDefinition rightLegPart = root.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, 6.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.92F))
            .texOffs(32, 0)
            .addBox(-3.1F, 4.6F, -3.1F, 6.2F, 1.0F, 6.2F)
            .texOffs(0, 10)
            .addBox(-2.7F, 10.4F, -4.4F, 5.4F, 2.3F, 3.4F)
            .texOffs(20, 23)
            .addBox(-0.8F, 7.6F, -3.5F, 1.6F, 2.0F, 0.8F),
         PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      rightLegPart.addOrReplaceChild(
         "toe_r0",
         CubeListBuilder.create()
            .texOffs(40, 16)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(-1.72F, 11.5F, -4.2F, 0.3142F, 0.1396F, 0.0F)
      );
      rightLegPart.addOrReplaceChild(
         "toe_r1",
         CubeListBuilder.create()
            .texOffs(50, 16)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(-0.3F, 11.5F, -4.2F, 0.3142F, 0.0F, 0.0F)
      );
      rightLegPart.addOrReplaceChild(
         "toe_r2",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(1.12F, 11.5F, -4.2F, 0.3142F, -0.1396F, 0.0F)
      );
      rightLegPart.addOrReplaceChild(
         "spur_r",
         CubeListBuilder.create()
            .texOffs(10, 17)
            .addBox(-0.6F, -0.6F, 0.0F, 1.2F, 1.2F, 3.0F),
         PartPose.offsetAndRotation(-0.2F, 8.4F, 2.8F, 0.9076F, 0.0F, 0.0F)
      );
      PartDefinition leftLegPart = root.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create()
            .texOffs(16, 0)
            .addBox(-2.0F, 6.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.95F))
            .texOffs(32, 8)
            .addBox(-3.13F, 4.57F, -3.13F, 6.26F, 1.0F, 6.26F)
            .texOffs(20, 16)
            .addBox(-2.7F, 10.37F, -4.43F, 5.4F, 2.33F, 3.43F)
            .texOffs(26, 23)
            .addBox(-0.8F, 7.6F, -3.5F, 1.6F, 2.0F, 0.8F),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      leftLegPart.addOrReplaceChild(
         "toe_l0",
         CubeListBuilder.create()
            .texOffs(40, 21)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(-1.12F, 11.5F, -4.2F, 0.3142F, 0.1396F, 0.0F)
      );
      leftLegPart.addOrReplaceChild(
         "toe_l1",
         CubeListBuilder.create()
            .texOffs(50, 21)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(0.3F, 11.5F, -4.2F, 0.3142F, 0.0F, 0.0F)
      );
      leftLegPart.addOrReplaceChild(
         "toe_l2",
         CubeListBuilder.create()
            .texOffs(0, 22)
            .addBox(-0.55F, -0.7F, -2.2F, 1.1F, 1.4F, 2.4F),
         PartPose.offsetAndRotation(1.72F, 11.5F, -4.2F, 0.3142F, -0.1396F, 0.0F)
      );
      leftLegPart.addOrReplaceChild(
         "spur_l",
         CubeListBuilder.create()
            .texOffs(10, 22)
            .addBox(-0.6F, -0.6F, 0.0F, 1.2F, 1.2F, 3.0F),
         PartPose.offsetAndRotation(0.2F, 8.4F, 2.8F, 0.9076F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 64, 64);
   }
}
