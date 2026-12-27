package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.menu.SoulForgeMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class SoulForgeScreen extends AbstractContainerScreen<SoulForgeMenu> {
   private static final int ARROW_X1 = 78;
   private static final int ARROW_X2 = 120;
   private static final int ARROW_Y = 56;
   private static final int POWER_X1 = 176;
   private static final int POWER_X2 = 184;
   private static final int POWER_Y1 = 40;
   private static final int POWER_Y2 = 88;
   private static final int ESSENCE_X1 = 162;
   private static final int ESSENCE_X2 = 170;
   private static final int ESSENCE_COLOR = 0xFF2FD6C8;
   private static final int TEXT_X = 8;
   private static final int STRUCTURE_Y = 18;
   private static final int STATUS_Y = 28;
   private static final int TEXT_W = 162;

   public SoulForgeScreen(SoulForgeMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 200;
      this.imageHeight = 180;
      this.inventoryLabelX = 19;
      this.inventoryLabelY = 85;
      this.titleLabelX = 8;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));
   }

   protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
      GuiStyle.panel(g, this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight);
      GuiStyle.slot(g, this.leftPos + 52, this.topPos + 42, GuiStyle.SLOT_BG);
      GuiStyle.slot(g, this.leftPos + 52, this.topPos + 62, GuiStyle.SLOT_BG);
      GuiStyle.slot(g, this.leftPos + 128, this.topPos + 52, GuiStyle.SLOT_BG);

      for (int i = 3; i < ((SoulForgeMenu)this.menu).slots.size(); i++) {
         Slot slot = (Slot)((SoulForgeMenu)this.menu).slots.get(i);
         GuiStyle.slot(g, this.leftPos + slot.x, this.topPos + slot.y, GuiStyle.SLOT_BG);
      }

      int max = ((SoulForgeMenu)this.menu).getData(3);
      int progress = ((SoulForgeMenu)this.menu).getData(2);
      float done = max > 0 ? (float)progress / (float)max : 0.0F;
      GuiStyle.bar(g, this.leftPos + 78, this.topPos + 56, this.leftPos + 120, this.topPos + 56 + 6, done);
      int x1 = this.leftPos + 176;
      int x2 = this.leftPos + 184;
      int y1 = this.topPos + 40;
      int y2 = this.topPos + 88;
      g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, GuiStyle.a(GuiStyle.SLOT_DARK_EDGE));
      g.fill(x1, y1, x2, y2, GuiStyle.a(GuiStyle.BAR_BG));
      int filled = y2 - Math.round((float)(y2 - y1) * this.powerFraction());
      g.fill(x1, filled, x2, y2, GuiStyle.a(GuiStyle.BAR_FILL));
      x1 = this.leftPos + ESSENCE_X1;
      x2 = this.leftPos + ESSENCE_X2;
      g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, GuiStyle.a(GuiStyle.SLOT_DARK_EDGE));
      g.fill(x1, y1, x2, y2, GuiStyle.a(GuiStyle.BAR_BG));
      int essence = (y2 - y1) * this.essence() / SoulForgeBlockEntity.ESSENCE_CAPACITY;
      g.fill(x1, y2 - essence, x2, y2, GuiStyle.a(ESSENCE_COLOR));
   }

   protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
      super.renderLabels(g, mouseX, mouseY);
      boolean formed = ((SoulForgeMenu)this.menu).getData(0) == 1;
      Component structure = formed
         ? Component.translatable("gui.grimsoul.soul_forge.structure_formed")
         : Component.translatable("gui.grimsoul.soul_forge.structure_missing", new Object[]{((SoulForgeMenu)this.menu).getData(1)});
      g.drawString(this.font, this.fit(structure), 8, 18, formed ? GuiStyle.TEXT_OK : GuiStyle.TEXT_WARN, false);
      Component status = Component.translatable(statusKey(((SoulForgeMenu)this.menu).getData(4)));
      g.drawString(this.font, this.fit(status), 8, 28, GuiStyle.TEXT_DIM, false);
   }

   private String fit(Component text) {
      return GuiStyle.fit(this.font, text, 162);
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      int x1 = this.leftPos + 176;
      int x2 = this.leftPos + 184;
      int y1 = this.topPos + 40;
      int y2 = this.topPos + 88;
      if (mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2) {
         g.renderTooltip(
            this.font,
            Component.translatable(
               "gui.grimsoul.soul_forge.energy", new Object[]{GuiStyle.compact(this.energy()), GuiStyle.compact((Integer)Config.FORGE_ENERGY_CAPACITY.get())}
            ),
            mouseX,
            mouseY
         );
      } else if (mouseX >= this.leftPos + ESSENCE_X1 && mouseX <= this.leftPos + ESSENCE_X2 && mouseY >= y1 && mouseY <= y2) {
         g.renderTooltip(
            this.font,
            Component.translatable("gui.grimsoul.soul_forge.essence", GuiStyle.compact(this.essence()), GuiStyle.compact(SoulForgeBlockEntity.ESSENCE_CAPACITY)),
            mouseX,
            mouseY
         );
      } else if (this.isOverStructureLine(mouseX, mouseY)) {
         g.renderTooltip(this.font, buildSteps(), Optional.empty(), mouseX, mouseY);
      } else {
         this.renderTooltip(g, mouseX, mouseY);
      }
   }

   private boolean isOverStructureLine(int mouseX, int mouseY) {
      int x1 = this.leftPos + 8;
      int x2 = this.leftPos + 8 + 162;
      int y1 = this.topPos + 18 - 1;
      int y2 = this.topPos + 28 - 1;
      return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
   }

   private static List<Component> buildSteps() {
      return List.of(
         Component.translatable("gui.grimsoul.soul_forge.build.title").withStyle(ChatFormatting.GOLD),
         Component.translatable("gui.grimsoul.soul_forge.build.1"),
         Component.translatable("gui.grimsoul.soul_forge.build.2"),
         Component.translatable("gui.grimsoul.soul_forge.build.3"),
         Component.translatable("gui.grimsoul.soul_forge.build.4"),
         Component.translatable("gui.grimsoul.soul_forge.build.5").withStyle(ChatFormatting.GRAY)
      );
   }

   private int energy() {
      return ((SoulForgeMenu)this.menu).getSplit(5);
   }

   private int essence() {
      return this.menu.getData(SoulForgeBlockEntity.DATA_ESSENCE);
   }

   private float powerFraction() {
      return Math.min(1.0F, (float)this.energy() / (float)((Integer)Config.FORGE_ENERGY_CAPACITY.get()).intValue());
   }

   private static String statusKey(int status) {
      return switch (status) {
         case 0 -> "gui.grimsoul.soul_forge.status.crafting";
         case 1 -> "gui.grimsoul.soul_forge.status.incomplete";
         case 2 -> "gui.grimsoul.soul_forge.status.no_work";
         case 3 -> "gui.grimsoul.soul_forge.status.no_steel";
         case 4 -> "gui.grimsoul.soul_forge.status.no_power";
         case 5 -> "gui.grimsoul.soul_forge.status.output_full";
         case 6 -> "gui.grimsoul.soul_forge.status.no_recipe";
         case 8 -> "gui.grimsoul.soul_forge.status.need_more";
         case SoulForgeBlockEntity.STATUS_NO_ESSENCE -> "gui.grimsoul.soul_forge.status.no_essence";
         case SoulForgeBlockEntity.STATUS_RITUAL -> "gui.grimsoul.soul_forge.status.ritual";
         default -> "gui.grimsoul.soul_forge.status.idle";
      };
   }
}
