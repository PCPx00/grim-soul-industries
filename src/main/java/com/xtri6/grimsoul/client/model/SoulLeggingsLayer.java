package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Soul Steel leggings with bone knees and a skull buckle. */
public final class SoulLeggingsLayer {
   private SoulLeggingsLayer() {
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
         CubeListBuilder.create()
            .texOffs(32, 11)
            .addBox(-4.0F, 8.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.55F))
            .texOffs(0, 16)
            .addBox(-4.7F, 9.6F, -2.7F, 9.4F, 2.0F, 5.4F)
            .texOffs(32, 19)
            .addBox(-2.5F, 9.4F, -4.8F, 5.0F, 4.0F, 2.0F),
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
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
         PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      rightLegPart.addOrReplaceChild(
         "thigh_r",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-0.6F, 0.0F, -2.6F, 1.2F, 5.0F, 5.2F),
         PartPose.offsetAndRotation(-2.3F, 0.2F, 0.0F, 0.0F, 0.0F, 0.1222F)
      );
      PartDefinition kneeRPart = rightLegPart.addOrReplaceChild(
         "knee_r",
         CubeListBuilder.create()
            .texOffs(46, 19)
            .addBox(-1.9F, -1.5F, -0.9F, 3.8F, 3.4F, 1.4F)
            .texOffs(58, 19)
            .addBox(-0.8F, -0.7F, -1.5F, 1.6F, 1.6F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 5.2F, -2.7F, -0.1396F, 0.0F, 0.0F)
      );
      kneeRPart.addOrReplaceChild(
         "kspike_r",
         CubeListBuilder.create()
            .texOffs(58, 11)
            .addBox(-0.55F, -2.2F, -0.5F, 1.1F, 2.4F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -1.2F, -0.4F, -0.4887F, 0.0F, 0.0F)
      );
      PartDefinition leftLegPart = root.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create()
            .texOffs(16, 0)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.53F)),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      leftLegPart.addOrReplaceChild(
         "thigh_l",
         CubeListBuilder.create()
            .texOffs(48, 0)
            .addBox(-0.6F, 0.0F, -2.6F, 1.2F, 5.0F, 5.2F),
         PartPose.offsetAndRotation(2.3F, 0.2F, 0.0F, 0.0F, 0.0F, -0.1222F)
      );
      PartDefinition kneeLPart = leftLegPart.addOrReplaceChild(
         "knee_l",
         CubeListBuilder.create()
            .texOffs(0, 24)
            .addBox(-1.9F, -1.5F, -0.9F, 3.8F, 3.4F, 1.4F)
            .texOffs(58, 22)
            .addBox(-0.8F, -0.7F, -1.5F, 1.6F, 1.6F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 5.2F, -2.7F, -0.1396F, 0.0F, 0.0F)
      );
      kneeLPart.addOrReplaceChild(
         "kspike_l",
         CubeListBuilder.create()
            .texOffs(58, 15)
            .addBox(-0.55F, -2.2F, -0.5F, 1.1F, 2.4F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -1.2F, -0.4F, -0.4887F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 64, 64);
   }
}
