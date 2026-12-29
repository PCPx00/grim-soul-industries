package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.client.guide.GuideScreen;
import com.xtri6.grimsoul.client.model.ModelIds;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.GuideBookItem;
import java.util.Locale;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidType;

@Mod(
   value = "grimsoul",
   dist = {Dist.CLIENT}
)
public class GrimSoulClient {
   public GrimSoulClient(IEventBus modBus, ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
      container.registerConfig(Type.CLIENT, ClientConfig.SPEC);
      modBus.addListener(Loading.class, ClientConfig::onLoad);
      modBus.addListener(Reloading.class, ClientConfig::onLoad);
      modBus.addListener(GrimSoulClient::registerScreens);
      modBus.addListener(GrimSoulClient::registerRenderers);
      modBus.addListener(GrimSoulClient::registerClientExtensions);
      modBus.addListener(GrimSoulClient::clientSetup);
      modBus.addListener(Fx::registerModels);
      modBus.addListener(ModelIds::register);
      modBus.addListener(EntityRenderersEvent.AddLayers.class, SoulArmorGlowLayer::addTo);
      NeoForge.EVENT_BUS.addListener(GrimSoulClient::addFuelTooltip);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LegendaryTooltip::onTooltip);
      NeoForge.EVENT_BUS.addListener(LegendaryTooltip::onColor);
      AnimClock.init();
      ReaperBlockEntity.clientClock = AnimClock::ticks;
      GuideBookItem.openScreen = () -> Minecraft.getInstance().setScreen(new GuideScreen());
      modBus.addListener(
         RegisterClientReloadListenersEvent.class, event -> event.registerReloadListener((ResourceManagerReloadListener)manager -> GuideScreen.invalidate())
      );
   }

   private static void addFuelTooltip(ItemTooltipEvent event) {
      GeneratorFuel fuel = GeneratorFuel.of(event.getItemStack());
      if (fuel != null) {
         double multiplier = Config.SPEC.isLoaded() ? (Double)Config.GENERATOR_FUEL_MULTIPLIER.get() : 1.0;
         long rate = Math.round((double)fuel.fePerTick() * multiplier);
         event.getToolTip()
            .add(
               Component.translatable(
                     "tooltip.grimsoul.generator_fuel",
                     new Object[]{
                        GuiStyle.compact((int)Math.min(2147483647L, rate)),
                        String.format(Locale.ROOT, "%.0f", (double)fuel.burnTime() / 20.0),
                        GuiStyle.compact((int)Math.min(2147483647L, rate * (long)fuel.burnTime()))
                     }
                  )
                  .withStyle(ChatFormatting.DARK_PURPLE)
            );
      }
   }

   private static void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> ItemProperties.register(
               (Item)Registration.DATA_CORE.get(),
               ResourceLocation.fromNamespaceAndPath("grimsoul", "tier"),
               (stack, level, entity, seed) -> DataCoreItem.getMob(stack).isEmpty() ? 0.0F : (float)(DataCoreItem.getTier(stack) + 1) / 5.0F
            )
      );
      event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer((Block)Registration.SOUL_FORGE_CASING.get(), RenderType.cutout()));
   }

   private static void registerScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)Registration.REAPER_MENU.get(), ReaperScreen::new);
      event.register((MenuType)Registration.MOB_FAN_MENU.get(), MobFanScreen::new);
      event.register((MenuType)Registration.XP_TANK_MENU.get(), XpTankScreen::new);
      event.register((MenuType)Registration.SPAWNER_MENU.get(), SpawnerScreen::new);
      event.register((MenuType)Registration.GENERATOR_MENU.get(), GeneratorScreen::new);
      event.register((MenuType)Registration.SIMULATION_MENU.get(), SimulationScreen::new);
      event.register((MenuType)Registration.CRATE_MENU.get(), CrateScreen::new);
      event.register((MenuType)Registration.SOUL_FORGE_MENU.get(), SoulForgeScreen::new);
      event.register((MenuType)Registration.CELL_MENU.get(), CellScreen::new);
   }

   private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
      final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("grimsoul", "block/xp_tank_liquid");
      event.registerFluidType(new IClientFluidTypeExtensions() {
         public ResourceLocation getStillTexture() {
            return texture;
         }

         public ResourceLocation getFlowingTexture() {
            return texture;
         }
      }, new FluidType[]{(FluidType)Registration.XP_FLUID_TYPE.get()});
      final ResourceLocation essence = ResourceLocation.fromNamespaceAndPath("grimsoul", "block/soul_essence");
      event.registerFluidType(new IClientFluidTypeExtensions() {
         public ResourceLocation getStillTexture() {
            return essence;
         }

         public ResourceLocation getFlowingTexture() {
            return essence;
         }
      }, Registration.ESSENCE_TYPE.get());
      event.registerItem(new IClientItemExtensions() {
         private ScytheRenderer renderer;

         @Override
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new ScytheRenderer();
            }

            return this.renderer;
         }
      }, Registration.SOUL_SCYTHE.get(), Registration.AWAKENED_SOUL_SCYTHE.get());
      event.registerItem(new IClientItemExtensions() {
         @Override
         public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            SoulArmorModel model = SoulArmorModel.get(slot);
            if (model == null) {
               return original;
            }

            model.hang(original, wearer);
            return model;
         }
      }, Registration.SOUL_HELMET.get(), Registration.SOUL_CHESTPLATE.get(), Registration.SOUL_LEGGINGS.get(), Registration.SOUL_BOOTS.get());
   }

   private static void registerRenderers(RegisterRenderers event) {
      event.registerEntityRenderer(Registration.SOUL_WITHER.get(), SoulWitherRenderer::new);
      event.registerEntityRenderer(Registration.SOUL_WARDEN.get(), SoulWardenRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.REAPER_BLOCK_ENTITY.get(), ReaperAreaRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.MOB_FAN_ENTITY.get(), MobFanAreaRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.XP_TANK_ENTITY.get(), XpTankRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.ESSENCE_SPAWNER_ENTITY.get(), EssenceSpawnerRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.SIMULATION_CHAMBER_ENTITY.get(), SimulationChamberRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.REAPER_GENERATOR_ENTITY.get(), GeneratorRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.ENERGY_CELL_ENTITY.get(), EnergyCellRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)Registration.SOUL_FORGE_ENTITY.get(), SoulForgeRenderer::new);
   }
}
