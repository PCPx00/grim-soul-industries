package com.xtri6.grimsoul.entity;

import com.xtri6.grimsoul.ritual.SoulBoss;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** The Soulbound Wither. It fights like the Wither, but it is bigger, tougher and burns with souls. */
public class SoulWither extends WitherBoss {
   public static final double SIZE = 1.25;

   public SoulWither(EntityType<? extends SoulWither> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return WitherBoss.createAttributes().add(Attributes.SCALE, SIZE);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
      SoulBoss.WITHER.empower(this);
      return result;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide && this.isAlive()) {
         // Souls stream off the ragged hem, and embers drip from the open ribs.
         for (int i = 0; i < 2; i++) {
            this.level().addParticle(ParticleTypes.SCULK_SOUL, this.getRandomX(0.9), this.getY(this.random.nextDouble() * 0.45), this.getRandomZ(0.9), 0.0, -0.03, 0.0);
         }

         if (this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.5), this.getY(0.35 + this.random.nextDouble() * 0.3), this.getRandomZ(0.5), 0.0, 0.02, 0.0);
         }
      }
   }
}
