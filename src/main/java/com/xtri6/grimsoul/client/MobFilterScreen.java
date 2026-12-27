package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/** Pick which mobs a Reaper Block attacks, from every living mob in the game. Opened from {@link ReaperScreen}. */
public class MobFilterScreen extends Screen {
   private static final int W = 220;
   private static final int H = 224;
   private static final int LIST_Y = 62;
   private static final int ROWS = 8;
   private static final int ROW_H = 16;
   private static final int LIST_X1 = 12;
   private static final int LIST_X2 = W - 20;
   private final ReaperScreen parent;
   private final List<EntityType<?>> shown = new ArrayList<>();
   private EditBox search;
   private Button modeButton;
   private String query = "";
   private int scroll;
   private boolean draggingBar;

   public MobFilterScreen(ReaperScreen parent) {
      super(Component.translatable("gui.grimsoul.mobs.title"));
      this.parent = parent;
   }

   private int left() {
      return (this.width - W) / 2;
   }

   private int top() {
      return (this.height - H) / 2;
   }

   protected void init() {
      int x = this.left();
      int y = this.top();
      this.modeButton = this.addRenderableWidget(
         Button.builder(Component.empty(), b -> this.parent.press(ReaperBlockEntity.BTN_MOB_MODE))
            .bounds(x + 12, y + 24, W - 24, 14)
            .tooltip(Tooltip.create(Component.translatable("gui.grimsoul.mobs.mode.tooltip")))
            .build()
      );
      this.search = this.addRenderableWidget(new EditBox(this.font, x + 12, y + 42, W - 24, 14, Component.translatable("gui.grimsoul.mobs.search")));
      this.search.setHint(Component.translatable("gui.grimsoul.mobs.search"));
      this.search.setValue(this.query);
      this.search.setResponder(text -> {
         this.query = text;
         this.scroll = 0;
         this.refresh();
      });
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.mobs.clear"), b -> this.parent.press(ReaperBlockEntity.BTN_MOB_CLEAR))
            .bounds(x + 12, y + H - 24, 96, 14)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.dossier.back"), b -> this.onClose()).bounds(x + W - 108, y + H - 24, 96, 14).build()
      );
      this.refresh();
   }

   /** Rebuilds the list: chosen mobs first, then by name. Not called on a click, so rows don't jump under the cursor. */
   private void refresh() {
      Set<ResourceLocation> chosen = this.chosen();
      String text = this.query.trim().toLowerCase(Locale.ROOT);
      this.shown.clear();

      for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
         boolean mob = DefaultAttributes.hasSupplier(type) && type != EntityType.PLAYER && type != EntityType.ARMOR_STAND;
         if (mob && !type.is(Registration.REAPER_IMMUNE)) {
            String name = type.getDescription().getString().toLowerCase(Locale.ROOT);
            if (text.isEmpty() || name.contains(text) || key(type).toString().contains(text)) {
               this.shown.add(type);
            }
         }
      }

      this.shown.sort(Comparator.<EntityType<?>, Boolean>comparing(type -> !chosen.contains(key(type))).thenComparing(type -> type.getDescription().getString()));
      this.scroll = Mth.clamp(this.scroll, 0, this.maxScroll());
   }

   private static ResourceLocation key(EntityType<?> type) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(type);
   }

   private Set<ResourceLocation> chosen() {
      ReaperBlockEntity reaper = this.parent.reaper();
      return reaper == null ? Set.of() : reaper.getFilteredMobs();
   }

   private int maxScroll() {
      return Math.max(0, this.shown.size() - ROWS);
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      GuiStyle.panel(graphics, this.left(), this.top(), this.left() + W, this.top() + H);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      ReaperBlockEntity reaper = this.parent.reaper();
      boolean only = reaper != null && reaper.isOnlyFilteredMobs();
      this.modeButton.setMessage(Component.translatable(only ? "gui.grimsoul.mobs.mode.only" : "gui.grimsoul.mobs.mode.except"));
      super.render(graphics, mouseX, mouseY, partialTick);
      int x = this.left();
      int y = this.top();
      Set<ResourceLocation> chosen = this.chosen();
      graphics.drawString(this.font, this.title, x + 12, y + 10, GuiStyle.TEXT_ACCENT, false);
      Component count = Component.translatable("gui.grimsoul.mobs.count", chosen.size());
      graphics.drawString(this.font, count, x + W - 12 - this.font.width(count), y + 10, GuiStyle.TEXT_DIM, false);
      if (this.shown.isEmpty()) {
         graphics.drawString(this.font, Component.translatable("gui.grimsoul.mobs.none_found"), x + 12, y + LIST_Y + 4, GuiStyle.TEXT_DIM, false);
      }

      int hovered = this.rowAt(mouseX, mouseY);

      for (int row = 0; row < ROWS && row + this.scroll < this.shown.size(); row++) {
         EntityType<?> type = this.shown.get(row + this.scroll);
         int rowY = y + LIST_Y + row * ROW_H;
         boolean listed = chosen.contains(key(type));
         if (listed || row == hovered) {
            graphics.fill(x + LIST_X1, rowY, x + LIST_X2, rowY + ROW_H - 1, (listed ? 0x60000000 : 0x28000000) | GuiStyle.ACCENT & 0xFFFFFF);
         }

         SpawnEggItem egg = SpawnEggItem.byId(type);
         if (egg != null) {
            graphics.renderItem(new ItemStack(egg), x + LIST_X1, rowY);
         }

         boolean attacked = chosen.isEmpty() || listed == only;
         Component state = Component.translatable(attacked ? "gui.grimsoul.mobs.attacked" : "gui.grimsoul.mobs.spared");
         int stateX = x + LIST_X2 - 4 - this.font.width(state);
         String name = GuiStyle.fit(this.font, type.getDescription(), stateX - (x + LIST_X1 + 20) - 6);
         graphics.drawString(this.font, name, x + LIST_X1 + 20, rowY + 4, GuiStyle.TEXT, false);
         graphics.drawString(this.font, state, stateX, rowY + 4, attacked ? GuiStyle.TEXT_WARN : GuiStyle.TEXT_OK, false);
      }

      if (this.maxScroll() > 0) {
         int track = ROWS * ROW_H;
         int bar = Math.max(12, track * ROWS / this.shown.size());
         int barY = y + LIST_Y + (track - bar) * this.scroll / this.maxScroll();
         graphics.fill(x + W - 17, y + LIST_Y, x + W - 12, y + LIST_Y + track, GuiStyle.BAR_BG);
         graphics.fill(x + W - 17, barY, x + W - 12, barY + bar, GuiStyle.BAR_FILL);
      }

      // The id only helps when telling apart mobs from different mods, so it follows F3+H.
      if (hovered >= 0 && this.minecraft.options.advancedItemTooltips) {
         graphics.renderTooltip(this.font, Component.literal(key(this.shown.get(hovered + this.scroll)).toString()), mouseX, mouseY);
      }
   }

   private int rowAt(double mouseX, double mouseY) {
      double x = mouseX - this.left();
      double y = mouseY - this.top() - LIST_Y;
      if (x < LIST_X1 || x >= LIST_X2 || y < 0 || y >= ROWS * ROW_H) {
         return -1;
      }

      int row = (int)(y / ROW_H);
      return row + this.scroll < this.shown.size() ? row : -1;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int row = this.rowAt(mouseX, mouseY);
      if (row >= 0 && button == 0) {
         this.parent.press(ReaperBlockEntity.BTN_MOB_BASE + BuiltInRegistries.ENTITY_TYPE.getId(this.shown.get(row + this.scroll)));
         return true;
      } else if (this.onScrollBar(mouseX, mouseY)) {
         this.draggingBar = true;
         this.scrollTo(mouseY);
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   private boolean onScrollBar(double mouseX, double mouseY) {
      double x = mouseX - this.left();
      double y = mouseY - this.top() - LIST_Y;
      return this.maxScroll() > 0 && x >= W - 18 && x < W - 11 && y >= 0 && y < ROWS * ROW_H;
   }

   private void scrollTo(double mouseY) {
      double part = (mouseY - this.top() - LIST_Y) / (ROWS * ROW_H);
      this.scroll = Mth.clamp((int)Math.round(part * this.maxScroll()), 0, this.maxScroll());
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.draggingBar) {
         this.scrollTo(mouseY);
         return true;
      }

      return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingBar = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      this.scroll = Mth.clamp(this.scroll - (int)Math.signum(scrollY) * 2, 0, this.maxScroll());
      return true;
   }

   /** Escape goes back to the Reaper's own screen. */
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
