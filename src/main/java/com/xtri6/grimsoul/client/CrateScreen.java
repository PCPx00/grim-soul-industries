package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.menu.CrateMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class CrateScreen extends AbstractContainerScreen<CrateMenu> {
   private Button voidButton;

   public CrateScreen(CrateMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 200;
      this.inventoryLabelX = GuiStyle.invX(200);
      this.titleLabelX = GuiStyle.invX(200);
      this.imageHeight = 242;
      this.inventoryLabelY = 149;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 16, this.topPos + 5));
      this.voidButton = (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), b -> {
               if (this.minecraft != null && this.minecraft.gameMode != null) {
                  this.minecraft.gameMode.handleInventoryButtonClick(((CrateMenu)this.menu).containerId, 0);
               }
            })
            .bounds(this.leftPos + 200 - 19 - 76, this.topPos + 128, 76, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.crate_void.tooltip")))
            .build()
      );
      this.updateLabels();
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private void updateLabels() {
      if (this.voidButton != null) {
         this.voidButton.setMessage(ReaperScreen.onOff("crate_void", ((CrateMenu)this.menu).getData(0) != 0));
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      GuiStyle.panel(graphics, this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight);

      for (Slot slot : ((CrateMenu)this.menu).slots) {
         GuiStyle.slot(graphics, this.leftPos + slot.x, this.topPos + slot.y, GuiStyle.SLOT_BG);
      }
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.slots", new Object[]{((CrateMenu)this.menu).getData(1), 54}),
         GuiStyle.invX(200),
         131,
         GuiStyle.TEXT_DIM,
         false
      );
   }
}
