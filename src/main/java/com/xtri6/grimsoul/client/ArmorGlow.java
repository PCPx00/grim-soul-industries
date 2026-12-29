package com.xtri6.grimsoul.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * {@link RenderType#eyes} for armor. The game draws armor a hair closer to the camera than it really is, so light on top of it has to be
 * moved by the same amount or it ends up behind the metal.
 */
public final class ArmorGlow extends RenderType {
   private static final Function<ResourceLocation, RenderType> GLOW = Util.memoize(
      texture -> create(
         "grimsoul_armor_glow",
         DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         CompositeState.builder()
            .setShaderState(RENDERTYPE_EYES_SHADER)
            .setTextureState(new TextureStateShard(texture, false, false))
            .setTransparencyState(ADDITIVE_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );

   private ArmorGlow() {
      super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
   }

   public static RenderType of(ResourceLocation texture) {
      return GLOW.apply(texture);
   }
}
