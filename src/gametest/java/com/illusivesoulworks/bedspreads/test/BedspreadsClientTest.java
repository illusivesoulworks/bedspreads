package com.illusivesoulworks.bedspreads.test;

import com.illusivesoulworks.bedspreads.common.*;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;

public class BedspreadsClientTest implements FabricClientGameTest {
  private static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }
  @Override public void runTest(ClientGameTestContext context) {
    try (var sp = context.worldBuilder().create()) {
      ItemStack decorated = sp.getServer().computeOnServer(server -> {
        var level = server.overworld();
        var banner = new ItemStack(Items.BANNER.pick(DyeColor.BLUE));
        var patterns = new BannerPatternLayers.Builder().add(
            level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.CROSS), DyeColor.YELLOW).build();
        banner.set(DataComponents.BANNER_PATTERNS, patterns);
        var input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.BED.pick(DyeColor.RED)), banner));
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow(
            () -> new AssertionError("Real recipe manager did not match bed and banner"));
        var result = recipe.value().assemble(input);
        check(result.is(BedspreadsRegistry.DECORATED_BED_ITEM.get()), "Wrong decorated item");
        var pos = new BlockPos(0, 100, 0);
        for (int x=-5; x<=5; x++) for(int z=-5; z<=5; z++) level.setBlockAndUpdate(new BlockPos(x,99,z), Blocks.STONE.defaultBlockState());
        var state = BedspreadsRegistry.DECORATED_BED_BLOCK.get().defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        level.setBlock(pos, state, 3);
        state.getBlock().setPlacedBy(level, pos, state, null, result);
        for (var part : List.of(pos, pos.north())) {
          check(level.getBlockEntity(part) instanceof DecoratedBedBlockEntity, "Missing block entity");
          var entity = (DecoratedBedBlockEntity) level.getBlockEntity(part);
          check(entity.getBannerColor() == DyeColor.BLUE, "Base colour lost");
          check(entity.getPatternList().equals(patterns), "Pattern layers lost");
        }
        var headState = level.getBlockState(pos.north());
        check(net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(headState).map(poi -> poi.equals(
            net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME)).orElse(false), "Decorated bed is not a home POI");
        check(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME.value().is(headState), "Home POI rejects decorated bed");
        var originalEntity = (DecoratedBedBlockEntity) level.getBlockEntity(pos);
        var saved = originalEntity.saveWithFullMetadata(level.registryAccess());
        var loaded = (DecoratedBedBlockEntity) BlockEntity.loadStatic(pos, state, saved, level.registryAccess());
        check(loaded != null && loaded.getPatternList().equals(patterns) && loaded.getBannerColor() == DyeColor.BLUE,
            "Saved bed lost banner data");
        var player = server.getPlayerList().getPlayers().getFirst();
        check(player.gameMode.destroyBlock(pos), "Player failed to break decorated bed");
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3));
        check(drops.size() == 1, "Expected exactly one bed drop");
        var drop = drops.getFirst().getItem();
        check(ItemStack.isSameItemSameComponents(drop, result), "Drop lost bed or banner data");
        var splitInput = CraftingInput.of(1, 1, List.of(drop));
        var split = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, splitInput, level).orElseThrow().value();
        check(ItemStack.isSameItemSameComponents(split.assemble(splitInput), banner), "Split lost banner data");
        check(split.getRemainingItems(splitInput).getFirst().is(Items.BED.pick(DyeColor.RED)), "Split lost original red bed");
        drops.forEach(ItemEntity::discard);
        level.setBlock(pos, state, 3);
        state.getBlock().setPlacedBy(level, pos, state, null, result);
        player.teleportTo(2.5,100,3);
        player.setYRot(145); player.setXRot(30);
        player.getInventory().setItem(0, result.copy());
        System.out.println("BEDSPREADS: crafting, placement, colour, layers, persistence, POI, drop and split assertions passed");
        return result;
      });
      context.waitTicks(50);
      context.runOnClient(client -> { client.player.setYRot(145); client.player.setXRot(30); });
      var screenshot = context.takeScreenshot("decorated-bed-world");
      // Restrict the visual check to the world bed, away from the held item and hotbar.
      try {
        var image = javax.imageio.ImageIO.read(screenshot.toFile());
        int blue = 0, yellow = 0;
        for (int y = image.getHeight() / 4; y < image.getHeight() / 2; y++) {
          for (int x = image.getWidth() * 3 / 8; x < image.getWidth() * 5 / 8; x++) {
            int rgb = image.getRGB(x, y);
            int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
            if (b > 40 && b > r * 1.8 && b > g * 1.3) blue++;
            if (r > 90 && g > 70 && b < g * 0.6) yellow++;
          }
        }
        check(blue > 50 && yellow > 30, "Placed bed does not render its blue base and yellow cross");
        System.out.println("BEDSPREADS: visual check passed, blue pixels=" + blue + ", yellow pixels=" + yellow);
      } catch (java.io.IOException exception) {
        throw new AssertionError("Cannot read bed screenshot", exception);
      }
      context.runOnClient(client -> client.setScreenAndShow(new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player)));
      context.waitTicks(5);
      context.takeScreenshot("decorated-bed-inventory");
    }
  }
}
