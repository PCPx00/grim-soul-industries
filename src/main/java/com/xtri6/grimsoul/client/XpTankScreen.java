package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.CardMachineBlockEntity;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.CardMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class XpTankScreen extends AbstractContainerScreen<CardMachineMenu> {
   private static final int[] AREA_ROW_Y = new int[]{116, 132, 148};
   private static final String[] AXES = new String[]{"X", "Y", "Z"};
   private Button magnetButton;
   private Button areaButton;
   private Button powerButton;
   private Button redstoneButton;

   public XpTankScreen(CardMachineMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 250;
      this.imageHeight = 260;
      this.inventoryLabelY = 165;
      this.inventoryLabelX = GuiStyle.invX(250);
      this.titleLabelX = 12;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));
      int x = this.leftPos;
      int y = this.topPos;
      this.magnetButton = this.button(x + 12, y + 64, 72, 0, "magnet");
      this.powerButton = this.button(x + 89, y + 64, 72, 1, "power");
      this.redstoneButton = this.button(x + 166, y + 64, 72, 2, "redstone");
      Button takeAll = this.button(x + 12, y + 84, 111, 3, "take_all");
      takeAll.setMessage(Component.translatable("gui.grimsoul.take_all"));
      Button takeLevel = this.button(x + 127, y + 84, 111, 4, "take_level");
      takeLevel.setMessage(Component.translatable("gui.grimsoul.take_level"));

      for (int axis = 0; axis < 3; axis++) {
         Tooltip tip = Tooltip.create(Component.translatable("gui.grimsoul.tank_area.tooltip", new Object[]{AXES[axis]}));
         int minusId = 5 + axis * 2;
         this.small(x + 76, y + AREA_ROW_Y[axis], "-", minusId, tip);
         this.small(x + 120, y + AREA_ROW_Y[axis], "+", minusId + 1, tip);
      }

      this.areaButton = this.button(x + 158, y + 115, 80, 11, "tank_show_area");
      Button max = this.button(x + 158, y + 133, 80, 12, "tank_area_max");
      max.setMessage(Component.translatable("gui.grimsoul.area_max"));
      this.updateLabels();
   }

   private Button button(int x, int y, int width, int id, String key) {
      return (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), b -> this.press(id))
            .bounds(x, y, width, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul." + key + ".tooltip")))
            .build()
      );
   }

   private void small(int x, int y, String label, int id, Tooltip tip) {
      this.addRenderableWidget(Button.builder(Component.literal(label), b -> this.press(id)).bounds(x, y, 12, 12).tooltip(tip).build());
   }

   private void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((CardMachineMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private void updateLabels() {
      if (this.magnetButton != null) {
         this.magnetButton.setMessage(ReaperScreen.onOff("magnet", ((CardMachineMenu)this.menu).getData(3) != 0));
         this.areaButton.setMessage(ReaperScreen.onOff("show_area", ((CardMachineMenu)this.menu).getData(11) != 0));
         this.powerButton.setMessage(ReaperScreen.onOff("power", ((CardMachineMenu)this.menu).getData(4) != 0));
         RedstoneMode mode = RedstoneMode.byIndex(((CardMachineMenu)this.menu).getData(5));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + mode.id()));
      }
   }

   private int storedXp() {
      return ((CardMachineMenu)this.menu).getData(0) & 65535 | (((CardMachineMenu)this.menu).getData(1) & 65535) << 16;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + this.imageWidth, y + this.imageHeight);

      for (Slot slot : ((CardMachineMenu)this.menu).slots) {
         GuiStyle.slot(graphics, x + slot.x, y + slot.y, GuiStyle.SLOT_BG);
      }

      float fill = (float)((CardMachineMenu)this.menu).getData(2) / 1000.0F;
      GuiStyle.bar(graphics, x + 12, y + 20, x + this.imageWidth - 12, y + 31, fill);
      Slot card = (Slot)((CardMachineMenu)this.menu).slots.get(0);
      if (!card.hasItem()) {
         GuiStyle.ghost(graphics, new ItemStack((ItemLike)Registration.CARDS.get(UpgradeType.RANGE).get()), x + card.x, y + card.y);
      }

      graphics.fill(x + 8, y + 101, x + this.imageWidth - 8, y + 102, GuiStyle.PANEL_METAL);
      int light = ((CardMachineMenu)this.menu).getData(4) != 0 ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_METAL;
      graphics.fill(x + this.imageWidth - 12, y + 7, x + this.imageWidth - 6, y + 13, light);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      GuiStyle.centered(
         graphics,
         this.font,
         Component.translatable("gui.grimsoul.xp_stored", new Object[]{GuiStyle.compact(this.storedXp())}),
         this.imageWidth / 2,
         22,
         -1,
         true
      );
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.range_cards", new Object[]{((CardMachineMenu)this.menu).getData(7), CardMachineBlockEntity.MAX_RANGE_CARDS}),
         34,
         40,
         GuiStyle.TEXT,
         false
      );
      graphics.drawString(
         this.font, Component.translatable("gui.grimsoul.radius", new Object[]{((CardMachineMenu)this.menu).getData(6)}), 34, 50, GuiStyle.TEXT_DIM, false
      );
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.magnet_area"), 12, 105, GuiStyle.TEXT_ACCENT, false);
      int[] values = new int[]{((CardMachineMenu)this.menu).getData(8), ((CardMachineMenu)this.menu).getData(9), ((CardMachineMenu)this.menu).getData(10)};

      for (int axis = 0; axis < 3; axis++) {
         graphics.drawString(
            this.font, Component.translatable("gui.grimsoul.reach", new Object[]{AXES[axis]}), 12, AREA_ROW_Y[axis] + 2, GuiStyle.TEXT_DIM, false
         );
         GuiStyle.centered(graphics, this.font, String.valueOf(values[axis]), 104, AREA_ROW_Y[axis] + 2, GuiStyle.TEXT);
      }
   }
}
