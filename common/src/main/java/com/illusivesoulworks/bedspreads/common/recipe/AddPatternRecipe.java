/*
 * Copyright (C) 2018-2022 Illusive Soulworks
 *
 * Bedspreads is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Bedspreads is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Bedspreads.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.bedspreads.common.recipe;

import com.illusivesoulworks.bedspreads.common.BedspreadsData;
import com.illusivesoulworks.bedspreads.common.BedspreadsRegistry;
import javax.annotation.Nonnull;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class AddPatternRecipe extends CustomRecipe {

  public static final RecipeSerializer<AddPatternRecipe> CRAFTING_ADD_PATTERN =
      new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(new AddPatternRecipe()), net.minecraft.network.codec.StreamCodec.unit(new AddPatternRecipe()));

  public AddPatternRecipe() {
  }

  @Override
  public boolean matches(@Nonnull CraftingInput inv, @Nonnull Level level) {
    ItemStack itemstack = ItemStack.EMPTY;
    ItemStack itemstack1 = ItemStack.EMPTY;

    for (int i = 0; i < inv.size(); ++i) {
      ItemStack stack = inv.getItem(i);

      if (!stack.isEmpty()) {

        if (stack.getItem() instanceof BannerItem) {

          if (!itemstack.isEmpty()) {
            return false;
          }

          itemstack = stack;
        } else if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof BedBlock && !(stack.getItem() instanceof com.illusivesoulworks.bedspreads.common.DecoratedBedItem)) {

          if (!itemstack1.isEmpty()) {
            return false;
          }

          itemstack1 = stack;
        } else {
          return false;
        }
      }
    }
    return !itemstack.isEmpty() && !itemstack1.isEmpty();
  }

  @Nonnull
  @Override
  public ItemStack assemble(@Nonnull CraftingInput inv) {
    ItemStack itemstack = ItemStack.EMPTY;
    ItemStack itemstack1 = ItemStack.EMPTY;

    for (int i = 0; i < inv.size(); ++i) {
      ItemStack stack = inv.getItem(i);

      if (!stack.isEmpty()) {

        if (stack.getItem() instanceof BannerItem) {
          itemstack = stack.copyWithCount(1);
        } else if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof BedBlock && !(stack.getItem() instanceof com.illusivesoulworks.bedspreads.common.DecoratedBedItem)) {
          itemstack1 = stack.copyWithCount(1);
        }
      }
    }

    if (itemstack1.isEmpty()) {
      return ItemStack.EMPTY;
    } else {
      ItemStack stack = new ItemStack(BedspreadsRegistry.DECORATED_BED_ITEM.get());
      stack.set(BedspreadsRegistry.BEDSPREADS_DATA.get(),
                new BedspreadsData(itemstack1.copy(), itemstack.copyWithCount(1)));
      return stack;
    }
  }

  @Nonnull
  @Override
  public RecipeSerializer<? extends CustomRecipe> getSerializer() {
    return CRAFTING_ADD_PATTERN;
  }
}
