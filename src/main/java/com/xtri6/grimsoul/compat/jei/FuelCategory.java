package com.xtri6.grimsoul.compat.jei;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.client.GuiStyle;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;

public class FuelCategory implements IRecipeCategory<GrimSoulJeiPlugin.FuelEntry> {
   private static final int WIDTH = 150;
   private static final int HEIGHT = 22;
   private final IDrawable icon;

   public FuelCategory(IGuiHelper guiHelper) {
      this.icon = guiHelper.createDrawableItemLike((ItemLike)Registration.REAPER_GENERATOR.get());
   }

   public RecipeType<GrimSoulJeiPlugin.FuelEntry> getRecipeType() {
      return GrimSoulJeiPlugin.FUEL;
   }

   public Component getTitle() {
      return Component.translatable("jei.grimsoul.generator_fuel");
   }

   public int getWidth() {
      return 150;
   }

   public int getHeight() {
      return 22;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, GrimSoulJeiPlugin.FuelEntry entry, IFocusGroup focuses) {
      builder.addInputSlot(2, 3).setStandardSlotBackground().addItemStack(entry.stack());
   }

   public void draw(GrimSoulJeiPlugin.FuelEntry entry, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
      Font font = Minecraft.getInstance().font;
      GeneratorFuel fuel = entry.fuel();
      graphics.drawString(
         font, Component.translatable("jei.grimsoul.fuel_rate", new Object[]{fuel.fePerTick()}).withStyle(ChatFormatting.GOLD), 24, 4, 16777215, false
      );
      graphics.drawString(
         font,
         Component.translatable(
               "jei.grimsoul.fuel_total",
               new Object[]{String.format("%.1f", (double)fuel.burnTime() / 20.0), GuiStyle.compact((int)Math.min(2147483647L, fuel.totalFe()))}
            )
            .withStyle(ChatFormatting.GRAY),
         24,
         13,
         16777215,
         false
      );
   }
}
