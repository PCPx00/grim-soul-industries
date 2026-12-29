package com.xtri6.grimsoul;

import com.xtri6.grimsoul.item.UpgradeType;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class Config {
   private static final Builder BUILDER = new Builder();
   public static final IntValue REAPER_BASE_INTERVAL = BUILDER.comment("Ticks between Reaper Block attack cycles with no Speed cards (20 ticks = 1 second).")
      .defineInRange("reaper.baseInterval", 30, 2, 200);
   public static final IntValue REAPER_MIN_INTERVAL = BUILDER.comment("Fastest attack interval in ticks, reached with a full stack of Speed cards.")
      .defineInRange("reaper.minInterval", 12, 1, 200);
   public static final DoubleValue REAPER_BASE_DAMAGE = BUILDER.comment("Damage per hit with no Damage cards.")
      .defineInRange("reaper.baseDamage", 4.0, 0.0, 10000.0);
   public static final DoubleValue REAPER_DAMAGE_PER_CARD = BUILDER.comment("Extra damage per hit for each Damage card.")
      .defineInRange("reaper.damagePerCard", 2.0, 0.0, 10000.0);
   public static final DoubleValue REAPER_ESSENCE_PER_HEALTH = BUILDER.comment(
         "Soul Essence (mB) a Reaper Block gets for each point of a killed mob's maximum health. 0 turns it off."
      )
      .defineInRange("reaper.essencePerHealth", 2.0, 0.0, 1000.0);
   public static final IntValue REAPER_COLLECT_INTERVAL = BUILDER.comment("Ticks between item and XP collection sweeps.")
      .defineInRange("reaper.collectInterval", 10, 1, 200);
   public static final BooleanValue REAPER_KILL_NAMED = BUILDER.comment("If false, mobs with a name tag are never attacked. Players are not affected by this.")
      .define("reaper.killNamedMobs", false);
   public static final BooleanValue REAPER_KILL_PETS = BUILDER.comment("If false, tamed pets (wolves, cats, horses...) are never attacked.")
      .define("reaper.killTamedPets", false);
   public static final IntValue FAN_BASE_RANGE = BUILDER.comment("How many blocks in front of the Mob Fan it pushes, with no Range cards.")
      .defineInRange("fan.baseRange", 4, 1, 32);
   public static final IntValue FAN_RANGE_PER_CARD = BUILDER.comment("Extra blocks of push range per Range card.").defineInRange("fan.rangePerCard", 2, 0, 16);
   public static final DoubleValue FAN_PUSH_STRENGTH = BUILDER.comment("How hard the Mob Fan pushes each tick (speed added per tick, in blocks).")
      .defineInRange("fan.pushForce", 0.3, 0.0, 4.0);
   public static final DoubleValue FAN_MAX_SPEED = BUILDER.comment("Fastest the Mob Fan can push something, in blocks per tick (1.0 = 20 blocks per second).")
      .defineInRange("fan.maxSpeed", 1.5, 0.1, 10.0);
   public static final IntValue TANK_CAPACITY = BUILDER.comment("Maximum XP points one XP Tank can hold.")
      .defineInRange("xpTank.capacity", 1000000, 100, Integer.MAX_VALUE);
   public static final IntValue TANK_BASE_RADIUS = BUILDER.comment("Radius in blocks the XP Tank pulls XP orbs from, with no Range cards.")
      .defineInRange("xpTank.baseRadius", 3, 1, 32);
   public static final IntValue TANK_RADIUS_PER_CARD = BUILDER.comment("Extra radius per Range card.").defineInRange("xpTank.radiusPerCard", 2, 0, 16);
   public static final IntValue SPAWNER_BASE_INTERVAL = BUILDER.comment("Ticks between Essence Spawner spawns with no Speed cards (20 ticks = 1 second).")
      .defineInRange("spawner.baseInterval", 300, 10, 6000);
   public static final IntValue SPAWNER_MIN_INTERVAL = BUILDER.comment("Fastest spawn interval in ticks, reached with a full stack of Speed cards.")
      .defineInRange("spawner.minInterval", 40, 1, 6000);
   public static final IntValue SPAWNER_BASE_RADIUS = BUILDER.comment(
         "How far from the Essence Spawner mobs can appear (horizontal radius), with no Range cards."
      )
      .defineInRange("spawner.baseRadius", 4, 1, 20);
   public static final IntValue SPAWNER_ENTITY_CAP = BUILDER.comment("The spawner pauses while this many of its mob are already around it (keeps TPS healthy).")
      .defineInRange("spawner.entityCap", 30, 1, 1000);
   public static final IntValue SPAWNER_PLAYER_RANGE = BUILDER.comment(
         "A player must be this close for the spawner to run, unless it has a No Player Needed card."
      )
      .defineInRange("spawner.playerRange", 16, 1, 128);
   public static final BooleanValue SPAWNER_REQUIRE_POWER = BUILDER.comment(
         "If true, the Reaper Spawner needs FE (from the Reaper Generator or any power mod) to run."
      )
      .define("spawner.requirePower", true);
   public static final IntValue SPAWNER_ENERGY_CAPACITY = BUILDER.comment("FE the Reaper Spawner can store.")
      .defineInRange("spawner.energyCapacity", 100000, 1000, Integer.MAX_VALUE);
   public static final IntValue SPAWNER_ENERGY_PER_SPAWN = BUILDER.comment(
         "Base FE for each spawn. The spawner charges this up while its timer fills, then spawns."
      )
      .defineInRange("spawner.energyPerSpawn", 2000, 0, Integer.MAX_VALUE);
   public static final IntValue SPAWNER_ENERGY_PER_MOB = BUILDER.comment(
         "Extra FE added to each spawn's cost for every mob it spawns (Count cards raise this)."
      )
      .defineInRange("spawner.energyPerMob", 400, 0, Integer.MAX_VALUE);
   public static final IntValue GENERATOR_CAPACITY = BUILDER.comment("FE the Reaper Generator can store.")
      .defineInRange("generator.capacity", 1000000, 1000, Integer.MAX_VALUE);
   public static final IntValue GENERATOR_MAX_OUTPUT = BUILDER.comment("Most FE per tick the Reaper Generator pushes out of each energy side.")
      .defineInRange("generator.maxOutputPerSide", 10000, 1, Integer.MAX_VALUE);
   public static final DoubleValue GENERATOR_FUEL_MULTIPLIER = BUILDER.comment(
         new String[]{
            "Multiplies the FE per tick of every fuel. Fuel values themselves live in the data map",
            "data/grimsoul/data_maps/item/generator_fuel.json (add modded mob drops with a datapack)."
         }
      )
      .defineInRange("generator.fuelMultiplier", 1.0, 0.0, 1000.0);
   public static final IntValue CELL_CAPACITY = BUILDER.comment("FE one Reaper Energy Cell can store.")
      .defineInRange("energyCell.capacity", 10000000, 1000, Integer.MAX_VALUE);
   public static final IntValue CELL_TRANSFER = BUILDER.comment("Most FE per tick an Energy Cell takes in, and pushes out of each output side.")
      .defineInRange("energyCell.maxTransfer", 50000, 1, Integer.MAX_VALUE);
   public static final ConfigValue<List<? extends Integer>> CORE_TIER_DATA = BUILDER.comment(
         "Total data a Data Core needs to reach Whispering, Restless, Wraithbound and Soulforged."
      )
      .defineList("dataCore.dataPerTier", List.of(25, 150, 600, 2500), () -> 10, o -> {
         if (o instanceof Integer i && i > 0) {
            return true;
         }

         return false;
      });
   public static final ConfigValue<List<? extends Integer>> CORE_TIER_CHANCE = BUILDER.comment(
         "Virtualization success chance in percent for Hollow, Whispering, Restless, Wraithbound and Soulforged cores."
      )
      .defineList("dataCore.successChance", List.of(10, 40, 65, 85, 100), () -> 50, o -> {
         if (o instanceof Integer i && i >= 0 && i <= 100) {
            return true;
         }

         return false;
      });
   public static final ConfigValue<List<? extends Integer>> CORE_TIER_LOOTING = BUILDER.comment(
         "Extra Looting levels in the Virtualization Chamber for Hollow, Whispering, Restless, Wraithbound and Soulforged cores."
      )
      .defineList("dataCore.lootingBonus", List.of(0, 0, 1, 2, 3), () -> 0, o -> o instanceof Integer i && i >= 0 && i <= 100);
   public static final ConfigValue<List<? extends Integer>> CORE_TIER_DOUBLE = BUILDER.comment(
         "Chance in percent that a Virtualization run drops everything twice, for Hollow, Whispering, Restless, Wraithbound and Soulforged cores."
      )
      .defineList("dataCore.doubleDropChance", List.of(0, 0, 0, 10, 25), () -> 0, o -> o instanceof Integer i && i >= 0 && i <= 100);
   public static final BooleanValue CORE_ALLOW_BOSSES = BUILDER.comment(
         "If true, Data Cores can be bound to bosses (Wither, Ender Dragon, modded bosses in c:bosses)."
      )
      .define("dataCore.allowBosses", false);
   public static final IntValue SIM_CAPACITY = BUILDER.comment("FE the Simulation Chamber can store.")
      .defineInRange("simulation.energyCapacity", 1000000, 1000, Integer.MAX_VALUE);
   public static final IntValue SIM_BASE_INTERVAL = BUILDER.comment("Ticks per simulation with no Speed cards.")
      .defineInRange("simulation.baseInterval", 120, 1, 72000);
   public static final IntValue SIM_MIN_INTERVAL = BUILDER.comment("Ticks per simulation with a full stack of Speed cards.")
      .defineInRange("simulation.minInterval", 6, 1, 72000);
   public static final IntValue SIM_BASE_COST = BUILDER.comment("FE per simulation for a mob with 20 health. Tougher mobs cost more (scaled by max health).")
      .defineInRange("simulation.baseCost", 10000, 0, Integer.MAX_VALUE);
   public static final DoubleValue SIM_MAX_EFFICIENCY = BUILDER.comment(
         "How much of the power cost a full set of Efficiency cards removes (0.75 = 75% cheaper)."
      )
      .defineInRange("simulation.maxEfficiency", 0.75, 0.0, 1.0);
   public static final IntValue SIM_DATA_PER_RUN = BUILDER.comment("Data a core gains from each successful simulation (0 = cores only level from real kills).")
      .defineInRange("simulation.dataPerRun", 2, 0, 1000);
   public static final BooleanValue GIVE_GUIDE_ON_JOIN = BUILDER.comment(
         "If true, every player gets a Grim Soul Codex (the in-game guide book) the first time they join a world."
      )
      .define("guide.giveOnFirstJoin", true);
   public static final DoubleValue APOTH_GEAR_CHANCE = BUILDER.comment(
         new String[]{
            "Apotheosis only: chance (0-1) that a hostile mob killed with a Player Kill card (Reaper Block or",
            "Virtualization Chamber) also drops a random Apotheosis affix weapon, tool or armor piece.",
            "Its rarity follows the nearest player's World Tier and luck. 0 turns this off."
         }
      )
      .defineInRange("compat.apotheosisGearChance", 0.05, 0.0, 1.0);
   public static final IntValue FORGE_ENERGY_CAPACITY = BUILDER.comment("FE the Soul Forge can store.")
      .defineInRange("soulForge.energyCapacity", 200000, 1000, Integer.MAX_VALUE);
   public static final IntValue FORGE_EGG_TIME = BUILDER.comment("Ticks for a spawn egg craft (20 ticks = 1 second).")
      .defineInRange("soulForge.eggTime", 200, 1, 72000);
   public static final IntValue FORGE_EGG_ENERGY = BUILDER.comment("Total FE for a spawn egg craft, spread evenly over its time.")
      .defineInRange("soulForge.eggEnergy", 60000, 0, Integer.MAX_VALUE);
   public static final IntValue FORGE_BOSS_TIME = BUILDER.comment("Ticks for a Boss Core craft.").defineInRange("soulForge.bossTime", 1200, 1, 72000);
   public static final IntValue FORGE_BOSS_ENERGY = BUILDER.comment("Total FE for a Boss Core craft.")
      .defineInRange("soulForge.bossEnergy", 300000, 0, Integer.MAX_VALUE);
   public static final IntValue FORGE_SOULBOUND_TIME = BUILDER.comment("Ticks for a soulbound item craft.")
      .defineInRange("soulForge.soulboundTime", 100, 1, 72000);
   public static final IntValue FORGE_SOULBOUND_ENERGY = BUILDER.comment("Total FE for a soulbound item craft.")
      .defineInRange("soulForge.soulboundEnergy", 20000, 0, Integer.MAX_VALUE);
   public static final IntValue FORGE_MAX_INPUT = BUILDER.comment("Most FE per tick the Soul Forge accepts from cables and generators.")
      .defineInRange("soulForge.maxInputPerTick", 10000, 1, Integer.MAX_VALUE);
   public static final IntValue RITUAL_ESSENCE = BUILDER.comment("Soul Essence (mB) a boss ritual uses. The Soul Forge holds 16000.")
      .defineInRange("ritual.essence", 4000, 0, 16000);
   public static final IntValue RITUAL_ENERGY = BUILDER.comment("FE a boss ritual uses. Never more than the Soul Forge can hold.")
      .defineInRange("ritual.energy", 150000, 0, Integer.MAX_VALUE);
   public static final BooleanValue RITUALS_ENABLED = BUILDER.comment("If false, sigils do nothing.").define("ritual.enabled", true);
   public static final DoubleValue SOUL_WITHER_HEALTH = BUILDER.comment("Soulbound Wither: health compared to a normal Wither. Minecraft itself stops at 1024 health.")
      .defineInRange("ritual.witherHealth", 2.0, 0.1, 100.0);
   public static final DoubleValue SOUL_WARDEN_HEALTH = BUILDER.comment("Soulbound Warden: health compared to a normal Warden. Minecraft itself stops at 1024 health.")
      .defineInRange("ritual.wardenHealth", 1.6, 0.1, 100.0);
   public static final DoubleValue SOUL_BOSS_DAMAGE = BUILDER.comment("Both Soulbound bosses: melee damage compared to the normal mob.")
      .defineInRange("ritual.bossDamage", 1.25, 0.0, 100.0);
   public static final DoubleValue SOUL_BOSS_PULSE = BUILDER.comment("Damage of the soul pulse both bosses send out every 8 seconds.")
      .defineInRange("ritual.pulseDamage", 5.0, 0.0, 1000.0);
   public static final DoubleValue SCYTHE_DAMAGE = BUILDER.comment("Soul Scythe: attack damage shown on the item. A netherite sword has 8.")
      .defineInRange("scythe.damage", 12.0, 1.0, 2000.0);
   public static final DoubleValue SCYTHE_SPEED = BUILDER.comment("Soul Scythe: attacks per second. A sword has 1.6.")
      .defineInRange("scythe.attackSpeed", 1.2, 0.1, 20.0);
   public static final DoubleValue SCYTHE_SWEEP = BUILDER.comment("Soul Scythe: part of the attack damage that mobs around the target take. 0 turns it off.")
      .defineInRange("scythe.sweepDamage", 0.5, 0.0, 10.0);
   public static final DoubleValue SCYTHE_SWEEP_RANGE = BUILDER.comment("Soul Scythe: how many blocks around the target the sweep reaches.")
      .defineInRange("scythe.sweepRange", 2.5, 0.0, 16.0);
   public static final DoubleValue SCYTHE_HEAL = BUILDER.comment("Soul Scythe: health a kill gives back. 2 is one heart.")
      .defineInRange("scythe.healPerKill", 2.0, 0.0, 1000.0);
   public static final IntValue SCYTHE_CARD_DATA = BUILDER.comment("Soul Scythe: Soul Card data per kill. Other weapons give 1.")
      .defineInRange("scythe.cardData", 2, 1, 1000);
   public static final DoubleValue AWAKENED_DAMAGE = BUILDER.comment("Awakened Soul Scythe: attack damage shown on the item.")
      .defineInRange("awakenedScythe.damage", 30.0, 1.0, 2000.0);
   public static final DoubleValue AWAKENED_SPEED = BUILDER.comment("Awakened Soul Scythe: attacks per second.")
      .defineInRange("awakenedScythe.attackSpeed", 1.6, 0.1, 20.0);
   public static final DoubleValue AWAKENED_SWEEP = BUILDER.comment("Awakened Soul Scythe: part of the attack damage that mobs around the target take.")
      .defineInRange("awakenedScythe.sweepDamage", 0.75, 0.0, 10.0);
   public static final DoubleValue AWAKENED_SWEEP_RANGE = BUILDER.comment("Awakened Soul Scythe: how many blocks around the target the sweep reaches.")
      .defineInRange("awakenedScythe.sweepRange", 5.0, 0.0, 16.0);
   public static final DoubleValue AWAKENED_HEAL = BUILDER.comment("Awakened Soul Scythe: health a kill gives back. 2 is one heart.")
      .defineInRange("awakenedScythe.healPerKill", 6.0, 0.0, 1000.0);
   public static final IntValue AWAKENED_CARD_DATA = BUILDER.comment("Awakened Soul Scythe: Soul Card data per kill.")
      .defineInRange("awakenedScythe.cardData", 5, 1, 1000);
   public static final IntValue AWAKENED_WITHER = BUILDER.comment("Awakened Soul Scythe: seconds of Wither II on everything it hits. 0 turns it off.")
      .defineInRange("awakenedScythe.witherSeconds", 4, 0, 600);
   public static final DoubleValue WAVE_DAMAGE = BUILDER.comment("Awakened Soul Scythe: damage of the Soul Wave.")
      .defineInRange("awakenedScythe.waveDamage", 30.0, 0.0, 2000.0);
   public static final DoubleValue WAVE_RANGE = BUILDER.comment("Awakened Soul Scythe: how many blocks the Soul Wave reaches.")
      .defineInRange("awakenedScythe.waveRange", 16.0, 1.0, 48.0);
   public static final IntValue WAVE_COOLDOWN = BUILDER.comment("Awakened Soul Scythe: ticks between Soul Waves. 20 ticks are one second.")
      .defineInRange("awakenedScythe.waveCooldown", 80, 0, 72000);
   public static final BooleanValue FORGE_EGG_ENABLED = BUILDER.comment("If false, the Soul Forge won't make spawn eggs from Soulforged cores.")
      .define("soulForge.eggEnabled", true);
   public static final BooleanValue FORGE_BOSS_ENABLED = BUILDER.comment("If false, the Soul Forge won't make Boss Core cards.")
      .define("soulForge.bossEnabled", true);
   public static final BooleanValue FORGE_SOULBOUND_ENABLED = BUILDER.comment("If false, the Soul Forge won't make soulbound items.")
      .define("soulForge.soulboundEnabled", true);
   public static final List<String> BLOCK_NAMES = List.of(
      "reaper_block",
      "mob_fan",
      "xp_tank",
      "essence_spawner",
      "reaper_generator",
      "simulation_chamber",
      "output_crate",
      "energy_cell",
      "soul_forge",
      "soul_forge_casing"
   );
   public static final Map<String, DoubleValue> BLOCK_HARDNESS = new LinkedHashMap<>();
   public static final Map<String, DoubleValue> BLOCK_BLAST_RESISTANCE = new LinkedHashMap<>();
   public static final List<String> ITEM_NAMES;
   public static final Map<String, IntValue> ITEM_MAX_STACK;
   public static final ModConfigSpec SPEC;

   private Config() {
   }

   static {
      BUILDER.push("blocks");

      for (String name : BLOCK_NAMES) {
         BUILDER.push(name);
         BLOCK_HARDNESS.put(
            name,
            BUILDER.comment("How long this block takes to break. Vanilla stone is 1.5, iron block 5.0, obsidian 50.")
               .defineInRange("hardness", 3.5, 0.0, 1000.0)
         );
         BLOCK_BLAST_RESISTANCE.put(
            name,
            BUILDER.comment("How well this block survives explosions. Vanilla stone is 6.0, obsidian 1200.")
               .defineInRange("blastResistance", 6.0, 0.0, 10000.0)
         );
         BUILDER.pop();
      }

      BUILDER.pop();
      ITEM_NAMES = Stream.concat(
            Stream.concat(
               Stream.of("settings_card", "soul_steel", "reapers_lantern", "data_core", "guide_book", "soul_plating", "wither_heart", "warden_heart", "wither_sigil", "warden_sigil"),
               Arrays.stream(UpgradeType.values()).map(UpgradeType::itemName)
            ),
            BLOCK_NAMES.stream()
         )
         .toList();
      ITEM_MAX_STACK = new LinkedHashMap<>();
      BUILDER.push("items");

      for (String name : ITEM_NAMES) {
         BUILDER.push(name);
         ITEM_MAX_STACK.put(
            name, BUILDER.comment("Most of this item that fit in one slot. 0 keeps the mod's default. Up to 64.").defineInRange("maxStackSize", 0, 0, 64)
         );
         BUILDER.pop();
      }

      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
