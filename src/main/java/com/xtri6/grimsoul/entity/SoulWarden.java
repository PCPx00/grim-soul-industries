package com.xtri6.grimsoul.entity;

import com.xtri6.grimsoul.ritual.SoulBoss;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** The Soulbound Warden. It hunts like the Warden, has a boss bar, and never burrows away from a fight. */
public class SoulWarden extends Warden {
   public static final double SIZE = 1.25;
   private final ServerBossEvent bossBar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

   public SoulWarden(EntityType<? extends SoulWarden> type, Level level) {
      super(type, level);
      this.bossBar.setDarkenScreen(true);
      this.xpReward = 50;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Warden.createAttributes().add(Attributes.SCALE, SIZE);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
      SoulBoss.WARDEN.empower(this);
      return result;
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
   }

   @Override
   public void setCustomName(@Nullable Component name) {
      super.setCustomName(name);
      this.bossBar.setName(this.getDisplayName());
   }

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossBar.addPlayer(player);
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossBar.removePlayer(player);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide && this.isAlive()) {
         if (this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SCULK_SOUL, this.getRandomX(0.8), this.getY(0.3 + this.random.nextDouble() * 0.7), this.getRandomZ(0.8), 0.0, 0.04, 0.0);
         }

         if (this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.SCULK_CHARGE_POP, this.getRandomX(0.8), this.getY() + 0.1, this.getRandomZ(0.8), 0.0, 0.02, 0.0);
         }
      }
   }
}
