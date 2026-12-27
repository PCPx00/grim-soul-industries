package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.machine.TargetMode;
import com.xtri6.grimsoul.menu.ReaperMenu;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ReaperScreen extends AbstractContainerScreen<ReaperMenu> {
   private static final int MAIN_W = 176;
   private static final int MAIN_H = 222;
   private static final int SIDE_LEFT = 180;
   private static final int TOTAL_W = 360;
   private static final int TOTAL_H = 296;
   private static final int AREA_HEADER_Y = 128;
   private static final int[] AREA_ROW_Y = new int[]{138, 152, 166};
   private static final int ROW_1 = 182;
   private static final int ROW_2 = 198;
   private static final int ROW_3 = 214;
   private static final int ROW_4 = 230;
   private static final int INFO_Y = 248;
   /** The mob filter panel, under the inventory. */
   private static final int MOBS_Y = 226;
   private Button whitelistButton;
   private Button voidButton;
   private Button voidWhenFullButton;
   private Button showAreaButton;
   private Button autoAreaButton;
   private Button ejectButton;
   private Button magnetButton;
   private Button powerButton;
   private Button redstoneButton;
   private Button targetButton;
   private static final float SEE_THROUGH = 0.3F;

   public ReaperScreen(ReaperMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 360;
      this.imageHeight = 296;
      this.inventoryLabelY = 129;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 16, this.topPos + 5));
      int x = this.leftPos;
      int y = this.topPos;
      this.whitelistButton = this.button(x + 256, y + 68, 92, 12, "whitelist");
      this.voidButton = this.button(x + 256, y + 68 + 18, 92, 13, "void");
      this.voidWhenFullButton = this.button(x + 256, y + 68 + 36, 92, 14, "void_full");
      String[] axes = new String[]{"X", "Y", "Z"};

      for (int axis = 0; axis < 3; axis++) {
         int rowY = y + AREA_ROW_Y[axis];
         Tooltip offsetTip = Tooltip.create(Component.translatable("gui.grimsoul.offset.tooltip", new Object[]{axes[axis]}));
         Tooltip sizeTip = Tooltip.create(Component.translatable("gui.grimsoul.size.tooltip", new Object[]{axes[axis]}));
         this.smallButton(x + 206, rowY, "-", 0 + axis * 2, offsetTip);
         this.smallButton(x + 244, rowY, "+", 0 + axis * 2 + 1, offsetTip);
         this.smallButton(x + 284, rowY, "-", 6 + axis * 2, sizeTip);
         this.smallButton(x + 322, rowY, "+", 6 + axis * 2 + 1, sizeTip);
      }

      this.showAreaButton = this.button(x + 188, y + 182, 78, 15, "show_area");
      this.autoAreaButton = this.button(x + 270, y + 182, 78, 18, "auto_area");
      this.magnetButton = this.button(x + 188, y + 198, 78, 22, "reaper_magnet");
      this.ejectButton = this.button(x + 270, y + 198, 78, 16, "eject");
      Button takeXp = this.button(x + 300, y + 248 - 3, 48, 17, "take_xp");
      takeXp.setMessage(Component.translatable("gui.grimsoul.take_xp_short"));
      this.powerButton = this.button(x + 188, y + 214, 78, 19, "power");
      this.redstoneButton = this.button(x + 270, y + 214, 78, 20, "redstone");
      this.targetButton = this.button(x + 188, y + 230, 160, 21, "target");
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.mobs.open"), b -> this.minecraft.setScreen(new MobFilterScreen(this)))
            .bounds(x + 8, y + MOBS_Y + 46, 78, 16)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.mobs.open.tooltip")))
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.stats.open"), b -> this.minecraft.setScreen(new FarmStatsScreen(this)))
            .bounds(x + 90, y + MOBS_Y + 46, 78, 16)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.stats.open.tooltip")))
            .build()
      );
      this.updateButtonLabels();
   }

   ReaperBlockEntity reaper() {
      return this.minecraft != null
            && this.minecraft.level != null
            && this.minecraft.level.getBlockEntity(((ReaperMenu)this.menu).getPos()) instanceof ReaperBlockEntity reaper
         ? reaper
         : null;
   }

   private Component mobFilterSummary() {
      ReaperBlockEntity reaper = this.reaper();
      int count = reaper == null ? 0 : reaper.getFilteredMobs().size();
      if (count == 0) {
         return Component.translatable("gui.grimsoul.mobs.summary.off");
      } else {
         return Component.translatable(reaper.isOnlyFilteredMobs() ? "gui.grimsoul.mobs.summary.only" : "gui.grimsoul.mobs.summary.except", count);
      }
   }

   private Button button(int x, int y, int width, int id, String tooltipKey) {
      return (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), b -> this.press(id))
            .bounds(x, y, width, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul." + tooltipKey + ".tooltip")))
            .build()
      );
   }

   private void smallButton(int x, int y, String label, int id, Tooltip tooltip) {
      this.addRenderableWidget(Button.builder(Component.literal(label), b -> this.press(id)).bounds(x, y, 12, 12).tooltip(tooltip).build());
   }

   void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((ReaperMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateButtonLabels();
   }

   private boolean flag(int index) {
      return ((ReaperMenu)this.menu).getData(index) != 0;
   }

   static Component onOff(String key, boolean on) {
      return Component.translatable("gui.grimsoul." + key, new Object[]{Component.translatable(on ? "gui.grimsoul.on" : "gui.grimsoul.off")});
   }

   private void updateButtonLabels() {
      if (this.whitelistButton != null) {
         this.whitelistButton.setMessage(Component.translatable(this.flag(6) ? "gui.grimsoul.whitelist" : "gui.grimsoul.blacklist"));
         this.voidButton.setMessage((Component)(!this.flag(16) ? Component.translatable("gui.grimsoul.void.no_card") : onOff("void", this.flag(7))));
         this.voidWhenFullButton.setMessage(Component.translatable(this.flag(8) ? "gui.grimsoul.void_full.on" : "gui.grimsoul.void_full.off"));
         this.showAreaButton.setMessage(onOff("show_area", this.flag(9)));
         this.autoAreaButton.setMessage(onOff("auto_area", this.flag(17)));
         this.ejectButton.setMessage(onOff("eject", this.flag(10)));
         this.magnetButton.setMessage(onOff("magnet", this.flag(21)));
         this.powerButton.setMessage(onOff("power", this.flag(18)));
         RedstoneMode redstone = RedstoneMode.byIndex(((ReaperMenu)this.menu).getData(19));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + redstone.id()));
         TargetMode target = TargetMode.byIndex(((ReaperMenu)this.menu).getData(20));
         this.targetButton.setMessage(Component.translatable("gui.grimsoul.target." + target.id()));
      }
   }

   private ItemStack cardIcon(int index) {
      UpgradeType type = ReaperBlockEntity.CARD_SLOTS[index];
      return new ItemStack((ItemLike)Registration.CARDS.get(type).get());
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      Slot hovered = this.hoveredSlot;
      if (hovered != null && !hovered.hasItem() && ((ReaperMenu)this.menu).getCarried().isEmpty()) {
         int index = ((ReaperMenu)this.menu).slots.indexOf(hovered);
         if (index == 73) {
            graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.reaper_core_slot"), mouseX, mouseY);
            return;
         }

         if (index >= 54 && index < 64) {
            UpgradeType type = ReaperBlockEntity.CARD_SLOTS[index - 54];
            graphics.renderTooltip(
               this.font,
               Component.translatable("gui.grimsoul.card_slot", new Object[]{this.cardIcon(index - 54).getHoverName(), type.maxCards()}),
               mouseX,
               mouseY
            );
            return;
         }
      }

      int rx = mouseX - this.leftPos;
      int ry = mouseY - this.topPos;
      if (rx >= 188 && rx < 348 && ry >= 246 && ry < 278) {
         int interval = Math.max(1, ((ReaperMenu)this.menu).getData(22));
         graphics.renderComponentTooltip(
            this.font,
            List.of(
               Component.translatable(
                  "gui.grimsoul.reaper.rate",
                  new Object[]{String.format(Locale.ROOT, "%.1f", 1200.0 / (double)interval), String.format(Locale.ROOT, "%.2f", (double)interval / 20.0)}
               )
            ),
            mouseX,
            mouseY
         );
      } else {
         this.renderTooltip(graphics, mouseX, mouseY);
      }
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      GuiStyle.setOpacity(0.3F);

      try {
         this.renderBg(graphics, partialTick, mouseX, mouseY);
      } finally {
         GuiStyle.setOpacity(0.93F);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + 176, y + 222);
      GuiStyle.panel(graphics, x + 180, y, x + 360, y + 296);
      GuiStyle.panel(graphics, x, y + MOBS_Y, x + 176, y + 296);
      int activeSlots = ((ReaperMenu)this.menu).getActiveSlots();

      for (int i = 0; i < ((ReaperMenu)this.menu).slots.size(); i++) {
         Slot slot = (Slot)((ReaperMenu)this.menu).slots.get(i);
         int sx = x + slot.x;
         int sy = y + slot.y;
         boolean filter = i >= 64 && i < 73;
         GuiStyle.slot(graphics, sx, sy, !filter && i != 73 ? GuiStyle.SLOT_BG : GuiStyle.FILTER_BG);
         if (i == 73 && !slot.hasItem()) {
            GuiStyle.ghost(graphics, new ItemStack((ItemLike)Registration.DATA_CORE.get()), sx, sy);
         }

         if (i < 54 && i >= activeSlots) {
            graphics.fill(sx, sy, sx + 16, sy + 16, GuiStyle.LOCKED);
         }

         if (i >= 54 && i < 64 && !slot.hasItem()) {
            GuiStyle.ghost(graphics, this.cardIcon(i - 54), sx, sy);
         }
      }

      int light = this.flag(18) ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_METAL;
      graphics.fill(x + 176 - 12, y + 7, x + 176 - 6, y + 13, light);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, true);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT, true);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.mobs.title"), 8, MOBS_Y + 9, GuiStyle.TEXT_ACCENT, true);
      graphics.drawWordWrap(this.font, this.mobFilterSummary(), 8, MOBS_Y + 22, 160, GuiStyle.TEXT);
      int side = 188;
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.upgrades"), side, 7, GuiStyle.TEXT_ACCENT, true);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.filter"), side, 58, GuiStyle.TEXT_ACCENT, true);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.offset"), 208, 128, GuiStyle.TEXT_ACCENT, true);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.size"), 294, 128, GuiStyle.TEXT_ACCENT, true);
      String[] axes = new String[]{"X", "Y", "Z"};
      int[] offsets = new int[]{((ReaperMenu)this.menu).getData(0), ((ReaperMenu)this.menu).getData(1), ((ReaperMenu)this.menu).getData(2)};
      int[] sizes = new int[]{((ReaperMenu)this.menu).getData(3), ((ReaperMenu)this.menu).getData(4), ((ReaperMenu)this.menu).getData(5)};

      for (int axis = 0; axis < 3; axis++) {
         int rowY = AREA_ROW_Y[axis] + 2;
         graphics.drawString(this.font, axes[axis], side, rowY, GuiStyle.TEXT, true);
         GuiStyle.centered(graphics, this.font, Component.literal(String.valueOf((short)offsets[axis])), 231, rowY, GuiStyle.TEXT, true);
         GuiStyle.centered(graphics, this.font, Component.literal(String.valueOf(sizes[axis])), 309, rowY, GuiStyle.TEXT, true);
      }

      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.xp", new Object[]{GuiStyle.compact(((ReaperMenu)this.menu).getStoredXp())}),
         side,
         248,
         GuiStyle.TEXT,
         true
      );
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.limits", new Object[]{((ReaperMenu)this.menu).getData(14), ((ReaperMenu)this.menu).getData(15)}),
         side,
         258,
         GuiStyle.TEXT,
         true
      );
      graphics.drawString(
         this.font, Component.translatable("gui.grimsoul.slots", new Object[]{((ReaperMenu)this.menu).getActiveSlots(), 54}), side, 268, GuiStyle.TEXT, true
      );
      int interval = Math.max(1, ((ReaperMenu)this.menu).getData(22));
      graphics.drawString(
         this.font,
         Component.translatable("gui.grimsoul.reaper.rate_line", new Object[]{String.format(Locale.ROOT, "%.1f", 1200.0 / (double)interval)}),
         side,
         278,
         GuiStyle.TEXT_OK,
         true
      );
   }
}
