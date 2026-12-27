package com.xtri6.grimsoul.blockentity;

import com.xtri6.grimsoul.Config;
import com.xtri6.grimsoul.Registration;
import com.xtri6.grimsoul.item.DataCoreItem;
import com.xtri6.grimsoul.item.SettingsCardItem;
import com.xtri6.grimsoul.item.UpgradeCardItem;
import com.xtri6.grimsoul.item.UpgradeType;
import com.xtri6.grimsoul.recipe.ForgeCraftingRecipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/**
 * One thing the Soul Forge can make. Three kinds are built in (spawn eggs, Boss Cores, soulbound items);
 * everything else comes from data pack recipes.
 *
 * @param count  how many of the work item one craft uses
 * @param steel    how much of the second slot (Soul Steel or the catalyst) one craft uses
 * @param catalyst what goes in the second slot instead of Soul Steel, or null
 * @param essence  how much Soul Essence (mB) one craft uses
 * @param keep     true: the result keeps the work item's enchantments, name and damage
 * @param custom   the result of a data pack recipe, empty for the built-in kinds
 */
public record SoulForgeRecipe(
   Kind kind, int time, int totalEnergy, int count, int steel, @Nullable Ingredient catalyst, int essence, boolean keep, ItemStack custom
) {
   public static SoulForgeRecipe egg() {
      return builtIn(Kind.SPAWN_EGG, Config.FORGE_EGG_TIME.get(), Config.FORGE_EGG_ENERGY.get());
   }

   public static SoulForgeRecipe boss() {
      return builtIn(Kind.BOSS_CORE, Config.FORGE_BOSS_TIME.get(), Config.FORGE_BOSS_ENERGY.get());
   }

   public static SoulForgeRecipe soulbound() {
      return builtIn(Kind.SOULBOUND, Config.FORGE_SOULBOUND_TIME.get(), Config.FORGE_SOULBOUND_ENERGY.get());
   }

   private static SoulForgeRecipe builtIn(Kind kind, int time, int energy) {
      return new SoulForgeRecipe(kind, time, energy, 1, 1, null, 0, false, ItemStack.EMPTY);
   }

   public static SoulForgeRecipe of(ForgeCraftingRecipe recipe) {
      return new SoulForgeRecipe(
         Kind.CUSTOM,
         recipe.time(),
         recipe.energy(),
         recipe.count(),
         recipe.soulSteel(),
         recipe.catalyst().orElse(null),
         recipe.essence(),
         recipe.keep(),
         recipe.result()
      );
   }

   /** Is this what the recipe wants in the second slot? */
   public boolean acceptsSecond(ItemStack stack) {
      return this.catalyst == null ? stack.is(Registration.SOUL_STEEL.get()) : this.catalyst.test(stack);
   }

   /** What to show in the second slot, one craft's worth. Empty if the recipe doesn't use it. */
   public List<ItemStack> secondItems() {
      if (this.steel == 0) {
         return List.of();
      } else {
         return this.catalyst == null
            ? List.of(new ItemStack(Registration.SOUL_STEEL.get(), this.steel))
            : Arrays.stream(this.catalyst.getItems()).map(stack -> stack.copyWithCount(this.steel)).toList();
      }
   }

   /** Does any recipe use this in the second slot? */
   public static boolean fitsSecondSlot(ItemStack stack, RecipeManager recipes) {
      return stack.is(Registration.SOUL_STEEL.get())
         || recipes.getAllRecipesFor(Registration.FORGE_RECIPE_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().catalyst().map(catalyst -> catalyst.test(stack)).orElse(false));
   }

   /** Every recipe, for JEI and EMI. */
   public static List<Example> examples(RecipeManager recipes) {
      List<Example> list = new ArrayList<>();

      for (RecipeHolder<ForgeCraftingRecipe> holder : recipes.getAllRecipesFor(Registration.FORGE_RECIPE_TYPE.get())) {
         ForgeCraftingRecipe recipe = holder.value();
         List<ItemStack> inputs = Arrays.stream(recipe.ingredient().getItems()).map(stack -> stack.copyWithCount(recipe.count())).toList();
         if (!inputs.isEmpty()) {
            list.add(new Example(inputs, recipe.result(), of(recipe)));
         }
      }

      if (Config.FORGE_BOSS_ENABLED.get()) {
         for (EntityType<?> boss : List.<EntityType<?>>of(EntityType.WITHER, EntityType.ENDER_DRAGON)) {
            list.add(new Example(List.of(soulforgedCore(boss)), bossCoreCard(), boss()));
         }
      }

      if (Config.FORGE_SOULBOUND_ENABLED.get()) {
         ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
         list.add(new Example(List.of(sword), soulboundCopy(sword), soulbound()));
      }

      if (Config.FORGE_EGG_ENABLED.get()) {
         for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof SpawnEggItem egg) {
               list.add(new Example(List.of(soulforgedCore(egg.getType(new ItemStack(egg)))), new ItemStack(egg), egg()));
            }
         }
      }

      return list;
   }

   private static ItemStack soulforgedCore(EntityType<?> mob) {
      ItemStack core = new ItemStack(Registration.DATA_CORE.get());
      core.set(Registration.DATA_CORE_MOB.get(), BuiltInRegistries.ENTITY_TYPE.getKey(mob));
      core.set(Registration.DATA_CORE_DATA.get(), DataCoreItem.threshold(4));
      return core;
   }

   private static ItemStack bossCoreCard() {
      return new ItemStack(Registration.CARDS.get(UpgradeType.BOSS_CORE).get());
   }

   private static ItemStack soulboundCopy(ItemStack work) {
      ItemStack copy = work.copyWithCount(1);
      copy.set(Registration.SOULBOUND.get(), Unit.INSTANCE);
      return copy;
   }

   public int perTick() {
      return Math.max(this.totalEnergy > 0 ? 1 : 0, this.totalEnergy / this.time);
   }

   /**
    * The recipe for this work item, or null if there is none. The recipe may need more of the item than is there:
    * check {@link #count()}.
    */
   @Nullable
   public static SoulForgeRecipe find(ItemStack work, ItemStack second, RecipeManager recipes) {
      if (work.isEmpty()) {
         return null;
      }

      SoulForgeRecipe custom = findCustom(work, second, recipes);
      if (custom != null) {
         return custom;
      }

      if (work.getItem() instanceof DataCoreItem) {
         if (DataCoreItem.getTier(work) < DataCoreItem.MAX_TIER) {
            return null;
         }

         EntityType<?> mob = DataCoreItem.getMob(work).orElse(null);
         if (mob == null) {
            return null;
         } else if (DataCoreItem.isBoss(mob)) {
            return Config.FORGE_BOSS_ENABLED.get() ? boss() : null;
         } else {
            return SpawnEggItem.byId(mob) != null && Config.FORGE_EGG_ENABLED.get() ? egg() : null;
         }
      }

      boolean cannotBind = work.getItem() instanceof UpgradeCardItem
         || work.getItem() instanceof SettingsCardItem
         || work.has(Registration.SOULBOUND.get());
      return !cannotBind && Config.FORGE_SOULBOUND_ENABLED.get() ? soulbound() : null;
   }

   /**
    * The biggest data pack recipe the stack can pay for, or the smallest one it can't.
    * Recipes with their own catalyst only count while it is in the second slot, and then come first.
    */
   @Nullable
   private static SoulForgeRecipe findCustom(ItemStack work, ItemStack second, RecipeManager recipes) {
      ForgeCraftingRecipe best = null;

      for (RecipeHolder<ForgeCraftingRecipe> holder : recipes.getAllRecipesFor(Registration.FORGE_RECIPE_TYPE.get())) {
         ForgeCraftingRecipe recipe = holder.value();
         boolean fits = recipe.ingredient().test(work) && (recipe.catalyst().isEmpty() || recipe.catalyst().get().test(second));
         if (fits && (best == null || isBetter(recipe, best, work.getCount()))) {
            best = recipe;
         }
      }

      return best == null ? null : of(best);
   }

   private static boolean isBetter(ForgeCraftingRecipe candidate, ForgeCraftingRecipe current, int available) {
      return candidate.catalyst().isPresent() != current.catalyst().isPresent()
         ? candidate.catalyst().isPresent()
         : betterCount(candidate.count(), current.count(), available);
   }

   static boolean betterCount(int candidate, int current, int available) {
      boolean candidateFits = candidate <= available;
      boolean currentFits = current <= available;
      if (candidateFits != currentFits) {
         return candidateFits;
      } else {
         return candidateFits ? candidate > current : candidate < current;
      }
   }

   public ItemStack result(ItemStack work) {
      return switch (this.kind) {
         case SPAWN_EGG -> new ItemStack(SpawnEggItem.byId(DataCoreItem.getMob(work).orElseThrow()));
         case BOSS_CORE -> bossCoreCard();
         case SOULBOUND -> soulboundCopy(work);
         case CUSTOM -> this.keep ? work.transmuteCopy(this.custom.getItem(), this.custom.getCount()) : this.custom.copy();
      };
   }

   public record Example(List<ItemStack> inputs, ItemStack output, SoulForgeRecipe recipe) {
   }

   public enum Kind {
      SPAWN_EGG,
      BOSS_CORE,
      SOULBOUND,
      CUSTOM
   }
}
