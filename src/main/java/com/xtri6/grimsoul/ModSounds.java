package com.xtri6.grimsoul;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's own sounds. The files and subtitles are listed in {@code assets/grimsoul/sounds.json}. */
public final class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "grimsoul");
   public static final Supplier<SoundEvent> REAPER_STRIKE = register("reaper_strike");
   public static final Supplier<SoundEvent> CHAMBER_RUN = register("chamber_run");
   public static final Supplier<SoundEvent> SPAWNER_SUMMON = register("spawner_summon");
   public static final Supplier<SoundEvent> FORGE_ASSEMBLE = register("forge_assemble");
   public static final Supplier<SoundEvent> FORGE_COLLAPSE = register("forge_collapse");
   public static final Supplier<SoundEvent> FORGE_HEARTBEAT = register("forge_heartbeat");
   public static final Supplier<SoundEvent> FORGE_COMPLETE = register("forge_complete");
   public static final Supplier<SoundEvent> FORGE_STRIKE = register("forge_strike");
   public static final Supplier<SoundEvent> SOUL_BIND = register("soul_bind");
   public static final Supplier<SoundEvent> LANTERN_CAPTURE = register("lantern_capture");
   public static final Supplier<SoundEvent> LANTERN_RELEASE = register("lantern_release");
   public static final Supplier<SoundEvent> TANK_DRAIN = register("tank_drain");

   public static final Supplier<SoundEvent> SOUL_WAVE = register("soul_wave");
   public static final Supplier<SoundEvent> RITUAL_START = register("ritual_start");
   public static final Supplier<SoundEvent> RITUAL_SUMMON = register("ritual_summon");

   private static Supplier<SoundEvent> register(String name) {
      return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("grimsoul", name)));
   }

   private ModSounds() {
   }
}
