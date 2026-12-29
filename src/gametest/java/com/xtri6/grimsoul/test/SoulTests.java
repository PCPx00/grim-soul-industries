package com.xtri6.grimsoul.test;

import com.xtri6.grimsoul.item.SoulScytheItem;
import net.minecraft.world.InteractionHand;
import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.blockentity.MobFanBlockEntity;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.recipe.ForgeCraftingRecipe;
import com.xtri6.grimsoul.ritual.SoulBoss;
import com.xtri6.grimsoul.stats.FarmStats;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Soul Essence, rituals, Soul gear, linked machines and farm stats. */
@GameTestHolder(GrimSoul.MODID)
@PrefixGameTestTemplate(false)
public class SoulTests {
   private static final BlockPos FORGE = new BlockPos(4, 1, 4);

   @SuppressWarnings("unchecked")
   private static <T extends BlockEntity> T be(GameTestHelper helper, BlockPos pos) {
      return (T)helper.getLevel().getBlockEntity(helper.absolutePos(pos));
   }

   private static SoulForgeBlockEntity buildForge(GameTestHelper helper) {
      helper.setBlock(FORGE, Registration.SOUL_FORGE.get());

      for (BlockPos pos : BlockPos.betweenClosed(FORGE.offset(-1, 0, -1), FORGE.offset(1, 2, 1))) {
         if (pos.getX() != FORGE.getX() || pos.getZ() != FORGE.getZ()) {
            helper.setBlock(pos.immutable(), Registration.SOUL_FORGE_CASING.get());
         }
      }

      return be(helper, FORGE);
   }

   private static void floor(GameTestHelper helper) {
      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.ZERO, new BlockPos(8, 0, 8))) {
         helper.setBlock(pos.immutable(), Blocks.STONE);
      }
   }

   private static ReaperBlockEntity reaper(GameTestHelper helper, BlockPos pos, Direction facing) {
      helper.setBlock(pos, Registration.REAPER_BLOCK.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
      return be(helper, pos);
   }

   private static void fillEssence(SoulForgeBlockEntity forge, int amount) {
      forge.getEssenceInput().fill(new FluidStack(Registration.ESSENCE.get(), amount), IFluidHandler.FluidAction.EXECUTE);
   }

   private static void fillEnergy(SoulForgeBlockEntity forge) {
      for (int i = 0; i < 40; i++) {
         forge.getEnergyHandler().receiveEnergy(10000, false);
      }
   }

   private static Holder<Enchantment> sharpness(GameTestHelper helper) {
      return helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
   }

   // ---------------------------------------------------------------- Soul Essence

   @GameTest(template = "empty", timeoutTicks = 600, batch = "essence")
   public static void killsBecomeEssenceAndFlowIntoTheForge(GameTestHelper helper) {
      floor(helper);
      SoulForgeBlockEntity forge = buildForge(helper);
      // The Reaper's back touches a casing, so essence should arrive through it.
      ReaperBlockEntity reaper = reaper(helper, new BlockPos(4, 1, 2), Direction.NORTH);
      reaper.handleButton(ReaperBlockEntity.BTN_POWER, helper.makeMockPlayer(GameType.SURVIVAL));
      helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 1, 0));
      helper.succeedWhen(() -> {
         helper.assertTrue(forge.getEssence().getFluidAmount() == 40, "a 20 health mob should give 40 mB, forge has " + forge.getEssence().getFluidAmount());
         helper.assertTrue(reaper.getStats().total(FarmStats.Kind.KILLS) == 1, "the kill should be counted");
         helper.assertTrue(
            reaper.getStats().topMobs().containsKey(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.HUSK)), "the husk should be in the top list"
         );
      });
   }

   @GameTest(template = "empty")
   public static void essencePipesOnlyGoOneWay(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      ReaperBlockEntity reaper = reaper(helper, new BlockPos(0, 1, 0), Direction.SOUTH);
      FluidStack essence = new FluidStack(Registration.ESSENCE.get(), 500);
      reaper.getEssence().fill(essence.copy(), IFluidHandler.FluidAction.EXECUTE);
      helper.startSequence()
         .thenExecuteAfter(3, () -> {
            var out = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, reaper.getBlockPos(), Direction.UP);
            var in = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(FORGE.offset(1, 2, 1)), Direction.UP);
            helper.assertTrue(out.fill(essence.copy(), IFluidHandler.FluidAction.EXECUTE) == 0, "nothing should go into the Reaper");
            helper.assertTrue(in.fill(new FluidStack(Registration.XP_FLUID.get(), 100), IFluidHandler.FluidAction.EXECUTE) == 0, "the forge only takes essence");
            helper.assertTrue(in.fill(out.drain(500, IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE) == 500, "essence should move over");
            helper.assertTrue(in.drain(500, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "nothing should come out of the forge");
            helper.assertTrue(forge.getEssence().getFluidAmount() == 500, "the forge should hold 500 mB");
            var registries = helper.getLevel().registryAccess();
            forge.loadWithComponents(forge.saveWithoutMetadata(registries), registries);
            helper.assertTrue(forge.getEssence().getFluidAmount() == 500, "essence should survive saving");
         })
         .thenSucceed();
   }

   // ---------------------------------------------------------------- Recipes

   @GameTest(template = "empty", timeoutTicks = 1500)
   public static void scytheKeepsTheSwordsEnchantments(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
      sword.enchant(sharpness(helper), 5);
      forge.getItems().insertItem(0, sword, false);
      forge.getItems().insertItem(1, new ItemStack(Registration.WITHER_HEART.get()), false);
      helper.onEachTick(() -> forge.getEnergyHandler().receiveEnergy(10000, false));
      helper.startSequence()
         .thenExecuteAfter(
            20,
            () -> helper.assertTrue(
               forge.getDataAccess().get(SoulForgeBlockEntity.DATA_STATUS) == SoulForgeBlockEntity.STATUS_NO_ESSENCE, "it should ask for essence first"
            )
         )
         .thenExecute(() -> fillEssence(forge, 5000))
         .thenWaitUntil(() -> {
            ItemStack out = forge.getItems().getStackInSlot(2);
            helper.assertTrue(out.is(Registration.SOUL_SCYTHE.get()), "expected a Soul Scythe, got " + out);
            helper.assertTrue(out.getEnchantmentLevel(sharpness(helper)) == 5, "Sharpness V should be kept");
            helper.assertTrue(out.has(Registration.SOULBOUND.get()), "Soul gear should be soulbound");
            helper.assertTrue(forge.getItems().getStackInSlot(1).isEmpty(), "the heart should be used up");
            helper.assertTrue(forge.getEssence().getFluidAmount() == 1000, "4000 mB should be used, left " + forge.getEssence().getFluidAmount());
         })
         .thenSucceed();
   }

   @GameTest(template = "empty", timeoutTicks = 200)
   public static void soulSteelStillSoulbindsNetheriteGear(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      forge.getItems().insertItem(0, new ItemStack(Items.NETHERITE_SWORD), false);
      forge.getItems().insertItem(1, new ItemStack(Registration.SOUL_STEEL.get()), false);
      helper.onEachTick(() -> forge.getEnergyHandler().receiveEnergy(10000, false));
      helper.succeedWhen(() -> {
         ItemStack out = forge.getItems().getStackInSlot(2);
         helper.assertTrue(out.is(Items.NETHERITE_SWORD) && out.has(Registration.SOULBOUND.get()), "expected a soulbound sword, got " + out);
      });
   }

   @GameTest(template = "empty")
   public static void aWrongCatalystIsNotUsedAsSoulSteel(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      forge.getItems().insertItem(0, new ItemStack(Items.DIAMOND_SWORD), false);
      forge.getItems().insertItem(1, new ItemStack(Registration.WITHER_HEART.get()), false);
      fillEnergy(forge);
      helper.startSequence()
         .thenExecuteAfter(
            10,
            () -> helper.assertTrue(
               forge.getDataAccess().get(SoulForgeBlockEntity.DATA_STATUS) == SoulForgeBlockEntity.STATUS_NO_STEEL, "a heart must not pay for soulbinding"
            )
         )
         .thenSucceed();
   }

   @GameTest(template = "empty")
   public static void forgeRecipesSurviveTheNetwork(GameTestHelper helper) {
      for (RecipeHolder<ForgeCraftingRecipe> holder : helper.getLevel().getRecipeManager().getAllRecipesFor(Registration.FORGE_RECIPE_TYPE.get())) {
         ForgeCraftingRecipe sent = holder.value();
         RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
         Registration.FORGE_RECIPE_SERIALIZER.get().streamCodec().encode(buf, sent);
         ForgeCraftingRecipe got = Registration.FORGE_RECIPE_SERIALIZER.get().streamCodec().decode(buf);
         boolean same = got.count() == sent.count()
            && got.soulSteel() == sent.soulSteel()
            && got.essence() == sent.essence()
            && got.keep() == sent.keep()
            && got.catalyst().isPresent() == sent.catalyst().isPresent()
            && got.time() == sent.time()
            && got.energy() == sent.energy()
            && ItemStack.matches(got.result(), sent.result());
         helper.assertTrue(same && buf.readableBytes() == 0, holder.id() + " changes on the way to the client");
      }

      helper.succeed();
   }

   // ---------------------------------------------------------------- Rituals

   private static void ritual(GameTestHelper helper, SoulBoss kind, Item heart, Item bonus) {
      SoulForgeBlockEntity forge = buildForge(helper);
      ReaperBlockEntity reaper = reaper(helper, new BlockPos(0, 1, 0), Direction.SOUTH);
      helper.startSequence()
         .thenExecuteAfter(3, () -> helper.assertTrue(forge.startRitual(kind) != null, "an empty forge must refuse the ritual"))
         .thenExecute(() -> {
            fillEssence(forge, 5000);
            fillEnergy(forge);
            var problem = forge.startRitual(kind);
            helper.assertTrue(problem == null, "the ritual should start, but: " + (problem == null ? "" : problem.getString()));
            helper.assertTrue(forge.getEssence().getFluidAmount() == 1000, "the ritual should use 4000 mB");
            helper.assertTrue(forge.startRitual(kind) != null, "only one ritual at a time");
         })
         .thenWaitUntil(() -> helper.assertEntityPresent(kind.type()))
         .thenExecute(() -> {
            Mob boss = helper.getEntities(kind.type()).get(0);
            helper.assertTrue(SoulBoss.of(boss) == kind, "the boss should carry its mark");
            double normal = kind == SoulBoss.WITHER ? 300.0 : 500.0;
            helper.assertTrue(boss.getMaxHealth() > normal * 1.5, "the boss should have more health, has " + boss.getMaxHealth());
            boss.setInvulnerable(false);
            boss.kill();
            var items = helper.getEntities(EntityType.ITEM);
            helper.assertTrue(items.stream().anyMatch(i -> i.getItem().is(heart)), "the boss should drop its heart");
            helper.assertTrue(items.stream().anyMatch(i -> i.getItem().is(bonus)), "the boss should drop its extra loot");
         })
         .thenExecute(() -> helper.assertTrue(forge.isFormed(), "the forge should survive"))
         .thenExecute(() -> helper.killAllEntities())
         .thenSucceed();
   }

   @GameTest(template = "empty", timeoutTicks = 500, batch = "ritual_wither")
   public static void witherRitual(GameTestHelper helper) {
      ritual(helper, SoulBoss.WITHER, Registration.WITHER_HEART.get(), Items.NETHER_STAR);
   }

   @GameTest(template = "empty", timeoutTicks = 500, batch = "ritual_warden")
   public static void wardenRitual(GameTestHelper helper) {
      ritual(helper, SoulBoss.WARDEN, Registration.WARDEN_HEART.get(), Items.ECHO_SHARD);
   }

   @GameTest(template = "empty", timeoutTicks = 200, batch = "ritual_broken")
   public static void breakingTheForgeGivesTheSigilBack(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      helper.startSequence()
         .thenExecuteAfter(3, () -> {
            fillEssence(forge, 4000);
            fillEnergy(forge);
            helper.assertTrue(forge.startRitual(SoulBoss.WITHER) == null, "the ritual should start");
         })
         .thenExecuteAfter(20, () -> helper.setBlock(FORGE.offset(1, 2, 1), Blocks.AIR))
         .thenExecuteAfter(5, () -> {
            helper.assertFalse(forge.isRitualRunning(), "a broken cube should stop the ritual");
            boolean sigil = helper.getEntities(EntityType.ITEM).stream().anyMatch(i -> i.getItem().is(Registration.WITHER_SIGIL.get()));
            helper.assertTrue(sigil, "the sigil should come back");
         })
         .thenSucceed();
   }

   @GameTest(template = "empty", timeoutTicks = 200, batch = "ritual_reaper")
   public static void reapersCantFarmRitualBosses(GameTestHelper helper) {
      floor(helper);
      ReaperBlockEntity reaper = reaper(helper, new BlockPos(4, 1, 1), Direction.SOUTH);
      Mob boss = SoulBoss.WARDEN.summon(helper.getLevel(), helper.absolutePos(new BlockPos(4, 1, 3)));
      boss.setNoAi(true);
      boss.setCustomName(null);
      reaper.handleButton(ReaperBlockEntity.BTN_POWER, helper.makeMockPlayer(GameType.SURVIVAL));
      helper.startSequence()
         .thenExecuteAfter(100, () -> helper.assertTrue(boss.getHealth() == boss.getMaxHealth(), "the Reaper must leave the boss alone"))
         .thenExecute(boss::discard)
         .thenSucceed();
   }

   // ---------------------------------------------------------------- Linked machines

   @GameTest(template = "empty")
   public static void tetherSharesTheReapersArea(GameTestHelper helper) {
      ReaperBlockEntity reaper = reaper(helper, new BlockPos(4, 1, 1), Direction.SOUTH);
      BlockPos spawnerPos = new BlockPos(0, 1, 0);
      BlockPos fanPos = new BlockPos(8, 1, 8);
      helper.setBlock(spawnerPos, Registration.ESSENCE_SPAWNER.get());
      helper.setBlock(fanPos, Registration.MOB_FAN.get());
      EssenceSpawnerBlockEntity spawner = be(helper, spawnerPos);
      MobFanBlockEntity fan = be(helper, fanPos);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tether = new ItemStack(Registration.SOUL_TETHER.get());
      var ownArea = spawner.getSpawnArea();
      var item = Registration.SOUL_TETHER.get();
      item.useOnMachine(helper.getLevel(), player, tether, spawner.getBlockPos());
      helper.assertTrue(spawner.getSpawnArea().equals(ownArea), "nothing should happen before a Reaper is picked");
      item.useOnMachine(helper.getLevel(), player, tether, reaper.getBlockPos());
      item.useOnMachine(helper.getLevel(), player, tether, spawner.getBlockPos());
      item.useOnMachine(helper.getLevel(), player, tether, fan.getBlockPos());
      helper.assertTrue(spawner.getSpawnArea().equals(reaper.getCollectionArea()), "the spawner should use the Reaper's area");
      helper.assertTrue(fan.getPushArea(Direction.NORTH).equals(reaper.getCollectionArea()), "the fan should use the Reaper's area");
      reaper.handleButton(ReaperBlockEntity.BTN_OFFSET_BASE + 3, player);
      helper.assertTrue(spawner.getSpawnArea().equals(reaper.getCollectionArea()), "moving the Reaper's area should move the spawner's");
      var registries = helper.getLevel().registryAccess();
      spawner.loadWithComponents(spawner.saveWithoutMetadata(registries), registries);
      helper.assertTrue(spawner.getSpawnArea().equals(reaper.getCollectionArea()), "the link should survive saving");
      player.setShiftKeyDown(true);
      item.useOnMachine(helper.getLevel(), player, tether, fan.getBlockPos());
      helper.assertFalse(fan.getPushArea(Direction.NORTH).equals(reaper.getCollectionArea()), "sneaking should unlink");
      helper.setBlock(new BlockPos(4, 1, 1), Blocks.AIR);
      helper.assertTrue(spawner.getSpawnArea().equals(ownArea), "without its Reaper the spawner should use its own area again");
      helper.succeed();
   }

   // ---------------------------------------------------------------- Soul gear

   @GameTest(template = "empty", batch = "scythe")
   public static void scytheHitsGroupsAndFeedsSoulCards(GameTestHelper helper) {
      floor(helper);
      // Never joins the server: joining would send packets to a client that isn't there.
      ServerPlayer player = new ServerPlayer(
         helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "scythe-tester"), ClientInformation.createDefault()
      );
      player.setPos(helper.absoluteVec(new BlockPos(4, 1, 1).getCenter()));
      ItemStack scythe = new ItemStack(Registration.SOUL_SCYTHE.get());
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, scythe);
      ItemStack card = new ItemStack(Registration.DATA_CORE.get());
      card.set(Registration.DATA_CORE_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.HUSK));
      player.getInventory().add(card);
      LivingEntity target = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 1, 3));
      LivingEntity near = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 1, 4));
      LivingEntity cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(3, 1, 4));
      scythe.hurtEnemy(target, player);
      helper.assertTrue(near.getHealth() < near.getMaxHealth(), "a hostile mob next to the target should be hurt");
      helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "animals should be left alone");
      target.hurt(helper.getLevel().damageSources().playerAttack(player), 1000.0F);
      int data = player.getInventory().items.stream().filter(s -> s.getItem() instanceof DataCoreItem).mapToInt(DataCoreItem::getData).sum();
      helper.assertTrue(data == 2, "a Soul Scythe kill should give 2 data, got " + data);
      helper.succeed();
   }

   private static double stat(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
      double[] sum = new double[1];
      stack.forEachModifier(EquipmentSlot.MAINHAND, (holder, modifier) -> {
         if (holder.is(attribute)) {
            sum[0] += modifier.amount();
         }
      });
      return sum[0];
   }

   @GameTest(template = "empty", batch = "scythe_config")
   public static void scytheDamageComesFromTheConfig(GameTestHelper helper) {
      ItemStack plain = new ItemStack(Registration.SOUL_SCYTHE.get());
      ItemStack awakened = new ItemStack(Registration.AWAKENED_SOUL_SCYTHE.get());
      var damage = net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
      helper.assertTrue(stat(plain, damage) == Config.SCYTHE_DAMAGE.get() - 1.0, "wrong scythe damage: " + stat(plain, damage));
      double before = Config.AWAKENED_DAMAGE.get();
      helper.assertTrue(stat(awakened, damage) == before - 1.0, "wrong awakened damage: " + stat(awakened, damage));
      helper.assertTrue(before >= 2.0 * Config.SCYTHE_DAMAGE.get(), "the awakened scythe should be far stronger");
      try {
         Config.AWAKENED_DAMAGE.set(77.0);
         helper.assertTrue(stat(awakened, damage) == 76.0, "a changed config should change the damage at once");
      } finally {
         Config.AWAKENED_DAMAGE.set(before);
      }

      LivingEntity husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 1, 4));
      awakened.hurtEnemy(husk, helper.makeMockPlayer(GameType.SURVIVAL));
      helper.assertTrue(husk.hasEffect(MobEffects.WITHER), "the awakened scythe should wither its target");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void breakingTheForgeDuringARitualGivesTheSigilBack(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      helper.startSequence()
         .thenExecuteAfter(3, () -> {
            fillEssence(forge, 16000);
            for (int i = 0; i < 200; i++) {
               forge.getEnergyHandler().receiveEnergy(1000000, false);
            }

            helper.assertTrue(forge.startRitual(SoulBoss.WITHER) == null, "the ritual should start");
         })
         .thenExecuteAfter(5, () -> helper.getLevel().destroyBlock(forge.getBlockPos(), false))
         .thenExecuteAfter(2, () -> {
            long sigils = helper.getEntities(EntityType.ITEM).stream().filter(i -> i.getItem().is(Registration.WITHER_SIGIL.get())).count();
            helper.assertTrue(sigils == 1, "exactly one sigil should come back, found " + sigils);
         })
         .thenSucceed();
   }

   @GameTest(template = "empty")
   public static void witheredKillsStillCountForTheAwakenedScythe(GameTestHelper helper) {
      var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(helper.getLevel());
      LivingEntity husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 1, 4));
      var wither = helper.getLevel().damageSources().wither();
      husk.setLastHurtByPlayer(player);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registration.SOUL_SCYTHE.get()));
      helper.assertTrue(SoulScytheItem.killer(husk, wither) == null, "only the awakened scythe withers");
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registration.AWAKENED_SOUL_SCYTHE.get()));
      helper.assertTrue(SoulScytheItem.killer(husk, wither) == player, "a mob that withers away should count as the player's kill");
      helper.assertTrue(SoulScytheItem.killer(husk, helper.getLevel().damageSources().lava()) == null, "lava kills are not the scythe's");
      player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      helper.succeed();
   }

   @GameTest(template = "empty", batch = "boss_cards")
   public static void soulBossesCountForTheirSoulCards(GameTestHelper helper) {
      for (SoulBoss kind : SoulBoss.values()) {
         Mob boss = kind.type().create(helper.getLevel());
         EntityType<?> base = kind == SoulBoss.WITHER ? EntityType.WITHER : EntityType.WARDEN;
         helper.assertTrue(boss != null && SoulBoss.of(boss) == kind, "the entity type alone should make it a soul boss");
         helper.assertTrue(SoulBoss.cardType(boss) == base, "a kill should count for the normal mob's card");
         Mob old = (Mob)base.create(helper.getLevel());
         helper.assertTrue(SoulBoss.of(old) == null, "an ordinary mob is not a soul boss");
         old.getPersistentData().putString("grimsoul_soul_boss", kind.id());
         helper.assertTrue(SoulBoss.of(old) == kind, "bosses from older versions should still count");
      }

      helper.succeed();
   }

   @GameTest(template = "empty", timeoutTicks = 100, batch = "forge_view")
   public static void playersSeeWhatTheForgeIsDoing(GameTestHelper helper) {
      SoulForgeBlockEntity forge = buildForge(helper);
      var registries = helper.getLevel().registryAccess();
      helper.startSequence()
         .thenExecuteAfter(3, () -> {
            fillEssence(forge, 8000);
            forge.getItems().insertItem(0, new ItemStack(Items.NETHERITE_SWORD), false);
            SoulForgeBlockEntity seen = new SoulForgeBlockEntity(forge.getBlockPos(), forge.getBlockState());
            seen.loadWithComponents(forge.getUpdateTag(registries), registries);
            helper.assertTrue(seen.isFormed(), "the client should know the forge is finished");
            helper.assertTrue(seen.getShownItem().is(Items.NETHERITE_SWORD), "the client should see the item in the core");
            helper.assertTrue(Math.abs(seen.getEssenceFill() - 0.5F) < 0.05F, "the basin should look half full, is " + seen.getEssenceFill());
            helper.assertTrue(forge.getUpdatePacket() != null, "changes need a packet");
         })
         .thenSucceed();
   }

   @GameTest(template = "empty")
   public static void soulArmorTakesNoTrim(GameTestHelper helper) {
      ItemStack chest = new ItemStack(Registration.SOUL_CHESTPLATE.get());
      helper.assertFalse(chest.is(net.minecraft.tags.ItemTags.TRIMMABLE_ARMOR), "Soul Steel armor must not be trimmable");
      var access = helper.getLevel().registryAccess();
      var material = access.registryOrThrow(net.minecraft.core.registries.Registries.TRIM_MATERIAL).holders().findFirst().orElseThrow();
      var pattern = access.registryOrThrow(net.minecraft.core.registries.Registries.TRIM_PATTERN).holders().findFirst().orElseThrow();
      chest.set(net.minecraft.core.component.DataComponents.TRIM, new net.minecraft.world.item.armortrim.ArmorTrim(material, pattern));
      chest.inventoryTick(helper.getLevel(), helper.spawn(net.minecraft.world.entity.EntityType.HUSK, 1, 2, 1), 38, false);
      helper.assertFalse(chest.has(net.minecraft.core.component.DataComponents.TRIM), "an old trim must come off");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void fullSoulArmorStopsWitherAndDarkness(GameTestHelper helper) {
      LivingEntity husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 1, 4));
      husk.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Registration.SOUL_HELMET.get()));
      husk.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Registration.SOUL_CHESTPLATE.get()));
      husk.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Registration.SOUL_LEGGINGS.get()));
      helper.assertTrue(husk.addEffect(new MobEffectInstance(MobEffects.WITHER, 100)), "three pieces are not enough");
      husk.removeAllEffects();
      husk.setItemSlot(EquipmentSlot.FEET, new ItemStack(Registration.SOUL_BOOTS.get()));
      helper.assertFalse(husk.addEffect(new MobEffectInstance(MobEffects.WITHER, 100)), "the full set should stop Wither");
      helper.assertFalse(husk.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100)), "the full set should stop Darkness");
      helper.assertTrue(husk.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100)), "other effects should still work");
      helper.succeed();
   }

   // ---------------------------------------------------------------- Farm stats

   @GameTest(template = "empty")
   public static void farmStatsAddUp(GameTestHelper helper) {
      FarmStats stats = new FarmStats();
      ResourceLocation zombie = ResourceLocation.withDefaultNamespace("zombie");
      ResourceLocation cow = ResourceLocation.withDefaultNamespace("cow");
      long start = 5_000_000L;

      for (int minute = 0; minute < 90; minute++) {
         for (int i = 0; i < 10; i++) {
            stats.kill(minute % 3 == 0 ? cow : zombie, start + minute * 1200L);
         }
      }

      long now = start + 89 * 1200L;
      helper.assertTrue(stats.total(FarmStats.Kind.KILLS) == 900, "900 kills in total");
      helper.assertTrue(stats.perHour(FarmStats.Kind.KILLS, now) == 600, "600 kills in the last hour, got " + stats.perHour(FarmStats.Kind.KILLS, now));
      helper.assertTrue(stats.topMobs().keySet().iterator().next().equals(zombie), "zombies should be on top");
      FarmStats copy = new FarmStats();
      copy.load(stats.save());
      helper.assertTrue(copy.save().equals(stats.save()), "stats should survive saving");
      helper.assertTrue(stats.perHour(FarmStats.Kind.KILLS, now + 30 * 1200L) == 300, "half an hour of nothing should halve the rate");
      helper.assertTrue(stats.perHour(FarmStats.Kind.KILLS, now + 500 * 1200L) == 0, "an idle farm makes nothing per hour");
      stats.clear();
      stats.add(FarmStats.Kind.XP, 50, start);
      helper.assertTrue(stats.perHour(FarmStats.Kind.XP, start) == 3000, "a new farm's first minute should be scaled up");
      helper.succeed();
   }

   // ---------------------------------------------------------------- Guide book

   /** Every language has the same pages, and every recipe and picture they show exists. */
   @GameTest(template = "empty")
   public static void guidePagesPointAtRealThings(GameTestHelper helper) throws Exception {
      int expected = -1;

      for (String lang : new String[]{"en_us", "es_es", "pt_br", "de_de", "fr_fr"}) {
         int pages = 0;

         try (var in = GrimSoul.class.getResourceAsStream("/assets/grimsoul/guide/" + lang + ".json")) {
            var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();

            for (var category : root.getAsJsonArray("categories")) {
               for (var entry : category.getAsJsonObject().getAsJsonArray("entries")) {
                  for (var page : entry.getAsJsonObject().getAsJsonArray("pages")) {
                     pages++;
                     if (page.isJsonObject() && page.getAsJsonObject().has("recipe")) {
                        String id = page.getAsJsonObject().get("recipe").getAsString();
                        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(ResourceLocation.parse(id)).isPresent(), lang + ": no recipe " + id);
                     }

                     if (page.isJsonObject() && page.getAsJsonObject().has("image")) {
                        ResourceLocation id = ResourceLocation.parse(page.getAsJsonObject().get("image").getAsString());
                        helper.assertTrue(GrimSoul.class.getResource("/assets/" + id.getNamespace() + "/" + id.getPath()) != null, lang + ": no picture " + id);
                     }
                  }
               }
            }
         }

         helper.assertTrue(expected == -1 || pages == expected, lang + " has " + pages + " pages, English has " + expected);
         expected = pages;
      }

      helper.succeed();
   }
}
