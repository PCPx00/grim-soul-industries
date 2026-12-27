package com.xtri6.grimsoul.client.guide;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.SoulForgeRecipe;
import com.xtri6.grimsoul.client.GuiStyle;
import com.xtri6.grimsoul.recipe.ForgeCraftingRecipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;

public class GuideScreen extends Screen {
   private static final int BOOK_W = 300;
   private static final int BOOK_H = 200;
   private static final int PAGE_W = 118;
   private static final int PAGE_TOP = 18;
   private static final int PAGE_BOTTOM = 172;
   private static final int LINE = 10;
   private static final int IMAGE_H = 66;
   private static final int IMAGE_SPACE = IMAGE_H + 6;
   private static final int LEFT_X = 20;
   private static final int RIGHT_X = 162;
   private static final int HEADER_H = 24;
   private static final int EDGE = -16317172;
   private static final int COVER = -14019504;
   private static final int COVER_TRIM = -10868056;
   private static final int COVER_GEM = -4616961;
   private static final int PAPER = -922633;
   private static final int PAPER_EDGE = -2700317;
   private static final int PAPER_SHADE = -1910546;
   private static final int INK = -14015693;
   private static final int INK_DIM = -9739912;
   private static final int INK_ACCENT = -10868056;
   private static final int INK_LINK = -9818172;
   private static final int INK_ESSENCE = 0xFF0E6E72;
   private static final int HOVER = 812265412;
   private static final int SLOT = -3556135;
   private static final int SLOT_DARK = -7372128;
   private static GuideBook cached;
   private static int lastCategory = -1;
   private static int lastEntry = -1;
   private static int lastSpread = 0;
   private final GuideBook book;
   private int category = -1;
   private int entry = -1;
   private int spread = 0;
   private List<GuideScreen.RenderPage> pages = List.of();
   private int left;
   private int top;
   private final List<GuideScreen.Click> clicks = new ArrayList<>();
   private ItemStack hoveredStack = ItemStack.EMPTY;

   public GuideScreen() {
      super(Component.translatable("item.grimsoul.guide_book"));
      if (cached == null) {
         cached = GuideBook.load();
      }

      this.book = cached;
      this.category = lastCategory;
      this.entry = lastEntry;
      this.spread = lastSpread;
   }

   public static void invalidate() {
      cached = null;
   }

   protected void init() {
      this.left = (this.width - 300) / 2;
      this.top = (this.height - 200) / 2;
      if (this.category >= this.book.categories.size() || this.category >= 0 && this.entry >= this.book.categories.get(this.category).entries().size()) {
         this.category = -1;
         this.entry = -1;
      }

      this.rebuildPages();
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void open(int cat, int ent, int spr) {
      this.category = cat;
      this.entry = ent;
      this.spread = spr;
      lastCategory = cat;
      lastEntry = ent;
      lastSpread = spr;
      this.rebuildPages();
      this.playTurn();
   }

   private void playTurn() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
   }

   private int spreadCount() {
      return Math.max(1, (this.pages.size() + 1) / 2);
   }

   private void next() {
      if (this.category < 0) {
         if (!this.book.categories.isEmpty()) {
            this.open(0, -1, 0);
         }
      } else if (this.entry < 0) {
         if (!this.book.categories.get(this.category).entries().isEmpty()) {
            this.open(this.category, 0, 0);
         }
      } else if (this.spread < this.spreadCount() - 1) {
         this.open(this.category, this.entry, this.spread + 1);
      } else if (this.entry < this.book.categories.get(this.category).entries().size() - 1) {
         this.open(this.category, this.entry + 1, 0);
      } else if (this.category < this.book.categories.size() - 1) {
         this.open(this.category + 1, -1, 0);
      }
   }

   private void previous() {
      if (this.category >= 0) {
         if (this.entry < 0) {
            if (this.category == 0) {
               this.open(-1, -1, 0);
            } else {
               GuideBook.Category prev = this.book.categories.get(this.category - 1);
               if (prev.entries().isEmpty()) {
                  this.open(this.category - 1, -1, 0);
               } else {
                  this.openLastSpread(this.category - 1, prev.entries().size() - 1);
               }
            }
         } else if (this.spread > 0) {
            this.open(this.category, this.entry, this.spread - 1);
         } else if (this.entry > 0) {
            this.openLastSpread(this.category, this.entry - 1);
         } else {
            this.open(this.category, -1, 0);
         }
      }
   }

   private void openLastSpread(int cat, int ent) {
      this.open(cat, ent, 0);
      this.open(cat, ent, this.spreadCount() - 1);
   }

   private void back() {
      if (this.entry >= 0) {
         this.open(this.category, -1, 0);
      } else if (this.category >= 0) {
         this.open(-1, -1, 0);
      }
   }

   private boolean hasNext() {
      if (this.category < 0) {
         return !this.book.categories.isEmpty();
      } else {
         return this.entry < 0
            ? !this.book.categories.get(this.category).entries().isEmpty()
            : this.spread < this.spreadCount() - 1
               || this.entry < this.book.categories.get(this.category).entries().size() - 1
               || this.category < this.book.categories.size() - 1;
      }
   }

   private List<FormattedCharSequence> wrap(String text, int width) {
      List<FormattedCharSequence> out = new ArrayList<>();

      for (String paragraph : text.split("\n", -1)) {
         if (paragraph.isEmpty()) {
            out.add(FormattedCharSequence.EMPTY);
         } else {
            out.addAll(this.font.split(styled(paragraph), width));
         }
      }

      return out;
   }

   static Component styled(String text) {
      MutableComponent out = Component.empty();
      Style style = Style.EMPTY;
      StringBuilder run = new StringBuilder();

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == 167 && i + 1 < text.length()) {
            if (!run.isEmpty()) {
               out.append(Component.literal(run.toString()).withStyle(style));
               run.setLength(0);
            }

            ChatFormatting format = ChatFormatting.getByCode(text.charAt(++i));
            if (format == ChatFormatting.RESET || format == null) {
               style = Style.EMPTY;
            } else if (format.isColor()) {
               style = Style.EMPTY.withColor(format);
            } else {
               style = style.applyFormat(format);
            }
         } else {
            run.append(c);
         }
      }

      if (!run.isEmpty()) {
         out.append(Component.literal(run.toString()).withStyle(style));
      }

      return out;
   }

   private void rebuildPages() {
      if (this.category >= 0 && this.entry >= 0) {
         GuideBook.Entry current = this.book.categories.get(this.category).entries().get(this.entry);
         int headerH = this.headerHeight(current.title(), !current.icon().isEmpty());
         List<GuideScreen.RenderPage> out = new ArrayList<>();
         boolean first = true;
         Iterator var5 = current.pages().iterator();

         while (true) {
            List<FormattedCharSequence> lines;
            while (true) {
               if (!var5.hasNext()) {
                  if (out.isEmpty()) {
                     out.add(new GuideScreen.RenderPage(true, List.of(), Optional.empty(), Optional.empty()));
                  }

                  this.pages = out;
                  this.spread = Math.min(this.spread, this.spreadCount() - 1);
                  return;
               }

               GuideBook.Page page = (GuideBook.Page)var5.next();
               lines = this.wrap(page.text(), 118);
               if (page.recipe().isEmpty() && page.image().isEmpty()) {
                  break;
               }

               int room = (154 - (first ? headerH : 0) - (page.recipe().isPresent() ? 82 : IMAGE_SPACE)) / 10;
               out.add(new GuideScreen.RenderPage(first, new ArrayList<>(lines.subList(0, Math.min(room, lines.size()))), page.recipe(), page.image()));
               first = false;
               if (lines.size() > room) {
                  lines = lines.subList(room, lines.size());
                  break;
               }
            }

            while (!lines.isEmpty()) {
               int room = (154 - (first ? headerH : 0)) / 10;
               int take = Math.min(room, lines.size());
               List<FormattedCharSequence> chunk = new ArrayList<>(lines.subList(0, take));
               out.add(new GuideScreen.RenderPage(first, chunk, Optional.empty(), Optional.empty()));
               first = false;
               lines = lines.subList(take, lines.size());

               while (!lines.isEmpty() && lines.get(0) == FormattedCharSequence.EMPTY) {
                  lines = lines.subList(1, lines.size());
               }
            }
         }
      } else {
         this.pages = List.of();
      }
   }

   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(g, mouseX, mouseY, partialTick);
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      this.clicks.clear();
      this.hoveredStack = ItemStack.EMPTY;
      this.drawBook(g);
      if (this.category < 0) {
         this.drawContents(g, mouseX, mouseY);
      } else if (this.entry < 0) {
         this.drawCategory(g, mouseX, mouseY);
      } else {
         this.drawEntry(g, mouseX, mouseY);
      }

      this.drawNavigation(g, mouseX, mouseY);
      if (!this.hoveredStack.isEmpty()) {
         g.renderTooltip(this.font, this.hoveredStack, mouseX, mouseY);
      }
   }

   private void drawBook(GuiGraphics g) {
      int x = this.left;
      int y = this.top;
      g.fill(x, y, x + 300, y + 200, -16317172);
      g.fill(x + 2, y + 2, x + 300 - 2, y + 200 - 2, -14019504);
      g.fill(x + 4, y + 4, x + 300 - 4, y + 5, -10868056);
      g.fill(x + 4, y + 200 - 5, x + 300 - 4, y + 200 - 4, -10868056);

      for (int[] c : new int[][]{{4, 4}, {292, 4}, {4, 192}, {292, 192}}) {
         g.fill(x + c[0], y + c[1], x + c[0] + 4, y + c[1] + 4, -4616961);
      }

      int pageY1 = y + 8;
      int pageY2 = y + 200 - 8;
      g.fill(x + 10, pageY1, x + 150 - 1, pageY2, -2700317);
      g.fill(x + 150 + 1, pageY1, x + 300 - 10, pageY2, -2700317);
      g.fill(x + 11, pageY1 + 1, x + 150 - 1, pageY2 - 1, -922633);
      g.fill(x + 150 + 1, pageY1 + 1, x + 300 - 11, pageY2 - 1, -922633);
      g.fill(x + 150 - 6, pageY1 + 1, x + 150 - 1, pageY2 - 1, -1910546);
      g.fill(x + 150 + 1, pageY1 + 1, x + 150 + 6, pageY2 - 1, -1910546);
      g.fill(x + 150 - 1, pageY1, x + 150 + 1, pageY2, -14019504);
   }

   private void drawLines(GuiGraphics g, List<FormattedCharSequence> lines, int x, int y) {
      for (FormattedCharSequence line : lines) {
         g.drawString(this.font, line, x, y, -14015693, false);
         y += 10;
      }
   }

   private List<FormattedCharSequence> titleLines(String title, boolean icon) {
      List<FormattedCharSequence> lines = this.font.split(styled(title).copy().withStyle(s -> s.withBold(true)), 118 - (icon ? 20 : 0));
      return lines.size() > 2 ? lines.subList(0, 2) : lines;
   }

   private int headerHeight(String title, boolean icon) {
      return this.titleLines(title, icon).size() > 1 ? 34 : 24;
   }

   private int drawHeader(GuiGraphics g, ItemStack icon, String title, int x, int y, int mouseX, int mouseY) {
      int tx = x;
      List<FormattedCharSequence> lines = this.titleLines(title, !icon.isEmpty());
      if (!icon.isEmpty()) {
         this.item(g, icon, x, y - 4 + (lines.size() - 1) * 10 / 2, mouseX, mouseY);
         tx = x + 20;
      }

      int ly = y;

      for (FormattedCharSequence line : lines) {
         g.drawString(this.font, line, tx, ly, -10868056, false);
         ly += 10;
      }

      int bottom = y + 13 + (lines.size() - 1) * 10;
      g.fill(x, bottom, x + 118, bottom + 1, -2700317);
      return y + this.headerHeight(title, !icon.isEmpty());
   }

   private void drawContents(GuiGraphics g, int mouseX, int mouseY) {
      int lx = this.left + 20;
      int ty = this.top + 18;
      ItemStack bookIcon = new ItemStack((ItemLike)Registration.GUIDE_BOOK.get());
      g.pose().pushPose();
      g.pose().translate((double)lx + 59.0 - 16.0, (double)ty, 0.0);
      g.pose().scale(2.0F, 2.0F, 1.0F);
      g.renderItem(bookIcon, 0, 0);
      g.pose().popPose();
      int y = ty + 38;

      for (FormattedCharSequence line : this.font.split(Component.literal(this.book.title).withStyle(s -> s.withBold(true)), 118)) {
         g.drawString(this.font, line, lx + (118 - this.font.width(line)) / 2, y, -10868056, false);
         y += 10;
      }

      g.fill(lx + 20, y + 2, lx + 118 - 20, y + 3, -2700317);
      List<FormattedCharSequence> intro = this.wrap(this.book.intro, 118);
      int room = (this.top + 172 - (y + 8)) / 10;
      this.drawLines(g, intro.subList(0, Math.min(room, intro.size())), lx, y + 8);
      int rx = this.left + 162;
      g.drawString(this.font, Component.translatable("guide.grimsoul.contents").withStyle(s -> s.withBold(true)), rx, ty, -10868056, false);
      g.fill(rx, ty + 13, rx + 118, ty + 14, -2700317);
      int rowY = ty + 20;

      for (int i = 0; i < this.book.categories.size(); i++) {
         GuideBook.Category cat = this.book.categories.get(i);
         int index = i;
         rowY = this.listRow(g, cat.icon(), i + 1 + ". " + cat.title(), rx, rowY, mouseX, mouseY, () -> this.open(index, -1, 0));
      }
   }

   private int listRow(GuiGraphics g, ItemStack icon, String label, int x, int y, int mouseX, int mouseY, Runnable action) {
      List<FormattedCharSequence> lines = this.font.split(styled(label), 96);
      int h = Math.max(18, lines.size() * 10 + 6);
      boolean hover = mouseX >= x - 2 && mouseX < x + 118 + 2 && mouseY >= y && mouseY < y + h;
      if (hover) {
         g.fill(x - 2, y, x + 118 + 2, y + h, 812265412);
      }

      if (!icon.isEmpty()) {
         g.renderItem(icon, x, y + 1);
      }

      int ly = y + (h - lines.size() * 10) / 2 + 1;

      for (FormattedCharSequence line : lines) {
         g.drawString(this.font, line, x + 20, ly, hover ? -9818172 : -14015693, false);
         ly += 10;
      }

      this.clicks.add(new GuideScreen.Click(x - 2, y, x + 118 + 2, y + h, action));
      return y + h + 1;
   }

   private void drawCategory(GuiGraphics g, int mouseX, int mouseY) {
      GuideBook.Category cat = this.book.categories.get(this.category);
      int lx = this.left + 20;
      int ty = this.top + 18;
      int textY = this.drawHeader(g, cat.icon(), cat.title(), lx, ty, mouseX, mouseY);
      this.drawLines(g, this.wrap(cat.description(), 118), lx, textY);
      int rx = this.left + 162;
      g.drawString(this.font, Component.translatable("guide.grimsoul.entries").withStyle(s -> s.withBold(true)), rx, ty, -10868056, false);
      g.fill(rx, ty + 13, rx + 118, ty + 14, -2700317);
      int rowY = ty + 18;
      List<GuideBook.Entry> entries = cat.entries();

      for (int i = 0; i < entries.size(); i++) {
         int index = i;
         rowY = this.listRow(g, entries.get(i).icon(), entries.get(i).title(), rx, rowY, mouseX, mouseY, () -> this.open(this.category, index, 0));
      }
   }

   private void drawEntry(GuiGraphics g, int mouseX, int mouseY) {
      GuideBook.Entry current = this.book.categories.get(this.category).entries().get(this.entry);

      for (int side = 0; side < 2; side++) {
         int index = this.spread * 2 + side;
         if (index >= this.pages.size()) {
            break;
         }

         GuideScreen.RenderPage page = this.pages.get(index);
         int px = this.left + (side == 0 ? 20 : 162);
         int y = this.top + 18;
         if (page.header()) {
            y = this.drawHeader(g, current.icon(), current.title(), px, y, mouseX, mouseY);
         }

         if (page.recipe().isPresent()) {
            y = this.drawRecipe(g, page.recipe().get(), px, y, mouseX, mouseY);
         } else if (page.image().isPresent()) {
            g.fill(px - 1, y - 1, px + PAGE_W + 1, y + IMAGE_H + 1, COVER);
            g.blit(page.image().get(), px, y, PAGE_W, IMAGE_H, 0.0F, 0.0F, 1, 1, 1, 1);
            y += IMAGE_SPACE;
         }

         this.drawLines(g, page.lines(), px, y);
         String number = String.valueOf(index + 1);
         g.drawString(this.font, number, px + (118 - this.font.width(number)) / 2, this.top + 200 - 20, -9739912, false);
      }
   }

   private int drawRecipe(GuiGraphics g, ResourceLocation id, int x, int y, int mouseX, int mouseY) {
      Minecraft mc = Minecraft.getInstance();
      Optional<RecipeHolder<?>> holder = mc.level == null ? Optional.empty() : mc.level.getRecipeManager().byKey(id);
      if (holder.isEmpty()) {
         for (FormattedCharSequence line : this.font.split(Component.translatable("guide.grimsoul.no_recipe"), 118)) {
            g.drawString(this.font, line, x, y, -9739912, false);
            y += 10;
         }

         return y + 4;
      } else {
         Recipe<?> recipe = holder.get().value();
         ItemStack result = recipe.getResultItem(mc.level.registryAccess());
         Component name = result.getHoverName().copy().withStyle(s -> s.withBold(true));
         List<FormattedCharSequence> nameLines = this.font.split(name, 118);

         for (int i = 0; i < Math.min(2, nameLines.size()); i++) {
            g.drawString(this.font, nameLines.get(i), x, y, -9818172, false);
            y += 10;
         }

         y += 2;
         if (recipe instanceof ForgeCraftingRecipe forge) {
            this.drawForgeRecipe(g, forge, x + 4, y + 2, mouseX, mouseY);
            return y + (nameLines.size() > 1 ? 63 : 70);
         }

         NonNullList<Ingredient> ingredients = recipe.getIngredients();
         int w = 3;
         int h = 3;
         if (recipe instanceof ShapedRecipe shaped) {
            w = shaped.getWidth();
            h = shaped.getHeight();
         }

         int gridX = x + 4;
         int gridY = y + 2;
         long tick = System.currentTimeMillis() / 1000L;

         for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
               int sx = gridX + col * 18;
               int sy = gridY + row * 18;
               this.slot(g, sx, sy);
               int index = recipe instanceof ShapedRecipe ? (col < w && row < h ? row * w + col : -1) : row * 3 + col;
               if (index >= 0 && index < ingredients.size()) {
                  ItemStack[] options = ((Ingredient)ingredients.get(index)).getItems();
                  if (options.length > 0) {
                     this.item(g, options[(int)(tick % (long)options.length)], sx + 1, sy + 1, mouseX, mouseY);
                  }
               }
            }
         }

         this.drawResult(g, result, gridX, gridY, mouseX, mouseY);
         return gridY + 58 + (nameLines.size() > 1 ? 0 : 10);
      }
   }

   private void drawResult(GuiGraphics g, ItemStack result, int gridX, int gridY, int mouseX, int mouseY) {
      int ax = gridX + 58;
      int ay = gridY + 22;
      g.fill(ax, ay + 3, ax + 12, ay + 6, INK_DIM);

      for (int i = 0; i < 5; i++) {
         g.fill(ax + 12 + i, ay - 1 + i, ax + 13 + i, ay + 10 - i, INK_DIM);
      }

      int rx = gridX + 80;
      int ry = gridY + 17;
      this.slot(g, rx - 2, ry - 2);
      g.fill(rx - 3, ry - 3, rx + 21, ry - 2, INK_ACCENT);
      g.fill(rx - 3, ry + 20, rx + 21, ry + 21, INK_ACCENT);
      this.item(g, result, rx, ry, mouseX, mouseY);
      g.renderItemDecorations(this.font, result, rx, ry);
   }

   /** The Soul Forge's own layout: work item on top, Soul Steel or catalyst below, essence underneath. */
   private void drawForgeRecipe(GuiGraphics g, ForgeCraftingRecipe recipe, int x, int y, int mouseX, int mouseY) {
      long tick = System.currentTimeMillis() / 1000L;
      SoulForgeRecipe shown = SoulForgeRecipe.of(recipe);
      List<ItemStack> work = Arrays.stream(recipe.ingredient().getItems()).map(stack -> stack.copyWithCount(recipe.count())).toList();
      int slotY = y + (shown.secondItems().isEmpty() ? 17 : 6);

      for (List<ItemStack> options : List.of(work, shown.secondItems())) {
         if (!options.isEmpty()) {
            ItemStack stack = options.get((int)(tick % (long)options.size()));
            this.slot(g, x + 28, slotY - 1);
            this.item(g, stack, x + 29, slotY, mouseX, mouseY);
            g.renderItemDecorations(this.font, stack, x + 29, slotY);
            slotY += 20;
         }
      }

      this.drawResult(g, recipe.result(), x, y, mouseX, mouseY);
      if (recipe.essence() > 0) {
         String essence = Component.translatable("jei.grimsoul.forge_essence", String.format(Locale.ROOT, "%,d", recipe.essence())).getString();
         GuiStyle.centered(g, this.font, essence, x + 55, y + 49, INK_ESSENCE);
      }
   }

   private void slot(GuiGraphics g, int x, int y) {
      g.fill(x, y, x + 18, y + 18, -7372128);
      g.fill(x + 1, y + 1, x + 18, y + 18, -922633);
      g.fill(x + 1, y + 1, x + 17, y + 17, -3556135);
   }

   private void item(GuiGraphics g, ItemStack stack, int x, int y, int mouseX, int mouseY) {
      g.renderItem(stack, x, y);
      if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
         this.hoveredStack = stack;
      }
   }

   private void drawNavigation(GuiGraphics g, int mouseX, int mouseY) {
      int by = this.top + 200 - 21;
      if (this.category >= 0) {
         this.arrow(g, this.left + 14, by, false, mouseX, mouseY, this::previous);
         String label = this.entry >= 0
            ? Component.translatable("guide.grimsoul.back").getString()
            : Component.translatable("guide.grimsoul.contents").getString();
         this.textButton(g, label, this.left + 32, by + 2, mouseX, mouseY, this::back);
      }

      if (this.hasNext()) {
         this.arrow(g, this.left + 300 - 30, by, true, mouseX, mouseY, this::next);
      }
   }

   private void arrow(GuiGraphics g, int x, int y, boolean right, int mouseX, int mouseY, Runnable action) {
      boolean hover = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 12;
      int color = hover ? -9818172 : -9739912;

      for (int i = 0; i < 6; i++) {
         int col = right ? x + 4 + i : x + 11 - i;
         g.fill(col, y + i, col + 1, y + 12 - i, color);
      }

      g.fill(right ? x : x + 9, y + 5, right ? x + 5 : x + 14, y + 7, color);
      this.clicks.add(new GuideScreen.Click(x - 2, y - 2, x + 18, y + 14, action));
   }

   private void textButton(GuiGraphics g, String label, int x, int y, int mouseX, int mouseY, Runnable action) {
      int w = this.font.width(label);
      boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y - 2 && mouseY < y + 10;
      g.drawString(this.font, label, x, y, hover ? -9818172 : -9739912, false);
      if (hover) {
         g.fill(x, y + 9, x + w, y + 10, -9818172);
      }

      this.clicks.add(new GuideScreen.Click(x, y - 2, x + w, y + 10, action));
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         for (GuideScreen.Click click : List.copyOf(this.clicks)) {
            if (click.contains(mouseX, mouseY)) {
               click.action().run();
               return true;
            }
         }
      } else if (button == 1 && this.category >= 0) {
         this.back();
         return true;
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (scrollY < 0.0 && this.hasNext()) {
         this.next();
      } else if (scrollY > 0.0 && this.category >= 0) {
         this.previous();
      }

      return true;
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      switch (key) {
         case 259:
            this.back();
            return true;
         case 260:
         case 261:
         case 264:
         case 265:
         default:
            return super.keyPressed(key, scanCode, modifiers);
         case 262:
         case 267:
            if (this.hasNext()) {
               this.next();
            }

            return true;
         case 263:
         case 266:
            this.previous();
            return true;
      }
   }

   private static record Click(int x1, int y1, int x2, int y2, Runnable action) {
      boolean contains(double mx, double my) {
         return mx >= (double)this.x1 && mx < (double)this.x2 && my >= (double)this.y1 && my < (double)this.y2;
      }
   }

   private static record RenderPage(boolean header, List<FormattedCharSequence> lines, Optional<ResourceLocation> recipe, Optional<ResourceLocation> image) {
   }
}
