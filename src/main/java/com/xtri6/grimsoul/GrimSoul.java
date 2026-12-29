package com.xtri6.grimsoul;

import com.mojang.logging.LogUtils;
import com.xtri6.grimsoul.block.SoulForgeCasingBlock;
import com.xtri6.grimsoul.blockentity.SimDrops;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.entity.SoulWarden;
import com.xtri6.grimsoul.entity.SoulWither;
import com.xtri6.grimsoul.generator.GeneratorFuel;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.ItemTuning;
import com.xtri6.grimsoul.item.ReapersLanternItem;
import com.xtri6.grimsoul.item.SettingsCardItem;
import com.xtri6.grimsoul.item.SoulArmorItem;
import com.xtri6.grimsoul.item.SoulScytheItem;
import com.xtri6.grimsoul.item.SoulTetherItem;
import com.xtri6.grimsoul.machine.NoAiMobs;
import com.xtri6.grimsoul.ritual.SoulBoss;
import com.xtri6.grimsoul.stats.PlayerStats;
import com.xtri6.grimsoul.trigger.CountTrigger;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.slf4j.Logger;

@Mod("grimsoul")
public class GrimSoul {
   private static final String SOULBOUND_STASH = "grimsoul_soulbound";
   public static final String MODID = "grimsoul";
   public static final Logger LOGGER = LogUtils.getLogger();

   public GrimSoul(IEventBus modBus, ModContainer container) {
      Registration.register(modBus);
      modBus.addListener(this::registerCapabilities);
      modBus.addListener(this::registerDataMaps);
      modBus.addListener(ItemTuning::apply);
      modBus.addListener(this::registerAttributes);
      NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
      NeoForge.EVENT_BUS.addListener(this::onLivingDeath);
      NeoForge.EVENT_BUS.addListener(this::onCountKill);
      NeoForge.EVENT_BUS.addListener(this::onCountPlace);
      NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);
      NeoForge.EVENT_BUS.addListener(this::onRightClickMachine);
      NeoForge.EVENT_BUS.addListener(this::onSoulboundDrops);
      NeoForge.EVENT_BUS.addListener(this::onSoulboundRespawn);
      NeoForge.EVENT_BUS.addListener(this::onItemTooltip);
      // Last in line, so loot that other mods add or remove is already settled.
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ReaperBlockEntity::onDrops);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ReaperBlockEntity::onExperience);
      NeoForge.EVENT_BUS.addListener(SoulBoss::onTick);
      NeoForge.EVENT_BUS.addListener(SoulBoss::onDrops);
      NeoForge.EVENT_BUS.addListener(SoulBoss::onExperience);
      NeoForge.EVENT_BUS.addListener(SoulBoss::onDeath);
      NeoForge.EVENT_BUS.addListener(SoulArmorItem::onEffect);
      NoAiMobs.register();
      SimDrops.register();
      container.registerConfig(Type.COMMON, Config.SPEC);
   }

   private void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(ItemHandler.BLOCK, Registration.REAPER_BLOCK_ENTITY.get(), (be, side) -> be.getOutputHandler(side));
      event.registerBlockEntity(FluidHandler.BLOCK, Registration.XP_TANK_ENTITY.get(), (be, side) -> be.getFluidHandler());
      event.registerBlockEntity(FluidHandler.BLOCK, Registration.REAPER_BLOCK_ENTITY.get(), (be, side) -> be.getEssenceOutput());
      event.registerBlockEntity(FluidHandler.BLOCK, Registration.SOUL_FORGE_ENTITY.get(), (be, side) -> be.getEssenceInput());
      event.registerBlock(FluidHandler.BLOCK, (level, pos, state, be, side) -> {
         BlockPos forge = SoulForgeCasingBlock.findFormedForge(level, pos);
         return forge != null && level.getBlockEntity(forge) instanceof SoulForgeBlockEntity forgeBe ? forgeBe.getEssenceInput() : null;
      }, Registration.SOUL_FORGE_CASING.get());
      event.registerBlockEntity(EnergyStorage.BLOCK, Registration.ESSENCE_SPAWNER_ENTITY.get(), (be, side) -> be.getEnergyHandler());
      event.registerBlockEntity(EnergyStorage.BLOCK, Registration.SIMULATION_CHAMBER_ENTITY.get(), (be, side) -> be.getEnergyHandler());
      event.registerBlockEntity(EnergyStorage.BLOCK, Registration.SOUL_FORGE_ENTITY.get(), (be, side) -> be.getEnergyHandler());
      event.registerBlock(EnergyStorage.BLOCK, (level, pos, state, be, side) -> {
         BlockPos forge = SoulForgeCasingBlock.findFormedForge(level, pos);
         return forge != null && level.getBlockEntity(forge) instanceof SoulForgeBlockEntity forgeBe ? forgeBe.getEnergyHandler() : null;
      }, new Block[]{(Block)Registration.SOUL_FORGE_CASING.get()});
      event.registerBlockEntity(ItemHandler.BLOCK, Registration.SOUL_FORGE_ENTITY.get(), (be, side) -> be.getPipeHandler());
      event.registerBlock(ItemHandler.BLOCK, (level, pos, state, be, side) -> {
         BlockPos forge = SoulForgeCasingBlock.findFormedForge(level, pos);
         return forge != null && level.getBlockEntity(forge) instanceof SoulForgeBlockEntity forgeBe ? forgeBe.getPipeHandler() : null;
      }, Registration.SOUL_FORGE_CASING.get());
      event.registerBlockEntity(ItemHandler.BLOCK, Registration.SIMULATION_CHAMBER_ENTITY.get(), (be, side) -> be.getOutputHandler());
      event.registerBlockEntity(ItemHandler.BLOCK, Registration.OUTPUT_CRATE_ENTITY.get(), (be, side) -> be.getPipeHandler());
      event.registerBlockEntity(EnergyStorage.BLOCK, Registration.ENERGY_CELL_ENTITY.get(), (be, side) -> be.getEnergyHandler(side));
      event.registerBlockEntity(EnergyStorage.BLOCK, Registration.REAPER_GENERATOR_ENTITY.get(), (be, side) -> be.getEnergyHandler(side));
      event.registerBlockEntity(ItemHandler.BLOCK, Registration.REAPER_GENERATOR_ENTITY.get(), (be, side) -> be.getItemHandler(side));
      event.registerItem(
         EnergyStorage.ITEM,
         (stack, context) -> stack.getCount() != 1
               ? null
               : new ComponentEnergyStorage(
                  stack,
                  (DataComponentType)Registration.STORED_ENERGY.get(),
                  (Integer)Config.CELL_CAPACITY.get(),
                  (Integer)Config.CELL_TRANSFER.get(),
                  (Integer)Config.CELL_TRANSFER.get()
               ),
         new ItemLike[]{(ItemLike)Registration.ENERGY_CELL.get()}
      );
   }

   /** Counts something a machine did for the player who owns it, if they're online. */
   public static void bumpOwnerStat(ServerLevel level, @Nullable UUID owner, String stat) {
      if (owner != null && level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer player) {
         bumpStat(player, stat);
      }
   }

   private void registerAttributes(EntityAttributeCreationEvent event) {
      event.put(Registration.SOUL_WITHER.get(), SoulWither.createAttributes().build());
      event.put(Registration.SOUL_WARDEN.get(), SoulWarden.createAttributes().build());
   }

   private void registerDataMaps(RegisterDataMapTypesEvent event) {
      event.register(GeneratorFuel.DATA_MAP);
   }

   private void onEntityInteract(EntityInteract event) {
      ItemStack stack = event.getItemStack();
      Entity clicked = event.getTarget();
      if (clicked instanceof PartEntity<?> part) {
         clicked = part.getParent();
      }

      if (stack.getItem() instanceof DataCoreItem core && clicked instanceof LivingEntity target) {
         InteractionResult result = core.interactLivingEntity(stack, event.getEntity(), target, event.getHand());
         if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
         }

         return;
      }

      if (stack.getItem() instanceof ReapersLanternItem lantern && clicked instanceof LivingEntity target) {
         InteractionResult result = lantern.interactLivingEntity(stack, event.getEntity(), target, event.getHand());
         if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
         }
      }
   }

   private void onRightClickMachine(RightClickBlock event) {
      ItemStack stack = event.getItemStack();
      if (stack.getItem() instanceof SettingsCardItem card) {
         event.setCanceled(true);
         event.setCancellationResult(card.useOnMachine(event.getLevel(), event.getEntity(), event.getHand(), stack, event.getPos()));
      } else if (stack.getItem() instanceof SoulTetherItem tether && SoulTetherItem.isMachine(event.getLevel(), event.getPos())) {
         event.setCanceled(true);
         event.setCancellationResult(tether.useOnMachine(event.getLevel(), event.getEntity(), stack, event.getPos()));
      }
   }

   private void onSoulboundDrops(LivingDropsEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         List<ItemEntity> kept = event.getDrops().stream().filter(dropx -> dropx.getItem().has((DataComponentType)Registration.SOULBOUND.get())).toList();
         if (!kept.isEmpty()) {
            CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
            ListTag stash = persisted.getList("grimsoul_soulbound", 10);

            for (ItemEntity drop : kept) {
               stash.add(drop.getItem().save(player.registryAccess()));
            }

            persisted.put("grimsoul_soulbound", stash);
            player.getPersistentData().put("PlayerPersisted", persisted);
            event.getDrops().removeAll(kept);
         }
      }
   }

   private void onItemTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      if (stack.has((DataComponentType)Registration.SOULBOUND.get())) {
         event.getToolTip().add(Component.translatable("tooltip.grimsoul.soulbound").withStyle(ChatFormatting.LIGHT_PURPLE));
      }

      if (stack.is((Item)Registration.SOUL_STEEL.get())) {
         event.getToolTip().add(Component.translatable("tooltip.grimsoul.soul_steel").withStyle(ChatFormatting.GRAY));
      }

      for (Item part : List.of(Registration.SOUL_PLATING.get(), Registration.WITHER_HEART.get(), Registration.WARDEN_HEART.get())) {
         if (stack.is(part)) {
            event.getToolTip().add(Component.translatable("tooltip.grimsoul." + BuiltInRegistries.ITEM.getKey(part).getPath()).withStyle(ChatFormatting.GRAY));
         }
      }
   }

   private void onSoulboundRespawn(Clone event) {
      if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer player) {
         CompoundTag oldPersisted = event.getOriginal().getPersistentData().getCompound("PlayerPersisted");

         for (Tag tag : oldPersisted.getList("grimsoul_soulbound", 10)) {
            ItemStack.parse(player.registryAccess(), tag).ifPresent(item -> {
               if (!player.getInventory().add(item)) {
                  player.drop(item, false);
               }
            });
         }

         CompoundTag newPersisted = player.getPersistentData().getCompound("PlayerPersisted");
         newPersisted.remove("grimsoul_soulbound");
         player.getPersistentData().put("PlayerPersisted", newPersisted);
      }
   }

   private void onPlayerLogin(PlayerLoggedInEvent event) {
      if ((Boolean)Config.GIVE_GUIDE_ON_JOIN.get() && event.getEntity() instanceof ServerPlayer player) {
         CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
         if (!persisted.getBoolean("grimsoul_got_codex")) {
            persisted.putBoolean("grimsoul_got_codex", true);
            player.getPersistentData().put("PlayerPersisted", persisted);
            ItemStack book = new ItemStack((ItemLike)Registration.GUIDE_BOOK.get());
            if (!player.getInventory().add(book)) {
               player.drop(book, false);
            }
         }
      }
   }

   private void onLivingDeath(LivingDeathEvent event) {
      ServerPlayer player = SoulScytheItem.killer(event.getEntity(), event.getSource());
      if (player != null && !(player instanceof FakePlayer)) {
         EntityType<?> type = SoulBoss.cardType(event.getEntity());
         Inventory inventory = player.getInventory();
         int data = 1;
         if (player.getMainHandItem().getItem() instanceof SoulScytheItem scythe) {
            data = scythe.cardData();
            scythe.onKill(player);
         }

         for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (DataCoreItem.isBoundTo(stack, type) && DataCoreItem.addData(stack, data)) {
               player.displayClientMessage(
                  Component.translatable(
                     "message.grimsoul.data_core.tier_up", new Object[]{type.getDescription(), DataCoreItem.tierName(DataCoreItem.getTier(stack))}
                  ),
                  true
               );
            }
         }

         return;
      }
   }

   private void onCountKill(LivingDeathEvent event) {
      if (event.getSource().getEntity() instanceof ServerPlayer player && !(player instanceof FakePlayer) && !(event.getEntity() instanceof Player)) {
         bumpStat(player, "kills");
      }
   }

   private void onCountPlace(EntityPlaceEvent event) {
      if (event.getEntity() instanceof ServerPlayer player
         && !(player instanceof FakePlayer)
         && BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()).getNamespace().equals("grimsoul")) {
         bumpStat(player, "machines_placed");
      }
   }

   /** Adds one to a player's counter and checks the advancements that watch it. */
   public static void bumpStat(ServerPlayer player, String stat) {
      int value = ((PlayerStats)player.getData(Registration.PLAYER_STATS)).increment(stat);
      ((CountTrigger)Registration.COUNT_TRIGGER.get()).trigger(player, stat, value);
   }
}
