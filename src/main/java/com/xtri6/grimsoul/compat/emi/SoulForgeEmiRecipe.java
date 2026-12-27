package com.xtri6.grimsoul.compat.emi;

import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
import com.xtri6.grimsoul.client.GuiStyle;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record SoulForgeEmiRecipe(ResourceLocation id, SoulForgeRecipe.Example example) implements EmiRecipe {
   public EmiRecipeCategory getCategory() {
      return GrimSoulEmiPlugin.FORGE;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public List<EmiIngredient> getInputs() {
      return this.example.recipe().steel() > 0 ? List.of(this.input(), this.steel()) : List.of(this.input());
   }

   private EmiIngredient input() {
      List<EmiStack> stacks = this.example.inputs().stream().map(stack -> EmiStack.of(stack.copyWithCount(1))).toList();
      return EmiIngredient.of(stacks, this.example.recipe().count());
   }

   private EmiIngredient steel() {
      List<EmiStack> stacks = this.example.recipe().secondItems().stream().map(stack -> EmiStack.of(stack.copyWithCount(1))).toList();
      return EmiIngredient.of(stacks, this.example.recipe().steel());
   }

   public List<EmiStack> getOutputs() {
      return List.of(EmiStack.of(this.example.output()));
   }

   public int getDisplayWidth() {
      return 160;
   }

   public int getDisplayHeight() {
      return 40;
   }

   public void addWidgets(WidgetHolder widgets) {
      SoulForgeRecipe recipe = this.example.recipe();
      widgets.addSlot(this.input(), 4, 4);
      if (recipe.steel() > 0) {
         widgets.addSlot(this.steel(), 4, 22);
      }

      widgets.addFillingArrow(50, 12, recipe.time());
      widgets.addSlot(EmiStack.of(this.example.output()), 120, 12).recipeContext(this);
      if (recipe.kind() == SoulForgeRecipe.Kind.SOULBOUND) {
         widgets.addText(Component.translatable("jei.grimsoul.forge_any").withStyle(ChatFormatting.GOLD), 26, 4, 16777215, false);
      }

      if (recipe.essence() > 0) {
         widgets.addText(
            Component.translatable("jei.grimsoul.forge_essence", recipe.essence()).withStyle(ChatFormatting.DARK_AQUA), 26, 4, 16777215, false
         );
      }

      widgets.addText(
         Component.translatable(
               "jei.grimsoul.forge_time", new Object[]{String.format("%.1f", (double)recipe.time() / 20.0), GuiStyle.compact(recipe.totalEnergy())}
            )
            .withStyle(ChatFormatting.GRAY),
         26,
         30,
         16777215,
         false
      );
   }
}
