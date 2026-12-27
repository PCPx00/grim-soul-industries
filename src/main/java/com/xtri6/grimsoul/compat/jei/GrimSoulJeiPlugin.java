package com.xtri6.grimsoul.compat.jei;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public class GrimSoulJeiPlugin implements IModPlugin {
   public static final RecipeType<GrimSoulJeiPlugin.FuelEntry> FUEL = RecipeType.create("grimsoul", "generator_fuel", GrimSoulJeiPlugin.FuelEntry.class);
   public static final RecipeType<SoulForgeRecipe.Example> FORGE = RecipeType.create("grimsoul", "soul_forge", SoulForgeRecipe.Example.class);

   public ResourceLocation getPluginUid() {
      return ResourceLocation.fromNamespaceAndPath("grimsoul", "jei");
   }

   public void registerCategories(IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(
         new IRecipeCategory[]{
            new FuelCategory(registration.getJeiHelpers().getGuiHelper()), new SoulForgeCategory(registration.getJeiHelpers().getGuiHelper())
         }
      );
   }

   public void registerRecipes(IRecipeRegistration registration) {
      List<GrimSoulJeiPlugin.FuelEntry> entries = new ArrayList<>();
      BuiltInRegistries.ITEM.holders().forEach(holder -> {
         GeneratorFuel fuel = (GeneratorFuel)holder.getData(GeneratorFuel.DATA_MAP);
         if (fuel != null) {
            entries.add(new GrimSoulJeiPlugin.FuelEntry(new ItemStack((ItemLike)holder.value()), fuel));
         }
      });
      entries.sort((a, b) -> Long.compare(b.fuel().totalFe(), a.fuel().totalFe()));
      registration.addRecipes(FUEL, entries);
      registration.addRecipes(FORGE, SoulForgeRecipe.examples(Minecraft.getInstance().level.getRecipeManager()));
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      registration.addRecipeCatalyst((ItemLike)Registration.REAPER_GENERATOR.get(), new RecipeType[]{FUEL});
      registration.addRecipeCatalyst((ItemLike)Registration.SOUL_FORGE.get(), new RecipeType[]{FORGE});
   }

   public static record FuelEntry(ItemStack stack, GeneratorFuel fuel) {
   }
}
