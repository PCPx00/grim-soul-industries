package com.xtri6.grimsoul.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.server.level.ServerPlayer;

public class CountTrigger extends SimpleCriterionTrigger<CountTrigger.Instance> {
   public Codec<CountTrigger.Instance> codec() {
      return CountTrigger.Instance.CODEC;
   }

   public void trigger(ServerPlayer player, String stat, int value) {
      this.trigger(player, instance -> instance.stat().equals(stat) && value >= instance.count());
   }

   public static record Instance(Optional<ContextAwarePredicate> player, String stat, int count) implements SimpleInstance {
      public static final Codec<CountTrigger.Instance> CODEC = RecordCodecBuilder.create(
         i -> i.group(
                  ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(CountTrigger.Instance::player),
                  Codec.STRING.fieldOf("stat").forGetter(CountTrigger.Instance::stat),
                  Codec.INT.fieldOf("count").forGetter(CountTrigger.Instance::count)
               )
               .apply(i, CountTrigger.Instance::new)
      );
   }
}
