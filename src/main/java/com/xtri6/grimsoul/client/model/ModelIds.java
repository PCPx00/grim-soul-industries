package com.xtri6.grimsoul.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;

/** The mod's 3D models that move in code. */
public final class ModelIds {
   public static final ModelLayerLocation SOUL_WITHER = id("soul_wither");
   public static final ModelLayerLocation SOUL_WARDEN = id("soul_warden");
   public static final ModelLayerLocation SOUL_FORGE = id("soul_forge");
   public static final ModelLayerLocation SOUL_HELMET = id("soul_helmet");
   public static final ModelLayerLocation SOUL_CHESTPLATE = id("soul_chestplate");
   public static final ModelLayerLocation SOUL_LEGGINGS = id("soul_leggings");
   public static final ModelLayerLocation SOUL_BOOTS = id("soul_boots");
   public static final ModelLayerLocation SOUL_SCYTHE = id("soul_scythe");
   public static final ModelLayerLocation AWAKENED_SCYTHE = id("awakened_soul_scythe");

   private ModelIds() {
   }

   private static ModelLayerLocation id(String name) {
      return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("grimsoul", name), "main");
   }

   public static void register(RegisterLayerDefinitions event) {
      event.registerLayerDefinition(SOUL_WITHER, SoulWitherLayer::create);
      event.registerLayerDefinition(SOUL_WARDEN, SoulWardenLayer::create);
      event.registerLayerDefinition(SOUL_FORGE, SoulForgeLayer::create);
      event.registerLayerDefinition(SOUL_HELMET, SoulHelmetLayer::create);
      event.registerLayerDefinition(SOUL_CHESTPLATE, SoulChestplateLayer::create);
      event.registerLayerDefinition(SOUL_LEGGINGS, SoulLeggingsLayer::create);
      event.registerLayerDefinition(SOUL_BOOTS, SoulBootsLayer::create);
      event.registerLayerDefinition(SOUL_SCYTHE, SoulScytheLayer::create);
      event.registerLayerDefinition(AWAKENED_SCYTHE, AwakenedScytheLayer::create);
   }
}
