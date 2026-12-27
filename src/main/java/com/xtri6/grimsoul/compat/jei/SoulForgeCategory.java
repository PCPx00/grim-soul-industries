package com.xtri6.grimsoul.compat.jei;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
import com.xtri6.grimsoul.client.GuiStyle;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class SoulForgeCategory implements IRecipeCategory<SoulForgeRecipe.Example> {
   private final IDrawable icon;

   public SoulForgeCategory(IGuiHelper guiHelper) {
      this.icon = guiHelper.createDrawableItemStack(new ItemStack((ItemLike)Registration.SOUL_FORGE_ITEM.get()));
   }

   public RecipeType<SoulForgeRecipe.Example> getRecipeType() {
      return GrimSoulJeiPlugin.FORGE;
   }

   public Component getTitle() {
      return Component.translatable("jei.grimsoul.soul_forge");
   }

   public int getWidth() {
      return 160;
   }

   public int getHeight() {
      return 40;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, SoulForgeRecipe.Example example, IFocusGroup focuses) {
      builder.addInputSlot(4, 4).setStandardSlotBackground().addItemStacks(example.inputs());
      if (example.recipe().steel() > 0) {
         builder.addInputSlot(4, 22).setStandardSlotBackground().addItemStacks(example.recipe().secondItems());
      }

      builder.addOutputSlot(120, 12).setStandardSlotBackground().addItemStack(example.output());
   }

   public void draw(SoulForgeRecipe.Example example, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
      Font font = Minecraft.getInstance().font;
      SoulForgeRecipe recipe = example.recipe();
      if (recipe.kind() == SoulForgeRecipe.Kind.SOULBOUND) {
         graphics.drawString(font, Component.translatable("jei.grimsoul.forge_any").withStyle(ChatFormatting.GOLD), 26, 4, 16777215, false);
      }

      if (recipe.essence() > 0) {
         graphics.drawString(
            font, Component.translatable("jei.grimsoul.forge_essence", recipe.essence()).withStyle(ChatFormatting.DARK_AQUA), 26, 4, 16777215, false
         );
      }

      graphics.drawString(
         font,
         Component.translatable(
               "jei.grimsoul.forge_time", new Object[]{String.format("%.1f", (double)recipe.time() / 20.0), GuiStyle.compact(recipe.totalEnergy())}
            )
            .withStyle(ChatFormatting.GRAY),
         26,
         22,
         16777215,
         false
      );
   }
}
