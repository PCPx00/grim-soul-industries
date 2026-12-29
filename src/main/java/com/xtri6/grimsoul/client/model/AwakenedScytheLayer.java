package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Awakened Soul Scythe: a bigger, barbed blade with burning runes. */
public final class AwakenedScytheLayer {
   private AwakenedScytheLayer() {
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
            .texOffs(80, 6)
            .addBox(-1.0F, -3.4F, -1.0F, 2.0F, 0.9F, 2.0F)
            .texOffs(88, 6)
            .addBox(-1.0F, 0.6F, -1.0F, 2.0F, 0.9F, 2.0F),
         PartPose.offset(0.0F, -1.0F, 0.0F)
      );
      PartDefinition shaft1Part = shaft0Part.addOrReplaceChild(
         "shaft_1",
         CubeListBuilder.create()
            .texOffs(16, 0)
            .addBox(-0.75F, -0.3F, -0.75F, 1.5F, 6.0F, 1.5F)
            .texOffs(24, 7)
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
            .texOffs(58, 6)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.2F, 2.0F)
            .texOffs(96, 6)
            .addBox(-0.5F, -6.6F, -0.5F, 1.0F, 1.8F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.1222F)
      );
      PartDefinition collarPart = shaft2Part.addOrReplaceChild(
         "collar",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-1.6F, -1.2F, -1.4F, 3.2F, 3.4F, 2.8F)
            .texOffs(100, 0)
            .addBox(-1.9F, -1.6F, -1.6F, 3.8F, 0.9F, 3.2F)
            .texOffs(100, 5)
            .addBox(-1.9F, 1.8F, -1.6F, 3.8F, 0.9F, 3.2F)
            .texOffs(66, 6)
            .addBox(-0.9F, 2.6F, -0.7F, 1.8F, 1.6F, 1.4F)
            .texOffs(32, 7)
            .addBox(-0.4F, 4.0F, -0.4F, 0.8F, 1.6F, 0.8F),
         PartPose.offset(0.0F, 5.6F, 0.0F)
      );
      collarPart.addOrReplaceChild(
         "gem",
         CubeListBuilder.create()
            .texOffs(58, 0)
            .addBox(-0.9F, -0.9F, -1.75F, 1.8F, 1.8F, 3.5F),
         PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition blade0Part = collarPart.addOrReplaceChild(
         "blade_0",
         CubeListBuilder.create()
            .texOffs(70, 0)
            .addBox(-0.15F, -4.8161F, -0.45F, 1.77F, 4.8161F, 0.9F)
            .texOffs(36, 7)
            .addBox(-0.15F, -0.45F, -0.6F, 1.77F, 0.6F, 1.2F)
            .texOffs(68, 10)
            .addBox(0.0F, -2.5668F, -0.5F, 1.42F, 0.42F, 1.0F),
         PartPose.offsetAndRotation(1.2F, 2.1F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      blade0Part.addOrReplaceChild(
         "edge_0",
         CubeListBuilder.create()
            .texOffs(74, 10)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1463F, 0.95F, 0.4F)
            .texOffs(100, 10)
            .addBox(-0.2F, 0.05F, -0.4F, 1.1463F, 0.3F, 0.8F),
         PartPose.offsetAndRotation(0.0F, -4.9361F, 0.0F, 0.0F, 0.0F, -0.1996F)
      );
      PartDefinition blade1Part = blade0Part.addOrReplaceChild(
         "blade_1",
         CubeListBuilder.create()
            .texOffs(46, 0)
            .addBox(-0.15F, -5.018F, -0.4367F, 1.77F, 5.018F, 0.8733F)
            .texOffs(44, 7)
            .addBox(-0.15F, -0.45F, -0.5833F, 1.77F, 0.6F, 1.1667F)
            .texOffs(106, 10)
            .addBox(0.0F, -2.6718F, -0.488F, 1.42F, 0.42F, 0.976F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade1Part.addOrReplaceChild(
         "edge_1",
         CubeListBuilder.create()
            .texOffs(112, 10)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1208F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(16, 11)
            .addBox(-0.2F, 0.05F, -0.388F, 1.1208F, 0.3F, 0.776F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -5.138F, 0.0F, 0.0F, 0.0F, -0.0714F)
      );
      PartDefinition blade2Part = blade1Part.addOrReplaceChild(
         "blade_2",
         CubeListBuilder.create()
            .texOffs(52, 0)
            .addBox(-0.15F, -5.091F, -0.4233F, 1.77F, 5.091F, 0.8467F)
            .texOffs(16, 8)
            .addBox(-0.15F, -0.45F, -0.5667F, 1.77F, 0.6F, 1.1333F)
            .texOffs(118, 10)
            .addBox(0.0F, -2.7202F, -0.476F, 0.781F, 0.42F, 0.952F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade2Part.addOrReplaceChild(
         "edge_2",
         CubeListBuilder.create()
            .texOffs(0, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1229F, 0.95F, 0.4F)
            .texOffs(6, 12)
            .addBox(-0.2F, 0.05F, -0.376F, 1.1229F, 0.3546F, 0.752F),
         PartPose.offsetAndRotation(0.0F, -5.2312F, 0.0F, 0.0F, 0.0F, 0.0666F)
      );
      PartDefinition blade3Part = blade2Part.addOrReplaceChild(
         "blade_3",
         CubeListBuilder.create()
            .texOffs(76, 0)
            .addBox(-0.15F, -4.9582F, -0.41F, 1.77F, 4.9582F, 0.82F)
            .texOffs(0, 9)
            .addBox(-0.15F, -0.45F, -0.55F, 1.77F, 0.6F, 1.1F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade3Part.addOrReplaceChild(
         "edge_3",
         CubeListBuilder.create()
            .texOffs(68, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.1527F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(74, 12)
            .addBox(-0.2F, 0.05F, -0.364F, 1.1527F, 0.4632F, 0.728F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -5.211F, 0.0F, 0.0F, 0.0F, 0.1965F)
      );
      blade3Part.addOrReplaceChild(
         "barb_3",
         CubeListBuilder.create()
            .texOffs(52, 7)
            .addBox(-0.5F, 0.0F, -0.35F, 1.0F, 1.94F, 0.7F)
            .texOffs(8, 9)
            .addBox(-0.25F, 1.74F, -0.2F, 0.5F, 1.3F, 0.4F),
         PartPose.offsetAndRotation(0.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4887F)
      );
      PartDefinition blade4Part = blade3Part.addOrReplaceChild(
         "blade_4",
         CubeListBuilder.create()
            .texOffs(82, 0)
            .addBox(-0.15F, -4.719F, -0.3967F, 1.77F, 4.719F, 0.7933F)
            .texOffs(80, 9)
            .addBox(-0.15F, -0.45F, -0.5333F, 1.77F, 0.6F, 1.0667F)
            .texOffs(80, 12)
            .addBox(0.0F, -2.6407F, -0.452F, 1.42F, 0.42F, 0.904F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade4Part.addOrReplaceChild(
         "edge_4",
         CubeListBuilder.create()
            .texOffs(86, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.2054F, 0.95F, 0.4F)
            .texOffs(92, 12)
            .addBox(-0.2F, 0.05F, -0.352F, 1.2054F, 0.5588F, 0.704F),
         PartPose.offsetAndRotation(0.0F, -5.0782F, 0.0F, 0.0F, 0.0F, 0.3043F)
      );
      PartDefinition blade5Part = blade4Part.addOrReplaceChild(
         "blade_5",
         CubeListBuilder.create()
            .texOffs(88, 0)
            .addBox(-0.15F, -4.4137F, -0.3833F, 1.77F, 4.4137F, 0.7667F)
            .texOffs(88, 9)
            .addBox(-0.15F, -0.45F, -0.5167F, 1.77F, 0.6F, 1.0333F)
            .texOffs(98, 12)
            .addBox(0.0F, -2.5163F, -0.44F, 1.42F, 0.42F, 0.88F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade5Part.addOrReplaceChild(
         "edge_5",
         CubeListBuilder.create()
            .texOffs(104, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.2594F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(110, 12)
            .addBox(-0.2F, 0.05F, -0.34F, 1.2594F, 0.6142F, 0.68F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -4.839F, 0.0F, 0.0F, 0.0F, 0.3571F)
      );
      PartDefinition blade6Part = blade5Part.addOrReplaceChild(
         "blade_6",
         CubeListBuilder.create()
            .texOffs(94, 0)
            .addBox(-0.15F, -4.0944F, -0.37F, 1.77F, 4.0944F, 0.74F)
            .texOffs(116, 12)
            .addBox(-0.15F, -0.45F, -0.5F, 1.77F, 0.6F, 1.0F)
            .texOffs(12, 12)
            .addBox(0.0F, -2.3575F, -0.428F, 0.781F, 0.42F, 0.856F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade6Part.addOrReplaceChild(
         "edge_6",
         CubeListBuilder.create()
            .texOffs(122, 12)
            .addBox(-0.2F, -0.6F, -0.2F, 1.298F, 0.95F, 0.4F)
            .texOffs(16, 13)
            .addBox(-0.2F, 0.05F, -0.328F, 1.298F, 0.6255F, 0.656F),
         PartPose.offsetAndRotation(0.0F, -4.5337F, 0.0F, 0.0F, 0.0F, 0.3554F)
      );
      blade6Part.addOrReplaceChild(
         "barb_6",
         CubeListBuilder.create()
            .texOffs(12, 9)
            .addBox(-0.5F, 0.0F, -0.35F, 1.0F, 1.58F, 0.7F)
            .texOffs(96, 9)
            .addBox(-0.25F, 1.38F, -0.2F, 0.5F, 1.3F, 0.4F),
         PartPose.offsetAndRotation(0.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4887F)
      );
      PartDefinition blade7Part = blade6Part.addOrReplaceChild(
         "blade_7",
         CubeListBuilder.create()
            .texOffs(116, 0)
            .addBox(-0.15F, -3.7596F, -0.3567F, 1.77F, 3.7596F, 0.7133F)
            .texOffs(22, 13)
            .addBox(-0.15F, -0.45F, -0.4833F, 1.77F, 0.6F, 0.9667F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade7Part.addOrReplaceChild(
         "edge_7",
         CubeListBuilder.create()
            .texOffs(28, 13)
            .addBox(-0.2F, -0.6F, -0.2F, 1.3387F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(34, 13)
            .addBox(-0.2F, 0.05F, -0.316F, 1.3387F, 0.6381F, 0.632F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -4.2144F, 0.0F, 0.0F, 0.0F, 0.3545F)
      );
      PartDefinition blade8Part = blade7Part.addOrReplaceChild(
         "blade_8",
         CubeListBuilder.create()
            .texOffs(122, 0)
            .addBox(-0.15F, -3.406F, -0.3433F, 1.77F, 3.406F, 0.6867F)
            .texOffs(40, 13)
            .addBox(-0.15F, -0.45F, -0.4667F, 1.77F, 0.6F, 0.9333F)
            .texOffs(46, 13)
            .addBox(0.0F, -2.0174F, -0.404F, 1.42F, 0.42F, 0.808F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade8Part.addOrReplaceChild(
         "edge_8",
         CubeListBuilder.create()
            .texOffs(52, 13)
            .addBox(-0.2F, -0.6F, -0.2F, 1.3825F, 0.95F, 0.4F)
            .texOffs(58, 13)
            .addBox(-0.2F, 0.05F, -0.304F, 1.3825F, 0.6534F, 0.608F),
         PartPose.offsetAndRotation(0.0F, -3.8796F, 0.0F, 0.0F, 0.0F, 0.3557F)
      );
      PartDefinition blade9Part = blade8Part.addOrReplaceChild(
         "blade_9",
         CubeListBuilder.create()
            .texOffs(116, 5)
            .addBox(-0.15F, -3.0291F, -0.33F, 1.77F, 3.0291F, 0.66F)
            .texOffs(0, 14)
            .addBox(-0.15F, -0.45F, -0.45F, 1.77F, 0.6F, 0.9F)
            .texOffs(6, 14)
            .addBox(0.0F, -1.8335F, -0.392F, 1.42F, 0.42F, 0.784F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade9Part.addOrReplaceChild(
         "edge_9",
         CubeListBuilder.create()
            .texOffs(64, 14)
            .addBox(-0.2F, -0.6F, -0.2F, 1.4303F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(70, 14)
            .addBox(-0.2F, 0.05F, -0.292F, 1.4303F, 0.6723F, 0.584F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -3.526F, 0.0F, 0.0F, 0.0F, 0.3596F)
      );
      blade9Part.addOrReplaceChild(
         "barb_9",
         CubeListBuilder.create()
            .texOffs(122, 9)
            .addBox(-0.5F, 0.0F, -0.35F, 1.0F, 1.22F, 0.7F)
            .texOffs(24, 10)
            .addBox(-0.25F, 1.02F, -0.2F, 0.5F, 1.3F, 0.4F),
         PartPose.offsetAndRotation(0.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4887F)
      );
      PartDefinition blade10Part = blade9Part.addOrReplaceChild(
         "blade_10",
         CubeListBuilder.create()
            .texOffs(122, 5)
            .addBox(-0.15F, -2.6222F, -0.3167F, 1.77F, 2.6222F, 0.6333F)
            .texOffs(76, 14)
            .addBox(-0.15F, -0.45F, -0.4333F, 1.77F, 0.6F, 0.8667F)
            .texOffs(12, 14)
            .addBox(0.0F, -1.6375F, -0.38F, 0.781F, 0.42F, 0.76F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade10Part.addOrReplaceChild(
         "edge_10",
         CubeListBuilder.create()
            .texOffs(82, 14)
            .addBox(-0.2F, -0.6F, -0.2F, 1.4838F, 0.95F, 0.4F)
            .texOffs(88, 14)
            .addBox(-0.2F, 0.05F, -0.28F, 1.4838F, 0.6967F, 0.56F),
         PartPose.offsetAndRotation(0.0F, -3.1491F, 0.0F, 0.0F, 0.0F, 0.3673F)
      );
      PartDefinition blade11Part = blade10Part.addOrReplaceChild(
         "blade_11",
         CubeListBuilder.create()
            .texOffs(74, 6)
            .addBox(-0.15F, -2.1742F, -0.3033F, 1.77F, 2.1742F, 0.6067F)
            .texOffs(94, 14)
            .addBox(-0.15F, -0.45F, -0.4167F, 1.77F, 0.6F, 0.8333F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade11Part.addOrReplaceChild(
         "edge_11",
         CubeListBuilder.create()
            .texOffs(100, 14)
            .addBox(-0.2F, -0.6F, -0.2F, 1.5456F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(106, 14)
            .addBox(-0.2F, 0.05F, -0.268F, 1.5456F, 0.73F, 0.536F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -2.7422F, 0.0F, 0.0F, 0.0F, 0.381F)
      );
      PartDefinition blade12Part = blade11Part.addOrReplaceChild(
         "blade_12",
         CubeListBuilder.create()
            .texOffs(28, 10)
            .addBox(-0.15F, -1.6643F, -0.29F, 1.77F, 1.6643F, 0.58F)
            .texOffs(112, 14)
            .addBox(-0.15F, -0.45F, -0.4F, 1.77F, 0.6F, 0.8F)
            .texOffs(118, 14)
            .addBox(0.0F, -1.193F, -0.356F, 1.42F, 0.42F, 0.712F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade12Part.addOrReplaceChild(
         "edge_12",
         CubeListBuilder.create()
            .texOffs(16, 15)
            .addBox(-0.2F, -0.6F, -0.2F, 1.6222F, 0.95F, 0.4F)
            .texOffs(22, 15)
            .addBox(-0.2F, 0.05F, -0.256F, 1.6222F, 0.7794F, 0.512F),
         PartPose.offsetAndRotation(0.0F, -2.2942F, 0.0F, 0.0F, 0.0F, 0.4057F)
      );
      PartDefinition blade13Part = blade12Part.addOrReplaceChild(
         "blade_13",
         CubeListBuilder.create()
            .texOffs(34, 10)
            .addBox(-0.15F, -1.041F, -0.2767F, 1.77F, 1.041F, 0.5533F)
            .texOffs(28, 15)
            .addBox(-0.15F, -0.45F, -0.3833F, 1.77F, 0.6F, 0.7667F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade13Part.addOrReplaceChild(
         "edge_13",
         CubeListBuilder.create()
            .texOffs(34, 15)
            .addBox(-0.2F, -0.6F, -0.2F, 1.733F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(40, 15)
            .addBox(-0.2F, 0.05F, -0.244F, 1.733F, 0.8665F, 0.488F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -1.7843F, 0.0F, 0.0F, 0.0F, 0.456F)
      );
      PartDefinition blade14Part = blade13Part.addOrReplaceChild(
         "blade_14",
         CubeListBuilder.create()
            .texOffs(46, 15)
            .addBox(-0.15F, -0.58F, -0.2633F, 1.77F, 0.58F, 0.5267F)
            .texOffs(52, 15)
            .addBox(-0.15F, -0.45F, -0.3667F, 1.77F, 0.6F, 0.7333F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade14Part.addOrReplaceChild(
         "edge_14",
         CubeListBuilder.create()
            .texOffs(58, 15)
            .addBox(-0.2F, -0.6F, -0.2F, 1.7182F, 0.95F, 0.4F)
            .texOffs(0, 16)
            .addBox(-0.2F, 0.05F, -0.232F, 1.7182F, 0.7398F, 0.464F),
         PartPose.offsetAndRotation(0.0F, -1.161F, 0.0F, 0.0F, 0.0F, 0.3345F)
      );
      PartDefinition blade15Part = blade14Part.addOrReplaceChild(
         "blade_15",
         CubeListBuilder.create()
            .texOffs(6, 16)
            .addBox(-0.15F, -0.58F, -0.25F, 1.77F, 0.58F, 0.5F)
            .texOffs(64, 16)
            .addBox(-0.15F, -0.45F, -0.35F, 1.77F, 0.6F, 0.7F),
         PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1152F)
      );
      blade15Part.addOrReplaceChild(
         "edge_15",
         CubeListBuilder.create()
            .texOffs(70, 16)
            .addBox(-0.2F, -0.6F, -0.2F, 1.5112F, 0.95F, 0.4F, new CubeDeformation(0.015F))
            .texOffs(76, 16)
            .addBox(-0.2F, 0.05F, -0.22F, 1.5112F, 0.6939F, 0.44F, new CubeDeformation(0.012F)),
         PartPose.offsetAndRotation(0.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.3541F)
      );
      PartDefinition hook0Part = collarPart.addOrReplaceChild(
         "hook_0",
         CubeListBuilder.create()
            .texOffs(40, 10)
            .addBox(-0.2F, -1.1F, -0.45F, 2.6F, 2.0F, 0.9F),
         PartPose.offsetAndRotation(-1.2F, 1.4F, 0.0F, 0.0F, 0.0F, 2.9322F)
      );
      PartDefinition hook1Part = hook0Part.addOrReplaceChild(
         "hook_1",
         CubeListBuilder.create()
            .texOffs(48, 10)
            .addBox(-0.2F, -0.8F, -0.35F, 2.2F, 1.4F, 0.7F),
         PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      hook1Part.addOrReplaceChild(
         "hook_2",
         CubeListBuilder.create()
            .texOffs(82, 16)
            .addBox(-0.2F, -0.5F, -0.25F, 2.0F, 0.8F, 0.5F),
         PartPose.offsetAndRotation(1.9F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F)
      );
      root.addOrReplaceChild(
         "mote_0",
         CubeListBuilder.create()
            .texOffs(56, 10)
            .addBox(-0.5F, -0.9F, -0.5F, 1.0F, 1.8F, 1.0F, new CubeDeformation(-0.18F)),
         PartPose.offsetAndRotation(4.6F, 18.4F, 0.0F, 0.0F, 0.7854F, 0.5236F)
      );
      root.addOrReplaceChild(
         "mote_1",
         CubeListBuilder.create()
            .texOffs(60, 10)
            .addBox(-0.5F, -0.9F, -0.5F, 1.0F, 1.8F, 1.0F, new CubeDeformation(-0.18F)),
         PartPose.offsetAndRotation(9.6F, 18.7F, 0.0F, 0.3491F, 0.7854F, 0.5236F)
      );
      root.addOrReplaceChild(
         "mote_2",
         CubeListBuilder.create()
            .texOffs(64, 10)
            .addBox(-0.5F, -0.9F, -0.5F, 1.0F, 1.8F, 1.0F, new CubeDeformation(-0.18F)),
         PartPose.offsetAndRotation(15.2F, 16.5F, 0.0F, 0.6981F, 0.7854F, 0.5236F)
      );
      return LayerDefinition.create(mesh, 128, 64);
   }
}
