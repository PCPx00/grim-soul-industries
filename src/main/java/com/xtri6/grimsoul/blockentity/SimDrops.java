package com.xtri6.grimsoul.blockentity;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class SimDrops {
   private static final Set<Entity> CAPTURING = Collections.newSetFromMap(new IdentityHashMap<>());
   private static List<ItemStack> captured = new ArrayList<>();
   private static final Method DROP_ALL_DEATH_LOOT = ObfuscationReflectionHelper.findMethod(
      LivingEntity.class, "dropAllDeathLoot", new Class[]{ServerLevel.class, DamageSource.class}
   );

   private SimDrops() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDropsEvent.class, SimDrops::onDrops);
   }

   public static List<ItemStack> capture(Entity entity, Runnable dropCode) {
      List<ItemStack> result = new ArrayList<>();
      captured = result;
      CAPTURING.add(entity);

      try {
         dropCode.run();
      } finally {
         CAPTURING.remove(entity);
      }

      return result;
   }

   public static void dropAllDeathLoot(LivingEntity entity, ServerLevel level, DamageSource source) {
      try {
         DROP_ALL_DEATH_LOOT.invoke(entity, level, source);
      } catch (ReflectiveOperationException var4) {
         throw new RuntimeException("Grim Soul Industries: could not run death drops for " + entity.getType(), var4);
      }
   }

   private static void onDrops(LivingDropsEvent event) {
      if (CAPTURING.contains(event.getEntity())) {
         for (ItemEntity drop : event.getDrops()) {
            captured.add(drop.getItem().copy());
         }

         event.setCanceled(true);
      }
   }
}
