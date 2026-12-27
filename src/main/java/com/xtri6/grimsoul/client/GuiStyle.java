package com.xtri6.grimsoul.client;

import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class GuiStyle {
   public static int PANEL_BG;
   public static int PANEL_EDGE;
   public static int PANEL_METAL;
   public static int PANEL_METAL_LIGHT;
   public static int PANEL_SHADOW;
   public static int ACCENT;
   public static int ACCENT_GLOW;
   public static int SLOT_BG;
   public static int SLOT_BORDER;
   public static int SLOT_DARK_EDGE;
   public static int SLOT_LIGHT_EDGE;
   public static int FILTER_BG;
   public static int LOCKED;
   public static int GHOST;
   public static int TEXT;
   public static int TEXT_ACCENT;
   public static int TEXT_DIM;
   public static int TEXT_OK;
   public static int TEXT_WARN;
   public static int TEXT_ENERGY;
   public static int TEXT_IN;
   public static int TEXT_OUT;
   public static int BAR_BG;
   public static int BAR_FILL;
   public static int BAR_FILL_LIGHT;
   private static GuiStyle.Theme theme = GuiStyle.Theme.REAPER;
   public static final float DEFAULT_OPACITY = 0.93F;
   private static float opacity = 0.93F;
   private static final int[][] BOLT = new int[][]{
      {2, 8, 11}, {3, 7, 10}, {4, 7, 9}, {5, 6, 9}, {6, 5, 8}, {7, 5, 11}, {8, 7, 10}, {9, 7, 9}, {10, 6, 8}, {11, 6, 7}, {12, 5, 7}, {13, 5, 6}
   };

   public static void setOpacity(float value) {
      opacity = Math.max(0.0F, Math.min(1.0F, value));
   }

   public static int a(int argb) {
      if (opacity >= 1.0F) {
         return argb;
      } else {
         int alpha = Math.round((float)(argb >>> 24 & 0xFF) * opacity);
         return alpha << 24 | argb & 16777215;
      }
   }

   private GuiStyle() {
   }

   public static GuiStyle.Theme theme() {
      return theme;
   }

   public static void apply(GuiStyle.Theme newTheme) {
      theme = newTheme;
      switch (newTheme) {
         case REAPER:
            PANEL_EDGE = -13949644;
            PANEL_METAL = -6514521;
            PANEL_METAL_LIGHT = -3421997;
            PANEL_SHADOW = -9540998;
            PANEL_BG = -2237469;
            ACCENT = -7712800;
            ACCENT_GLOW = -5870593;
            SLOT_BG = -6317142;
            SLOT_BORDER = -855818;
            SLOT_DARK_EDGE = -10659478;
            SLOT_LIGHT_EDGE = -855818;
            FILTER_BG = -4874533;
            LOCKED = -1066768778;
            GHOST = -1328953646;
            TEXT = -14278354;
            TEXT_ACCENT = -9818172;
            TEXT_DIM = -10791322;
            TEXT_OK = -14779858;
            TEXT_WARN = -5088768;
            TEXT_ENERGY = -6656512;
            TEXT_IN = -14002752;
            TEXT_OUT = -4169702;
            BAR_BG = -11909547;
            BAR_FILL = -7712800;
            BAR_FILL_LIGHT = -3562753;
            break;
         case VANILLA:
            PANEL_EDGE = -16777216;
            PANEL_METAL = -3750202;
            PANEL_METAL_LIGHT = -1;
            PANEL_SHADOW = -11184811;
            PANEL_BG = -3750202;
            ACCENT = -3750202;
            ACCENT_GLOW = -7631989;
            SLOT_BG = -7631989;
            SLOT_BORDER = -3750202;
            SLOT_DARK_EDGE = -13158601;
            SLOT_LIGHT_EDGE = -1;
            FILTER_BG = -6648918;
            LOCKED = -1336584875;
            GHOST = -1601467509;
            TEXT = -12566464;
            TEXT_ACCENT = -12566464;
            TEXT_DIM = -10461088;
            TEXT_OK = -14782934;
            TEXT_WARN = -6665728;
            TEXT_ENERGY = -8759296;
            TEXT_IN = -14005592;
            TEXT_OUT = -5746662;
            BAR_BG = -13158601;
            BAR_FILL = -7712800;
            BAR_FILL_LIGHT = -3562753;
            break;
         case DARK:
            PANEL_EDGE = -16053746;
            PANEL_METAL = -11909037;
            PANEL_METAL_LIGHT = -9672072;
            PANEL_SHADOW = -14014158;
            PANEL_BG = -15132642;
            ACCENT = -7712800;
            ACCENT_GLOW = -4616961;
            SLOT_BG = -14277588;
            SLOT_BORDER = -11053985;
            SLOT_DARK_EDGE = -15658987;
            SLOT_LIGHT_EDGE = -11053985;
            FILTER_BG = -13359541;
            LOCKED = -804648691;
            GHOST = -1070321088;
            TEXT = -1777428;
            TEXT_ACCENT = -4616961;
            TEXT_DIM = -7435623;
            TEXT_OK = -6560357;
            TEXT_WARN = -15770;
            TEXT_ENERGY = -2047430;
            TEXT_IN = -8411393;
            TEXT_OUT = -20378;
            BAR_BG = -15856366;
            BAR_FILL = -7712800;
            BAR_FILL_LIGHT = -3562753;
      }
   }

   public static void cycleTheme() {
      GuiStyle.Theme next = GuiStyle.Theme.values()[(theme.ordinal() + 1) % GuiStyle.Theme.values().length];
      apply(next);
      ClientConfig.saveTheme(next);
   }

   public static Button themeButton(int x, int y) {
      return new GuiStyle.ThemeButton(x, y);
   }

   public static void panel(GuiGraphics g, int x1, int y1, int x2, int y2) {
      if (opacity < 1.0F) {
         g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, a(PANEL_BG));
         outline(g, x1, y1, x2, y2, PANEL_EDGE);
         if (theme != GuiStyle.Theme.VANILLA) {
            g.fill(x1 + 3, y1 + 3, x2 - 3, y1 + 4, ACCENT);
         }
      } else if (theme == GuiStyle.Theme.VANILLA) {
         g.fill(x1 + 1, y1, x2 - 1, y2, a(PANEL_EDGE));
         g.fill(x1, y1 + 1, x2, y2 - 1, a(PANEL_EDGE));
         g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, a(PANEL_BG));
         g.fill(x1 + 1, y1 + 1, x2 - 3, y1 + 3, a(PANEL_METAL_LIGHT));
         g.fill(x1 + 1, y1 + 1, x1 + 3, y2 - 3, a(PANEL_METAL_LIGHT));
         g.fill(x1 + 3, y2 - 3, x2 - 1, y2 - 1, a(PANEL_SHADOW));
         g.fill(x2 - 3, y1 + 3, x2 - 1, y2 - 1, a(PANEL_SHADOW));
      } else {
         g.fill(x1, y1, x2, y2, a(PANEL_EDGE));
         g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, a(PANEL_METAL));
         g.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, a(PANEL_METAL_LIGHT));
         g.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, a(PANEL_SHADOW));
         g.fill(x1 + 3, y1 + 3, x2 - 3, y2 - 3, a(PANEL_BG));
         g.fill(x1 + 3, y1 + 3, x2 - 3, y1 + 4, a(ACCENT));
         g.fill(x1 + 1, y1 + 1, x1 + 3, y1 + 3, a(ACCENT_GLOW));
         g.fill(x2 - 3, y1 + 1, x2 - 1, y1 + 3, a(ACCENT_GLOW));
         g.fill(x1 + 1, y2 - 3, x1 + 3, y2 - 1, a(ACCENT_GLOW));
         g.fill(x2 - 3, y2 - 3, x2 - 1, y2 - 1, a(ACCENT_GLOW));
      }
   }

   public static void slot(GuiGraphics g, int x, int y, int bg) {
      if (opacity < 1.0F) {
         g.fill(x, y, x + 16, y + 16, a(bg));
         outline(g, x - 1, y - 1, x + 17, y + 17, SLOT_DARK_EDGE);
      } else {
         g.fill(x - 1, y - 1, x + 17, y + 17, a(SLOT_LIGHT_EDGE));
         g.fill(x - 1, y - 1, x + 16, y + 16, a(SLOT_DARK_EDGE));
         g.fill(x, y, x + 16, y + 16, a(bg));
      }
   }

   public static void bar(GuiGraphics g, int x1, int y1, int x2, int y2, float fraction) {
      g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, a(SLOT_DARK_EDGE));
      g.fill(x1, y1, x2, y2, a(BAR_BG));
      int filled = x1 + Math.round((float)(x2 - x1) * Math.max(0.0F, Math.min(1.0F, fraction)));
      if (filled > x1) {
         g.fill(x1, y1, filled, y2, a(BAR_FILL));
         g.fill(x1, y1, filled, y1 + 2, a(BAR_FILL_LIGHT));
      }
   }

   private static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
      g.fill(x1, y1, x2, y1 + 1, color);
      g.fill(x1, y2 - 1, x2, y2, color);
      g.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
      g.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
   }

   /** Shortens text with "..." so it can't run into whatever is next to it. */
   public static String fit(Font font, Component text, int width) {
      String full = text.getString();
      return font.width(full) <= width ? full : font.plainSubstrByWidth(full, width - font.width("...")) + "...";
   }

   public static void centered(GuiGraphics g, Font font, String text, int cx, int y, int color) {
      g.drawString(font, text, cx - font.width(text) / 2, y, color, false);
   }

   public static void centered(GuiGraphics g, Font font, Component text, int cx, int y, int color, boolean shadow) {
      g.drawString(font, text, cx - font.width(text) / 2, y, color, shadow);
   }

   public static int invX(int screenWidth) {
      return (screenWidth - 162) / 2;
   }

   public static void ghost(GuiGraphics g, ItemStack ghost, int x, int y) {
      g.renderFakeItem(ghost, x, y);
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 250.0F);
      g.fill(x, y, x + 16, y + 16, GHOST);
      g.pose().popPose();
   }

   public static void chargeSlotExtras(GuiGraphics g, int x, int y, boolean hasItem, int permille) {
      if (hasItem) {
         if (permille >= 0) {
            int filled = Math.round((float)(16 * Math.min(1000, permille)) / 1000.0F);
            g.fill(x, y + 18, x + 16, y + 20, BAR_BG);
            if (filled > 0) {
               g.fill(x, y + 18, x + filled, y + 20, permille >= 1000 ? -12599473 : -2047430);
            }
         }
      } else {
         int color = theme == GuiStyle.Theme.DARK ? 1893777978 : -1868927488;

         for (int[] row : BOLT) {
            g.fill(x + row[1], y + row[0], x + row[2], y + row[0] + 1, color);
         }
      }
   }

   public static String compact(int value) {
      if (value < 10000) {
         return String.valueOf(value);
      } else {
         return value < 1000000 ? String.format(Locale.ROOT, "%.1fK", (double)value / 1000.0) : String.format(Locale.ROOT, "%.1fM", (double)value / 1000000.0);
      }
   }

   static {
      apply(GuiStyle.Theme.REAPER);
   }

   public static enum Theme {
      REAPER,
      VANILLA,
      DARK;
   }

   private static final class ThemeButton extends Button {
      ThemeButton(int x, int y) {
         super(x, y, 10, 10, Component.empty(), b -> GuiStyle.cycleTheme(), DEFAULT_NARRATION);
         this.setTooltip(Tooltip.create(Component.translatable("gui.grimsoul.theme.tooltip")));
      }

      protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
         int x1 = this.getX();
         int y1 = this.getY();
         int x2 = x1 + this.width;
         int y2 = y1 + this.height;
         g.fill(x1, y1, x2, y2, this.isHoveredOrFocused() ? GuiStyle.ACCENT_GLOW : GuiStyle.PANEL_EDGE);
         int[] swatches = new int[]{-2237469, -3750202, -15132642};
         g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, -7712800);

         for (int i = 0; i < 3; i++) {
            int sx = x1 + 1 + i * 3 - (i == 2 ? 0 : 0);
            g.fill(sx, y1 + 1, sx + 3, y2 - 1, swatches[i]);
         }

         int mark = x1 + 1 + GuiStyle.theme.ordinal() * 3;
         g.fill(mark, y2 - 3, mark + 3, y2 - 1, -7712800);
      }
   }
}
