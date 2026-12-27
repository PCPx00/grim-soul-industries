package com.xtri6.grimsoul.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.xtri6.grimsoul.GrimSoul;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class GuideBook {
   public final String title;
   public final String intro;
   public final List<GuideBook.Category> categories;

   private GuideBook(String title, String intro, List<GuideBook.Category> categories) {
      this.title = title;
      this.intro = intro;
      this.categories = categories;
   }

   public static GuideBook load() {
      Minecraft mc = Minecraft.getInstance();
      String lang = mc.getLanguageManager().getSelected();

      for (String code : new String[]{lang, "en_us"}) {
         ResourceLocation file = ResourceLocation.fromNamespaceAndPath("grimsoul", "guide/" + code + ".json");
         Optional<Resource> resource = mc.getResourceManager().getResource(file);
         if (!resource.isEmpty()) {
            try {
               GuideBook var9;
               try (Reader reader = resource.get().openAsReader()) {
                  var9 = parse(JsonParser.parseReader(reader).getAsJsonObject());
               }

               return var9;
            } catch (Exception var13) {
               GrimSoul.LOGGER.error("Could not read the Grim Soul Codex from {}", file, var13);
            }
         }
      }

      return new GuideBook("Grim Soul Codex", "The guide could not be loaded.", List.of());
   }

   private static GuideBook parse(JsonObject root) {
      List<GuideBook.Category> categories = new ArrayList<>();

      for (JsonElement c : root.getAsJsonArray("categories")) {
         JsonObject cat = c.getAsJsonObject();
         List<GuideBook.Entry> entries = new ArrayList<>();

         for (JsonElement e : cat.getAsJsonArray("entries")) {
            JsonObject entry = e.getAsJsonObject();
            List<GuideBook.Page> pages = new ArrayList<>();

            for (JsonElement p : entry.getAsJsonArray("pages")) {
               if (p.isJsonPrimitive()) {
                  pages.add(new GuideBook.Page(p.getAsString(), Optional.empty(), Optional.empty()));
               } else {
                  JsonObject page = p.getAsJsonObject();
                  String text = page.has("text") ? page.get("text").getAsString() : "";
                  pages.add(new GuideBook.Page(text, id(page, "recipe"), id(page, "image")));
               }
            }

            entries.add(new GuideBook.Entry(entry.get("title").getAsString(), icon(entry), pages));
         }

         categories.add(
            new GuideBook.Category(cat.get("title").getAsString(), icon(cat), cat.has("description") ? cat.get("description").getAsString() : "", entries)
         );
      }

      return new GuideBook(root.get("title").getAsString(), root.has("intro") ? root.get("intro").getAsString() : "", categories);
   }

   private static Optional<ResourceLocation> id(JsonObject page, String key) {
      return page.has(key) ? Optional.ofNullable(ResourceLocation.tryParse(page.get(key).getAsString())) : Optional.empty();
   }

   private static ItemStack icon(JsonObject object) {
      if (!object.has("icon")) {
         return ItemStack.EMPTY;
      } else {
         ResourceLocation id = ResourceLocation.tryParse(object.get("icon").getAsString());
         if (id == null) {
            return ItemStack.EMPTY;
         } else {
            Item item = (Item)BuiltInRegistries.ITEM.get(id);
            return new ItemStack(item);
         }
      }
   }

   public static record Category(String title, ItemStack icon, String description, List<GuideBook.Entry> entries) {
   }

   public static record Entry(String title, ItemStack icon, List<GuideBook.Page> pages) {
   }

   /**
    * @param recipe a recipe to draw above the text
    * @param image  a picture to draw above the text: a 16:9 texture, {@code <namespace>:textures/guide/<name>.png}
    */
   public static record Page(String text, Optional<ResourceLocation> recipe, Optional<ResourceLocation> image) {
   }
}
