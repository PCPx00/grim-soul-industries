package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.blockentity.ReaperGeneratorBlockEntity;
import com.xtri6.grimsoul.machine.ItemSideMode;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.machine.RelativeSide;
import com.xtri6.grimsoul.menu.GeneratorMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
   private static final int SIDE_SIZE = 14;
   private static final int SIDE_PITCH = 15;
   private static final int SIDES_Y = 130;
   private static final int ITEM_MAP_X = 16;
   private static final int ENERGY_MAP_X = 98;
   private static final int BUTTON_Y = 120;
   private static final int COLOR_OFF = -12961470;
   private static final int COLOR_IN = -12685352;
   private static final int COLOR_OUT = -2061778;
   private static final int COLOR_BOTH = -7712800;
   private static final int COLOR_ENERGY = -2047430;
   private static final int ENERGY_FILL = -2047430;
   private static final int ENERGY_SHINE = -6774;
   private final GeneratorScreen.SideButton[] itemButtons = new GeneratorScreen.SideButton[RelativeSide.values().length];
   private final GeneratorScreen.SideButton[] energyButtons = new GeneratorScreen.SideButton[RelativeSide.values().length];
   private Button powerButton;
   private Button redstoneButton;
   private Button ejectButton;
   private Button passButton;

   public GeneratorScreen(GeneratorMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 260;
      this.inventoryLabelX = GuiStyle.invX(260);
      this.titleLabelX = 12;
      this.imageHeight = 274;
      this.inventoryLabelY = 181;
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
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));

      for (RelativeSide side : RelativeSide.values()) {
         int[] cell = layout(side);
         int dy = this.topPos + 130 + cell[1] * 15;
         this.itemButtons[side.ordinal()] = (GeneratorScreen.SideButton)this.addRenderableWidget(
            new GeneratorScreen.SideButton(this.leftPos + 16 + cell[0] * 15, dy, side, 0 + side.ordinal())
         );
         this.energyButtons[side.ordinal()] = (GeneratorScreen.SideButton)this.addRenderableWidget(
            new GeneratorScreen.SideButton(this.leftPos + 98 + cell[0] * 15, dy, side, 6 + side.ordinal())
         );
      }

      this.powerButton = this.button(0, 12, "power");
      this.redstoneButton = this.button(1, 13, "redstone");
      this.ejectButton = this.button(2, 14, "generator_eject");
      this.passButton = this.button(3, 15, "generator_pass");
      this.updateLabels();
   }

   private Button button(int row, int id, String key) {
      return (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), b -> this.press(id))
            .bounds(this.leftPos + 176, this.topPos + 120 + row * 16, 72, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul." + key + ".tooltip")))
            .build()
      );
   }

   private void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((GeneratorMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private void updateLabels() {
      if (this.powerButton != null) {
         this.powerButton.setMessage(ReaperScreen.onOff("power", ((GeneratorMenu)this.menu).getData(10) != 0));
         RedstoneMode mode = RedstoneMode.byIndex(((GeneratorMenu)this.menu).getData(11));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + mode.id()));
         this.ejectButton.setMessage(ReaperScreen.onOff("eject", ((GeneratorMenu)this.menu).getData(12) != 0));
         this.passButton.setMessage(ReaperScreen.onOff("generator_pass", ((GeneratorMenu)this.menu).getData(13) != 0));
         int itemSides = ((GeneratorMenu)this.menu).getData(8);
         int energySides = ((GeneratorMenu)this.menu).getData(9);

         for (RelativeSide side : RelativeSide.values()) {
            Component sideName = Component.translatable("gui.grimsoul.side." + side.id());
            ItemSideMode itemMode = ReaperGeneratorBlockEntity.unpackItemSide(itemSides, side);
            GeneratorScreen.SideButton itemButton = this.itemButtons[side.ordinal()];

            itemButton.color = switch (itemMode) {
               case OFF -> -12961470;
               case INPUT -> -12685352;
               case OUTPUT -> -2061778;
               case BOTH -> -7712800;
            };
            itemButton.setTooltip(
               Tooltip.create(
                  Component.translatable("gui.grimsoul.side.items", new Object[]{sideName, Component.translatable("gui.grimsoul.side.mode." + itemMode.id())})
               )
            );
            boolean energyOut = ReaperGeneratorBlockEntity.unpackEnergySide(energySides, side);
            GeneratorScreen.SideButton energyButton = this.energyButtons[side.ordinal()];
            energyButton.color = energyOut ? -2047430 : -12961470;
            energyButton.setTooltip(
               Tooltip.create(
                  Component.translatable(
                     "gui.grimsoul.side.energy",
                     new Object[]{sideName, Component.translatable(energyOut ? "gui.grimsoul.side.mode.out" : "gui.grimsoul.side.mode.off")}
                  )
               )
            );
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int x = this.leftPos + 78;
      int y = this.topPos + 22;
      if (mouseX >= x && mouseX < x + 10 && mouseY >= y && mouseY < y + 52) {
         graphics.renderTooltip(
            this.font,
            Component.translatable(
               "gui.grimsoul.generator.energy_tooltip",
               new Object[]{
                  String.format(Locale.ROOT, "%,d", ((GeneratorMenu)this.menu).getSplit(0)),
                  String.format(Locale.ROOT, "%,d", ((GeneratorMenu)this.menu).getSplit(2))
               }
            ),
            mouseX,
            mouseY
         );
      } else {
         Slot hovered = this.hoveredSlot;
         if (hovered != null && !hovered.hasItem() && ((GeneratorMenu)this.menu).getCarried().isEmpty()) {
            int index = ((GeneratorMenu)this.menu).slots.indexOf(hovered);
            if (index < 9) {
               graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.generator.fuel_slot"), mouseX, mouseY);
               return;
            }

            if (index == 18) {
               graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.charge_slot"), mouseX, mouseY);
               return;
            }

            if (index < 19) {
               graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.generator.output_slot"), mouseX, mouseY);
               return;
            }
         }

         this.renderTooltip(graphics, mouseX, mouseY);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + this.imageWidth, y + this.imageHeight);

      for (int i = 0; i < ((GeneratorMenu)this.menu).slots.size(); i++) {
         Slot slot = (Slot)((GeneratorMenu)this.menu).slots.get(i);
         int bg = i < 9 ? GuiStyle.FILTER_BG : GuiStyle.SLOT_BG;
         GuiStyle.slot(graphics, x + slot.x, y + slot.y, bg);
      }

      Slot charge = (Slot)((GeneratorMenu)this.menu).slots.get(18);
      GuiStyle.chargeSlotExtras(graphics, x + charge.x, y + charge.y, charge.hasItem(), ((GeneratorMenu)this.menu).getData(14));
      int energy = ((GeneratorMenu)this.menu).getSplit(0);
      int capacity = Math.max(1, ((GeneratorMenu)this.menu).getSplit(2));
      int bx1 = x + 78;
      int by1 = y + 22;
      int bx2 = x + 88;
      int by2 = y + 74;
      graphics.fill(bx1 - 1, by1 - 1, bx2 + 1, by2 + 1, GuiStyle.SLOT_BORDER);
      graphics.fill(bx1, by1, bx2, by2, GuiStyle.BAR_BG);
      int filled = Math.round((float)(by2 - by1) * Math.min(1.0F, (float)energy / (float)capacity));
      if (filled > 0) {
         graphics.fill(bx1, by2 - filled, bx2, by2, -2047430);
         graphics.fill(bx1, by2 - filled, bx1 + 2, by2, -6774);
      }

      int burn = ((GeneratorMenu)this.menu).getData(6);
      int burnTotal = Math.max(1, ((GeneratorMenu)this.menu).getData(7));
      GuiStyle.bar(graphics, x + 98, y + 68, x + 248, y + 74, (float)burn / (float)burnTotal);
      int light = ((GeneratorMenu)this.menu).getData(4) == 0 && ((GeneratorMenu)this.menu).getData(5) == 0 ? GuiStyle.PANEL_METAL : GuiStyle.ACCENT_GLOW;
      graphics.fill(x + this.imageWidth - 12, y + 7, x + this.imageWidth - 6, y + 13, light);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      int energy = ((GeneratorMenu)this.menu).getSplit(0);
      int capacity = ((GeneratorMenu)this.menu).getSplit(2);
      int rate = ((GeneratorMenu)this.menu).getSplit(4);
      int burn = ((GeneratorMenu)this.menu).getData(6);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.generator.energy"), 98, 22, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, GuiStyle.compact(energy) + " / " + GuiStyle.compact(capacity) + " FE", 98, 32, GuiStyle.TEXT, false);
      Component status = rate > 0
         ? Component.translatable("gui.grimsoul.generator.making", new Object[]{GuiStyle.compact(rate)})
         : Component.translatable(burn > 0 ? "gui.grimsoul.generator.full" : "gui.grimsoul.generator.idle");
      graphics.drawString(this.font, status, 98, 44, rate > 0 ? GuiStyle.TEXT_OK : GuiStyle.TEXT_WARN, false);
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.generator.burn", new Object[]{String.format(Locale.ROOT, "%.1f", (double)burn / 20.0)}),
         98,
         56,
         GuiStyle.TEXT_DIM,
         false
      );
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.generator.output"), 49, 86, GuiStyle.TEXT_ACCENT, false);
      GuiStyle.centered(graphics, this.font, Component.translatable("gui.grimsoul.charge").getString(), 230, 26, GuiStyle.TEXT_ACCENT);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.generator.item_sides"), 16, 120, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.generator.energy_sides"), 98, 120, GuiStyle.TEXT_ACCENT, false);
   }

   private class SideButton extends Button {
      private final RelativeSide side;
      int color = -12961470;

      SideButton(int x, int y, RelativeSide side, int id) {
         super(x, y, 14, 14, Component.empty(), b -> GeneratorScreen.this.press(id), DEFAULT_NARRATION);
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
         graphics.drawString(GeneratorScreen.this.font, label, x1 + (this.width - GeneratorScreen.this.font.width(label)) / 2 + 1, y1 + 3, -1, true);
      }
   }
}
