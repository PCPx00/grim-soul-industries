package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Soul Steel chestplate: open ribs, spiked shoulders, clawed gauntlets and a torn coat. */
public final class SoulChestplateLayer {
   private SoulChestplateLayer() {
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
      PartDefinition bodyPart = root.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.0F))
            .texOffs(92, 24)
            .addBox(-3.6F, 1.6F, -3.5F, 7.2F, 8.0F, 0.8F)
            .texOffs(110, 42)
            .addBox(-1.6F, 3.0F, -4.5F, 3.2F, 3.6F, 1.6F)
            .texOffs(50, 48)
            .addBox(-1.1F, 0.6F, -4.6F, 2.2F, 1.6F, 1.4F)
            .texOffs(60, 48)
            .addBox(-0.8F, 6.9F, -4.7F, 1.6F, 1.9F, 1.2F)
            .texOffs(0, 26)
            .addBox(-5.3F, 10.7F, -3.3F, 10.6F, 1.1F, 6.6F)
            .texOffs(110, 48)
            .addBox(-0.9F, 0.8F, 3.0F, 1.8F, 1.7F, 1.5F)
            .texOffs(118, 48)
            .addBox(-1.0F, 3.4F, 3.0F, 2.0F, 1.7F, 1.5F)
            .texOffs(0, 49)
            .addBox(-0.9F, 6.0F, 3.0F, 1.8F, 1.7F, 1.5F)
            .texOffs(8, 49)
            .addBox(-1.0F, 8.6F, 3.0F, 2.0F, 1.7F, 1.5F)
            .texOffs(110, 0)
            .addBox(-3.8F, 1.4F, 2.9F, 7.6F, 8.6F, 0.5F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "rib_r0",
         CubeListBuilder.create()
            .texOffs(16, 49)
            .addBox(0.0F, 0.0F, -1.3F, 3.7F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(-4.9F, 1.4F, -3.6F, 0.0F, 0.2269F, -0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "rib_l0",
         CubeListBuilder.create()
            .texOffs(28, 49)
            .addBox(-3.7F, 0.0F, -1.3F, 3.7F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(4.9F, 1.4F, -3.6F, 0.0F, -0.2269F, 0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "rib_r1",
         CubeListBuilder.create()
            .texOffs(96, 49)
            .addBox(0.0F, 0.0F, -1.3F, 3.7F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(-4.9F, 4.1F, -3.6F, 0.0F, 0.2269F, -0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "rib_l1",
         CubeListBuilder.create()
            .texOffs(68, 50)
            .addBox(-3.7F, 0.0F, -1.3F, 3.7F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(4.9F, 4.1F, -3.6F, 0.0F, -0.2269F, 0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "rib_r2",
         CubeListBuilder.create()
            .texOffs(80, 50)
            .addBox(0.0F, 0.0F, -1.3F, 3.2F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(-4.4F, 6.8F, -3.6F, 0.0F, 0.2269F, -0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "rib_l2",
         CubeListBuilder.create()
            .texOffs(40, 52)
            .addBox(-3.2F, 0.0F, -1.3F, 3.2F, 1.1F, 1.3F),
         PartPose.offsetAndRotation(4.4F, 6.8F, -3.6F, 0.0F, -0.2269F, 0.1571F)
      );
      bodyPart.addOrReplaceChild(
         "collar_r",
         CubeListBuilder.create()
            .texOffs(110, 10)
            .addBox(-0.6F, -3.2F, -3.2F, 1.2F, 3.6F, 5.6F),
         PartPose.offsetAndRotation(-4.4F, 0.6F, 0.8F, 0.0F, 0.0F, -0.2793F)
      );
      bodyPart.addOrReplaceChild(
         "collar_l",
         CubeListBuilder.create()
            .texOffs(56, 13)
            .addBox(-0.6F, -3.2F, -3.2F, 1.2F, 3.6F, 5.6F),
         PartPose.offsetAndRotation(4.4F, 0.6F, 0.8F, 0.0F, 0.0F, 0.2793F)
      );
      bodyPart.addOrReplaceChild(
         "collar_b",
         CubeListBuilder.create()
            .texOffs(0, 43)
            .addBox(-4.6F, -3.6F, -0.4F, 9.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(0.0F, 0.6F, 3.0F, -0.2793F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "coat_back",
         CubeListBuilder.create()
            .texOffs(56, 0)
            .addBox(-4.8F, 0.0F, -0.4F, 9.6F, 12.0F, 0.9F),
         PartPose.offset(0.0F, 11.6F, 2.6F)
      );
      bodyPart.addOrReplaceChild(
         "coat_front",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.8F, 0.0F, -0.5F, 3.6F, 9.0F, 0.9F)
            .texOffs(10, 16)
            .addBox(1.2F, 0.0F, -0.5F, 3.6F, 9.0F, 0.9F),
         PartPose.offset(0.0F, 11.6F, -2.6F)
      );
      PartDefinition rightArmPart = root.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create()
            .texOffs(24, 0)
            .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.62F))
            .texOffs(20, 16)
            .addBox(-3.0F, 4.0F, -2.0F, 4.0F, 5.4F, 4.0F, new CubeDeformation(0.95F))
            .texOffs(0, 35)
            .addBox(-4.1F, 2.7F, -3.1F, 6.2F, 0.9F, 6.2F),
         PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      PartDefinition padRPart = rightArmPart.addOrReplaceChild(
         "pad_r",
         CubeListBuilder.create()
            .texOffs(78, 0)
            .addBox(-3.6F, -2.2F, -3.6F, 7.2F, 3.6F, 7.2F)
            .texOffs(92, 33)
            .addBox(-3.9F, 1.0F, -3.9F, 7.8F, 1.0F, 7.8F)
            .texOffs(36, 23)
            .addBox(-3.1F, 1.8F, -3.1F, 6.2F, 2.2F, 6.2F)
            .texOffs(52, 52)
            .addBox(-1.4F, -2.7F, -1.4F, 2.8F, 0.8F, 2.8F),
         PartPose.offsetAndRotation(-1.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1745F)
      );
      PartDefinition padRs0Part = padRPart.addOrReplaceChild(
         "pad_rs0",
         CubeListBuilder.create()
            .texOffs(28, 35)
            .addBox(-0.8F, -4.4F, -0.8F, 1.6F, 4.4F, 1.6F),
         PartPose.offsetAndRotation(-2.4F, -1.6F, -1.9F, 0.0F, 0.0F, -0.5934F)
      );
      padRs0Part.addOrReplaceChild(
         "pad_rt0",
         CubeListBuilder.create()
            .texOffs(92, 50)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -4.1F, 0.0F, 0.0F, 0.0F, 0.384F)
      );
      PartDefinition padRs1Part = padRPart.addOrReplaceChild(
         "pad_rs1",
         CubeListBuilder.create()
            .texOffs(34, 43)
            .addBox(-0.8F, -3.6F, -0.8F, 1.6F, 3.6F, 1.6F),
         PartPose.offsetAndRotation(-2.6F, -1.6F, 1.8F, 0.0F, 0.0F, -0.6981F)
      );
      padRs1Part.addOrReplaceChild(
         "pad_rt1",
         CubeListBuilder.create()
            .texOffs(64, 52)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -3.3F, 0.0F, 0.0F, 0.0F, 0.384F)
      );
      PartDefinition padRs2Part = padRPart.addOrReplaceChild(
         "pad_rs2",
         CubeListBuilder.create()
            .texOffs(50, 43)
            .addBox(-0.8F, -2.6F, -0.8F, 1.6F, 2.6F, 1.6F),
         PartPose.offsetAndRotation(-0.2F, -1.6F, 2.6F, 0.0F, 0.0F, -0.2094F)
      );
      padRs2Part.addOrReplaceChild(
         "pad_rt2",
         CubeListBuilder.create()
            .texOffs(108, 52)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -2.3F, 0.0F, 0.0F, 0.0F, 0.384F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r0",
         CubeListBuilder.create()
            .texOffs(112, 52)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(-3.6F, 9.6F, -1.8F, 0.0F, 0.0F, 0.2443F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r1",
         CubeListBuilder.create()
            .texOffs(116, 52)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(-3.6F, 9.6F, 0.0F, 0.0F, 0.0F, 0.2443F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r2",
         CubeListBuilder.create()
            .texOffs(120, 52)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(-3.6F, 9.6F, 1.8F, 0.0F, 0.0F, 0.2443F)
      );
      rightArmPart.addOrReplaceChild(
         "blade_r",
         CubeListBuilder.create()
            .texOffs(28, 42)
            .addBox(-0.4F, -5.0F, -0.7F, 0.8F, 5.0F, 1.4F),
         PartPose.offsetAndRotation(-3.8F, 7.6F, 0.0F, 0.0F, 0.0F, -0.4189F)
      );
      PartDefinition leftArmPart = root.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create()
            .texOffs(40, 0)
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.62F))
            .texOffs(110, 20)
            .addBox(-1.0F, 4.0F, -2.0F, 4.0F, 5.4F, 4.0F, new CubeDeformation(0.95F))
            .texOffs(68, 42)
            .addBox(-2.1F, 2.7F, -3.1F, 6.2F, 0.9F, 6.2F),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      PartDefinition padLPart = leftArmPart.addOrReplaceChild(
         "pad_l",
         CubeListBuilder.create()
            .texOffs(78, 12)
            .addBox(-3.6F, -2.2F, -3.6F, 7.2F, 3.6F, 7.2F)
            .texOffs(36, 34)
            .addBox(-3.9F, 1.0F, -3.9F, 7.8F, 1.0F, 7.8F)
            .texOffs(64, 24)
            .addBox(-3.1F, 1.8F, -3.1F, 6.2F, 2.2F, 6.2F)
            .texOffs(0, 53)
            .addBox(-1.4F, -2.7F, -1.4F, 2.8F, 0.8F, 2.8F),
         PartPose.offsetAndRotation(1.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1745F)
      );
      PartDefinition padLs0Part = padLPart.addOrReplaceChild(
         "pad_ls0",
         CubeListBuilder.create()
            .texOffs(96, 42)
            .addBox(-0.8F, -4.4F, -0.8F, 1.6F, 4.4F, 1.6F),
         PartPose.offsetAndRotation(2.4F, -1.6F, -1.9F, 0.0F, 0.0F, 0.5934F)
      );
      padLs0Part.addOrReplaceChild(
         "pad_lt0",
         CubeListBuilder.create()
            .texOffs(124, 52)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -4.1F, 0.0F, 0.0F, 0.0F, -0.384F)
      );
      PartDefinition padLs1Part = padLPart.addOrReplaceChild(
         "pad_ls1",
         CubeListBuilder.create()
            .texOffs(42, 43)
            .addBox(-0.8F, -3.6F, -0.8F, 1.6F, 3.6F, 1.6F),
         PartPose.offsetAndRotation(2.6F, -1.6F, 1.8F, 0.0F, 0.0F, 0.6981F)
      );
      padLs1Part.addOrReplaceChild(
         "pad_lt1",
         CubeListBuilder.create()
            .texOffs(12, 53)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -3.3F, 0.0F, 0.0F, 0.0F, -0.384F)
      );
      PartDefinition padLs2Part = padLPart.addOrReplaceChild(
         "pad_ls2",
         CubeListBuilder.create()
            .texOffs(58, 43)
            .addBox(-0.8F, -2.6F, -0.8F, 1.6F, 2.6F, 1.6F),
         PartPose.offsetAndRotation(0.2F, -1.6F, 2.6F, 0.0F, 0.0F, 0.2094F)
      );
      padLs2Part.addOrReplaceChild(
         "pad_lt2",
         CubeListBuilder.create()
            .texOffs(16, 53)
            .addBox(-0.45F, -2.0F, -0.45F, 0.9F, 2.2F, 0.9F),
         PartPose.offsetAndRotation(0.0F, -2.3F, 0.0F, 0.0F, 0.0F, -0.384F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l0",
         CubeListBuilder.create()
            .texOffs(20, 53)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(3.6F, 9.6F, -1.8F, 0.0F, 0.0F, -0.2443F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l1",
         CubeListBuilder.create()
            .texOffs(24, 53)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(3.6F, 9.6F, 0.0F, 0.0F, 0.0F, -0.2443F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l2",
         CubeListBuilder.create()
            .texOffs(28, 53)
            .addBox(-0.45F, 0.0F, -0.5F, 0.9F, 2.8F, 1.0F),
         PartPose.offsetAndRotation(3.6F, 9.6F, 1.8F, 0.0F, 0.0F, -0.2443F)
      );
      leftArmPart.addOrReplaceChild(
         "blade_l",
         CubeListBuilder.create()
            .texOffs(104, 42)
            .addBox(-0.4F, -5.0F, -0.7F, 0.8F, 5.0F, 1.4F),
         PartPose.offsetAndRotation(3.8F, 7.6F, 0.0F, 0.0F, 0.0F, 0.4189F)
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
      return LayerDefinition.create(mesh, 128, 128);
   }
}
