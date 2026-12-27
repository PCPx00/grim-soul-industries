package com.xtri6.grimsoul.compat;

import com.mojang.logging.LogUtils;
import com.xtri6.grimsoul.Config;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class ApothCompat {
   private static final double PLAYER_SEARCH_RANGE = 128.0;
   private static boolean checked;
   @Nullable
   private static Method forPlayerAtPos;
   @Nullable
   private static Method createRandomLootItem;

   private ApothCompat() {
   }

   private static boolean ready() {
      if (!checked) {
         checked = true;
         if (ModList.get().isLoaded("apotheosis")) {
            try {
               Class<?> genContext = Class.forName("dev.shadowsoffire.apotheosis.tiers.GenContext");
               Class<?> rarity = Class.forName("dev.shadowsoffire.apotheosis.loot.LootRarity");
               Class<?> controller = Class.forName("dev.shadowsoffire.apotheosis.loot.LootController");
               forPlayerAtPos = genContext.getMethod("forPlayerAtPos", RandomSource.class, Player.class, BlockPos.class);
               createRandomLootItem = controller.getMethod("createRandomLootItem", genContext, rarity);
               LogUtils.getLogger().info("Grim Soul Industries: Apotheosis found, Player Kill cards can drop affix gear.");
            } catch (LinkageError | ReflectiveOperationException var3) {
               LogUtils.getLogger().warn("Grim Soul Industries: couldn't hook into Apotheosis, affix gear drops are off.", var3);
               forPlayerAtPos = null;
               createRandomLootItem = null;
            }
         }
      }

      return createRandomLootItem != null;
   }

   public static ItemStack rollPlayerKillGear(ServerLevel level, LivingEntity victim, BlockPos machine, Player killer) {
      double chance = (Double)Config.APOTH_GEAR_CHANCE.get();
      if (!(chance <= 0.0) && victim instanceof Enemy && ready()) {
         RandomSource rand = level.random;
         if (rand.nextDouble() >= chance) {
            return ItemStack.EMPTY;
         } else {
            Player player = level.getNearestPlayer(
               (double)machine.getX() + 0.5, (double)machine.getY() + 0.5, (double)machine.getZ() + 0.5, 128.0, p -> !p.isSpectator()
            );
            if (player == null) {
               player = killer;
            }

            try {
               Object ctx = forPlayerAtPos.invoke(null, rand, player, machine);
               return createRandomLootItem.invoke(null, ctx, null) instanceof ItemStack item ? item : ItemStack.EMPTY;
            } catch (RuntimeException | ReflectiveOperationException var11) {
               LogUtils.getLogger().warn("Grim Soul Industries: failed to roll Apotheosis gear, turning the drop off.", var11);
               createRandomLootItem = null;
               return ItemStack.EMPTY;
            }
         }
      } else {
         return ItemStack.EMPTY;
      }
   }
}
