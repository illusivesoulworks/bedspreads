package com.illusivesoulworks.bedspreads.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import com.illusivesoulworks.bedspreads.common.*;

public class BedspreadsServerTest {
  @GameTest
  public void stackedInputsConserveItems(GameTestHelper helper) {
    var level = helper.getLevel();
    var bed = new ItemStack(Items.BED.pick(DyeColor.RED));
    bed.setCount(Math.min(2, bed.getMaxStackSize()));
    var banner = new ItemStack(Items.BANNER.pick(DyeColor.BLUE), 2);
    int bedsBefore = bed.getCount();
    int bannersBefore = banner.getCount();
    var input = CraftingInput.of(2, 1, List.of(bed, banner));
    var add = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value();
    var decorated = add.assemble(input);
    // ResultSlot consumes one item from each occupied input slot.
    bed.shrink(1);
    banner.shrink(1);
    var splitInput = CraftingInput.of(1, 1, List.of(decorated));
    var split = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, splitInput, level).orElseThrow().value();
    if (banner.getCount() + split.assemble(splitInput).getCount() != bannersBefore)
      throw new AssertionError("Crafting and splitting must conserve stacked banners");
    if (bed.getCount() + split.getRemainingItems(splitInput).getFirst().getCount() != bedsBefore)
      throw new AssertionError("Crafting and splitting must conserve beds");
    helper.succeed();
  }

  @GameTest
  public void recipes(GameTestHelper helper) {
    var level = helper.getLevel();
    for (var color : DyeColor.values()) {
      var bed = new ItemStack(Items.BED.pick(color));
      var banner = new ItemStack(Items.BANNER.pick(color));
      var input = CraftingInput.of(2, 1, List.of(bed, banner));
      var recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value();
      var decorated = recipe.assemble(input);
      if (!decorated.is(BedspreadsRegistry.DECORATED_BED_ITEM.get())) throw new AssertionError("No decorated bed for " + color);
      var splitInput = CraftingInput.of(1, 1, List.of(decorated));
      var split = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, splitInput, level).orElseThrow().value();
      if (!ItemStack.matches(split.assemble(splitInput), banner)) throw new AssertionError("Wrong banner for " + color);
      if (!ItemStack.matches(split.getRemainingItems(splitInput).getFirst(), bed)) throw new AssertionError("Wrong bed for " + color);
    }
    var invalid = CraftingInput.of(2, 1, List.of(new ItemStack(Items.STONE), new ItemStack(Items.BANNER.pick(DyeColor.WHITE))));
    if (level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, invalid, level).isPresent()) throw new AssertionError("Accepted non-bed input");
    helper.succeed();
  }
}
