package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.item.ReapersLanternItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.SpawnerMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class SpawnerScreen extends AbstractContainerScreen<SpawnerMenu> {
   private final List<Button> areaControls = new ArrayList<>();
   private Button areaButton;
   private Button powerButton;
   private Button redstoneButton;
   private static final int AREA_TITLE_Y = 138;
   private static final int AREA_HEADER_Y = 150;
   private static final int AREA_ROW_Y = 161;
   private static final int OFFSET_X = 40;
   private static final int SIZE_X = 112;
   private static final int ENERGY_X1 = 30;
   private static final int ENERGY_X2 = 238;
   private static final int ENERGY_Y1 = 125;
   private static final int ENERGY_Y2 = 131;

   public SpawnerScreen(SpawnerMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 250;
      this.inventoryLabelX = GuiStyle.invX(250);
      this.titleLabelX = 12;
      this.imageHeight = 312;
      this.inventoryLabelY = 217;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));
      int x = this.leftPos;
      int y = this.topPos;
      this.areaControls.clear();
      this.areaButton = this.button(x + 12, y + 102, 72, 0, "spawner_area");
      this.powerButton = this.button(x + 89, y + 102, 72, 1, "power");
      this.redstoneButton = this.button(x + 166, y + 102, 72, 2, "redstone");
      String[] axes = new String[]{"X", "Y", "Z"};

      for (int axis = 0; axis < 3; axis++) {
         int rowY = y + 161 + axis * 16;
         Tooltip offsetTip = Tooltip.create(Component.translatable("gui.grimsoul.spawner.offset.tooltip", new Object[]{axes[axis]}));
         Tooltip sizeTip = Tooltip.create(Component.translatable("gui.grimsoul.spawner.size.tooltip", new Object[]{axes[axis]}));
         this.smallButton(x + 40, rowY, "-", 3 + axis * 2, offsetTip);
         this.smallButton(x + 40 + 40, rowY, "+", 3 + axis * 2 + 1, offsetTip);
         this.smallButton(x + 112, rowY, "-", 9 + axis * 2, sizeTip);
         this.smallButton(x + 112 + 40, rowY, "+", 9 + axis * 2 + 1, sizeTip);
      }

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

   private void smallButton(int x, int y, String label, int id, Tooltip tooltip) {
      this.areaControls.add(this.addRenderableWidget(Button.builder(Component.literal(label), b -> this.press(id)).bounds(x, y, 12, 12).tooltip(tooltip).build()));
   }

   private void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((SpawnerMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private boolean linked() {
      return this.menu.getData(EssenceSpawnerBlockEntity.DATA_LINKED) != 0;
   }

   private void updateLabels() {
      if (this.areaButton != null) {
         this.areaControls.forEach(b -> b.active = !this.linked());
         this.areaButton.setMessage(ReaperScreen.onOff("show_area", ((SpawnerMenu)this.menu).getData(7) != 0));
         this.powerButton.setMessage(ReaperScreen.onOff("power", ((SpawnerMenu)this.menu).getData(8) != 0));
         RedstoneMode mode = RedstoneMode.byIndex(((SpawnerMenu)this.menu).getData(9));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + mode.id()));
      }
   }

   private ItemStack cardIcon(int index) {
      return new ItemStack((ItemLike)Registration.CARDS.get(EssenceSpawnerBlockEntity.CARD_SLOTS[index]).get());
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      if (mouseX >= this.leftPos + 30 && mouseX < this.leftPos + 238 && mouseY >= this.topPos + 125 - 1 && mouseY < this.topPos + 131 + 1) {
         graphics.renderComponentTooltip(
            this.font,
            List.of(
               Component.translatable(
                  "gui.grimsoul.spawner.energy",
                  new Object[]{
                     String.format(Locale.ROOT, "%,d", ((SpawnerMenu)this.menu).getSplit(10)),
                     String.format(Locale.ROOT, "%,d", ((SpawnerMenu)this.menu).getSplit(12))
                  }
               ),
               Component.translatable("gui.grimsoul.spawner.energy_use", new Object[]{String.format(Locale.ROOT, "%,d", ((SpawnerMenu)this.menu).getSplit(14))})
            ),
            mouseX,
            mouseY
         );
      } else {
         Slot hovered = this.hoveredSlot;
         if (hovered != null && !hovered.hasItem() && ((SpawnerMenu)this.menu).getCarried().isEmpty()) {
            int index = ((SpawnerMenu)this.menu).slots.indexOf(hovered);
            if (index >= 1 && index < SpawnerMenu.PLAYER_START) {
               int card = index - 1;
               UpgradeType type = EssenceSpawnerBlockEntity.CARD_SLOTS[card];
               graphics.renderTooltip(
                  this.font,
                  Component.translatable("gui.grimsoul.card_slot", new Object[]{this.cardIcon(card).getHoverName(), type.maxCards()}),
                  mouseX,
                  mouseY
               );
               return;
            }

            if (index == 0) {
               graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.lantern_slot"), mouseX, mouseY);
               return;
            }
         }

         int sx = mouseX - this.leftPos;
         int sy = mouseY - this.topPos;
         if (sx >= 12 && sx < 170 && sy >= 78 && sy < 89) {
            int interval = Math.max(1, ((SpawnerMenu)this.menu).getData(1));
            double spawnsPerMinute = 1200.0 / (double)interval;
            int perSpawn = ((SpawnerMenu)this.menu).getData(3);
            graphics.renderComponentTooltip(
               this.font,
               List.of(
                  Component.translatable("gui.grimsoul.spawner.rate.tip", new Object[]{String.format(Locale.ROOT, "%.1f", spawnsPerMinute)}),
                  Component.translatable("gui.grimsoul.spawner.rate.mobs", new Object[]{String.format(Locale.ROOT, "%.1f", spawnsPerMinute * (double)perSpawn)})
               ),
               mouseX,
               mouseY
            );
         } else {
            this.renderTooltip(graphics, mouseX, mouseY);
         }
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + this.imageWidth, y + this.imageHeight);

      for (int i = 0; i < ((SpawnerMenu)this.menu).slots.size(); i++) {
         Slot slot = (Slot)((SpawnerMenu)this.menu).slots.get(i);
         int sx = x + slot.x;
         int sy = y + slot.y;
         GuiStyle.slot(graphics, sx, sy, i == 0 ? GuiStyle.FILTER_BG : GuiStyle.SLOT_BG);
         if (!slot.hasItem()) {
            ItemStack ghost = ItemStack.EMPTY;
            if (i == 0) {
               ghost = new ItemStack((ItemLike)Registration.REAPERS_LANTERN.get());
            } else if (i < SpawnerMenu.PLAYER_START) {
               ghost = this.cardIcon(i - 1);
            }

            if (!ghost.isEmpty()) {
               GuiStyle.ghost(graphics, ghost, sx, sy);
            }
         }
      }

      int interval = Math.max(1, ((SpawnerMenu)this.menu).getData(1));
      float progress = (float)((SpawnerMenu)this.menu).getData(2) / (float)interval;
      GuiStyle.bar(graphics, x + 166, y + 58, x + 238, y + 66, progress);
      int energy = ((SpawnerMenu)this.menu).getSplit(10);
      int capacity = Math.max(1, ((SpawnerMenu)this.menu).getSplit(12));
      int ex1 = x + 30;
      int ex2 = x + 238;
      int ey1 = y + 125;
      int ey2 = y + 131;
      graphics.fill(ex1 - 1, ey1 - 1, ex2 + 1, ey2 + 1, GuiStyle.SLOT_BORDER);
      graphics.fill(ex1, ey1, ex2, ey2, GuiStyle.BAR_BG);
      int filled = Math.round((float)(ex2 - ex1) * Math.min(1.0F, (float)energy / (float)capacity));
      if (filled > 0) {
         graphics.fill(ex1, ey1, ex1 + filled, ey2, -2047430);
         graphics.fill(ex1, ey1, ex1 + filled, ey1 + 2, -6774);
      }

      int light = ((SpawnerMenu)this.menu).getData(8) != 0 ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_METAL;
      graphics.fill(x + this.imageWidth - 12, y + 7, x + this.imageWidth - 6, y + 13, light);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      Optional<EntityType<?>> mob = ReapersLanternItem.getCaptured(((Slot)((SpawnerMenu)this.menu).slots.get(0)).getItem());
      Component mobName = mob.<Component>map(EntityType::getDescription).orElse(Component.translatable("gui.grimsoul.spawner.no_mob"));
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.mob", new Object[]{mobName}), 34, 22, GuiStyle.TEXT, false);
      int status = ((SpawnerMenu)this.menu).getData(0);
      int color = status == 0 ? GuiStyle.TEXT_OK : GuiStyle.TEXT_WARN;
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.status." + status), 34, 32, color, false);
      graphics.drawString(this.font, "FE", 12, 124, GuiStyle.TEXT_ENERGY, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.upgrades"), 12, 45, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.next"), 166, 47, GuiStyle.TEXT_DIM, false);
      int interval = ((SpawnerMenu)this.menu).getData(1);
      String seconds = String.format(Locale.ROOT, "%.1f", (double)interval / 20.0);
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.spawner.rate", new Object[]{((SpawnerMenu)this.menu).getData(3), seconds}),
         12,
         80,
         GuiStyle.TEXT,
         false
      );
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.spawner.nearby", new Object[]{((SpawnerMenu)this.menu).getData(5), ((SpawnerMenu)this.menu).getData(6)}),
         12,
         90,
         GuiStyle.TEXT_DIM,
         false
      );
      int spawnInterval = Math.max(1, ((SpawnerMenu)this.menu).getData(1));
      graphics.drawString(
         this.font,
         Component.translatable(
            "gui.grimsoul.spawner.mobs_per_min",
            new Object[]{String.format(Locale.ROOT, "%.1f", 1200.0 / (double)spawnInterval * (double)((SpawnerMenu)this.menu).getData(3))}
         ),
         150,
         80,
         GuiStyle.TEXT_OK,
         false
      );
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.area"), 12, 138, GuiStyle.TEXT_ACCENT, false);
      if (this.linked()) {
         graphics.drawString(this.font, GuiStyle.fit(this.font, Component.translatable("gui.grimsoul.linked"), 238 - 130), 130, 138, GuiStyle.TEXT_OK, false);
      }

      GuiStyle.centered(graphics, this.font, Component.translatable("gui.grimsoul.offset").getString(), 66, 150, GuiStyle.TEXT_ACCENT);
      GuiStyle.centered(graphics, this.font, Component.translatable("gui.grimsoul.size").getString(), 138, 150, GuiStyle.TEXT_ACCENT);
      String[] axes = new String[]{"X", "Y", "Z"};

      for (int axis = 0; axis < 3; axis++) {
         int rowY = 161 + axis * 16 + 2;
         graphics.drawString(this.font, axes[axis], 26, rowY, GuiStyle.TEXT_DIM, false);
         GuiStyle.centered(graphics, this.font, this.linked() ? "-" : String.valueOf((short)((SpawnerMenu)this.menu).getData(16 + axis)), 66, rowY, GuiStyle.TEXT);
         GuiStyle.centered(graphics, this.font, this.linked() ? "-" : String.valueOf(((SpawnerMenu)this.menu).getData(19 + axis)), 138, rowY, GuiStyle.TEXT);
      }

      int maxSize = ((SpawnerMenu)this.menu).getData(22);
      int maxOffset = ((SpawnerMenu)this.menu).getData(23);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.limits", new Object[]{maxSize}), 176, 163, GuiStyle.TEXT_DIM, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.limits_offset", new Object[]{maxOffset}), 176, 179, GuiStyle.TEXT_DIM, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.limits_hint"), 176, 195, GuiStyle.TEXT_DIM, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.limits_hint2"), 176, 205, GuiStyle.TEXT_DIM, false);
   }
}
