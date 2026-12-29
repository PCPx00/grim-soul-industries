package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Soul Scythe in 3D: a short bent shaft and a curved blade. */
public final class SoulScytheLayer {
   private SoulScytheLayer() {
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition shaftPart = root.addOrReplaceChild(
         "shaft",
         CubeListBuilder.create(),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition shaft0Part = shaftPart.addOrReplaceChild(
         "shaft_0",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-0.8F, -5.0F, -0.8F, 1.6F, 7.0F, 1.6F)
            .texOffs(46, 6)
            .addBox(-1.0F, -3.4F, -1.0F, 2.0F, 0.9F, 2.0F)
            .texOffs(54, 6)
            .addBox(-1.0F, 0.6F, -1.0F, 2.0F, 0.9F, 2.0F),
         PartPose.offset(0.0F, -1.0F, 0.0F)
      );
      PartDefinition shaft1Part = shaft0Part.addOrReplaceChild(
         "shaft_1",
         CubeListBuilder.create()
            .texOffs(16, 0)
            .addBox(-0.75F, -0.3F, -0.75F, 1.5F, 6.0F, 1.5F)
            .texOffs(62, 6)
            .addBox(-1.0F, 3.6F, -1.0F, 2.0F, 0.9F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.0873F)
      );
      PartDefinition shaft2Part = shaft1Part.addOrReplaceChild(
         "shaft_2",
         CubeListBuilder.create()
            .texOffs(8, 0)
            .addBox(-0.75F, -0.3F, -0.75F, 1.5F, 6.2F, 1.5F, new CubeDeformation(0.02F)),
         PartPose.offsetAndRotation(0.0F, 5.4F, 0.0F, 0.0F, 0.0F, 0.1222F)
      );
      shaft0Part.addOrReplaceChild(
         "shaft_b",
         CubeListBuilder.create()
            .texOffs(24, 0)
            .addBox(-0.7F, -4.0F, -0.7F, 1.4F, 4.3F, 1.4F)
            .texOffs(94, 5)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.2F, 2.0F)
            .texOffs(70, 6)
            .addBox(-0.5F, -6.6F, -0.5F, 1.0F, 1.8F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.1222F)
      );
      PartDefinition collarPart = shaft2Part.addOrReplaceChild(
         "collar",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-1.6F, -1.2F, -1.4F, 3.2F, 3.4F, 2.8F)
            .texOffs(82, 0)
            .addBox(-1.9F, -1.6F, -1.6F, 3.8F, 0.9F, 3.2F)
            .texOffs(98, 0)
            .addBox(-1.9F, 1.8F, -1.6F, 3.8F, 0.9F, 3.2F)
            .texOffs(102, 5)
            .addBox(-0.9F, 2.6F, -0.7F, 1.8F, 1.6F, 1.4F)
            .texOffs(74, 6)
            .addBox(-0.4F, 4.0F, -0.4F, 0.8F, 1.6F, 0.8F),
         PartPose.offset(0.0F, 5.6F, 0.0F)
      );
      collarPart.addOrReplaceChild(
         "gem",
         CubeListBuilder.create()
            .texOffs(46, 0)
            .addBox(-0.9F, -0.9F, -1.75F, 1.8F, 1.8F, 3.5F),
         PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition blade0Part = collarPart.addOrReplaceChild(
         "blade_0",
         CubeListBuilder.create()
            .texOffs(58, 0)
            .addBox(-0.15F, -4.0102F, -0.45F, 1.65F, 4.0102F, 0.9F)
            .texOffs(24, 7)
            .addBox(-0.15F, -0.45F, -0.6F, 1.65F, 0.6F, 1.2F),
         PartPose.offsetAndRotation(1.2F, 2.1F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      blade0Part.addOrReplaceChild(
         "edge_0",
         CubeListBuilder.create()
            .texOffs(76, 9)
            .addBox(-0.2F, -0.6F, -0.2F, 1.118F, 0.95F, 0.4F)
            .texOffs(94, 9)
            .addBox(-0.2F, 0.05F, -0.4F, 1.118F, 0.3F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -4.1302F, 0.0F, 0.0F, 0.0F, -0.1725F)
      );
      PartDefinition blade1Part = blade0Part.addOrReplaceChild(
         "blade_1",
         CubeListBuilder.create()
            .texOffs(64, 0)
            .addBox(-0.15F, -4.1791F, -0.4367F, 1.65F, 4.1791F, 0.8733F)
            .texOffs(32, 7)
            .addBox(-0.15F, -0.45F, -0.5833F, 1.65F, 0.6F, 1.1667F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade1Part.addOrReplaceChild(
         "edge_1",
         CubeListBuilder.create()
            .texOffs(100, 9)
            .addBox(-0.2F, -0.6F, -0.2F, 1.0984F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(106, 9)
            .addBox(-0.2F, 0.05F, -0.388F, 1.0984F, 0.3F, 0.776F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -4.2991F, 0.0F, 0.0F, 0.0F, -0.0614F)
      );
      PartDefinition blade2Part = blade1Part.addOrReplaceChild(
         "blade_2",
         CubeListBuilder.create()
            .texOffs(70, 0)
            .addBox(-0.15F, -4.2403F, -0.4233F, 1.65F, 4.2403F, 0.8467F)
            .texOffs(16, 8)
            .addBox(-0.15F, -0.45F, -0.5667F, 1.65F, 0.6F, 1.1333F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade2Part.addOrReplaceChild(
         "edge_2",
         CubeListBuilder.create()
            .texOffs(112, 9)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1002F, 0.95F, 0.4F)
            .texOffs(118, 9)
            .addBox(-0.2F, 0.05F, -0.376F, 1.1002F, 0.3457F, 0.752F),
         PartPose.offsetAndRotation(0.0F, -4.3771F, 0.0F, 0.0F, 0.0F, 0.0573F)
      );
      PartDefinition blade3Part = blade2Part.addOrReplaceChild(
         "blade_3",
         CubeListBuilder.create()
            .texOffs(76, 0)
            .addBox(-0.15F, -4.1291F, -0.41F, 1.65F, 4.1291F, 0.82F)
            .texOffs(0, 9)
            .addBox(-0.15F, -0.45F, -0.55F, 1.65F, 0.6F, 1.1F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade3Part.addOrReplaceChild(
         "edge_3",
         CubeListBuilder.create()
            .texOffs(24, 10)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1235F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(30, 10)
            .addBox(-0.2F, 0.05F, -0.364F, 1.1235F, 0.4373F, 0.728F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -4.3603F, 0.0F, 0.0F, 0.0F, 0.1699F)
      );
      PartDefinition blade4Part = blade3Part.addOrReplaceChild(
         "blade_4",
         CubeListBuilder.create()
            .texOffs(114, 0)
            .addBox(-0.15F, -3.929F, -0.3967F, 1.65F, 3.929F, 0.7933F)
            .texOffs(8, 9)
            .addBox(-0.15F, -0.45F, -0.5333F, 1.65F, 0.6F, 1.0667F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade4Part.addOrReplaceChild(
         "edge_4",
         CubeListBuilder.create()
            .texOffs(82, 10)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1649F, 0.95F, 0.4F)
            .texOffs(88, 10)
            .addBox(-0.2F, 0.05F, -0.352F, 1.1649F, 0.519F, 0.704F),
         PartPose.offsetAndRotation(0.0F, -4.2491F, 0.0F, 0.0F, 0.0F, 0.2655F)
      );
      PartDefinition blade5Part = blade4Part.addOrReplaceChild(
         "blade_5",
         CubeListBuilder.create()
            .texOffs(120, 0)
            .addBox(-0.15F, -3.6735F, -0.3833F, 1.65F, 3.6735F, 0.7667F)
            .texOffs(40, 9)
            .addBox(-0.15F, -0.45F, -0.5167F, 1.65F, 0.6F, 1.0333F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade5Part.addOrReplaceChild(
         "edge_5",
         CubeListBuilder.create()
            .texOffs(16, 11)
            .addBox(-0.2F, -0.6F, -0.2F, 1.2084F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(76, 11)
            .addBox(-0.2F, 0.05F, -0.34F, 1.2084F, 0.5669F, 0.68F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -4.049F, 0.0F, 0.0F, 0.0F, 0.314F)
      );
      PartDefinition blade6Part = blade5Part.addOrReplaceChild(
         "blade_6",
         CubeListBuilder.create()
            .texOffs(82, 5)
            .addBox(-0.15F, -3.4064F, -0.37F, 1.65F, 3.4064F, 0.74F)
            .texOffs(94, 11)
            .addBox(-0.15F, -0.45F, -0.5F, 1.65F, 0.6F, 1.0F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade6Part.addOrReplaceChild(
         "edge_6",
         CubeListBuilder.create()
            .texOffs(100, 11)
            .addBox(-0.2F, -0.6F, -0.2F, 1.2407F, 0.95F, 0.4F)
            .texOffs(106, 11)
            .addBox(-0.2F, 0.05F, -0.328F, 1.2407F, 0.5763F, 0.656F),
         PartPose.offsetAndRotation(0.0F, -3.7935F, 0.0F, 0.0F, 0.0F, 0.314F)
      );
      PartDefinition blade7Part = blade6Part.addOrReplaceChild(
         "blade_7",
         CubeListBuilder.create()
            .texOffs(88, 5)
            .addBox(-0.15F, -3.1262F, -0.3567F, 1.65F, 3.1262F, 0.7133F)
            .texOffs(112, 11)
            .addBox(-0.15F, -0.45F, -0.4833F, 1.65F, 0.6F, 0.9667F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade7Part.addOrReplaceChild(
         "edge_7",
         CubeListBuilder.create()
            .texOffs(118, 11)
            .addBox(-0.2F, -0.6F, -0.2F, 1.2748F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(0, 12)
            .addBox(-0.2F, 0.05F, -0.316F, 1.2748F, 0.5869F, 0.632F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -3.5264F, 0.0F, 0.0F, 0.0F, 0.3147F)
      );
      PartDefinition blade8Part = blade7Part.addOrReplaceChild(
         "blade_8",
         CubeListBuilder.create()
            .texOffs(110, 5)
            .addBox(-0.15F, -2.8303F, -0.3433F, 1.65F, 2.8303F, 0.6867F)
            .texOffs(6, 12)
            .addBox(-0.15F, -0.45F, -0.4667F, 1.65F, 0.6F, 0.9333F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade8Part.addOrReplaceChild(
         "edge_8",
         CubeListBuilder.create()
            .texOffs(22, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.3114F, 0.95F, 0.4F)
            .texOffs(28, 12)
            .addBox(-0.2F, 0.05F, -0.304F, 1.3114F, 0.5997F, 0.608F),
         PartPose.offsetAndRotation(0.0F, -3.2462F, 0.0F, 0.0F, 0.0F, 0.3172F)
      );
      PartDefinition blade9Part = blade8Part.addOrReplaceChild(
         "blade_9",
         CubeListBuilder.create()
            .texOffs(116, 5)
            .addBox(-0.15F, -2.515F, -0.33F, 1.65F, 2.515F, 0.66F)
            .texOffs(34, 12)
            .addBox(-0.15F, -0.45F, -0.45F, 1.65F, 0.6F, 0.9F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade9Part.addOrReplaceChild(
         "edge_9",
         CubeListBuilder.create()
            .texOffs(40, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.3512F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(46, 12)
            .addBox(-0.2F, 0.05F, -0.292F, 1.3512F, 0.6157F, 0.584F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -2.9503F, 0.0F, 0.0F, 0.0F, 0.3221F)
      );
      PartDefinition blade10Part = blade9Part.addOrReplaceChild(
         "blade_10",
         CubeListBuilder.create()
            .texOffs(122, 5)
            .addBox(-0.15F, -2.1745F, -0.3167F, 1.65F, 2.1745F, 0.6333F)
            .texOffs(52, 12)
            .addBox(-0.15F, -0.45F, -0.4333F, 1.65F, 0.6F, 0.8667F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade10Part.addOrReplaceChild(
         "edge_10",
         CubeListBuilder.create()
            .texOffs(58, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.3956F, 0.95F, 0.4F)
            .texOffs(64, 12)
            .addBox(-0.2F, 0.05F, -0.28F, 1.3956F, 0.6364F, 0.56F),
         PartPose.offsetAndRotation(0.0F, -2.635F, 0.0F, 0.0F, 0.0F, 0.3306F)
      );
      PartDefinition blade11Part = blade10Part.addOrReplaceChild(
         "blade_11",
         CubeListBuilder.create()
            .texOffs(48, 9)
            .addBox(-0.15F, -1.7997F, -0.3033F, 1.65F, 1.7997F, 0.6067F)
            .texOffs(70, 12)
            .addBox(-0.15F, -0.45F, -0.4167F, 1.65F, 0.6F, 0.8333F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade11Part.addOrReplaceChild(
         "edge_11",
         CubeListBuilder.create()
            .texOffs(82, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.4468F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(88, 12)
            .addBox(-0.2F, 0.05F, -0.268F, 1.4468F, 0.6648F, 0.536F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -2.2945F, 0.0F, 0.0F, 0.0F, 0.3447F)
      );
      PartDefinition blade12Part = blade11Part.addOrReplaceChild(
         "blade_12",
         CubeListBuilder.create()
            .texOffs(54, 9)
            .addBox(-0.15F, -1.373F, -0.29F, 1.65F, 1.373F, 0.58F)
            .texOffs(12, 13)
            .addBox(-0.15F, -0.45F, -0.4F, 1.65F, 0.6F, 0.8F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade12Part.addOrReplaceChild(
         "edge_12",
         CubeListBuilder.create()
            .texOffs(76, 13)
            .addBox(-0.2F, -0.6F, -0.2F, 1.5099F, 0.95F, 0.4F)
            .texOffs(94, 13)
            .addBox(-0.2F, 0.05F, -0.256F, 1.5099F, 0.7072F, 0.512F),
         PartPose.offsetAndRotation(0.0F, -1.9197F, 0.0F, 0.0F, 0.0F, 0.3692F)
      );
      PartDefinition blade13Part = blade12Part.addOrReplaceChild(
         "blade_13",
         CubeListBuilder.create()
            .texOffs(100, 13)
            .addBox(-0.15F, -0.8514F, -0.2767F, 1.65F, 0.8514F, 0.5533F)
            .texOffs(106, 13)
            .addBox(-0.15F, -0.45F, -0.3833F, 1.65F, 0.6F, 0.7667F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade13Part.addOrReplaceChild(
         "edge_13",
         CubeListBuilder.create()
            .texOffs(112, 13)
            .addBox(-0.2F, -0.6F, -0.2F, 1.6004F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(118, 13)
            .addBox(-0.2F, 0.05F, -0.244F, 1.6004F, 0.7825F, 0.488F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -1.493F, 0.0F, 0.0F, 0.0F, 0.4181F)
      );
      PartDefinition blade14Part = blade13Part.addOrReplaceChild(
         "blade_14",
         CubeListBuilder.create()
            .texOffs(0, 14)
            .addBox(-0.15F, -0.58F, -0.2633F, 1.65F, 0.58F, 0.5267F)
            .texOffs(6, 14)
            .addBox(-0.15F, -0.45F, -0.3667F, 1.65F, 0.6F, 0.7333F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade14Part.addOrReplaceChild(
         "edge_14",
         CubeListBuilder.create()
            .texOffs(18, 14)
            .addBox(-0.2F, -0.6F, -0.2F, 1.5504F, 0.95F, 0.4F)
            .texOffs(24, 14)
            .addBox(-0.2F, 0.05F, -0.232F, 1.5504F, 0.5693F, 0.464F),
         PartPose.offsetAndRotation(0.0F, -0.9714F, 0.0F, 0.0F, 0.0F, 0.2226F)
      );
      PartDefinition blade15Part = blade14Part.addOrReplaceChild(
         "blade_15",
         CubeListBuilder.create()
            .texOffs(30, 14)
            .addBox(-0.15F, -0.58F, -0.25F, 1.65F, 0.58F, 0.5F)
            .texOffs(36, 14)
            .addBox(-0.15F, -0.45F, -0.35F, 1.65F, 0.6F, 0.7F),
         PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade15Part.addOrReplaceChild(
         "edge_15",
         CubeListBuilder.create()
            .texOffs(42, 14)
            .addBox(-0.2F, -0.6F, -0.2F, 1.4216F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(48, 14)
            .addBox(-0.2F, 0.05F, -0.22F, 1.4216F, 0.6894F, 0.44F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.3838F)
      );
      PartDefinition hook0Part = collarPart.addOrReplaceChild(
         "hook_0",
         CubeListBuilder.create()
            .texOffs(60, 9)
            .addBox(-0.2F, -1.1F, -0.45F, 2.6F, 2.0F, 0.9F),
         PartPose.offsetAndRotation(-1.2F, 1.4F, 0.0F, 0.0F, 0.0F, 2.9322F)
      );
      PartDefinition hook1Part = hook0Part.addOrReplaceChild(
         "hook_1",
         CubeListBuilder.create()
            .texOffs(68, 9)
            .addBox(-0.2F, -0.8F, -0.35F, 2.2F, 1.4F, 0.7F),
         PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      hook1Part.addOrReplaceChild(
         "hook_2",
         CubeListBuilder.create()
            .texOffs(54, 14)
            .addBox(-0.2F, -0.5F, -0.25F, 2.0F, 0.8F, 0.5F),
         PartPose.offsetAndRotation(1.9F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      return LayerDefinition.create(mesh, 128, 64);
   }
}
