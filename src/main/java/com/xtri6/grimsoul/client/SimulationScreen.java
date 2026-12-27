package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.machine.RedstoneMode;
import com.xtri6.grimsoul.menu.SimulationMenu;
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

public class SimulationScreen extends AbstractContainerScreen<SimulationMenu> {
   private static final int BAR_X1 = 154;
   private static final int BAR_X2 = 248;
   private static final int ENERGY_Y = 54;
   private static final int PROGRESS_Y = 66;
   private static final int BUTTON_Y = 154;
   private Button powerButton;
   private Button redstoneButton;
   private Button ejectButton;

   public SimulationScreen(SimulationMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageWidth = 260;
      this.inventoryLabelX = GuiStyle.invX(260);
      this.titleLabelX = 12;
      this.imageHeight = 280;
      this.inventoryLabelY = 187;
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(GuiStyle.themeButton(this.leftPos + this.imageWidth - 26, this.topPos + 5));
      this.powerButton = this.button(12, 0, 115, 0, "power");
      this.redstoneButton = this.button(133, 0, 115, 1, "redstone");
      this.ejectButton = this.button(12, 1, 115, 2, "sim_eject");
      Button takeXp = this.button(133, 1, 115, 3, "sim_take_xp");
      takeXp.setMessage(Component.translatable("gui.grimsoul.take_xp"));
      this.addRenderableWidget(
         Button.builder(
               Component.translatable("gui.grimsoul.dossier.open"),
               b -> this.minecraft.setScreen(new DossierScreen(this, ((SimulationMenu)this.menu).getPos(), (SimulationMenu)this.menu))
            )
            .bounds(this.leftPos + 186, this.topPos + 5, 46, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.dossier.open.tooltip")))
            .build()
      );
      this.updateLabels();
   }

   private Button button(int x, int row, int width, int id, String key) {
      return (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), b -> this.press(id))
            .bounds(this.leftPos + x, this.topPos + 154 + row * 17, width, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul." + key + ".tooltip")))
            .build()
      );
   }

   public void press(int id) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(((SimulationMenu)this.menu).containerId, id);
      }
   }

   protected void containerTick() {
      super.containerTick();
      this.updateLabels();
   }

   private void updateLabels() {
      if (this.powerButton != null) {
         this.powerButton.setMessage(ReaperScreen.onOff("power", ((SimulationMenu)this.menu).getData(12) != 0));
         RedstoneMode mode = RedstoneMode.byIndex(((SimulationMenu)this.menu).getData(13));
         this.redstoneButton.setMessage(Component.translatable("gui.grimsoul.redstone." + mode.id()));
         this.ejectButton.setMessage(ReaperScreen.onOff("eject", ((SimulationMenu)this.menu).getData(14) != 0));
      }
   }

   private ItemStack cardIcon(int index) {
      return new ItemStack((ItemLike)Registration.CARDS.get(SimulationChamberBlockEntity.CARD_SLOTS[index]).get());
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int mx = mouseX - this.leftPos;
      int my = mouseY - this.topPos;
      if (mx >= 154 && mx < 248 && my >= 53 && my < 61) {
         graphics.renderComponentTooltip(
            this.font,
            List.of(
               Component.translatable(
                  "gui.grimsoul.spawner.energy",
                  new Object[]{
                     String.format(Locale.ROOT, "%,d", ((SimulationMenu)this.menu).getSplit(3)),
                     String.format(Locale.ROOT, "%,d", ((SimulationMenu)this.menu).getSplit(5))
                  }
               ),
               Component.translatable("gui.grimsoul.sim.energy_use", new Object[]{String.format(Locale.ROOT, "%,d", ((SimulationMenu)this.menu).getSplit(7))})
            ),
            mouseX,
            mouseY
         );
      } else if (mx >= 12 && mx < 106 && my >= 90 && my < 102) {
         graphics.renderComponentTooltip(this.font, this.rateTooltip(), mouseX, mouseY);
      } else {
         Slot hovered = this.hoveredSlot;
         if (hovered != null && !hovered.hasItem() && ((SimulationMenu)this.menu).getCarried().isEmpty()) {
            int index = ((SimulationMenu)this.menu).slots.indexOf(hovered);
            if (index == 0) {
               graphics.renderTooltip(this.font, Component.translatable("gui.grimsoul.sim.core_slot"), mouseX, mouseY);
               return;
            }

            if (index >= 1 && index < SimulationMenu.OUTPUT_START) {
               int card = index - 1;
               UpgradeType type = SimulationChamberBlockEntity.CARD_SLOTS[card];
               graphics.renderTooltip(
                  this.font,
                  Component.translatable("gui.grimsoul.card_slot", new Object[]{this.cardIcon(card).getHoverName(), type.maxCards()}),
                  mouseX,
                  mouseY
               );
               return;
            }
         }

         this.renderTooltip(graphics, mouseX, mouseY);
      }
   }

   /** How many kills each run rolls: 1, plus 1 per Parallel card. */
   private int runsAtOnce() {
      for (int i = 0; i < SimulationChamberBlockEntity.CARD_COUNT; i++) {
         if (SimulationChamberBlockEntity.CARD_SLOTS[i] == UpgradeType.PARALLEL) {
            return 1 + this.menu.slots.get(SimulationMenu.CARD_START + i).getItem().getCount();
         }
      }

      return 1;
   }

   private List<Component> rateTooltip() {
      if (!DataCoreItem.getMob(((Slot)((SimulationMenu)this.menu).slots.get(0)).getItem()).isPresent()) {
         return List.of(Component.translatable("gui.grimsoul.sim.rate.none"));
      } else {
         int interval = Math.max(1, ((SimulationMenu)this.menu).getData(2));
         double cyclesPerMinute = 1200.0 / (double)interval;
         double runsPerMinute = cyclesPerMinute * this.runsAtOnce();
         double killsPerMinute = runsPerMinute * (double)((SimulationMenu)this.menu).getData(9) / 100.0;
         double fePerMinute = cyclesPerMinute * (double)((SimulationMenu)this.menu).getSplit(7);
         return List.of(
            Component.translatable("gui.grimsoul.sim.rate.title"),
            Component.translatable("gui.grimsoul.sim.rate.at_once", this.runsAtOnce()),
            Component.translatable("gui.grimsoul.sim.rate.runs", new Object[]{String.format(Locale.ROOT, "%.1f", runsPerMinute)}),
            Component.translatable("gui.grimsoul.sim.rate.kills", new Object[]{String.format(Locale.ROOT, "%.1f", killsPerMinute)}),
            Component.translatable("gui.grimsoul.sim.rate.fe", new Object[]{GuiStyle.compact((int)Math.min(2147483647L, Math.round(fePerMinute)))})
         );
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      GuiStyle.panel(graphics, x, y, x + this.imageWidth, y + this.imageHeight);

      for (int i = 0; i < ((SimulationMenu)this.menu).slots.size(); i++) {
         Slot slot = (Slot)((SimulationMenu)this.menu).slots.get(i);
         int sx = x + slot.x;
         int sy = y + slot.y;
         GuiStyle.slot(graphics, sx, sy, i == 0 ? GuiStyle.FILTER_BG : GuiStyle.SLOT_BG);
         if (!slot.hasItem()) {
            ItemStack ghost = ItemStack.EMPTY;
            if (i == 0) {
               ghost = new ItemStack((ItemLike)Registration.DATA_CORE.get());
            } else if (i < SimulationMenu.OUTPUT_START) {
               ghost = this.cardIcon(i - 1);
            }

            if (!ghost.isEmpty()) {
               GuiStyle.ghost(graphics, ghost, sx, sy);
            }
         }
      }

      int energy = ((SimulationMenu)this.menu).getSplit(3);
      int capacity = Math.max(1, ((SimulationMenu)this.menu).getSplit(5));
      int ex1 = x + 154;
      int ex2 = x + 248;
      int ey1 = y + 54;
      int ey2 = y + 54 + 6;
      graphics.fill(ex1 - 1, ey1 - 1, ex2 + 1, ey2 + 1, GuiStyle.SLOT_BORDER);
      graphics.fill(ex1, ey1, ex2, ey2, GuiStyle.BAR_BG);
      int filled = Math.round((float)(ex2 - ex1) * Math.min(1.0F, (float)energy / (float)capacity));
      if (filled > 0) {
         graphics.fill(ex1, ey1, ex1 + filled, ey2, -2047430);
         graphics.fill(ex1, ey1, ex1 + filled, ey1 + 2, -6774);
      }

      int interval = Math.max(1, ((SimulationMenu)this.menu).getData(2));
      GuiStyle.bar(graphics, x + 154, y + 66, x + 248, y + 66 + 6, (float)((SimulationMenu)this.menu).getData(1) / (float)interval);
      boolean running = ((SimulationMenu)this.menu).getData(0) == 0;
      graphics.fill(x + this.imageWidth - 12, y + 7, x + this.imageWidth - 6, y + 13, running ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_METAL);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, GuiStyle.fit(this.font, this.title, 170), this.titleLabelX, this.titleLabelY, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, GuiStyle.TEXT_DIM, false);
      ItemStack coreStack = ((Slot)((SimulationMenu)this.menu).slots.get(0)).getItem();
      Optional<EntityType<?>> mob = DataCoreItem.getMob(coreStack);
      Component mobName = mob.<Component>map(EntityType::getDescription).orElse(Component.translatable("gui.grimsoul.spawner.no_mob"));
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.spawner.mob", new Object[]{mobName}), 34, 22, GuiStyle.TEXT, false);
      if (mob.isPresent()) {
         graphics.drawString(this.font, DataCoreItem.tierName(DataCoreItem.getTier(coreStack)).getString(), 34, 32, GuiStyle.TEXT_ACCENT, false);
      }

      int status = ((SimulationMenu)this.menu).getData(0);
      int color = status == 0 ? GuiStyle.TEXT_OK : GuiStyle.TEXT_WARN;
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.sim.status." + status), 12, 82, color, false);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.upgrades"), 12, 45, GuiStyle.TEXT_ACCENT, false);
      graphics.drawString(this.font, "FE", 124, 53, GuiStyle.TEXT_ENERGY, false);
      graphics.drawString(this.font, this.font.plainSubstrByWidth(Component.translatable("gui.grimsoul.sim.run").getString(), 28), 124, 65, GuiStyle.TEXT_DIM, false);
      int interval = ((SimulationMenu)this.menu).getData(2);
      graphics.drawString(
         this.font,
         Component.translatable(
            "gui.grimsoul.sim.info",
            new Object[]{
               GuiStyle.compact(((SimulationMenu)this.menu).getSplit(7)),
               String.format(Locale.ROOT, "%.1f", (double)interval / 20.0),
               ((SimulationMenu)this.menu).getData(9)
            }
         ),
         12,
         92,
         GuiStyle.TEXT_DIM,
         false
      );
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.output"), 49, 103, GuiStyle.TEXT_ACCENT, false);
      Component stats = Component.translatable(
         "gui.grimsoul.sim.stats",
         new Object[]{GuiStyle.compact(((SimulationMenu)this.menu).getSplit(10)), GuiStyle.compact(((SimulationMenu)this.menu).getSplit(15))}
      );
      graphics.drawString(this.font, stats, 211 - this.font.width(stats), 103, GuiStyle.TEXT_DIM, false);
   }
}
