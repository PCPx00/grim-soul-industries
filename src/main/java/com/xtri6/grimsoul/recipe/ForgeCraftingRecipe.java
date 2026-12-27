package com.xtri6.grimsoul.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.xtri6.grimsoul.Registration;
import java.util.Optional;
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
 * @param soulSteel how much Soul Steel, or of the catalyst if there is one, one craft uses (0 = none)
 * @param catalyst  what goes in the second slot instead of Soul Steel. The recipe only applies while it is there,
 *                  so the same item can have several recipes
 * @param essence   how much Soul Essence (mB) one craft uses
 * @param keep      true: the result keeps the ingredient's enchantments, name and damage
 * @param time      craft time in ticks
 * @param energy    total FE, spread evenly over the craft time
 */
public record ForgeCraftingRecipe(
      Ingredient ingredient, int count, int soulSteel, Optional<Ingredient> catalyst, int essence, boolean keep, ItemStack result, int time, int energy
   )
   implements Recipe<SingleRecipeInput> {
   @Override
   public boolean matches(SingleRecipeInput input, Level level) {
      return this.ingredient.test(input.item()) && input.item().getCount() >= this.count;
   }

   @Override
   public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
      return this.keep ? input.item().transmuteCopy(this.result.getItem(), this.result.getCount()) : this.result.copy();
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
               Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst").forGetter(ForgeCraftingRecipe::catalyst),
               Codec.intRange(0, 16000).optionalFieldOf("essence", 0).forGetter(ForgeCraftingRecipe::essence),
               Codec.BOOL.optionalFieldOf("keep_components", false).forGetter(ForgeCraftingRecipe::keep),
               ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ForgeCraftingRecipe::result),
               Codec.intRange(1, 32767).optionalFieldOf("time", 200).forGetter(ForgeCraftingRecipe::time),
               Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("energy", 20000).forGetter(ForgeCraftingRecipe::energy)
            )
            .apply(i, ForgeCraftingRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_INGREDIENT =
         ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC);
      private static final StreamCodec<RegistryFriendlyByteBuf, ForgeCraftingRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

      private static void write(RegistryFriendlyByteBuf buf, ForgeCraftingRecipe recipe) {
         Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient);
         buf.writeVarInt(recipe.count);
         buf.writeVarInt(recipe.soulSteel);
         OPTIONAL_INGREDIENT.encode(buf, recipe.catalyst);
         buf.writeVarInt(recipe.essence);
         buf.writeBoolean(recipe.keep);
         ItemStack.STREAM_CODEC.encode(buf, recipe.result);
         buf.writeVarInt(recipe.time);
         buf.writeVarInt(recipe.energy);
      }

      private static ForgeCraftingRecipe read(RegistryFriendlyByteBuf buf) {
         return new ForgeCraftingRecipe(
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            buf.readVarInt(),
            buf.readVarInt(),
            OPTIONAL_INGREDIENT.decode(buf),
            buf.readVarInt(),
            buf.readBoolean(),
            ItemStack.STREAM_CODEC.decode(buf),
            buf.readVarInt(),
            buf.readVarInt()
         );
      }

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
