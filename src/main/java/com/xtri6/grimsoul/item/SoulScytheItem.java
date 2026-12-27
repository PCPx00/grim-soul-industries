package com.xtri6.grimsoul.item;

import com.xtri6.grimsoul.ModSounds;
import com.xtri6.grimsoul.Registration;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SimpleTier;

/** Hits every hostile mob around its target, heals on kills, and fills Soul Cards faster. Awakened, it also throws a Soul Wave. */
public class SoulScytheItem extends SwordItem {
   public static final Tier TIER = new SimpleTier(
      BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2600, 9.0F, 4.0F, 18, () -> Ingredient.of(Registration.SOUL_STEEL.get())
   );
   private static final double WAVE_RANGE = 12.0;
   private static final float WAVE_DAMAGE = 12.0F;
   private static final int WAVE_COOLDOWN = 120;
   private final boolean awakened;

   public SoulScytheItem(boolean awakened, Properties properties) {
      super(TIER, properties.attributes(SwordItem.createAttributes(TIER, awakened ? 8 : 5, -2.8F)));
      this.awakened = awakened;
   }

   private double reach() {
      return this.awakened ? 4.0 : 2.5;
   }

   /** Soul Card data for a kill with this weapon. A normal kill gives 1. */
   public int cardData() {
      return this.awakened ? 4 : 2;
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player && player.level() instanceof ServerLevel level) {
         float damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;

         for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(this.reach(), 0.75, this.reach()))) {
            if (mob != target && mob != player && mob instanceof Enemy && mob.isAlive()) {
               mob.hurt(level.damageSources().playerAttack(player), damage);
            }
         }

         level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.5), target.getZ(), 6, this.reach() * 0.4, 0.3, this.reach() * 0.4, 0.02);
      }

      return super.hurtEnemy(stack, target, attacker);
   }

   /** Called when this weapon kills something. */
   public void onKill(Player player) {
      player.heal(this.awakened ? 3.0F : 2.0F);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.awakened) {
         return InteractionResultHolder.pass(stack);
      }

      if (level instanceof ServerLevel server) {
         Vec3 eye = player.getEyePosition();
         Vec3 look = player.getLookAngle();

         for (int i = 1; i <= (int)WAVE_RANGE; i++) {
            Vec3 at = eye.add(look.scale(i));
            server.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y - 0.3, at.z, 2 + i, i * 0.12, 0.15, i * 0.12, 0.01);
         }

         for (LivingEntity mob : server.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(WAVE_RANGE))) {
            Vec3 to = mob.getBoundingBox().getCenter().subtract(eye);
            boolean inFront = to.length() <= WAVE_RANGE && to.normalize().dot(look) > 0.8;
            if (mob instanceof Enemy && mob.isAlive() && inFront && player.hasLineOfSight(mob)) {
               mob.hurt(server.damageSources().indirectMagic(player, player), WAVE_DAMAGE);
               mob.knockback(0.8, -look.x, -look.z);
            }
         }

         server.playSound(null, player.blockPosition(), ModSounds.SOUL_WAVE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         stack.hurtAndBreak(2, player, LivingEntity.getSlotForHand(hand));
      }

      player.getCooldowns().addCooldown(this, WAVE_COOLDOWN);
      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.grimsoul.scythe.sweep").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("tooltip.grimsoul.scythe.kill", this.cardData()).withStyle(ChatFormatting.GRAY));
      if (this.awakened) {
         tooltip.add(Component.translatable("tooltip.grimsoul.scythe.wave").withStyle(ChatFormatting.AQUA));
      }
   }
}
