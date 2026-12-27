package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.blockentity.EnergyCellBlockEntity;
import com.xtri6.grimsoul.machine.RelativeSide;
import com.xtri6.grimsoul.menu.CellMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class CellScreen extends AbstractContainerScreen<CellMenu> {
   private static final int COLOR_IN = -12685352;
   private static final int COLOR_OUT = -2061778;
   private static final int COLOR_OFF = -12961470;
   private static final int MAP_X = 156;
   private static final int MAP_Y = 60;
   private static final int PITCH = 15;
   private static final int SIZE = 14;
   private static final int BAR_X1 = 12;
   private static final int BAR_X2 = 32;
   private static final int BAR_Y1 = 20;
   private static final int BAR_Y2 = 100;
   private final CellScreen.SideButton[] sideButtons = new CellScreen.SideButton[RelativeSide.values().length];

   public CellScreen(CellMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 232;
      this.imageHeight = 216;
      this.inventoryLabelX = GuiStyle.invX(232);
      this.inventoryLabelY = 121;
   }

   private static int[] layout(RelativeSide side) {
      return switch (side) {
         case TOP -> new int[]{1, 0};
         case LEFT -> new int[]{0, 1};
         case FRONT -> new int[]{1, 1};
         case RIGHT -> new int[]{2, 1};
         case BACK -> new int[]{3, 1};
         case BOTTOM -> new int[]{1, 2};
      };
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 16, this.topPos + 5));

      for (RelativeSide side : RelativeSide.values()) {
         int[] cell = layout(side);
         this.sideButtons[side.ordinal()] = (CellScreen.SideButton)this.addRenderableWidget(
            new CellScreen.SideButton(this.leftPos + 156 + cell[0] * 15, this.topPos + 60 + cell[1] * 15, side, 0 + side.ordinal())
         );
      }

      this.updateLabels();
   }

   private void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((CellMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private void updateLabels() {
      int packed = ((CellMenu)this.menu).getData(8);

      for (RelativeSide side : RelativeSide.values()) {
         int mode = EnergyCellBlockEntity.unpackSide(packed, side);
         CellScreen.SideButton button = this.sideButtons[side.ordinal()];
         if (button != null) {
            button.color = mode == 0 ? -12685352 : (mode == 1 ? -2061778 : -12961470);
            String modeKey = mode == 0 ? "in" : (mode == 1 ? "out" : "off");
            button.setTooltip(
               Tooltip.create(
                  Component.translatable(
                     "gui.grimsoul.cell.side",
                     new Object[]{Component.translatable("gui.grimsoul.side." + side.id()), Component.translatable("gui.grimsoul.side.mode." + modeKey)}
                  )
               )
            );
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      Slot hovered = this.hoveredSlot;
      if (hovered != null && !hovered.hasItem() && ((CellMenu)this.menu).getCarried().isEmpty() && ((CellMenu)this.menu).slots.indexOf(hovered) < 1) {
         graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.charge_slot"), mouseX, mouseY);
      } else {
         this.renderTooltip(graphics, mouseX, mouseY);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + this.imageWidth, y + this.imageHeight);
      int energy = ((CellMenu)this.menu).getSplit(0);
      int capacity = Math.max(1, ((CellMenu)this.menu).getSplit(2));
      graphics.fill(x + 12 - 1, y + 20 - 1, x + 32 + 1, y + 100 + 1, GuiStyle.SLOT_BORDER);
      graphics.fill(x + 12, y + 20, x + 32, y + 100, GuiStyle.BAR_BG);
      int filled = Math.round(80.0F * Math.min(1.0F, (float)energy / (float)capacity));
      if (filled > 0) {
         graphics.fill(x + 12, y + 100 - filled, x + 32, y + 100, -2047430);
         graphics.fill(x + 12, y + 100 - filled, x + 12 + 3, y + 100, -6774);
      }

      for (int i = 1; i < 8; i++) {
         int ty = y + 20 + 80 * i / 8;
         graphics.fill(x + 32 - 4, ty, x + 32, ty + 1, Integer.MIN_VALUE);
      }

      for (Slot slot : ((CellMenu)this.menu).slots) {
         GuiStyle.slot(graphics, x + slot.x, y + slot.y, GuiStyle.SLOT_BG);
      }

      Slot charge = (Slot)((CellMenu)this.menu).slots.get(0);
      GuiStyle.chargeSlotExtras(graphics, x + charge.x, y + charge.y, charge.hasItem(), ((CellMenu)this.menu).getData(9));
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      int energy = ((CellMenu)this.menu).getSplit(0);
      int capacity = ((CellMenu)this.menu).getSplit(2);
      int percent = capacity <= 0 ? 0 : (int)((long)energy * 100L / (long)capacity);
      graphics.drawString(this.font, String.format(Locale.ROOT, "%,d FE", energy), 42, 20, GuiStyle.TEXT, false);
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.cell.of", new Object[]{String.format(Locale.ROOT, "%,d", capacity), percent}),
         42,
         30,
         GuiStyle.TEXT_DIM,
         false
      );
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.cell.in", new Object[]{GuiStyle.compact(((CellMenu)this.menu).getSplit(4))}),
         42,
         48,
         GuiStyle.TEXT_IN,
         false
      );
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.cell.out", new Object[]{GuiStyle.compact(((CellMenu)this.menu).getSplit(6))}),
         42,
         58,
         GuiStyle.TEXT_OUT,
         false
      );
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.cell.sides"), 156, 50, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.charge"), 42, 69, GuiStyle.TEXT_ACCENT, false);
      int permille = ((CellMenu)this.menu).getData(9);
      if (permille >= 0 && ((Slot)((CellMenu)this.menu).slots.get(0)).hasItem()) {
         graphics.drawString(
            this.font,
            Component.translatable(permille >= 1000 ? "gui.grimsoul.charge.full" : "gui.grimsoul.charge.percent", new Object[]{permille / 10}),
            64,
            84,
            permille >= 1000 ? GuiStyle.TEXT_OK : GuiStyle.TEXT_ENERGY,
            false
         );
      }

      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
   }

   private class SideButton extends Button {
      private final RelativeSide side;
      int color = -12961470;

      SideButton(int x, int y, RelativeSide side, int id) {
         super(x, y, 14, 14, Component.empty(), b -> CellScreen.this.press(id), DEFAULT_NARRATION);
         this.side = side;
      }

      protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         int x1 = this.getX();
         int y1 = this.getY();
         int x2 = x1 + this.width;
         int y2 = y1 + this.height;
         graphics.fill(x1, y1, x2, y2, this.isHoveredOrFocused() ? GuiStyle.TEXT : GuiStyle.PANEL_EDGE);
         graphics.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, this.color);
         graphics.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, 1090519039);
         String label = Component.translatable("gui.grimsoul.side.short." + this.side.id()).getString();
         graphics.drawString(CellScreen.this.font, label, x1 + (this.width - CellScreen.this.font.width(label)) / 2 + 1, y1 + 3, -1, true);
      }
   }
}
