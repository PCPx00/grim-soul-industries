package com.xtri6.grimsoul.block;

import com.xtri6.grimsoul.Config;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;

public final class BlockTuning {
   public static final float DEFAULT_HARDNESS = 3.5F;

   private BlockTuning() {
   }

   public static float hardness(Block block) {
      DoubleValue value = Config.BLOCK_HARDNESS.get(name(block));
      return value != null && Config.SPEC.isLoaded() ? ((Double)value.get()).floatValue() : 3.5F;
   }

   public static float blastResistance(Block block) {
      DoubleValue value = Config.BLOCK_BLAST_RESISTANCE.get(name(block));
      return value != null && Config.SPEC.isLoaded() ? ((Double)value.get()).floatValue() : 6.0F;
   }

   private static String name(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block).getPath();
   }
}
