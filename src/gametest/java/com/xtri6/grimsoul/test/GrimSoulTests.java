package com.xtri6.grimsoul.test;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.recipe.ForgeCraftingRecipe;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(GrimSoul.MODID)
@PrefixGameTestTemplate(false)
public class GrimSoulTests {
   private static final BlockPos FORGE = new BlockPos(4, 1, 4);

   // ---------------------------------------------------------------- Soul Forge

   private static SoulForgeBlockEntity buildForge(GameTestHelper helper) {
      helper.setBlock(FORGE, Registration.SOUL_FORGE.get());

      for (int dy = 0; dy <= 2; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (dx != 0 || dz != 0) {
                  helper.setBlock(FORGE.offset(dx, dy, dz), Registration.SOUL_FORGE_CASING.get());
               }
            }
         }
      }

      return be(helper, FORGE);
   }

   @SuppressWarnings("unchecked")
   private static <T extends BlockEntity> T be(GameTestHelper helper, BlockPos pos) {
      return (T)helper.getLevel().getBlockEntity(helper.absolutePos(pos));
   }

   @GameTest(template = "empty")
   public static void forgeFormsAndBreaksRightAway(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      // Every change must be noticed well before the 100-tick safety check.
      helper.startSequence()
         .thenExecuteAfter(3, () -> helper.assertTrue(forge.isFormed(), "a full cube should form"))
         .thenExecute(() -> helper.setBlock(FORGE.offset(1, 2, 1), Blocks.AIR))
         .thenExecuteAfter(3, () -> helper.assertFalse(forge.isFormed(), "a missing corner should break the cube"))
         .thenExecute(() -> helper.setBlock(FORGE.offset(1, 2, 1), Registration.SOUL_FORGE_CASING.get()))
         .thenExecuteAfter(3, () -> helper.assertTrue(forge.isFormed(), "putting the corner back should form it again"))
         .thenExecute(() -> helper.setBlock(FORGE.above(2), Blocks.STONE))
         .thenExecuteAfter(3, () -> helper.assertFalse(forge.isFormed(), "a blocked shaft should break the cube"))
         .thenExecute(() -> helper.setBlock(FORGE.above(2), Blocks.AIR))
         .thenExecuteAfter(3, () -> helper.assertTrue(forge.isFormed(), "clearing the shaft should form it again"))
         .thenSucceed();
   }

   private static IItemHandler casingPipe(GameTestHelper helper) {
      return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(FORGE.offset(1, 1, 0)), Direction.EAST);
   }

   @GameTest(template = "empty", timeoutTicks = 200)
   public static void forgeMakesDataPackRecipeThroughPipes(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      helper.startSequence()
         .thenExecuteAfter(3, () -> {
            IItemHandler pipe = casingPipe(helper);
            helper.assertTrue(pipe != null, "casings of a formed forge should accept pipes");
            helper.assertTrue(pipe.insertItem(0, new ItemStack(Items.STICK), false).getCount() == 1, "pipes must not feed items to soulbind");
            helper.assertTrue(pipe.insertItem(0, new ItemStack(Items.SAND, 8), false).isEmpty(), "sand should go in");
            helper.assertTrue(pipe.extractItem(0, 8, false).isEmpty(), "pipes must not take the work item back out");
            forge.getEnergyHandler().receiveEnergy(10000, false);
         })
         .thenExecuteAfter(110, () -> {
            ItemStack out = casingPipe(helper).extractItem(2, 64, false);
            helper.assertTrue(out.is(Items.SOUL_SAND) && out.getCount() == 8, "expected 8 soul sand, got " + out);
            helper.assertTrue(forge.getItems().getStackInSlot(0).isEmpty(), "the sand should be used up");
         })
         .thenSucceed();
   }

   @GameTest(template = "empty")
   public static void forgeWaitsForEnoughItems(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      forge.getItems().insertItem(0, new ItemStack(Items.SAND, 1), false);
      forge.getEnergyHandler().receiveEnergy(10000, false);
      helper.startSequence()
         .thenExecuteAfter(
            10,
            () -> helper.assertTrue(
               forge.getDataAccess().get(SoulForgeBlockEntity.DATA_STATUS) == SoulForgeBlockEntity.STATUS_NEED_MORE,
               "one sand should ask for more, not get soulbound"
            )
         )
         .thenSucceed();
   }

   @GameTest(template = "empty", timeoutTicks = 200)
   public static void forgeStillMakesSoulboundItems(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      forge.getItems().insertItem(0, new ItemStack(Items.ARROW, 16), false);
      forge.getItems().insertItem(1, new ItemStack(Registration.SOUL_STEEL.get()), false);
      helper.onEachTick(() -> forge.getEnergyHandler().receiveEnergy(10000, false));
      helper.succeedWhen(() -> {
         ItemStack out = forge.getItems().getStackInSlot(2);
         helper.assertTrue(out.is(Items.ARROW) && out.getCount() == 1 && out.has(Registration.SOULBOUND.get()), "expected one soulbound arrow");
         helper.assertTrue(forge.getItems().getStackInSlot(1).isEmpty(), "the Soul Steel should be used up");
         helper.assertTrue(forge.getItems().getStackInSlot(0).getCount() == 15, "only one arrow should be used");
      });
   }

   // ---------------------------------------------------------------- Reaper Block

   private static ReaperBlockEntity placeReaper(GameTestHelper helper, BlockPos pos) {
      helper.setBlock(pos, Registration.REAPER_BLOCK.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
      return be(helper, pos);
   }

   private static int mobButton(EntityType<?> type) {
      return ReaperBlockEntity.BTN_MOB_BASE + BuiltInRegistries.ENTITY_TYPE.getId(type);
   }

   @GameTest(template = "empty", timeoutTicks = 800, batch = "reaper")
   public static void reaperOnlyAttacksChosenMobs(GameTestHelper helper) {
      floor(helper);
      ReaperBlockEntity reaper = placeReaper(helper, new BlockPos(4, 1, 1));
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      reaper.handleButton(mobButton(EntityType.HUSK), player);
      reaper.handleButton(ReaperBlockEntity.BTN_MOB_MODE, player);
      reaper.handleButton(ReaperBlockEntity.BTN_POWER, player);
      helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(3, 1, 3));
      helper.spawnWithNoFreeWill(EntityType.WITCH, new BlockPos(5, 1, 3));
      helper.startSequence()
         .thenWaitUntil(() -> helper.assertEntityNotPresent(EntityType.HUSK))
         .thenIdle(60)
         .thenExecute(() -> helper.assertEntityPresent(EntityType.WITCH))
         .thenExecute(() -> reaper.handleButton(ReaperBlockEntity.BTN_MOB_MODE, player))
         .thenWaitUntil(() -> helper.assertEntityNotPresent(EntityType.WITCH))
         .thenSucceed();
   }

   @GameTest(template = "empty", timeoutTicks = 400, batch = "direct_loot")
   public static void reaperTakesLootWithoutDroppingIt(GameTestHelper helper) {
      floor(helper);
      ReaperBlockEntity reaper = placeReaper(helper, new BlockPos(4, 1, 1));
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      reaper.getUpgrades().setStackInSlot(reaper.getUpgrades().slotFor(UpgradeType.PLAYER_KILL), new ItemStack(Registration.CARDS.get(UpgradeType.PLAYER_KILL).get()));
      reaper.handleButton(ReaperBlockEntity.BTN_POWER, player);
      LivingEntity cow = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(4, 1, 3));
      cow.setHealth(1.0F);
      reaper.handleButton(ReaperBlockEntity.BTN_TARGET, player);
      reaper.handleButton(ReaperBlockEntity.BTN_TARGET, player);
      reaper.handleButton(ReaperBlockEntity.BTN_TARGET, player);
      helper.onEachTick(() -> helper.assertTrue(helper.getEntities(EntityType.ITEM).isEmpty(), "loot must never touch the ground"));
      helper.succeedWhen(() -> {
         int iron = 0;
         for (int i = 0; i < reaper.getStorage().getSlots(); i++) {
            if (reaper.getStorage().getStackInSlot(i).is(Items.IRON_INGOT)) {
               iron += reaper.getStorage().getStackInSlot(i).getCount();
            }
         }
         helper.assertTrue(iron >= 3, "the golem's iron should be in the Reaper, found " + iron);
      });
   }

   @GameTest(template = "empty")
   public static void mobFilterRules(GameTestHelper helper) {
      ResourceLocation zombie = ResourceLocation.withDefaultNamespace("zombie");
      ResourceLocation cow = ResourceLocation.withDefaultNamespace("cow");
      Set<ResourceLocation> list = new TreeSet<>(Set.of(zombie));
      helper.assertTrue(ReaperBlockEntity.passesMobFilter(Set.of(), true, cow), "an empty list lets everything through");
      helper.assertTrue(ReaperBlockEntity.passesMobFilter(Set.of(), false, cow), "an empty list lets everything through");
      helper.assertTrue(ReaperBlockEntity.passesMobFilter(list, true, zombie), "only: listed is attacked");
      helper.assertFalse(ReaperBlockEntity.passesMobFilter(list, true, cow), "only: unlisted is spared");
      helper.assertFalse(ReaperBlockEntity.passesMobFilter(list, false, zombie), "except: listed is spared");
      helper.assertTrue(ReaperBlockEntity.passesMobFilter(list, false, cow), "except: unlisted is attacked");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void settingsCardCopiesMobFilter(GameTestHelper helper) {
      ReaperBlockEntity from = placeReaper(helper, new BlockPos(1, 1, 1));
      ReaperBlockEntity to = placeReaper(helper, new BlockPos(6, 1, 1));
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      from.handleButton(mobButton(EntityType.CREEPER), player);
      from.handleButton(ReaperBlockEntity.BTN_MOB_MODE, player);
      ItemStack card = new ItemStack(Registration.SETTINGS_CARD.get());
      Registration.SETTINGS_CARD.get().useOnMachine(helper.getLevel(), player, InteractionHand.MAIN_HAND, card, from.getBlockPos());
      Registration.SETTINGS_CARD.get().useOnMachine(helper.getLevel(), player, InteractionHand.MAIN_HAND, card, to.getBlockPos());
      helper.assertTrue(to.getFilteredMobs().equals(from.getFilteredMobs()) && to.isOnlyFilteredMobs(), "the mob filter should be copied");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void reaperAutoAreaTouchesTheBlock(GameTestHelper helper) {
      BlockPos pos = new BlockPos(4, 1, 1);
      ReaperBlockEntity reaper = placeReaper(helper, pos);
      int slot = reaper.getUpgrades().slotFor(UpgradeType.RANGE);

      for (int cards = 0; cards <= UpgradeType.RANGE.maxCards(); cards++) {
         reaper.getUpgrades().setStackInSlot(slot, cards == 0 ? ItemStack.EMPTY : new ItemStack(Registration.CARDS.get(UpgradeType.RANGE).get(), cards));
         AABB area = reaper.getCollectionArea();
         BlockPos at = reaper.getBlockPos();
         helper.assertTrue(area.minZ == at.getZ() + 1, cards + " cards: the area should start right in front, but starts at " + (area.minZ - at.getZ()));
         helper.assertTrue(area.minY == at.getY(), cards + " cards: the area should start at the block's level");
         helper.assertTrue(area.getZsize() <= ReaperBlockEntity.MAX_RANGE, cards + " cards: the area is too deep");
      }

      helper.succeed();
   }

   // ---------------------------------------------------------------- Virtualization Chamber

   private static ItemStack core(EntityType<?> mob, int tier) {
      ItemStack core = new ItemStack(Registration.DATA_CORE.get());
      core.set(Registration.DATA_CORE_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(mob));
      core.set(Registration.DATA_CORE_DATA.get(), DataCoreItem.threshold(tier));
      return core;
   }

   private static void card(SimulationChamberBlockEntity chamber, UpgradeType type, int count) {
      chamber.getCards().setStackInSlot(chamber.getCards().slotFor(type), new ItemStack(Registration.CARDS.get(type).get(), count));
   }

   private static int runs(SimulationChamberBlockEntity chamber) {
      return chamber.getDataAccess().get(SimulationChamberBlockEntity.DATA_RUNS_LO);
   }

   @GameTest(template = "empty", timeoutTicks = 60)
   public static void parallelCardsRollMoreKillsAndCostMore(GameTestHelper helper) {
      BlockPos pos = new BlockPos(4, 1, 4);
      helper.setBlock(pos, Registration.SIMULATION_CHAMBER.get());
      SimulationChamberBlockEntity chamber = be(helper, pos);
      chamber.getCore().setStackInSlot(0, core(EntityType.ZOMBIE, 4));
      card(chamber, UpgradeType.SPEED, 30);
      int single = chamber.getRunCost();
      card(chamber, UpgradeType.PARALLEL, 4);
      helper.assertTrue(chamber.getRunCost() == single * 5, "5 kills should cost 5 times as much");
      helper.onEachTick(() -> chamber.getEnergyHandler().receiveEnergy(1000000, false));
      helper.succeedWhen(() -> helper.assertTrue(runs(chamber) >= 5 && runs(chamber) % 5 == 0, "a Soulforged run should roll 5 kills, got " + runs(chamber)));
   }

   @GameTest(template = "empty", timeoutTicks = 100)
   public static void dropsThatDontFitAreKept(GameTestHelper helper) {
      BlockPos pos = new BlockPos(4, 1, 4);
      helper.setBlock(pos, Registration.SIMULATION_CHAMBER.get());
      SimulationChamberBlockEntity chamber = be(helper, pos);
      var registries = helper.getLevel().registryAccess();

      for (int i = 0; i < chamber.getOutput().getSlots(); i++) {
         chamber.getOutput().setStackInSlot(i, new ItemStack(Items.DIRT, 64));
      }

      CompoundTag tag = chamber.saveWithoutMetadata(registries);
      ListTag held = new ListTag();
      held.add(new ItemStack(Items.NETHER_STAR, 3).save(registries));
      tag.put("Waiting", held);
      chamber.loadWithComponents(tag, registries);
      helper.startSequence()
         .thenExecuteAfter(30, () -> {
            helper.assertTrue(chamber.getWaitingDrops().size() == 1, "a full chamber should hold on to the drop");
            CompoundTag saved = chamber.saveWithoutMetadata(registries);
            chamber.loadWithComponents(saved, registries);
            helper.assertTrue(chamber.getWaitingDrops().get(0).getCount() == 3, "the held drop should survive saving");
            chamber.getOutput().setStackInSlot(0, ItemStack.EMPTY);
         })
         .thenExecuteAfter(15, () -> {
            helper.assertTrue(chamber.getWaitingDrops().isEmpty(), "the held drop should move once there's room");
            helper.assertTrue(chamber.getOutput().getStackInSlot(0).is(Items.NETHER_STAR), "the held drop should be in the output");
         })
         .thenSucceed();
   }

   @GameTest(template = "empty")
   public static void higherTiersGiveBetterLoot(GameTestHelper helper) {
      for (int tier = 1; tier <= DataCoreItem.MAX_TIER; tier++) {
         helper.assertTrue(DataCoreItem.lootingBonus(tier) >= DataCoreItem.lootingBonus(tier - 1), "looting bonus drops at tier " + tier);
         helper.assertTrue(DataCoreItem.doubleDropChance(tier) >= DataCoreItem.doubleDropChance(tier - 1), "double drops drop at tier " + tier);
         helper.assertTrue(DataCoreItem.chance(tier) >= DataCoreItem.chance(tier - 1), "success drops at tier " + tier);
      }

      helper.assertTrue(DataCoreItem.lootingBonus(4) == 3 && DataCoreItem.doubleDropChance(4) == 25, "unexpected Soulforged defaults");
      helper.succeed();
   }

   // ---------------------------------------------------------------- Data files

   @GameTest(template = "empty")
   public static void everyBlockDropsItself(GameTestHelper helper) {
      ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);

      for (String name : Config.BLOCK_NAMES) {
         Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(GrimSoul.MODID, name));
         BlockState state = block.defaultBlockState();
         helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), name + " can't be mined with a pickaxe");
         BlockPos pos = new BlockPos(4, 1, 4);
         helper.setBlock(pos, state);
         BlockPos at = helper.absolutePos(pos);
         List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), at, helper.getLevel().getBlockEntity(at), null, pickaxe);
         helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(block.asItem())), name + " doesn't drop itself");
      }

      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void everyCardAndForgeRecipeLoads(GameTestHelper helper) {
      var recipes = helper.getLevel().getRecipeManager();
      var registries = helper.getLevel().registryAccess();
      List<RecipeHolder<ForgeCraftingRecipe>> forge = recipes.getAllRecipesFor(Registration.FORGE_RECIPE_TYPE.get());
      helper.assertTrue(forge.size() >= 18, "expected 18 Soul Forge recipes, found " + forge.size());

      for (UpgradeType type : UpgradeType.values()) {
         Item card = Registration.CARDS.get(type).get();
         boolean made = type == UpgradeType.BOSS_CORE || recipes.getRecipes().stream().anyMatch(r -> r.value().getResultItem(registries).is(card));
         helper.assertTrue(made, type.id() + " card has no recipe");
      }

      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void advancementsLoad(GameTestHelper helper) {
      long count = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
         .filter(a -> a.id().getNamespace().equals(GrimSoul.MODID) && a.value().display().isPresent())
         .count();
      helper.assertTrue(count == 33, "expected 33 advancements, found " + count);
      helper.succeed();
   }

   private static void floor(GameTestHelper helper) {
      for (int x = 0; x < 9; x++) {
         for (int z = 0; z < 9; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
         }
      }
   }
}
