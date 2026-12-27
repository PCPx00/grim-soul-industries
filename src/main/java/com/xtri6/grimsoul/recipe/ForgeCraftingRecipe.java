package com.xtri6.grimsoul.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.xtri6.grimsoul.Registration;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * A Soul Forge recipe loaded from a data pack ({@code data/<namespace>/recipe/*.json}, type {@code grimsoul:soul_forge}).
 *
 * @param count     how many of the ingredient one craft uses
 * @param soulSteel how much Soul Steel one craft uses (0 = none)
 * @param time      craft time in ticks
 * @param energy    total FE, spread evenly over the craft time
 */
public record ForgeCraftingRecipe(Ingredient ingredient, int count, int soulSteel, ItemStack result, int time, int energy)
   implements Recipe<SingleRecipeInput> {
   @Override
   public boolean matches(SingleRecipeInput input, Level level) {
      return this.ingredient.test(input.item()) && input.item().getCount() >= this.count;
   }

   @Override
   public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
      return this.result.copy();
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   @Override
   public ItemStack getResultItem(HolderLookup.Provider registries) {
      return this.result;
   }

   @Override
   public NonNullList<Ingredient> getIngredients() {
      return NonNullList.of(Ingredient.EMPTY, this.ingredient);
   }

   /** Keeps these out of the vanilla recipe book, which has no page for the Soul Forge. */
   @Override
   public boolean isSpecial() {
      return true;
   }

   @Override
   public ItemStack getToastSymbol() {
      return new ItemStack(Registration.SOUL_FORGE.get());
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return Registration.FORGE_RECIPE_SERIALIZER.get();
   }

   @Override
   public RecipeType<?> getType() {
      return Registration.FORGE_RECIPE_TYPE.get();
   }

   public static class Serializer implements RecipeSerializer<ForgeCraftingRecipe> {
      private static final MapCodec<ForgeCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(
         i -> i.group(
               Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ForgeCraftingRecipe::ingredient),
               Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(ForgeCraftingRecipe::count),
               Codec.intRange(0, 64).optionalFieldOf("soul_steel", 1).forGetter(ForgeCraftingRecipe::soulSteel),
               ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ForgeCraftingRecipe::result),
               Codec.intRange(1, 32767).optionalFieldOf("time", 200).forGetter(ForgeCraftingRecipe::time),
               Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("energy", 20000).forGetter(ForgeCraftingRecipe::energy)
            )
            .apply(i, ForgeCraftingRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, ForgeCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
         Ingredient.CONTENTS_STREAM_CODEC, ForgeCraftingRecipe::ingredient,
         ByteBufCodecs.VAR_INT, ForgeCraftingRecipe::count,
         ByteBufCodecs.VAR_INT, ForgeCraftingRecipe::soulSteel,
         ItemStack.STREAM_CODEC, ForgeCraftingRecipe::result,
         ByteBufCodecs.VAR_INT, ForgeCraftingRecipe::time,
         ByteBufCodecs.VAR_INT, ForgeCraftingRecipe::energy,
         ForgeCraftingRecipe::new
      );

      @Override
      public MapCodec<ForgeCraftingRecipe> codec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, ForgeCraftingRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
