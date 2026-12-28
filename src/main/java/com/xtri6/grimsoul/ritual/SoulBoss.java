package com.xtri6.grimsoul.ritual;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.entity.SoulWarden;
import com.xtri6.grimsoul.entity.SoulWither;
import com.xtri6.grimsoul.stats.PlayerStats;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** The two bosses a finished Soul Forge can summon: a Wither and a Warden with more health, a soul pulse and their own drops. */
public enum SoulBoss {
   WITHER("wither", EntityType.WITHER, Registration.SOUL_WITHER, SoulWither.SIZE, Config.SOUL_WITHER_HEALTH, MobEffects.WITHER, Registration.WITHER_HEART, Items.NETHER_STAR, 2),
   WARDEN("warden", EntityType.WARDEN, Registration.SOUL_WARDEN, SoulWarden.SIZE, Config.SOUL_WARDEN_HEALTH, MobEffects.DARKNESS, Registration.WARDEN_HEART, Items.ECHO_SHARD, 6);

   /** Bosses summoned before 2.4.0 were ordinary mobs with this mark. They still count. */
   private static final String TAG = "grimsoul_soul_boss";
   private static final int PULSE_INTERVAL = 160;
   private static final double PULSE_RADIUS = 12.0;
   private final String id;
   private final EntityType<? extends Mob> base;
   private final Supplier<? extends EntityType<? extends Mob>> type;
   private final double size;
   private final Supplier<Double> healthMultiplier;
   private final net.minecraft.core.Holder<MobEffect> effect;
   private final Supplier<Item> heart;
   private final Item bonus;
   private final int bonusCount;

   SoulBoss(
      String id,
      EntityType<? extends Mob> base,
      Supplier<? extends EntityType<? extends Mob>> type,
      double size,
      Supplier<Double> healthMultiplier,
      net.minecraft.core.Holder<MobEffect> effect,
      Supplier<Item> heart,
      Item bonus,
      int bonusCount
   ) {
      this.id = id;
      this.base = base;
      this.type = type;
      this.size = size;
      this.healthMultiplier = healthMultiplier;
      this.effect = effect;
      this.heart = heart;
      this.bonus = bonus;
      this.bonusCount = bonusCount;
   }

   public String id() {
      return this.id;
   }

   public EntityType<? extends Mob> type() {
      return this.type.get();
   }

   /** The mob a Soul Card has to be bound to for a kill of this mob to count. */
   public static EntityType<?> cardType(Entity entity) {
      SoulBoss boss = of(entity);
      return boss == null ? entity.getType() : boss.base;
   }

   @Nullable
   public static SoulBoss byId(String id) {
      for (SoulBoss boss : values()) {
         if (boss.id.equals(id)) {
            return boss;
         }
      }

      return null;
   }

   @Nullable
   public static SoulBoss of(Entity entity) {
      for (SoulBoss boss : values()) {
         if (entity.getType() == boss.type.get() || entity.getType() == boss.base && boss.id.equals(entity.getPersistentData().getString(TAG))) {
            return boss;
         }
      }

      return null;
   }

   public ItemStack sigil() {
      return new ItemStack(this == WITHER ? Registration.WITHER_SIGIL.get() : Registration.WARDEN_SIGIL.get());
   }

   /** Is there room for the boss at this spot? */
   public boolean fits(ServerLevel level, BlockPos pos) {
      return level.noCollision(this.type().getDimensions().scale((float)this.size).makeBoundingBox(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
   }

   @Nullable
   public Mob summon(ServerLevel level, BlockPos pos) {
      Mob mob = this.type().create(level);
      if (mob == null) {
         return null;
      }

      mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
      EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
      mob.setPersistenceRequired();
      Player nearest = level.getNearestPlayer(mob, 48.0);
      if (mob instanceof Warden warden) {
         // Wardens burrow away after a minute without a target. This one stays for the fight.
         stayAboveGround(warden);
         if (nearest != null && warden.canTargetEntity(nearest)) {
            warden.increaseAngerAt(nearest, 100, false);
         }
      }

      level.addFreshEntityWithPassengers(mob);
      return mob;
   }

   /** Gives a fresh boss the health and damage from the config. */
   public void empower(Mob mob) {
      boost(mob.getAttribute(Attributes.MAX_HEALTH), this.healthMultiplier.get() - 1.0);
      boost(mob.getAttribute(Attributes.ATTACK_DAMAGE), Config.SOUL_BOSS_DAMAGE.get() - 1.0);
      mob.setHealth(mob.getMaxHealth());
   }

   private static void stayAboveGround(Warden warden) {
      warden.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
   }

   private static void boost(@Nullable AttributeInstance attribute, double amount) {
      if (attribute != null) {
         attribute.addOrReplacePermanentModifier(
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath(GrimSoul.MODID, "soul_boss"), amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            )
         );
      }
   }

   /** Every 8 seconds the boss lashes out at everyone near it. */
   public static void onTick(EntityTickEvent.Post event) {
      if (event.getEntity() instanceof LivingEntity mob && mob.tickCount % PULSE_INTERVAL == 0 && mob.level() instanceof ServerLevel level && mob.isAlive()) {
         SoulBoss boss = of(mob);
         if (boss != null) {
            if (mob instanceof Warden warden) {
               stayAboveGround(warden);
            }

            level.sendParticles(ParticleTypes.SCULK_SOUL, mob.getX(), mob.getY(0.5), mob.getZ(), 120, 3.0, 1.2, 3.0, 0.12);
            level.playSound(null, mob.blockPosition(), ModSounds.FORGE_HEARTBEAT.get(), SoundSource.HOSTILE, 3.0F, 0.7F);

            for (Player player : level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(PULSE_RADIUS), p -> !p.isCreative() && !p.isSpectator())) {
               player.hurt(level.damageSources().indirectMagic(mob, mob), Config.SOUL_BOSS_PULSE.get().floatValue());
               player.addEffect(new MobEffectInstance(boss.effect, 80, 0), mob);
            }
         }
      }
   }

   public static void onDrops(LivingDropsEvent event) {
      SoulBoss boss = of(event.getEntity());
      if (boss != null) {
         LivingEntity mob = event.getEntity();
         event.getDrops().add(drop(mob, new ItemStack(boss.heart.get())));
         event.getDrops().add(drop(mob, new ItemStack(boss.bonus, boss.bonusCount)));
      }
   }

   private static ItemEntity drop(LivingEntity mob, ItemStack stack) {
      ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY() + 0.5, mob.getZ(), stack);
      item.setDefaultPickUpDelay();
      item.setExtendedLifetime();
      return item;
   }

   public static void onExperience(LivingExperienceDropEvent event) {
      if (of(event.getEntity()) != null) {
         event.setDroppedExperience(event.getDroppedExperience() * 5);
      }
   }

   /** Everyone who helped (within 48 blocks) gets the credit, not just the last hit. */
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level && of(event.getEntity()) != null) {
         AABB around = event.getEntity().getBoundingBox().inflate(48.0);

         for (ServerPlayer player : level.players()) {
            if (!(player instanceof FakePlayer) && !player.isSpectator() && around.contains(player.position())) {
               GrimSoul.bumpStat(player, PlayerStats.SOUL_BOSSES);
            }
         }
      }
   }
}
