package com.illusivesoulworks.bedspreads.client;

import com.illusivesoulworks.bedspreads.common.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.joml.Vector3f;

public class DecoratedBedSpecialRenderer implements SpecialModelRenderer<BedspreadsData> {
  private final DecoratedBedRenderer renderer;
  public DecoratedBedSpecialRenderer(DecoratedBedRenderer renderer) { this.renderer = renderer; }
  @Override public void submit(BedspreadsData data, PoseStack poses, SubmitNodeCollector collector,
      int light, int overlay, boolean foil, int outline) {
    renderer.renderInHand(data, poses, collector, light, overlay, outline);
  }
  @Override public BedspreadsData extractArgument(ItemStack stack) {
    return stack.getOrDefault(BedspreadsRegistry.BEDSPREADS_DATA.get(), BedspreadsData.EMPTY);
  }
  @Override public void getExtents(Consumer<Vector3fc> output) {
    output.accept(new Vector3f(0, 0, -1));
    output.accept(new Vector3f(1, 0.5625F, 1));
  }
  public record Unbaked() implements SpecialModelRenderer.Unbaked<BedspreadsData> {
    public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());
    @Override public MapCodec<Unbaked> type() { return MAP_CODEC; }
    @Override public SpecialModelRenderer<BedspreadsData> bake(SpecialModelRenderer.BakingContext context) {
      return new DecoratedBedSpecialRenderer(new DecoratedBedRenderer(context.sprites()));
    }
  }
}
