package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.CardMachineBlockEntity;
import com.xtri6.grimsoul.blockentity.MobFanBlockEntity;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.CardMachineMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class MobFanScreen extends AbstractContainerScreen<CardMachineMenu> {
   private static final int[] ROW_Y = new int[]{48, 66, 84};
   private static final String[] ROW_KEYS = new String[]{"length", "width", "height"};
   private final List<Button> areaControls = new ArrayList<>();
   private Button areaButton;
   private Button powerButton;
   private Button redstoneButton;

   public MobFanScreen(CardMachineMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 250;
      this.imageHeight = 216;
      this.inventoryLabelY = 121;
      this.inventoryLabelX = GuiStyle.invX(250);
      this.titleLabelX = 12;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));
      int x = this.leftPos;
      int y = this.topPos;
      this.areaControls.clear();

      for (int row = 0; row < 3; row++) {
         Tooltip tip = Tooltip.create(Component.translatable("gui.grimsoul.fan_" + ROW_KEYS[row] + ".tooltip"));
         int minusId = 0 + row * 2;
         this.small(x + 76, y + ROW_Y[row], "-", minusId, tip);
         this.small(x + 120, y + ROW_Y[row], "+", minusId + 1, tip);
      }

      Button max = this.button(x + 12, y + 104, 120, 9, "fan_max");
      this.areaControls.add(max);
      max.setMessage(Component.translatable("gui.grimsoul.fan_max"));
      this.areaButton = this.button(x + 158, y + 46, 80, 6, "fan_area");
      this.powerButton = this.button(x + 158, y + 66, 80, 7, "power");
      this.redstoneButton = this.button(x + 158, y + 86, 80, 8, "redstone");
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
      this.areaControls.add(this.addRenderableWidget(Button.builder(Component.literal(label), b -> this.press(id)).bounds(x, y, 12, 12).tooltip(tip).build()));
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

   private boolean linked() {
      return this.menu.getData(MobFanBlockEntity.DATA_LINKED) != 0;
   }

   private void updateLabels() {
      if (this.areaButton != null) {
         this.areaControls.forEach(b -> b.active = !this.linked());
         this.areaButton.setMessage(ReaperScreen.onOff("show_area", ((CardMachineMenu)this.menu).getData(6) != 0));
         this.powerButton.setMessage(ReaperScreen.onOff("power", ((CardMachineMenu)this.menu).getData(7) != 0));
         RedstoneMode mode = RedstoneMode.byIndex(((CardMachineMenu)this.menu).getData(8));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + mode.id()));
      }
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

      Slot card = (Slot)((CardMachineMenu)this.menu).slots.get(0);
      if (!card.hasItem()) {
         GuiStyle.ghost(graphics, new ItemStack((ItemLike)Registration.CARDS.get(UpgradeType.RANGE).get()), x + card.x, y + card.y);
      }

      graphics.fill(x + 8, y + 42, x + this.imageWidth - 8, y + 43, GuiStyle.PANEL_METAL);
      int light = ((CardMachineMenu)this.menu).getData(7) != 0 ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_METAL;
      graphics.fill(x + this.imageWidth - 12, y + 7, x + this.imageWidth - 6, y + 13, light);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.range_cards", new Object[]{((CardMachineMenu)this.menu).getData(9), CardMachineBlockEntity.MAX_RANGE_CARDS}),
         34,
         22,
         GuiStyle.TEXT,
         false
      );
      graphics.drawString(
         this.font,
         this.linked() ? Component.translatable("gui.grimsoul.linked") : Component.translatable(
            "gui.grimsoul.fan_limits",
            new Object[]{((CardMachineMenu)this.menu).getData(3), ((CardMachineMenu)this.menu).getData(4), ((CardMachineMenu)this.menu).getData(5)}
         ),
         34,
         32,
         this.linked() ? GuiStyle.TEXT_OK : GuiStyle.TEXT_DIM,
         false
      );
      int[] values = new int[]{((CardMachineMenu)this.menu).getData(0), ((CardMachineMenu)this.menu).getData(1), ((CardMachineMenu)this.menu).getData(2)};

      for (int row = 0; row < 3; row++) {
         graphics.drawString(this.font, Component.translatable("gui.grimsoul." + ROW_KEYS[row]), 12, ROW_Y[row] + 2, GuiStyle.TEXT_DIM, false);
         GuiStyle.centered(graphics, this.font, this.linked() ? "-" : String.valueOf(values[row]), 104, ROW_Y[row] + 2, GuiStyle.TEXT);
      }
   }
}
