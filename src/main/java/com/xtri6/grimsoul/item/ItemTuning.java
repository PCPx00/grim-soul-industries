package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public final class ItemTuning {
   private ItemTuning() {
   }

   public static void apply(ModifyDefaultComponentsEvent event) {
      if (Config.SPEC.isLoaded()) {
         event.getAllItems().forEach(item -> {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if ("grimsoul".equals(key.getNamespace())) {
               IntValue value = Config.ITEM_MAX_STACK.get(key.getPath());
               int size = value == null ? 0 : (Integer)value.get();
               if (size > 0) {
                  event.modify(item, builder -> builder.set(DataComponents.MAX_STACK_SIZE, size));
               }
            }
         });
      }
   }
}
