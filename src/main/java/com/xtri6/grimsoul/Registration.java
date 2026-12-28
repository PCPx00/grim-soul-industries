package com.xtri6.grimsoul;

import com.mojang.serialization.Codec;
import com.xtri6.grimsoul.block.EnergyCellBlock;
import com.xtri6.grimsoul.block.EssenceSpawnerBlock;
import com.xtri6.grimsoul.block.MobFanBlock;
import com.xtri6.grimsoul.block.OutputCrateBlock;
import com.xtri6.grimsoul.block.ReaperBlock;
import com.xtri6.grimsoul.block.ReaperGeneratorBlock;
import com.xtri6.grimsoul.block.SimulationChamberBlock;
import com.xtri6.grimsoul.block.SoulForgeBlock;
import com.xtri6.grimsoul.block.SoulForgeCasingBlock;
import com.xtri6.grimsoul.block.XpTankBlock;
import com.xtri6.grimsoul.blockentity.EnergyCellBlockEntity;
import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.blockentity.MobFanBlockEntity;
import com.xtri6.grimsoul.blockentity.OutputCrateBlockEntity;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.ReaperGeneratorBlockEntity;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.blockentity.XpTankBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.GuideBookItem;
import com.xtri6.grimsoul.item.ReapersLanternItem;
import com.xtri6.grimsoul.item.SettingsCardItem;
import com.xtri6.grimsoul.item.SoulArmorItem;
import com.xtri6.grimsoul.item.SoulScytheItem;
import com.xtri6.grimsoul.entity.SoulWarden;
import com.xtri6.grimsoul.entity.SoulWither;
import com.xtri6.grimsoul.item.SoulSigilItem;
import com.xtri6.grimsoul.item.SoulTetherItem;
import com.xtri6.grimsoul.item.UpgradeCardItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.menu.CardMachineMenu;
import com.xtri6.grimsoul.menu.CellMenu;
import com.xtri6.grimsoul.menu.CrateMenu;
import com.xtri6.grimsoul.menu.GeneratorMenu;
import com.xtri6.grimsoul.menu.ReaperMenu;
import com.xtri6.grimsoul.menu.SimulationMenu;
import com.xtri6.grimsoul.menu.SoulForgeMenu;
import com.xtri6.grimsoul.menu.SpawnerMenu;
import com.xtri6.grimsoul.recipe.ForgeCraftingRecipe;
import com.xtri6.grimsoul.ritual.SoulBoss;
import com.xtri6.grimsoul.stats.PlayerStats;
import com.xtri6.grimsoul.trigger.CountTrigger;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Source;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidType.Properties;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public final class Registration {
   private static final String MODID = "grimsoul";
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("grimsoul");
   public static final Items ITEMS = DeferredRegister.createItems("grimsoul");
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "grimsoul");
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "grimsoul");
   public static final DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "grimsoul");
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "grimsoul");
   public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(BuiltInRegistries.TRIGGER_TYPES, "grimsoul");
   public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> COUNT_TRIGGER = TRIGGERS.register("count", CountTrigger::new);
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "grimsoul");
   public static final Supplier<AttachmentType<PlayerStats>> PLAYER_STATS = ATTACHMENTS.register(
      "player_stats", () -> AttachmentType.builder(PlayerStats::new).serialize(PlayerStats.CODEC).copyOnDeath().build()
   );
   public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(Keys.FLUID_TYPES, "grimsoul");
   public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, "grimsoul");
   public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, "grimsoul");
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "grimsoul");
   public static final Supplier<RecipeType<ForgeCraftingRecipe>> FORGE_RECIPE_TYPE = RECIPE_TYPES.register(
      "soul_forge", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath("grimsoul", "soul_forge"))
   );
   public static final Supplier<RecipeSerializer<ForgeCraftingRecipe>> FORGE_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register(
      "soul_forge", ForgeCraftingRecipe.Serializer::new
   );
   public static final int MB_PER_XP = 20;
   public static final DeferredHolder<FluidType, FluidType> XP_FLUID_TYPE = FLUID_TYPES.register(
      "liquid_experience",
      () -> new FluidType(Properties.create().descriptionId("fluid_type.grimsoul.liquid_experience").lightLevel(10).density(800).viscosity(1500))
   );
   public static final DeferredHolder<Fluid, Source> XP_FLUID = FLUIDS.register("liquid_experience", () -> new Source(xpFluidProperties()));
   public static final DeferredHolder<Fluid, Flowing> XP_FLUID_FLOWING = FLUIDS.register("liquid_experience_flowing", () -> new Flowing(xpFluidProperties()));
   /** Mobs killed by a Reaper leave this behind. The Soul Forge runs its strongest recipes and its rituals on it. */
   public static final DeferredHolder<FluidType, FluidType> ESSENCE_TYPE = FLUID_TYPES.register(
      "soul_essence",
      () -> new FluidType(Properties.create().descriptionId("fluid_type.grimsoul.soul_essence").lightLevel(8).density(400).viscosity(2000))
   );
   public static final DeferredHolder<Fluid, Source> ESSENCE = FLUIDS.register("soul_essence", () -> new Source(essenceProperties()));
   public static final DeferredHolder<Fluid, Flowing> ESSENCE_FLOWING = FLUIDS.register("soul_essence_flowing", () -> new Flowing(essenceProperties()));
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> TETHER_TARGET = COMPONENTS.registerComponentType(
      "tether_target", builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> CAPTURED_MOB = COMPONENTS.registerComponentType(
      "captured_mob", builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> DATA_CORE_MOB = COMPONENTS.registerComponentType(
      "data_core_mob", builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> DATA_CORE_DATA = COMPONENTS.registerComponentType(
      "data_core_data", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> SETTINGS_DATA = COMPONENTS.registerComponentType(
      "settings_data", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> SOULBOUND = COMPONENTS.registerComponentType(
      "soulbound", builder -> builder.persistent(Codec.unit(Unit.INSTANCE)).networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_ENERGY = COMPONENTS.registerComponentType(
      "stored_energy", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DeferredBlock<ReaperBlock> REAPER_BLOCK = BLOCKS.register("reaper_block", () -> new ReaperBlock(machineProps()));
   public static final DeferredBlock<MobFanBlock> MOB_FAN = BLOCKS.register("mob_fan", () -> new MobFanBlock(machineProps().noOcclusion()));
   public static final DeferredBlock<XpTankBlock> XP_TANK = BLOCKS.register("xp_tank", () -> new XpTankBlock(machineProps().noOcclusion()));
   public static final DeferredBlock<EssenceSpawnerBlock> ESSENCE_SPAWNER = BLOCKS.register(
      "essence_spawner", () -> new EssenceSpawnerBlock(machineProps().noOcclusion())
   );
   public static final DeferredBlock<ReaperGeneratorBlock> REAPER_GENERATOR = BLOCKS.register(
      "reaper_generator", () -> new ReaperGeneratorBlock(machineProps())
   );
   public static final DeferredBlock<SimulationChamberBlock> SIMULATION_CHAMBER = BLOCKS.register(
      "simulation_chamber", () -> new SimulationChamberBlock(machineProps().noOcclusion())
   );
   public static final DeferredBlock<OutputCrateBlock> OUTPUT_CRATE = BLOCKS.register("output_crate", () -> new OutputCrateBlock(machineProps()));
   public static final DeferredBlock<EnergyCellBlock> ENERGY_CELL = BLOCKS.register("energy_cell", () -> new EnergyCellBlock(machineProps()));
   public static final DeferredItem<BlockItem> REAPER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(REAPER_BLOCK);
   public static final DeferredItem<BlockItem> MOB_FAN_ITEM = ITEMS.registerSimpleBlockItem(MOB_FAN);
   public static final DeferredItem<BlockItem> XP_TANK_ITEM = ITEMS.registerSimpleBlockItem(XP_TANK);
   public static final DeferredItem<BlockItem> ESSENCE_SPAWNER_ITEM = ITEMS.registerSimpleBlockItem(ESSENCE_SPAWNER);
   public static final DeferredItem<BlockItem> REAPER_GENERATOR_ITEM = ITEMS.registerSimpleBlockItem(REAPER_GENERATOR);
   public static final DeferredItem<BlockItem> SIMULATION_CHAMBER_ITEM = ITEMS.registerSimpleBlockItem(SIMULATION_CHAMBER);
   public static final DeferredItem<BlockItem> OUTPUT_CRATE_ITEM = ITEMS.registerSimpleBlockItem(OUTPUT_CRATE);
   public static final DeferredItem<BlockItem> ENERGY_CELL_ITEM = ITEMS.registerSimpleBlockItem(ENERGY_CELL);
   public static final DeferredBlock<SoulForgeBlock> SOUL_FORGE = BLOCKS.register("soul_forge", () -> new SoulForgeBlock(machineProps()));
   public static final DeferredBlock<SoulForgeCasingBlock> SOUL_FORGE_CASING = BLOCKS.register(
      "soul_forge_casing", () -> new SoulForgeCasingBlock(machineProps())
   );
   public static final DeferredItem<BlockItem> SOUL_FORGE_ITEM = ITEMS.registerSimpleBlockItem(SOUL_FORGE);
   public static final DeferredItem<BlockItem> SOUL_FORGE_CASING_ITEM = ITEMS.registerSimpleBlockItem(SOUL_FORGE_CASING);
   public static final DeferredItem<SettingsCardItem> SETTINGS_CARD = ITEMS.register(
      "settings_card", () -> new SettingsCardItem(new net.minecraft.world.item.Item.Properties())
   );
   public static final DeferredItem<Item> SOUL_STEEL = ITEMS.register("soul_steel", () -> new Item(new net.minecraft.world.item.Item.Properties()));
   public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "grimsoul");
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SOUL_ARMOR_MATERIAL = ARMOR_MATERIALS.register(
      "soul",
      () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 9, ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.BOOTS, 4, ArmorItem.Type.BODY, 12),
            18,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(SOUL_STEEL.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("grimsoul", "soul"))),
            3.5F,
            0.1F
         )
   );
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "grimsoul");
   public static final Supplier<EntityType<SoulWither>> SOUL_WITHER = ENTITIES.register(
      "soul_wither",
      () -> EntityType.Builder.<SoulWither>of(SoulWither::new, MobCategory.MONSTER)
         .fireImmune()
         .immuneTo(net.minecraft.world.level.block.Blocks.WITHER_ROSE)
         .sized(0.9F, 3.5F)
         .clientTrackingRange(10)
         .build("grimsoul:soul_wither")
   );
   public static final Supplier<EntityType<SoulWarden>> SOUL_WARDEN = ENTITIES.register(
      "soul_warden",
      () -> EntityType.Builder.<SoulWarden>of(SoulWarden::new, MobCategory.MONSTER)
         .sized(0.9F, 2.9F)
         .passengerAttachments(3.15F)
         .attach(EntityAttachment.WARDEN_CHEST, 0.0F, 1.6F, 0.0F)
         .clientTrackingRange(16)
         .fireImmune()
         .build("grimsoul:soul_warden")
   );
   public static final DeferredItem<SoulTetherItem> SOUL_TETHER = ITEMS.register("soul_tether", () -> new SoulTetherItem(props().stacksTo(1)));
   public static final DeferredItem<Item> SOUL_PLATING = ITEMS.register("soul_plating", () -> new Item(props()));
   public static final DeferredItem<Item> WITHER_HEART = ITEMS.register("wither_heart", () -> new Item(props().rarity(Rarity.EPIC).fireResistant()));
   public static final DeferredItem<Item> WARDEN_HEART = ITEMS.register("warden_heart", () -> new Item(props().rarity(Rarity.EPIC).fireResistant()));
   public static final DeferredItem<SoulSigilItem> WITHER_SIGIL = ITEMS.register(
      "wither_sigil", () -> new SoulSigilItem(() -> SoulBoss.WITHER, props().stacksTo(16).rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulSigilItem> WARDEN_SIGIL = ITEMS.register(
      "warden_sigil", () -> new SoulSigilItem(() -> SoulBoss.WARDEN, props().stacksTo(16).rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulScytheItem> SOUL_SCYTHE = ITEMS.register(
      "soul_scythe", () -> new SoulScytheItem(false, gearProps().rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulScytheItem> AWAKENED_SOUL_SCYTHE = ITEMS.register(
      "awakened_soul_scythe", () -> new SoulScytheItem(true, gearProps().rarity(Rarity.EPIC))
   );
   public static final DeferredItem<SoulArmorItem> SOUL_HELMET = ITEMS.register(
      "soul_helmet", () -> new SoulArmorItem(ArmorItem.Type.HELMET, gearProps().rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulArmorItem> SOUL_CHESTPLATE = ITEMS.register(
      "soul_chestplate", () -> new SoulArmorItem(ArmorItem.Type.CHESTPLATE, gearProps().rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulArmorItem> SOUL_LEGGINGS = ITEMS.register(
      "soul_leggings", () -> new SoulArmorItem(ArmorItem.Type.LEGGINGS, gearProps().rarity(Rarity.RARE))
   );
   public static final DeferredItem<SoulArmorItem> SOUL_BOOTS = ITEMS.register(
      "soul_boots", () -> new SoulArmorItem(ArmorItem.Type.BOOTS, gearProps().rarity(Rarity.RARE))
   );
   public static final DeferredItem<ReapersLanternItem> REAPERS_LANTERN = ITEMS.register(
      "reapers_lantern", () -> new ReapersLanternItem(new net.minecraft.world.item.Item.Properties().stacksTo(1))
   );
   public static final DeferredItem<DataCoreItem> DATA_CORE = ITEMS.register(
      "data_core", () -> new DataCoreItem(new net.minecraft.world.item.Item.Properties())
   );
   public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.register(
      "guide_book", () -> new GuideBookItem(new net.minecraft.world.item.Item.Properties().stacksTo(1))
   );
   public static final Map<UpgradeType, DeferredItem<UpgradeCardItem>> CARDS = new EnumMap<>(UpgradeType.class);
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReaperBlockEntity>> REAPER_BLOCK_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobFanBlockEntity>> MOB_FAN_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpTankBlockEntity>> XP_TANK_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EssenceSpawnerBlockEntity>> ESSENCE_SPAWNER_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulForgeBlockEntity>> SOUL_FORGE_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReaperGeneratorBlockEntity>> REAPER_GENERATOR_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimulationChamberBlockEntity>> SIMULATION_CHAMBER_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OutputCrateBlockEntity>> OUTPUT_CRATE_ENTITY;
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCellBlockEntity>> ENERGY_CELL_ENTITY;
   public static final DeferredHolder<MenuType<?>, MenuType<ReaperMenu>> REAPER_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<CardMachineMenu>> MOB_FAN_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<CardMachineMenu>> XP_TANK_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<SpawnerMenu>> SPAWNER_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<GeneratorMenu>> GENERATOR_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<SimulationMenu>> SIMULATION_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<CrateMenu>> CRATE_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<CellMenu>> CELL_MENU;
   public static final DeferredHolder<MenuType<?>, MenuType<SoulForgeMenu>> SOUL_FORGE_MENU;
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB;
   public static final TagKey<EntityType<?>> CAPTURE_BLACKLIST;
   public static final TagKey<EntityType<?>> REAPER_IMMUNE;
   public static final TagKey<EntityType<?>> SIMULATION_BLACKLIST;

   private static net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties xpFluidProperties() {
      return new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(XP_FLUID_TYPE, XP_FLUID, XP_FLUID_FLOWING);
   }

   private static net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties essenceProperties() {
      return new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(ESSENCE_TYPE, ESSENCE, ESSENCE_FLOWING);
   }

   private static net.minecraft.world.item.Item.Properties props() {
      return new net.minecraft.world.item.Item.Properties();
   }

   /** Soul gear stays with its owner on death and doesn't burn in lava. */
   private static net.minecraft.world.item.Item.Properties gearProps() {
      return props().fireResistant().component(SOULBOUND, Unit.INSTANCE);
   }

   private static net.minecraft.world.level.block.state.BlockBehaviour.Properties machineProps() {
      return net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
         .mapColor(MapColor.COLOR_PURPLE)
         .strength(3.5F, 6.0F)
         .requiresCorrectToolForDrops()
         .noOcclusion()
         .sound(SoundType.METAL);
   }

   public static void register(IEventBus modBus) {
      BLOCKS.register(modBus);
      TRIGGERS.register(modBus);
      RECIPE_TYPES.register(modBus);
      RECIPE_SERIALIZERS.register(modBus);
      ModSounds.SOUNDS.register(modBus);
      ATTACHMENTS.register(modBus);
      ARMOR_MATERIALS.register(modBus);
      ENTITIES.register(modBus);
      ITEMS.register(modBus);
      BLOCK_ENTITIES.register(modBus);
      MENUS.register(modBus);
      COMPONENTS.register(modBus);
      TABS.register(modBus);
      FLUID_TYPES.register(modBus);
      FLUIDS.register(modBus);
   }

   private Registration() {
   }

   static {
      for (UpgradeType type : UpgradeType.values()) {
         CARDS.put(type, ITEMS.register(type.itemName(), () -> new UpgradeCardItem(type, new net.minecraft.world.item.Item.Properties())));
      }

      REAPER_BLOCK_ENTITY = BLOCK_ENTITIES.register(
         "reaper_block", () -> Builder.of(ReaperBlockEntity::new, new Block[]{(Block)REAPER_BLOCK.get()}).build(null)
      );
      MOB_FAN_ENTITY = BLOCK_ENTITIES.register("mob_fan", () -> Builder.of(MobFanBlockEntity::new, new Block[]{(Block)MOB_FAN.get()}).build(null));
      XP_TANK_ENTITY = BLOCK_ENTITIES.register("xp_tank", () -> Builder.of(XpTankBlockEntity::new, new Block[]{(Block)XP_TANK.get()}).build(null));
      ESSENCE_SPAWNER_ENTITY = BLOCK_ENTITIES.register(
         "essence_spawner", () -> Builder.of(EssenceSpawnerBlockEntity::new, new Block[]{(Block)ESSENCE_SPAWNER.get()}).build(null)
      );
      SOUL_FORGE_ENTITY = BLOCK_ENTITIES.register("soul_forge", () -> Builder.of(SoulForgeBlockEntity::new, new Block[]{(Block)SOUL_FORGE.get()}).build(null));
      REAPER_GENERATOR_ENTITY = BLOCK_ENTITIES.register(
         "reaper_generator", () -> Builder.of(ReaperGeneratorBlockEntity::new, new Block[]{(Block)REAPER_GENERATOR.get()}).build(null)
      );
      SIMULATION_CHAMBER_ENTITY = BLOCK_ENTITIES.register(
         "simulation_chamber", () -> Builder.of(SimulationChamberBlockEntity::new, new Block[]{(Block)SIMULATION_CHAMBER.get()}).build(null)
      );
      OUTPUT_CRATE_ENTITY = BLOCK_ENTITIES.register(
         "output_crate", () -> Builder.of(OutputCrateBlockEntity::new, new Block[]{(Block)OUTPUT_CRATE.get()}).build(null)
      );
      ENERGY_CELL_ENTITY = BLOCK_ENTITIES.register(
         "energy_cell", () -> Builder.of(EnergyCellBlockEntity::new, new Block[]{(Block)ENERGY_CELL.get()}).build(null)
      );
      REAPER_MENU = MENUS.register("reaper_block", () -> IMenuTypeExtension.create(ReaperMenu::new));
      MOB_FAN_MENU = MENUS.register("mob_fan", () -> IMenuTypeExtension.create(CardMachineMenu::mobFanClient));
      XP_TANK_MENU = MENUS.register("xp_tank", () -> IMenuTypeExtension.create(CardMachineMenu::xpTankClient));
      SPAWNER_MENU = MENUS.register("essence_spawner", () -> IMenuTypeExtension.create(SpawnerMenu::new));
      GENERATOR_MENU = MENUS.register("reaper_generator", () -> IMenuTypeExtension.create(GeneratorMenu::new));
      SIMULATION_MENU = MENUS.register("simulation_chamber", () -> IMenuTypeExtension.create(SimulationMenu::new));
      CRATE_MENU = MENUS.register("output_crate", () -> IMenuTypeExtension.create(CrateMenu::new));
      CELL_MENU = MENUS.register("energy_cell", () -> IMenuTypeExtension.create(CellMenu::new));
      SOUL_FORGE_MENU = MENUS.register("soul_forge", () -> IMenuTypeExtension.create(SoulForgeMenu::new));
      TAB = TABS.register(
         "main",
         () -> CreativeModeTab.builder()
               .title(Component.translatable("itemGroup.grimsoul"))
               .icon(() -> ((BlockItem)REAPER_BLOCK_ITEM.get()).getDefaultInstance())
               .displayItems((params, output) -> {
                  output.accept((ItemLike)GUIDE_BOOK.get());
                  output.accept((ItemLike)REAPER_BLOCK_ITEM.get());
                  output.accept((ItemLike)MOB_FAN_ITEM.get());
                  output.accept((ItemLike)XP_TANK_ITEM.get());
                  output.accept((ItemLike)ESSENCE_SPAWNER_ITEM.get());
                  output.accept((ItemLike)REAPER_GENERATOR_ITEM.get());
                  output.accept((ItemLike)ENERGY_CELL_ITEM.get());
                  output.accept((ItemLike)SIMULATION_CHAMBER_ITEM.get());
                  output.accept((ItemLike)OUTPUT_CRATE_ITEM.get());
                  output.accept((ItemLike)DATA_CORE.get());
                  output.accept((ItemLike)REAPERS_LANTERN.get());
                  output.accept((ItemLike)SOUL_FORGE_ITEM.get());
                  output.accept((ItemLike)SOUL_FORGE_CASING_ITEM.get());
                  output.accept((ItemLike)SOUL_STEEL.get());
                  output.accept((ItemLike)SETTINGS_CARD.get());
                  output.accept((ItemLike)SOUL_TETHER.get());
                  output.accept((ItemLike)WITHER_SIGIL.get());
                  output.accept((ItemLike)WARDEN_SIGIL.get());
                  output.accept((ItemLike)WITHER_HEART.get());
                  output.accept((ItemLike)WARDEN_HEART.get());
                  output.accept((ItemLike)SOUL_PLATING.get());
                  output.accept((ItemLike)SOUL_SCYTHE.get());
                  output.accept((ItemLike)AWAKENED_SOUL_SCYTHE.get());
                  output.accept((ItemLike)SOUL_HELMET.get());
                  output.accept((ItemLike)SOUL_CHESTPLATE.get());
                  output.accept((ItemLike)SOUL_LEGGINGS.get());
                  output.accept((ItemLike)SOUL_BOOTS.get());

                  for (UpgradeType typex : UpgradeType.values()) {
                     output.accept((ItemLike)CARDS.get(typex).get());
                  }
               })
               .build()
      );
      CAPTURE_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("grimsoul", "capture_blacklist"));
      REAPER_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("grimsoul", "reaper_immune"));
      SIMULATION_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("grimsoul", "simulation_blacklist"));
   }
}
