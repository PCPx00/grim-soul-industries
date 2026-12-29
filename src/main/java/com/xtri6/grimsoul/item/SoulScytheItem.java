package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.SimpleTier;

/** Hits every hostile mob around its target, heals on kills, and fills Soul Cards faster. Awakened, it also throws a Soul Wave. */
public class SoulScytheItem extends SwordItem {
   public static final Tier TIER = new SimpleTier(
      BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2600, 9.0F, 4.0F, 18, () -> Ingredient.of(Registration.SOUL_STEEL.get())
   );
   private final boolean awakened;

   public SoulScytheItem(boolean awakened, Properties properties) {
      super(TIER, properties);
      this.awakened = awakened;
   }

   public boolean isAwakened() {
      return this.awakened;
   }

   /** Damage and speed come from the config. Anything that sets its own modifiers on the stack still wins. */
   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      double damage = value(this.awakened ? Config.AWAKENED_DAMAGE : Config.SCYTHE_DAMAGE);
      double speed = value(this.awakened ? Config.AWAKENED_SPEED : Config.SCYTHE_SPEED);
      return ItemAttributeModifiers.builder()
         // A player without a weapon already has 1 damage and 4 attacks per second.
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage - 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build();
   }

   /** Other mods may ask for an item's stats before the config file is read. */
   private static double value(ModConfigSpec.DoubleValue setting) {
      return Config.SPEC.isLoaded() ? setting.get() : setting.getDefault();
   }

   private static int value(ModConfigSpec.IntValue setting) {
      return Config.SPEC.isLoaded() ? setting.get() : setting.getDefault();
   }

   /** Soul Card data for a kill with this weapon. A normal kill gives 1. */
   public int cardData() {
      return value(this.awakened ? Config.AWAKENED_CARD_DATA : Config.SCYTHE_CARD_DATA);
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player && player.level() instanceof ServerLevel level) {
         double reach = value(this.awakened ? Config.AWAKENED_SWEEP_RANGE : Config.SCYTHE_SWEEP_RANGE);
         float damage = (float)(player.getAttributeValue(Attributes.ATTACK_DAMAGE) * value(this.awakened ? Config.AWAKENED_SWEEP : Config.SCYTHE_SWEEP));
         // A half-ready swing is as weak for the mobs around as it is for the target.
         float ready = player.getAttackStrengthScale(0.5F);
         damage *= 0.2F + ready * ready * 0.8F;
         this.curse(target, player);
         if (damage > 0.0F) {
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(reach, 0.75, reach))) {
               if (mob != target && mob != player && mob instanceof Enemy && mob.isAlive()) {
                  mob.hurt(level.damageSources().playerAttack(player), damage);
                  this.curse(mob, player);
               }
            }
         }

         level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.5), target.getZ(), this.awakened ? 14 : 6, reach * 0.4, 0.3, reach * 0.4, 0.02);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   private void curse(LivingEntity mob, Player player) {
      int seconds = this.awakened ? value(Config.AWAKENED_WITHER) : 0;
      if (seconds > 0) {
         mob.addEffect(new MobEffectInstance(MobEffects.WITHER, seconds * 20, 1), player);
      }
   }

   /** The player to credit for a death: whoever dealt the last hit, or whoever's Awakened Scythe withered the mob away. */
   @Nullable
   public static ServerPlayer killer(LivingEntity mob, DamageSource source) {
      if (source.getEntity() instanceof ServerPlayer player) {
         return player;
      }

      return source.is(DamageTypes.WITHER)
            && mob.getKillCredit() instanceof ServerPlayer player
            && player.getMainHandItem().getItem() instanceof SoulScytheItem scythe
            && scythe.awakened
         ? player
         : null;
   }

   /** Called when this weapon kills something. */
   public void onKill(Player player) {
      player.heal((float)value(this.awakened ? Config.AWAKENED_HEAL : Config.SCYTHE_HEAL));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.awakened) {
         return InteractionResultHolder.pass(stack);
      }

      if (level instanceof ServerLevel server) {
         double range = value(Config.WAVE_RANGE);
         Vec3 eye = player.getEyePosition();
         Vec3 look = player.getLookAngle();
         Vec3 side = new Vec3(-look.z, 0.0, look.x).normalize();

         // A widening crescent of souls, bent back at the ends like the blade.
         for (int i = 2; i <= (int)range; i += 2) {
            double half = 0.6 + i * 0.3;
            int steps = 4 + i / 2;

            for (int k = -steps; k <= steps; k++) {
               double t = (double)k / steps;
               Vec3 at = eye.add(look.scale(i - t * t * half * 0.7)).add(side.scale(t * half));
               server.sendParticles(k % 3 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SCULK_SOUL, at.x, at.y - 0.4, at.z, 1, 0.03, 0.05, 0.03, 0.005);
            }
         }

         for (LivingEntity mob : server.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
            Vec3 to = mob.getBoundingBox().getCenter().subtract(eye);
            boolean inFront = to.length() <= range && to.normalize().dot(look) > 0.8;
            if (mob instanceof Enemy && mob.isAlive() && inFront && player.hasLineOfSight(mob)) {
               mob.hurt(server.damageSources().indirectMagic(player, player), (float)value(Config.WAVE_DAMAGE));
               mob.knockback(0.8, -look.x, -look.z);
               this.curse(mob, player);
            }
         }

         server.playSound(null, player.blockPosition(), ModSounds.SOUL_WAVE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         stack.hurtAndBreak(2, player, LivingEntity.getSlotForHand(hand));
      }

      player.getCooldowns().addCooldown(this, value(Config.WAVE_COOLDOWN));
      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      if (this.awakened) {
         tooltip.add(Component.translatable("tooltip.grimsoul.legendary").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
      }

      tooltip.add(Component.translatable("tooltip.grimsoul.scythe.sweep").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("tooltip.grimsoul.scythe.kill", this.cardData()).withStyle(ChatFormatting.GRAY));
      if (this.awakened) {
         if (value(Config.AWAKENED_WITHER) > 0) {
            tooltip.add(Component.translatable("tooltip.grimsoul.scythe.wither").withStyle(ChatFormatting.GRAY));
         }

         String cooldown = String.format(Locale.ROOT, "%.1f", value(Config.WAVE_COOLDOWN) / 20.0).replace(".0", "");
         String damage = String.format(Locale.ROOT, "%.1f", value(Config.WAVE_DAMAGE)).replace(".0", "");
         tooltip.add(Component.translatable("tooltip.grimsoul.scythe.wave", damage, cooldown).withStyle(ChatFormatting.AQUA));
      }
   }
}
