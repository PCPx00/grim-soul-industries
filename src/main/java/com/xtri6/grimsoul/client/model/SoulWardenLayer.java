package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Soulbound Warden: the Warden's own body with a split face, tusks, spines and claws. */
public final class SoulWardenLayer {
   private SoulWardenLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition bonePart = root.addOrReplaceChild(
         "bone",
         CubeListBuilder.create(),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition bodyPart = bonePart.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-9.0F, -13.0F, -4.0F, 18.0F, 21.0F, 11.0F),
         PartPose.offset(0.0F, -21.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "right_ribcage",
         CubeListBuilder.create()
            .texOffs(174, 0)
            .addBox(-2.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F, new CubeDeformation(0.05F)),
         PartPose.offset(-7.0F, -2.0F, -4.0F)
      );
      bodyPart.addOrReplaceChild(
         "left_ribcage",
         CubeListBuilder.create()
            .texOffs(192, 0).mirror()
            .addBox(-7.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F, new CubeDeformation(0.09F)).mirror(false),
         PartPose.offset(7.0F, -2.0F, -4.0F)
      );
      bodyPart.addOrReplaceChild(
         "back_spike_0",
         CubeListBuilder.create()
            .texOffs(178, 40)
            .addBox(-2.0F, -6.05F, -2.0F, 4.0F, 6.05F, 4.0F, new CubeDeformation(0.03F))
            .texOffs(38, 62)
            .addBox(-1.0F, -11.0F, -1.0F, 2.0F, 4.95F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -11.0F, 6.0F, -1.0821F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "back_spike_1",
         CubeListBuilder.create()
            .texOffs(104, 32)
            .addBox(-2.0F, -7.15F, -2.0F, 4.0F, 7.15F, 4.0F)
            .texOffs(30, 53)
            .addBox(-1.0F, -13.0F, -1.0F, 2.0F, 5.85F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -6.0F, 6.0F, -0.9774F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "back_spike_2",
         CubeListBuilder.create()
            .texOffs(88, 49)
            .addBox(-2.0F, -6.05F, -2.0F, 4.0F, 6.05F, 4.0F, new CubeDeformation(0.03F))
            .texOffs(46, 62)
            .addBox(-1.0F, -11.0F, -1.0F, 2.0F, 4.95F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, -0.8378F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "back_spike_3",
         CubeListBuilder.create()
            .texOffs(134, 56)
            .addBox(-2.0F, -4.4F, -2.0F, 4.0F, 4.4F, 4.0F, new CubeDeformation(0.06F))
            .texOffs(198, 64)
            .addBox(-1.0F, -8.0F, -1.0F, 2.0F, 3.6F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, 6.0F, -0.6981F, 0.0F, 0.0F)
      );
      bodyPart.addOrReplaceChild(
         "back_side_r0",
         CubeListBuilder.create()
            .texOffs(134, 45)
            .addBox(-1.5F, -8.0F, -1.5F, 3.0F, 8.0F, 3.0F),
         PartPose.offsetAndRotation(-5.5F, -9.0F, 6.0F, -1.0123F, 0.0F, -0.4538F)
      );
      bodyPart.addOrReplaceChild(
         "back_side_r1",
         CubeListBuilder.create()
            .texOffs(242, 50)
            .addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F),
         PartPose.offsetAndRotation(-5.5F, -2.0F, 6.0F, -1.0123F, 0.0F, -0.4538F)
      );
      bodyPart.addOrReplaceChild(
         "back_side_l0",
         CubeListBuilder.create()
            .texOffs(230, 50)
            .addBox(-1.5F, -8.0F, -1.5F, 3.0F, 8.0F, 3.0F),
         PartPose.offsetAndRotation(5.5F, -9.0F, 6.0F, -1.0123F, 0.0F, 0.4538F)
      );
      bodyPart.addOrReplaceChild(
         "back_side_l1",
         CubeListBuilder.create()
            .texOffs(178, 51)
            .addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F),
         PartPose.offsetAndRotation(5.5F, -2.0F, 6.0F, -1.0123F, 0.0F, 0.4538F)
      );
      PartDefinition headPart = bodyPart.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(122, 0)
            .addBox(-8.0F, -16.0F, -5.0F, 16.0F, 16.0F, 10.0F)
            .texOffs(206, 64)
            .addBox(-7.0F, -2.6F, -6.0F, 1.6F, 4.0F, 1.6F)
            .texOffs(64, 69)
            .addBox(-4.4F, -2.6F, -6.0F, 1.6F, 3.0F, 1.6F)
            .texOffs(72, 69)
            .addBox(-1.9F, -2.6F, -6.0F, 1.6F, 2.4F, 1.6F)
            .texOffs(168, 69)
            .addBox(0.6F, -2.6F, -6.0F, 1.6F, 2.4F, 1.6F)
            .texOffs(176, 69)
            .addBox(3.0F, -2.6F, -6.0F, 1.6F, 3.0F, 1.6F)
            .texOffs(214, 64)
            .addBox(5.4F, -2.6F, -6.0F, 1.6F, 4.0F, 1.6F),
         PartPose.offset(0.0F, -13.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "jaw",
         CubeListBuilder.create()
            .texOffs(40, 49)
            .addBox(-7.5F, 1.5F, -8.5F, 15.0F, 4.0F, 9.0F)
            .texOffs(88, 60)
            .addBox(-7.2F, -4.2F, -8.8F, 2.0F, 6.0F, 2.0F)
            .texOffs(222, 64)
            .addBox(-4.2F, -1.6F, -8.8F, 1.6F, 3.4F, 1.6F)
            .texOffs(230, 69)
            .addBox(-1.0F, -0.8F, -8.8F, 1.6F, 2.6F, 1.6F)
            .texOffs(0, 65)
            .addBox(2.2F, -1.6F, -8.8F, 1.6F, 3.4F, 1.6F)
            .texOffs(96, 60)
            .addBox(5.2F, -4.2F, -8.8F, 2.0F, 6.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -2.2F, 1.0F, 0.2967F, 0.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "right_tendril",
         CubeListBuilder.create()
            .texOffs(198, 38)
            .addBox(-16.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.05F)),
         PartPose.offset(-8.0F, -12.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "left_tendril",
         CubeListBuilder.create()
            .texOffs(146, 40)
            .addBox(0.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.05F)),
         PartPose.offset(8.0F, -12.0F, 0.0F)
      );
      headPart.addOrReplaceChild(
         "crown_0",
         CubeListBuilder.create()
            .texOffs(150, 56)
            .addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F)
            .texOffs(8, 65)
            .addBox(-0.8F, -10.0F, -0.8F, 1.6F, 4.0F, 1.6F),
         PartPose.offsetAndRotation(-6.0F, -15.5F, 0.0F, -0.1745F, 0.0F, -0.4189F)
      );
      headPart.addOrReplaceChild(
         "crown_1",
         CubeListBuilder.create()
            .texOffs(230, 38)
            .addBox(-1.5F, -8.4F, -1.5F, 3.0F, 8.4F, 3.0F)
            .texOffs(242, 60)
            .addBox(-0.8F, -14.0F, -0.8F, 1.6F, 5.6F, 1.6F),
         PartPose.offsetAndRotation(-2.4F, -15.5F, 0.0F, -0.2793F, 0.0F, -0.1396F)
      );
      headPart.addOrReplaceChild(
         "crown_2",
         CubeListBuilder.create()
            .texOffs(242, 38)
            .addBox(-1.5F, -8.4F, -1.5F, 3.0F, 8.4F, 3.0F)
            .texOffs(30, 61)
            .addBox(-0.8F, -14.0F, -0.8F, 1.6F, 5.6F, 1.6F),
         PartPose.offsetAndRotation(2.4F, -15.5F, 0.0F, -0.2793F, 0.0F, 0.1396F)
      );
      headPart.addOrReplaceChild(
         "crown_3",
         CubeListBuilder.create()
            .texOffs(162, 56)
            .addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F)
            .texOffs(16, 65)
            .addBox(-0.8F, -10.0F, -0.8F, 1.6F, 4.0F, 1.6F),
         PartPose.offsetAndRotation(6.0F, -15.5F, 0.0F, -0.1745F, 0.0F, 0.4189F)
      );
      PartDefinition rightArmPart = bodyPart.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F)
            .texOffs(64, 32)
            .addBox(-5.0F, -1.5F, -5.0F, 10.0F, 7.0F, 10.0F, new CubeDeformation(0.05F))
            .texOffs(210, 0)
            .addBox(-4.6F, 17.0F, -4.6F, 9.2F, 9.0F, 9.2F),
         PartPose.offset(-13.0F, -13.0F, 1.0F)
      );
      rightArmPart.addOrReplaceChild(
         "arm_spike_r0",
         CubeListBuilder.create()
            .texOffs(104, 57)
            .addBox(-1.5F, -5.5F, -1.5F, 3.0F, 5.5F, 3.0F)
            .texOffs(54, 62)
            .addBox(-0.8F, -10.0F, -0.8F, 1.6F, 4.5F, 1.6F),
         PartPose.offsetAndRotation(-2.5F, -1.0F, -1.0F, -0.1047F, 0.0F, -0.384F)
      );
      rightArmPart.addOrReplaceChild(
         "arm_spike_r1",
         CubeListBuilder.create()
            .texOffs(174, 61)
            .addBox(-1.5F, -4.4F, -1.5F, 3.0F, 4.4F, 3.0F)
            .texOffs(128, 65)
            .addBox(-0.8F, -8.0F, -0.8F, 1.6F, 3.6F, 1.6F),
         PartPose.offsetAndRotation(-4.4F, -1.0F, 1.0F, 0.1745F, 0.0F, -0.8029F)
      );
      rightArmPart.addOrReplaceChild(
         "arm_spike_r2",
         CubeListBuilder.create()
            .texOffs(62, 62)
            .addBox(-1.5F, -3.85F, -1.5F, 3.0F, 3.85F, 3.0F)
            .texOffs(136, 65)
            .addBox(-0.8F, -7.0F, -0.8F, 1.6F, 3.15F, 1.6F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 3.0F, 0.384F, 0.0F, -0.0698F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r0",
         CubeListBuilder.create()
            .texOffs(144, 65)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(152, 65)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(-2.8F, 27.0F, -2.6F, -0.3491F, 0.0F, 0.1955F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r1",
         CubeListBuilder.create()
            .texOffs(160, 65)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(104, 66)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(0.0F, 27.0F, -2.6F, -0.3491F, 0.0F, 0.0F)
      );
      rightArmPart.addOrReplaceChild(
         "claw_r2",
         CubeListBuilder.create()
            .texOffs(112, 66)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(120, 66)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(2.8F, 27.0F, -2.6F, -0.3491F, 0.0F, -0.1955F)
      );
      rightArmPart.addOrReplaceChild(
         "elbow_r",
         CubeListBuilder.create()
            .texOffs(190, 54)
            .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 8.0F),
         PartPose.offsetAndRotation(-3.6F, 17.0F, 2.0F, 0.6632F, 0.0F, 0.3491F)
      );
      PartDefinition leftArmPart = bodyPart.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F)
            .texOffs(0, 36)
            .addBox(-5.0F, -1.5F, -5.0F, 10.0F, 7.0F, 10.0F, new CubeDeformation(0.05F))
            .texOffs(210, 19)
            .addBox(-4.6F, 17.0F, -4.6F, 9.2F, 9.0F, 9.2F),
         PartPose.offset(13.0F, -13.0F, 1.0F)
      );
      leftArmPart.addOrReplaceChild(
         "arm_spike_l0",
         CubeListBuilder.create()
            .texOffs(116, 57)
            .addBox(-1.5F, -5.5F, -1.5F, 3.0F, 5.5F, 3.0F)
            .texOffs(74, 62)
            .addBox(-0.8F, -10.0F, -0.8F, 1.6F, 4.5F, 1.6F),
         PartPose.offsetAndRotation(2.5F, -1.0F, -1.0F, -0.1047F, 0.0F, 0.384F)
      );
      leftArmPart.addOrReplaceChild(
         "arm_spike_l1",
         CubeListBuilder.create()
            .texOffs(230, 61)
            .addBox(-1.5F, -4.4F, -1.5F, 3.0F, 4.4F, 3.0F)
            .texOffs(82, 68)
            .addBox(-0.8F, -8.0F, -0.8F, 1.6F, 3.6F, 1.6F),
         PartPose.offsetAndRotation(4.4F, -1.0F, 1.0F, 0.1745F, 0.0F, 0.8029F)
      );
      leftArmPart.addOrReplaceChild(
         "arm_spike_l2",
         CubeListBuilder.create()
            .texOffs(186, 64)
            .addBox(-1.5F, -3.85F, -1.5F, 3.0F, 3.85F, 3.0F)
            .texOffs(90, 68)
            .addBox(-0.8F, -7.0F, -0.8F, 1.6F, 3.15F, 1.6F),
         PartPose.offsetAndRotation(0.0F, -1.0F, 3.0F, 0.384F, 0.0F, 0.0698F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l0",
         CubeListBuilder.create()
            .texOffs(242, 68)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(24, 69)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(-2.8F, 27.0F, -2.6F, -0.3491F, 0.0F, 0.1955F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l1",
         CubeListBuilder.create()
            .texOffs(32, 69)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(40, 69)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(0.0F, 27.0F, -2.6F, -0.3491F, 0.0F, 0.0F)
      );
      leftArmPart.addOrReplaceChild(
         "claw_l2",
         CubeListBuilder.create()
            .texOffs(48, 69)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(56, 69)
            .addBox(-0.6F, 4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
         PartPose.offsetAndRotation(2.8F, 27.0F, -2.6F, -0.3491F, 0.0F, -0.1955F)
      );
      leftArmPart.addOrReplaceChild(
         "elbow_l",
         CubeListBuilder.create()
            .texOffs(210, 54)
            .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 8.0F),
         PartPose.offsetAndRotation(3.6F, 17.0F, 2.0F, 0.6632F, 0.0F, -0.3491F)
      );
      bonePart.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create()
            .texOffs(174, 21)
            .addBox(-3.1F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F)
            .texOffs(104, 45)
            .addBox(-3.6F, 9.0F, -3.6F, 7.0F, 4.0F, 7.2F, new CubeDeformation(0.05F))
            .texOffs(198, 70)
            .addBox(-2.5F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F)
            .texOffs(208, 70)
            .addBox(-0.3F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F)
            .texOffs(218, 70)
            .addBox(1.9F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F),
         PartPose.offset(-5.9F, -13.0F, 0.0F)
      );
      bonePart.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create()
            .texOffs(122, 26)
            .addBox(-2.9F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F)
            .texOffs(0, 53)
            .addBox(-3.4F, 9.0F, -3.6F, 7.0F, 4.0F, 7.2F, new CubeDeformation(0.05F))
            .texOffs(0, 71)
            .addBox(-2.7F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F)
            .texOffs(10, 71)
            .addBox(-0.5F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F)
            .texOffs(128, 71)
            .addBox(1.7F, 11.0F, -6.0F, 1.2F, 2.0F, 2.6F),
         PartPose.offset(5.9F, -13.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 256, 128);
   }
}
