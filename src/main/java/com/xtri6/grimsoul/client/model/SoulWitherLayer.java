package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Soulbound Wither: the Wither's own skeleton with horns, jaws, open ribs and a burning core. */
public final class SoulWitherLayer {
   private SoulWitherLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition shouldersPart = root.addOrReplaceChild(
         "shoulders",
         CubeListBuilder.create()
            .texOffs(44, 35)
            .addBox(-10.0F, 3.9F, -0.5F, 20.0F, 3.0F, 3.0F)
            .texOffs(80, 0)
            .addBox(-13.0F, 2.4F, -1.5F, 5.0F, 5.0F, 5.0F)
            .texOffs(100, 0)
            .addBox(8.0F, 2.4F, -1.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_r0",
         CubeListBuilder.create()
            .texOffs(120, 0)
            .addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F)
            .texOffs(112, 46)
            .addBox(-0.5F, -11.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(-10.5F, 3.4F, 1.0F, 0.1396F, 0.0F, -0.4887F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_r1",
         CubeListBuilder.create()
            .texOffs(28, 15)
            .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
            .texOffs(116, 46)
            .addBox(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(-12.5F, 3.4F, 0.0F, -0.2094F, 0.0F, -1.0123F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_r2",
         CubeListBuilder.create()
            .texOffs(120, 20)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F)
            .texOffs(120, 46)
            .addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(-8.6F, 3.4F, 2.0F, 0.4887F, 0.0F, -0.1745F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_l0",
         CubeListBuilder.create()
            .texOffs(80, 10)
            .addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F)
            .texOffs(124, 46)
            .addBox(-0.5F, -11.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(10.5F, 3.4F, 1.0F, 0.1396F, 0.0F, 0.4887F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_l1",
         CubeListBuilder.create()
            .texOffs(80, 20)
            .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
            .texOffs(40, 47)
            .addBox(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(12.5F, 3.4F, 0.0F, -0.2094F, 0.0F, 1.0123F)
      );
      shouldersPart.addOrReplaceChild(
         "shoulder_spike_l2",
         CubeListBuilder.create()
            .texOffs(28, 23)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F)
            .texOffs(44, 47)
            .addBox(-0.5F, -8.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(8.6F, 3.4F, 2.0F, 0.4887F, 0.0F, 0.1745F)
      );
      PartDefinition ribcagePart = root.addOrReplaceChild(
         "ribcage",
         CubeListBuilder.create()
            .texOffs(68, 0)
            .addBox(0.0F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F)
            .texOffs(48, 47)
            .addBox(-4.0F, 1.5F, 0.5F, 11.0F, 2.0F, 2.0F)
            .texOffs(0, 49)
            .addBox(-4.0F, 4.0F, 0.5F, 11.0F, 2.0F, 2.0F)
            .texOffs(26, 51)
            .addBox(-4.0F, 6.5F, 0.5F, 11.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-2.0F, 6.9F, -0.5F, 0.2042F, 0.0F, 0.0F)
      );
      PartDefinition ribR0Part = ribcagePart.addOrReplaceChild(
         "rib_r0",
         CubeListBuilder.create()
            .texOffs(88, 20)
            .addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-3.8F, 2.5F, 1.5F, 0.0F, 0.3142F, -0.1047F)
      );
      ribR0Part.addOrReplaceChild(
         "rib_tip_r0",
         CubeListBuilder.create()
            .texOffs(80, 41)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, -0.9076F, 0.0F)
      );
      PartDefinition ribL0Part = ribcagePart.addOrReplaceChild(
         "rib_l0",
         CubeListBuilder.create()
            .texOffs(104, 20)
            .addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(6.8F, 2.5F, 1.5F, 0.0F, -0.3142F, 0.1047F)
      );
      ribL0Part.addOrReplaceChild(
         "rib_tip_l0",
         CubeListBuilder.create()
            .texOffs(90, 41)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.9076F, 0.0F)
      );
      PartDefinition ribR1Part = ribcagePart.addOrReplaceChild(
         "rib_r1",
         CubeListBuilder.create()
            .texOffs(0, 24)
            .addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-3.8F, 5.0F, 1.5F, 0.0F, 0.3142F, -0.1745F)
      );
      ribR1Part.addOrReplaceChild(
         "rib_tip_r1",
         CubeListBuilder.create()
            .texOffs(0, 44)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, -0.9076F, 0.0F)
      );
      PartDefinition ribL1Part = ribcagePart.addOrReplaceChild(
         "rib_l1",
         CubeListBuilder.create()
            .texOffs(14, 24)
            .addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(6.8F, 5.0F, 1.5F, 0.0F, -0.3142F, 0.1745F)
      );
      ribL1Part.addOrReplaceChild(
         "rib_tip_l1",
         CubeListBuilder.create()
            .texOffs(10, 44)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, 0.9076F, 0.0F)
      );
      PartDefinition ribR2Part = ribcagePart.addOrReplaceChild(
         "rib_r2",
         CubeListBuilder.create()
            .texOffs(112, 34)
            .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-3.8F, 7.5F, 1.5F, 0.0F, 0.3142F, -0.2443F)
      );
      ribR2Part.addOrReplaceChild(
         "rib_tip_r2",
         CubeListBuilder.create()
            .texOffs(20, 44)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, -0.9076F, 0.0F)
      );
      PartDefinition ribL2Part = ribcagePart.addOrReplaceChild(
         "rib_l2",
         CubeListBuilder.create()
            .texOffs(90, 35)
            .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(6.8F, 7.5F, 1.5F, 0.0F, -0.3142F, 0.2443F)
      );
      ribL2Part.addOrReplaceChild(
         "rib_tip_l2",
         CubeListBuilder.create()
            .texOffs(30, 44)
            .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.9076F, 0.0F)
      );
      ribcagePart.addOrReplaceChild(
         "spine_0",
         CubeListBuilder.create()
            .texOffs(36, 24)
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F)
            .texOffs(112, 50)
            .addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 0.6F, 2.6F, -0.6632F, 0.0F, 0.0F)
      );
      ribcagePart.addOrReplaceChild(
         "spine_1",
         CubeListBuilder.create()
            .texOffs(76, 28)
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.4F)
            .texOffs(120, 50)
            .addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 3.3F, 2.6F, -0.7679F, 0.0F, 0.0F)
      );
      ribcagePart.addOrReplaceChild(
         "spine_2",
         CubeListBuilder.create()
            .texOffs(0, 38)
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.8F)
            .texOffs(52, 51)
            .addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 6.0F, 2.6F, -0.8727F, 0.0F, 0.0F)
      );
      ribcagePart.addOrReplaceChild(
         "spine_3",
         CubeListBuilder.create()
            .texOffs(12, 38)
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.2F, new CubeDeformation(0.03F))
            .texOffs(60, 51)
            .addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 8.7F, 2.6F, -0.9774F, 0.0F, 0.0F)
      );
      ribcagePart.addOrReplaceChild(
         "soul_core",
         CubeListBuilder.create()
            .texOffs(60, 23)
            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(1.5F, 5.0F, -1.8F, 0.0F, 0.7854F, 0.0F)
      );
      PartDefinition tailPart = root.addOrReplaceChild(
         "tail",
         CubeListBuilder.create()
            .texOffs(68, 13)
            .addBox(0.0F, 0.0F, 0.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.04F)),
         PartPose.offsetAndRotation(-2.0F, 16.7F, 1.5F, 0.8325F, 0.0F, 0.0F)
      );
      PartDefinition tailMidPart = tailPart.addOrReplaceChild(
         "tail_mid",
         CubeListBuilder.create()
            .texOffs(60, 14)
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
         PartPose.offsetAndRotation(1.5F, 5.6F, 1.5F, -0.4538F, 0.0F, 0.0F)
      );
      tailMidPart.addOrReplaceChild(
         "tail_blade",
         CubeListBuilder.create()
            .texOffs(88, 10)
            .addBox(-0.5F, 0.0F, -2.5F, 1.0F, 5.0F, 5.0F)
            .texOffs(50, 24)
            .addBox(-0.5F, 5.0F, -1.5F, 1.0F, 4.0F, 3.0F)
            .texOffs(74, 47)
            .addBox(-0.5F, 9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.4189F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "shroud",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-9.0F, 0.0F, 0.0F, 18.0F, 15.0F, 0.0F, new CubeDeformation(0.05F)),
         PartPose.offsetAndRotation(0.0F, 5.8F, 2.8F, 0.2443F, 0.0F, 0.0F)
      );
      PartDefinition centerHeadPart = root.addOrReplaceChild(
         "center_head",
         CubeListBuilder.create()
            .texOffs(36, 0)
            .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 6.0F, 8.0F)
            .texOffs(68, 51)
            .addBox(-3.6F, 1.8F, -4.1F, 1.0F, 2.4F, 1.0F)
            .texOffs(118, 54)
            .addBox(-1.7F, 1.8F, -4.1F, 1.0F, 1.4F, 1.0F)
            .texOffs(122, 54)
            .addBox(0.7F, 1.8F, -4.1F, 1.0F, 1.4F, 1.0F)
            .texOffs(72, 51)
            .addBox(2.6F, 1.8F, -4.1F, 1.0F, 2.4F, 1.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      centerHeadPart.addOrReplaceChild(
         "jaw",
         CubeListBuilder.create()
            .texOffs(0, 15)
            .addBox(-3.5F, 0.2F, -6.6F, 7.0F, 2.0F, 7.0F)
            .texOffs(62, 55)
            .addBox(-3.2F, -1.4F, -6.5F, 0.8F, 1.8F, 0.8F)
            .texOffs(66, 55)
            .addBox(-0.9F, -1.4F, -6.5F, 0.8F, 1.8F, 0.8F)
            .texOffs(70, 55)
            .addBox(1.4F, -1.4F, -6.5F, 0.8F, 1.8F, 0.8F)
            .texOffs(74, 55)
            .addBox(2.4F, -1.4F, -6.5F, 0.8F, 1.8F, 0.8F)
            .texOffs(90, 28)
            .addBox(-2.4F, 0.05F, -6.0F, 4.8F, 0.2F, 5.6F),
         PartPose.offsetAndRotation(0.0F, 1.6F, 2.4F, 0.3491F, 0.0F, 0.0F)
      );
      centerHeadPart.addOrReplaceChild(
         "brow_r",
         CubeListBuilder.create()
            .texOffs(76, 51)
            .addBox(-2.3F, -1.0F, -0.9F, 4.6F, 1.6F, 1.4F),
         PartPose.offsetAndRotation(-2.1F, -1.6F, -4.0F, 0.0F, 0.0F, 0.4189F)
      );
      PartDefinition hornRaPart = centerHeadPart.addOrReplaceChild(
         "horn_ra",
         CubeListBuilder.create()
            .texOffs(24, 38)
            .addBox(-3.3F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F),
         PartPose.offsetAndRotation(-3.4F, -2.6F, 0.6F, 0.0F, -0.2094F, 0.4189F)
      );
      PartDefinition hornRbPart = hornRaPart.addOrReplaceChild(
         "horn_rb",
         CubeListBuilder.create()
            .texOffs(102, 40)
            .addBox(-4.5F, -1.1F, -1.1F, 5.0F, 2.2F, 2.2F),
         PartPose.offsetAndRotation(-4.2F, -0.4F, 0.0F, 0.0F, 0.0F, 0.733F)
      );
      hornRbPart.addOrReplaceChild(
         "horn_rc",
         CubeListBuilder.create()
            .texOffs(90, 51)
            .addBox(-4.7F, -0.7F, -0.7F, 5.0F, 1.4F, 1.4F)
            .texOffs(86, 58)
            .addBox(-7.3F, -0.4F, -0.4F, 3.0F, 0.8F, 0.8F),
         PartPose.offsetAndRotation(-4.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5934F)
      );
      centerHeadPart.addOrReplaceChild(
         "brow_l",
         CubeListBuilder.create()
            .texOffs(0, 53)
            .addBox(-2.3F, -1.0F, -0.9F, 4.6F, 1.6F, 1.4F, new CubeDeformation(0.03F)),
         PartPose.offsetAndRotation(2.1F, -1.6F, -4.0F, 0.0F, 0.0F, -0.4189F)
      );
      PartDefinition hornLaPart = centerHeadPart.addOrReplaceChild(
         "horn_la",
         CubeListBuilder.create()
            .texOffs(40, 41)
            .addBox(0.3F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F),
         PartPose.offsetAndRotation(3.4F, -2.6F, 0.6F, 0.0F, 0.2094F, -0.4189F)
      );
      PartDefinition hornLbPart = hornLaPart.addOrReplaceChild(
         "horn_lb",
         CubeListBuilder.create()
            .texOffs(56, 41)
            .addBox(-0.5F, -1.1F, -1.1F, 5.0F, 2.2F, 2.2F),
         PartPose.offsetAndRotation(4.2F, -0.4F, 0.0F, 0.0F, 0.0F, -0.733F)
      );
      hornLbPart.addOrReplaceChild(
         "horn_lc",
         CubeListBuilder.create()
            .texOffs(104, 54)
            .addBox(-0.3F, -0.7F, -0.7F, 5.0F, 1.4F, 1.4F)
            .texOffs(94, 58)
            .addBox(4.3F, -0.4F, -0.4F, 3.0F, 0.8F, 0.8F),
         PartPose.offsetAndRotation(4.2F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5934F)
      );
      centerHeadPart.addOrReplaceChild(
         "crown_0",
         CubeListBuilder.create()
            .texOffs(118, 40)
            .addBox(-0.6F, -3.4F, -0.6F, 1.2F, 3.4F, 1.2F),
         PartPose.offsetAndRotation(-2.0F, -3.8F, -1.5F, -0.2443F, 0.0F, -0.2443F)
      );
      centerHeadPart.addOrReplaceChild(
         "crown_1",
         CubeListBuilder.create()
            .texOffs(120, 27)
            .addBox(-0.6F, -5.0F, -0.6F, 1.2F, 5.0F, 1.2F),
         PartPose.offsetAndRotation(0.0F, -3.8F, -1.5F, -0.2443F, 0.0F, 0.0F)
      );
      centerHeadPart.addOrReplaceChild(
         "crown_2",
         CubeListBuilder.create()
            .texOffs(72, 41)
            .addBox(-0.6F, -3.4F, -0.6F, 1.2F, 3.4F, 1.2F),
         PartPose.offsetAndRotation(2.0F, -3.8F, -1.5F, -0.2443F, 0.0F, 0.2443F)
      );
      PartDefinition rightHeadPart = root.addOrReplaceChild(
         "right_head",
         CubeListBuilder.create()
            .texOffs(100, 10)
            .addBox(-4.0F, -4.0F, -4.0F, 6.0F, 4.0F, 6.0F)
            .texOffs(78, 55)
            .addBox(-3.6F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F)
            .texOffs(82, 55)
            .addBox(-0.9F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F)
            .texOffs(86, 55)
            .addBox(0.8F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F),
         PartPose.offset(-8.0F, 4.0F, 0.0F)
      );
      rightHeadPart.addOrReplaceChild(
         "jaw_r",
         CubeListBuilder.create()
            .texOffs(0, 31)
            .addBox(-2.6F, 0.2F, -4.7F, 5.2F, 1.6F, 5.0F)
            .texOffs(90, 55)
            .addBox(-2.3F, -1.1F, -4.6F, 0.8F, 1.4F, 0.8F)
            .texOffs(94, 55)
            .addBox(1.5F, -1.1F, -4.6F, 0.8F, 1.4F, 0.8F)
            .texOffs(80, 46)
            .addBox(-1.8F, 0.06F, -4.2F, 3.6F, 0.2F, 4.0F),
         PartPose.offsetAndRotation(-1.0F, -0.2F, 1.0F, 0.4189F, 0.0F, 0.0F)
      );
      PartDefinition sideHornRaPart = rightHeadPart.addOrReplaceChild(
         "side_horn_ra",
         CubeListBuilder.create()
            .texOffs(14, 53)
            .addBox(-2.9F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-3.6F, -3.0F, -0.4F, 0.0F, -0.1745F, 0.5585F)
      );
      sideHornRaPart.addOrReplaceChild(
         "side_horn_rb",
         CubeListBuilder.create()
            .texOffs(26, 55)
            .addBox(-3.6F, -0.6F, -0.6F, 4.0F, 1.2F, 1.2F),
         PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8029F)
      );
      rightHeadPart.addOrReplaceChild(
         "side_brow_ra",
         CubeListBuilder.create()
            .texOffs(0, 57)
            .addBox(-1.6F, -0.7F, -0.7F, 3.2F, 1.2F, 1.0F),
         PartPose.offsetAndRotation(-2.6F, -2.3F, -4.0F, 0.0F, 0.0F, 0.4189F)
      );
      rightHeadPart.addOrReplaceChild(
         "side_brow_rb",
         CubeListBuilder.create()
            .texOffs(10, 57)
            .addBox(-1.6F, -0.7F, -0.7F, 3.2F, 1.2F, 1.0F),
         PartPose.offsetAndRotation(0.6F, -2.3F, -4.0F, 0.0F, 0.0F, -0.4189F)
      );
      PartDefinition leftHeadPart = root.addOrReplaceChild(
         "left_head",
         CubeListBuilder.create()
            .texOffs(36, 14)
            .addBox(-4.0F, -4.0F, -4.0F, 6.0F, 4.0F, 6.0F)
            .texOffs(98, 55)
            .addBox(-3.6F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F)
            .texOffs(20, 57)
            .addBox(-0.9F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F)
            .texOffs(118, 57)
            .addBox(0.8F, -0.2F, -4.1F, 0.8F, 1.6F, 0.8F),
         PartPose.offset(10.0F, 4.0F, 0.0F)
      );
      leftHeadPart.addOrReplaceChild(
         "jaw_l",
         CubeListBuilder.create()
            .texOffs(22, 31)
            .addBox(-2.6F, 0.2F, -4.7F, 5.2F, 1.6F, 5.0F)
            .texOffs(122, 57)
            .addBox(-2.3F, -1.1F, -4.6F, 0.8F, 1.4F, 0.8F)
            .texOffs(62, 58)
            .addBox(1.5F, -1.1F, -4.6F, 0.8F, 1.4F, 0.8F)
            .texOffs(96, 46)
            .addBox(-1.8F, 0.06F, -4.2F, 3.6F, 0.2F, 4.0F),
         PartPose.offsetAndRotation(-1.0F, -0.2F, 1.0F, 0.4189F, 0.0F, 0.0F)
      );
      PartDefinition sideHornLaPart = leftHeadPart.addOrReplaceChild(
         "side_horn_la",
         CubeListBuilder.create()
            .texOffs(38, 55)
            .addBox(-0.1F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(1.6F, -3.0F, -0.4F, 0.0F, 0.1745F, -0.5585F)
      );
      sideHornLaPart.addOrReplaceChild(
         "side_horn_lb",
         CubeListBuilder.create()
            .texOffs(50, 55)
            .addBox(-0.4F, -0.6F, -0.6F, 4.0F, 1.2F, 1.2F),
         PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8029F)
      );
      leftHeadPart.addOrReplaceChild(
         "side_brow_la",
         CubeListBuilder.create()
            .texOffs(66, 58)
            .addBox(-1.6F, -0.7F, -0.7F, 3.2F, 1.2F, 1.0F),
         PartPose.offsetAndRotation(-2.6F, -2.3F, -4.0F, 0.0F, 0.0F, 0.4189F)
      );
      leftHeadPart.addOrReplaceChild(
         "side_brow_lb",
         CubeListBuilder.create()
            .texOffs(76, 58)
            .addBox(-1.6F, -0.7F, -0.7F, 3.2F, 1.2F, 1.0F),
         PartPose.offsetAndRotation(0.6F, -2.3F, -4.0F, 0.0F, 0.0F, -0.4189F)
      );
      return LayerDefinition.create(mesh, 128, 64);
   }
}
