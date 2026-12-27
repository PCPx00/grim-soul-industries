package com.xtri6.grimsoul.compat.emi;

import com.xtri6.grimsoul.client.GuiStyle;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public record FuelEmiRecipe(ResourceLocation id, Item item, GeneratorFuel fuel) implements EmiRecipe {
   public EmiRecipeCategory getCategory() {
      return GrimSoulEmiPlugin.FUEL;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public List<EmiIngredient> getInputs() {
      return List.of(EmiStack.of(this.item));
   }

   public List<EmiStack> getOutputs() {
      return List.of();
   }

   public int getDisplayWidth() {
      return 150;
   }

   public int getDisplayHeight() {
      return 22;
   }

   public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(EmiStack.of(this.item), 2, 3);
      widgets.addText(
         Component.translatable("jei.grimsoul.fuel_rate", new Object[]{this.fuel.fePerTick()}).withStyle(ChatFormatting.GOLD), 24, 4, 16777215, false
      );
      widgets.addText(
         Component.translatable(
               "jei.grimsoul.fuel_total",
               new Object[]{String.format("%.1f", (double)this.fuel.burnTime() / 20.0), GuiStyle.compact((int)Math.min(2147483647L, this.fuel.totalFe()))}
            )
            .withStyle(ChatFormatting.GRAY),
         24,
         13,
         16777215,
         false
      );
   }
}
