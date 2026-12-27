package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.menu.SimulationMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DossierScreen extends Screen {
   private static final int W = 220;
   private static final int H = 218;
   private static final int ROWS = 9;
   private static final int ROW_H = 16;
   private final SimulationScreen parent;
   private final BlockPos pos;
   private final SimulationMenu menu;

   public DossierScreen(SimulationScreen parent, BlockPos pos, SimulationMenu menu) {
      super(Component.translatable("gui.grimsoul.dossier.title"));
      this.parent = parent;
      this.pos = pos;
      this.menu = menu;
   }

   protected void init() {
      int x = (this.width - 220) / 2;
      int y = (this.height - 218) / 2;
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.dossier.sample"), b -> this.parent.press(4)).bounds(x + 12, y + 218 - 26, 96, 16).build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.grimsoul.dossier.back"), b -> this.minecraft.setScreen(this.parent))
            .bounds(x + 220 - 108, y + 218 - 26, 96, 16)
            .build()
      );
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      int x = (this.width - 220) / 2;
      int y = (this.height - 218) / 2;
      GuiStyle.panel(graphics, x, y, x + 220, y + 218);
   }

   private SimulationChamberBlockEntity chamber() {
      if (this.minecraft != null && this.minecraft.level != null) {
         return this.minecraft.level.getBlockEntity(this.pos) instanceof SimulationChamberBlockEntity chamber ? chamber : null;
      } else {
         return null;
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int x = (this.width - 220) / 2;
      int y = (this.height - 218) / 2;
      graphics.drawString(this.font, this.title, x + 12, y + 10, GuiStyle.TEXT_ACCENT, false);
      SimulationChamberBlockEntity be = this.chamber();
      if (be != null) {
         CompoundTag dossier = be.getDossier();
         String current = DataCoreItem.getMob(((Slot)this.menu.slots.get(0)).getItem())
            .map(typex -> BuiltInRegistries.ENTITY_TYPE.getKey(typex).toString())
            .orElse("");
         if (!dossier.isEmpty() && current.equals(dossier.getString("Mob"))) {
            EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(current));
            graphics.drawString(this.font, type.getDescription(), x + 12, y + 28, GuiStyle.TEXT, false);
            graphics.drawString(
               this.font,
               Component.translatable("gui.grimsoul.dossier.runs", new Object[]{dossier.getInt("Samples"), dossier.getInt("Chance")}),
               x + 12,
               y + 40,
               GuiStyle.TEXT_DIM,
               false
            );
            if (dossier.getBoolean("PlayerKill") && dossier.getInt("Xp") > 0) {
               graphics.drawString(
                  this.font, Component.translatable("gui.grimsoul.dossier.xp", new Object[]{dossier.getInt("Xp")}), x + 12, y + 52, GuiStyle.TEXT_ENERGY, false
               );
            }

            if (dossier.getInt("Double") > 0) {
               Component twice = Component.translatable("gui.grimsoul.dossier.double", dossier.getInt("Double"));
               graphics.drawString(this.font, twice, x + W - 12 - this.font.width(twice), y + 52, GuiStyle.TEXT_OK, false);
            }

            Component setup = Component.translatable(
               "gui.grimsoul.dossier.setup",
               new Object[]{
                  dossier.getInt("Looting"), Component.translatable(dossier.getBoolean("PlayerKill") ? "gui.grimsoul.dossier.on" : "gui.grimsoul.dossier.off")
               }
            );
            graphics.drawString(this.font, setup, x + 12, y + 64, GuiStyle.TEXT_DIM, false);
            ListTag items = dossier.getList("Items", 10);
            int top = y + 80;

            for (int i = 0; i < Math.min(items.size(), 9); i++) {
               CompoundTag entry = items.getCompound(i);
               Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.getString("Id")));
               int rowY = top + i * 16;
               ItemStack stack = new ItemStack(item);
               graphics.renderItem(stack, x + 12, rowY);
               String avg = String.format(Locale.ROOT, "%.2f", entry.getDouble("Avg"));
               int nameWidth = W - 12 - 34 - 6 - this.font.width(Component.translatable("gui.grimsoul.dossier.per_run", avg));
               graphics.drawString(this.font, GuiStyle.fit(this.font, stack.getHoverName(), nameWidth), x + 34, rowY + 4, GuiStyle.TEXT, false);
               graphics.drawString(
                  this.font,
                  Component.translatable("gui.grimsoul.dossier.per_run", new Object[]{avg}),
                  x + 220 - 12 - this.font.width(Component.translatable("gui.grimsoul.dossier.per_run", new Object[]{avg})),
                  rowY + 4,
                  GuiStyle.TEXT_OK,
                  false
               );
            }

            if (items.size() > 9) {
               graphics.drawString(
                  this.font,
                  Component.translatable("gui.grimsoul.dossier.more", new Object[]{items.size() - 9}),
                  x + 12,
                  top + 144 + 2,
                  GuiStyle.TEXT_DIM,
                  false
               );
            }
         } else {
            Component message = current.isEmpty()
               ? Component.translatable("gui.grimsoul.dossier.empty")
               : Component.translatable("gui.grimsoul.dossier.sampling");
            graphics.drawWordWrap(this.font, message, x + 12, y + 40, 196, GuiStyle.TEXT_DIM);
         }
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
