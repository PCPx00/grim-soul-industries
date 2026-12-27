package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.stats.FarmStats;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/** What a farm makes: kills, loot and XP per hour and in total, and its most killed mobs. Opened from {@link ReaperScreen}. */
public class FarmStatsScreen extends Screen {
   private static final int W = 220;
   private static final int H = 224;
   private static final int TABLE_Y = 26;
   private static final int ROW_H = 12;
   private static final int HOUR_RIGHT = 148;
   private static final int TOTAL_RIGHT = W - 12;
   private static final int ESSENCE_Y = 78;
   private static final int TOP_Y = 106;
   private static final int TOP_ROW_H = 16;
   private static final int REFRESH_TICKS = 20;
   private final ReaperScreen parent;
   private int ticks;

   public FarmStatsScreen(ReaperScreen parent) {
      super(Component.translatable("gui.grimsoul.stats.title"));
      this.parent = parent;
   }

   private int left() {
      return (this.width - W) / 2;
   }

   private int top() {
      return (this.height - H) / 2;
   }

   @Override
   protected void init() {
      int x = this.left();
      int y = this.top();
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.stats.reset"), b -> this.parent.press(ReaperBlockEntity.BTN_STATS_RESET))
            .bounds(x + 12, y + H - 24, 96, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.stats.reset.tooltip")))
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.dossier.back"), b -> this.onClose()).bounds(x + W - 108, y + H - 24, 96, 14).build()
      );
      this.parent.press(ReaperBlockEntity.BTN_STATS_REFRESH);
   }

   @Override
   public void tick() {
      if (++this.ticks % REFRESH_TICKS == 0) {
         this.parent.press(ReaperBlockEntity.BTN_STATS_REFRESH);
      }
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      GuiStyle.panel(graphics, this.left(), this.top(), this.left() + W, this.top() + H);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      ReaperBlockEntity reaper = this.parent.reaper();
      CompoundTag stats = reaper == null ? new CompoundTag() : reaper.getClientStats();
      int x = this.left();
      int y = this.top();
      graphics.drawString(this.font, this.title, x + 12, y + 10, GuiStyle.TEXT_ACCENT, false);
      this.right(graphics, Component.translatable("gui.grimsoul.stats.per_hour").getString(), x + HOUR_RIGHT, y + TABLE_Y, GuiStyle.TEXT_DIM);
      this.right(graphics, Component.translatable("gui.grimsoul.stats.total").getString(), x + TOTAL_RIGHT, y + TABLE_Y, GuiStyle.TEXT_DIM);

      for (FarmStats.Kind kind : FarmStats.Kind.values()) {
         int rowY = y + TABLE_Y + ROW_H * (kind.ordinal() + 1) + 2;
         Component name = Component.translatable("gui.grimsoul.stats." + kind.name().toLowerCase(Locale.ROOT));
         graphics.drawString(this.font, GuiStyle.fit(this.font, name, 80), x + 12, rowY, GuiStyle.TEXT, false);
         this.right(graphics, number(stats.getLong(kind.name() + "Hour")), x + HOUR_RIGHT, rowY, GuiStyle.TEXT_OK);
         this.right(graphics, number(stats.getLong(kind.name() + "Total")), x + TOTAL_RIGHT, rowY, GuiStyle.TEXT);
      }

      int essence = stats.getInt("Essence");
      Component stored = Component.translatable("gui.grimsoul.stats.essence", number(essence), number(ReaperBlockEntity.ESSENCE_CAPACITY));
      graphics.drawString(this.font, GuiStyle.fit(this.font, stored, W - 24), x + 12, y + ESSENCE_Y, GuiStyle.TEXT, false);
      GuiStyle.bar(graphics, x + 12, y + ESSENCE_Y + 11, x + W - 12, y + ESSENCE_Y + 17, (float)essence / ReaperBlockEntity.ESSENCE_CAPACITY);
      graphics.drawString(this.font, Component.translatable("gui.grimsoul.stats.top"), x + 12, y + TOP_Y, GuiStyle.TEXT_ACCENT, false);
      this.renderTopMobs(graphics, stats.getCompound("Top"), x, y + TOP_Y + 11);
   }

   private void renderTopMobs(GuiGraphics graphics, CompoundTag top, int x, int y) {
      List<String> ids = new ArrayList<>(top.getAllKeys());
      ids.sort(Comparator.comparingLong(top::getLong).reversed());
      if (ids.isEmpty()) {
         graphics.drawString(this.font, Component.translatable("gui.grimsoul.stats.none"), x + 12, y + 4, GuiStyle.TEXT_DIM, false);
         return;
      }

      long most = Math.max(1, top.getLong(ids.get(0)));

      for (int row = 0; row < ids.size(); row++) {
         long count = top.getLong(ids.get(row));
         EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(ids.get(row)));
         int rowY = y + row * TOP_ROW_H;
         int length = Math.max(1, (int)((W - 44) * count / most));
         graphics.fill(x + 32, rowY + 1, x + 32 + length, rowY + TOP_ROW_H - 2, 0x50000000 | GuiStyle.ACCENT & 0xFFFFFF);
         SpawnEggItem egg = SpawnEggItem.byId(type);
         if (egg != null) {
            graphics.renderItem(new ItemStack(egg), x + 12, rowY - 1);
         }

         String amount = number(count);
         int amountX = x + W - 16 - this.font.width(amount);
         graphics.drawString(this.font, GuiStyle.fit(this.font, type.getDescription(), amountX - (x + 36) - 6), x + 36, rowY + 3, GuiStyle.TEXT, false);
         graphics.drawString(this.font, amount, amountX, rowY + 3, GuiStyle.TEXT_OK, false);
      }
   }

   private void right(GuiGraphics graphics, String text, int right, int y, int color) {
      graphics.drawString(this.font, text, right - this.font.width(text), y, color, false);
   }

   private static String number(long value) {
      return value < 100000L ? String.format(Locale.ROOT, "%,d", value) : GuiStyle.compact((int)Math.min(Integer.MAX_VALUE, value));
   }

   /** Escape goes back to the Reaper's own screen. */
   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
