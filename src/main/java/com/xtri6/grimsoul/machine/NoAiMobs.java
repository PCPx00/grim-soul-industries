package com.xtri6.grimsoul.machine;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Post;
import net.neoforged.neoforge.event.level.ExplosionEvent.Start;

public final class NoAiMobs {
   public static final String TAG = "grimsoul_no_ai";

   private NoAiMobs() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(NoAiMobs::onDamage);
      NeoForge.EVENT_BUS.addListener(NoAiMobs::onTarget);
      NeoForge.EVENT_BUS.addListener(NoAiMobs::onExplosion);
      NeoForge.EVENT_BUS.addListener(NoAiMobs::onConvert);
      NeoForge.EVENT_BUS.addListener(NoAiMobs::onJoin);
   }

   public static void apply(Mob mob) {
      mob.addTag("grimsoul_no_ai");
      freeze(mob);

      for (Entity rider : mob.getPassengers()) {
         if (rider instanceof Mob riderMob) {
            riderMob.addTag("grimsoul_no_ai");
            freeze(riderMob);
         }
      }
   }

   private static void freeze(Mob mob) {
      mob.setNoAi(true);
      mob.setSilent(true);
      mob.setTarget(null);
      mob.setAggressive(false);
      mob.getNavigation().stop();
   }

   public static boolean isNoAi(@Nullable Entity entity) {
      return entity != null && entity.getTags().contains("grimsoul_no_ai");
   }

   private static boolean fromNoAiMob(@Nullable Entity direct, @Nullable Entity owner) {
      if (!isNoAi(direct) && !isNoAi(owner)) {
         if (direct instanceof Projectile projectile && isNoAi(projectile.getOwner())) {
            return true;
         }

         return false;
      } else {
         return true;
      }
   }

   private static void onDamage(LivingIncomingDamageEvent event) {
      if (fromNoAiMob(event.getSource().getDirectEntity(), event.getSource().getEntity())) {
         event.setCanceled(true);
      }
   }

   private static void onTarget(LivingChangeTargetEvent event) {
      if (isNoAi(event.getEntity()) && event.getNewAboutToBeSetTarget() != null) {
         event.setCanceled(true);
      }
   }

   private static void onExplosion(Start event) {
      if (fromNoAiMob(event.getExplosion().getDirectSourceEntity(), event.getExplosion().getIndirectSourceEntity())) {
         event.setCanceled(true);
      }
   }

   private static void onConvert(Post event) {
      if (isNoAi(event.getEntity()) && event.getOutcome() instanceof Mob converted) {
         apply(converted);
      }
   }

   private static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && isNoAi(mob)) {
         freeze(mob);
      }
   }
}
