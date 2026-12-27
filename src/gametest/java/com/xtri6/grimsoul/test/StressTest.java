package com.xtri6.grimsoul.test;

import com.xtri6.grimsoul.GrimSoul;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.UpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Prints what fully upgraded machines cost the server, in microseconds per tick. A server tick has 50,000 to spend.
 * The limits are loose on purpose: they catch a machine that suddenly gets many times slower, not small changes.
 */
@GameTestHolder(GrimSoul.MODID)
@PrefixGameTestTemplate(false)
public class StressTest {
   private static final int WARMUP = 4000;
   private static final int TICKS = 6000;
   private static final BlockPos POS = new BlockPos(4, 1, 4);

   private interface Ticker {
      void tick(BlockPos pos, BlockState state);
   }

   private static double measure(GameTestHelper helper, String name, Runnable before, Ticker ticker) {
      BlockPos pos = helper.absolutePos(POS);
      long spent = 0;

      for (int i = 0; i < WARMUP + TICKS; i++) {
         before.run();
         BlockState state = helper.getLevel().getBlockState(pos);
         long start = System.nanoTime();
         ticker.tick(pos, state);
         if (i >= WARMUP) {
            spent += System.nanoTime() - start;
         }
      }

      double micros = spent / 1000.0 / TICKS;
      GrimSoul.LOGGER.info("STRESS {}: {} us per tick, {} machines fit in 5 ms", name, String.format("%.2f", micros), Math.round(5000 / micros));
      return micros;
   }

   private static void check(GameTestHelper helper, double micros, double limit) {
      helper.assertTrue(micros < limit, "too slow: " + micros + " us per tick, the limit is " + limit);
      helper.succeed();
   }

   @SuppressWarnings("unchecked")
   private static <T extends BlockEntity> T be(GameTestHelper helper) {
      return (T)helper.getLevel().getBlockEntity(helper.absolutePos(POS));
   }

   private static ItemStack card(UpgradeType type) {
      return new ItemStack(Registration.CARDS.get(type).get(), type.maxCards());
   }

   @GameTest(template = "empty", batch = "stress1")
   public static void stressReaper(GameTestHelper helper) {
      helper.setBlock(POS, Registration.REAPER_BLOCK.get());
      ReaperBlockEntity reaper = be(helper);
      for (UpgradeType type : new UpgradeType[]{UpgradeType.SPEED, UpgradeType.DAMAGE, UpgradeType.LOOTING, UpgradeType.PLAYER_KILL, UpgradeType.STORAGE}) {
         reaper.getUpgrades().setStackInSlot(reaper.getUpgrades().slotFor(type), card(type));
      }
      reaper.handleButton(ReaperBlockEntity.BTN_POWER, helper.makeMockPlayer(GameType.SURVIVAL));
      int[] kills = {0};
      double micros = measure(helper, "Reaper Block, 10 kills per second", () -> {
         if (kills[0]++ % 2 == 0) {
            Mob mob = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 3));
            mob.setHealth(1.0F);
         }
         if (kills[0] % 400 == 0) {
            for (int i = 0; i < reaper.getStorage().getSlots(); i++) {
               reaper.getStorage().setStackInSlot(i, ItemStack.EMPTY);
            }
         }
      }, (pos, state) -> ReaperBlockEntity.serverTick(helper.getLevel(), pos, state, reaper));
      helper.killAllEntities();
      check(helper, micros, 3000);
   }

   @GameTest(template = "empty", batch = "stress2")
   public static void stressChamber(GameTestHelper helper) {
      helper.setBlock(POS, Registration.SIMULATION_CHAMBER.get());
      SimulationChamberBlockEntity chamber = be(helper);
      ItemStack core = new ItemStack(Registration.DATA_CORE.get());
      core.set(Registration.DATA_CORE_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.WITHER_SKELETON));
      core.set(Registration.DATA_CORE_DATA.get(), DataCoreItem.threshold(4));
      chamber.getCore().setStackInSlot(0, core);
      for (UpgradeType type : new UpgradeType[]{UpgradeType.SPEED, UpgradeType.LOOTING, UpgradeType.EFFICIENCY, UpgradeType.PLAYER_KILL, UpgradeType.PARALLEL}) {
         chamber.getCards().setStackInSlot(chamber.getCards().slotFor(type), card(type));
      }
      double micros = measure(helper, "Virtualization Chamber, full speed, 5 at once", () -> {
         chamber.getEnergyHandler().receiveEnergy(Integer.MAX_VALUE, false);
         for (int i = 0; i < chamber.getOutput().getSlots(); i++) {
            chamber.getOutput().setStackInSlot(i, ItemStack.EMPTY);
         }
      }, (pos, state) -> SimulationChamberBlockEntity.serverTick(helper.getLevel(), pos, state, chamber));
      check(helper, micros, 3000);
   }

   @GameTest(template = "empty", batch = "stress3")
   public static void stressSpawner(GameTestHelper helper) {
      for (int x = 0; x < 9; x++) {
         for (int z = 0; z < 9; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
         }
      }
      helper.setBlock(POS, Registration.ESSENCE_SPAWNER.get());
      EssenceSpawnerBlockEntity spawner = be(helper);
      ItemStack lantern = new ItemStack(Registration.REAPERS_LANTERN.get());
      lantern.set(Registration.CAPTURED_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ZOMBIE));
      spawner.getLantern().setStackInSlot(0, lantern);
      for (UpgradeType type : new UpgradeType[]{UpgradeType.SPEED, UpgradeType.COUNT, UpgradeType.NO_PLAYER_NEEDED, UpgradeType.IGNORE_LIGHT, UpgradeType.NO_AI}) {
         spawner.getCards().setStackInSlot(spawner.getCards().slotFor(type), card(type));
      }
      int[] tick = {0};
      double micros = measure(helper, "Reaper Spawner, full speed, 20 per spawn", () -> {
         spawner.getEnergyHandler().receiveEnergy(Integer.MAX_VALUE, false);
         if (tick[0]++ % 10 == 0) {
            helper.getEntities(EntityType.ZOMBIE).forEach(net.minecraft.world.entity.Entity::discard);
         }
      }, (pos, state) -> EssenceSpawnerBlockEntity.serverTick(helper.getLevel(), pos, state, spawner));
      helper.killAllEntities();
      check(helper, micros, 6000);
   }

   @GameTest(template = "empty", batch = "stress4")
   public static void stressIdleForge(GameTestHelper helper) {
      helper.setBlock(POS, Registration.SOUL_FORGE.get());
      SoulForgeBlockEntity forge = be(helper);
      double micros = measure(helper, "Soul Forge, idle", () -> {
      }, (pos, state) -> SoulForgeBlockEntity.serverTick(helper.getLevel(), pos, state, forge));
      check(helper, micros, 100);
   }
}
