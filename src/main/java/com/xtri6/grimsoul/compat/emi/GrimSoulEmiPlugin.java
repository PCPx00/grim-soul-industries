package com.xtri6.grimsoul.compat.emi;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

@EmiEntrypoint
public class GrimSoulEmiPlugin implements EmiPlugin {
   public static final EmiRecipeCategory FUEL = new EmiRecipeCategory(
      ResourceLocation.fromNamespaceAndPath("grimsoul", "generator_fuel"), EmiStack.of((ItemLike)Registration.REAPER_GENERATOR.get())
   );
   public static final EmiRecipeCategory FORGE = new EmiRecipeCategory(
      ResourceLocation.fromNamespaceAndPath("grimsoul", "soul_forge"), EmiStack.of((ItemLike)Registration.SOUL_FORGE_ITEM.get())
   );

   public void register(EmiRegistry registry) {
      registry.addCategory(FORGE);
      registry.addWorkstation(FORGE, EmiStack.of((ItemLike)Registration.SOUL_FORGE_ITEM.get()));
      registry.addDeferredRecipes(consumer -> {
         int index = 0;

         for (SoulForgeRecipe.Example example : SoulForgeRecipe.examples(registry.getRecipeManager())) {
            consumer.accept(new SoulForgeEmiRecipe(ResourceLocation.fromNamespaceAndPath("grimsoul", "/soul_forge/" + index++), example));
         }
      });
      registry.addCategory(FUEL);
      registry.addWorkstation(FUEL, EmiStack.of((ItemLike)Registration.REAPER_GENERATOR.get()));
      registry.addDeferredRecipes(
         consumer -> {
            for (Reference<Item> holder : BuiltInRegistries.ITEM.holders().toList()) {
               GeneratorFuel fuel = (GeneratorFuel)holder.getData(GeneratorFuel.DATA_MAP);
               if (fuel != null) {
                  Item item = (Item)holder.value();
                  ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                     "grimsoul", "/generator_fuel/" + BuiltInRegistries.ITEM.getKey(item).getNamespace() + "/" + BuiltInRegistries.ITEM.getKey(item).getPath()
                  );
                  consumer.accept(new FuelEmiRecipe(id, item, fuel));
               }
            }
         }
      );
   }
}
