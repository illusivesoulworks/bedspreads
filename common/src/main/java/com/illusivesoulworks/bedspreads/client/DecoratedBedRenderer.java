package com.illusivesoulworks.bedspreads.client;

import com.illusivesoulworks.bedspreads.common.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.*;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

public class DecoratedBedRenderer implements BlockEntityRenderer<DecoratedBedBlockEntity, DecoratedBedRenderer.State> {
  private final Model.Simple head = model(false);
  private final Model.Simple foot = model(true);
  private final SpriteGetter sprites;

  public DecoratedBedRenderer(BlockEntityRendererProvider.Context context) { this(context.sprites()); }
  public DecoratedBedRenderer(SpriteGetter sprites) { this.sprites = sprites; }

  // Preserve the original 64 by 64 bed UV layout used by the bundled banner textures.
  private static Model.Simple model(boolean feet) {
    MeshDefinition mesh = new MeshDefinition();
    var root = mesh.getRoot();
    root.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, feet ? 22 : 0)
        .addBox(0, 0, 0, 16, 16, 6), net.minecraft.client.model.geom.PartPose.ZERO);
    float quarterTurn = (float) Math.PI / 2;
    root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, feet ? 0 : 6)
        .addBox(0, 6, feet ? -16 : 0, 3, 3, 3),
        net.minecraft.client.model.geom.PartPose.rotation(quarterTurn, 0, feet ? 0 : quarterTurn));
    root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(50, feet ? 12 : 18)
        .addBox(-16, 6, feet ? -16 : 0, 3, 3, 3),
        net.minecraft.client.model.geom.PartPose.rotation(quarterTurn, 0, feet ? quarterTurn * 3 : quarterTurn * 2));
    return new Model.Simple(LayerDefinition.create(mesh, 64, 64).bakeRoot(), RenderTypes::entitySolid);
  }

  public static class State extends BlockEntityRenderState {
    BannerPatternLayers patterns = BannerPatternLayers.EMPTY;
    int color;
    Direction direction;
    boolean feet;
  }
  @Override public State createRenderState() { return new State(); }
  @Override public void extractRenderState(DecoratedBedBlockEntity entity, State state, float delta,
      Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
    BlockEntityRenderer.super.extractRenderState(entity, state, delta, camera, breaking);
    state.patterns = entity.getPatternList();
    state.color = color(entity.getBannerColor());
    state.direction = entity.getBlockState().getValue(BedBlock.FACING);
    state.feet = entity.getBlockState().getValue(BedBlock.PART) == BedPart.FOOT;
  }
  @Override public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
    piece(poses, collector, state.feet ? foot : head, state.direction, state.color,
        state.patterns, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
  }
  public void renderInHand(BedspreadsData data, PoseStack poses, SubmitNodeCollector collector, int light, int overlay, int outline) {
    if (data == null) data = BedspreadsData.EMPTY;
    var patterns = data.banner().getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
    int color = color(DecoratedBedItem.getBannerColor(data.banner()));
    piece(poses, collector, head, Direction.SOUTH, color, patterns, light, overlay, outline, null);
    poses.pushPose();
    poses.translate(0, 0, -1);
    piece(poses, collector, foot, Direction.SOUTH, color, patterns, light, overlay, outline, null);
    poses.popPose();
  }
  private static int color(net.minecraft.world.item.DyeColor color) { return net.minecraft.client.renderer.blockentity.BannerRenderer.DYED_PATTERN_COLOR.pick(color); }
  private void layer(PoseStack poses, SubmitNodeCollector collector, Model.Simple model,
      String texture, int color, int order, int light, int overlay, int outline) {
    SpriteId sprite = new SpriteId(Sheets.BANNER_SHEET, Identifier.fromNamespaceAndPath("bedspreads", texture));
    if (sprites.get(sprite).contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation())) return;
    collector.order(order).submitModel(model, Unit.INSTANCE, poses,
        sprite.renderType(RenderTypes::bannerPattern), light, overlay, color, sprites.get(sprite), outline);
  }
  private void piece(PoseStack poses, SubmitNodeCollector collector, Model.Simple model, Direction direction,
      int color, BannerPatternLayers patterns, int light, int overlay, int outline, ModelFeatureRenderer.CrumblingOverlay breaking) {
    poses.pushPose();
    poses.translate(0, 0.5625F, 0);
    poses.rotate(Axis.XP.rotationDegrees(90));
    poses.translate(0.5F, 0.5F, 0.5F);
    poses.rotate(Axis.ZP.rotationDegrees(180 + direction.toYRot()));
    poses.translate(-0.5F, -0.5F, -0.5F);
    layer(poses, collector, model, "entity/banner/minecraft/base", color, 0, light, overlay, outline);
    if (patterns != null) for (int i = 0; i < Math.min(16, patterns.layers().size()); i++) {
      var pattern = patterns.layers().get(i);
      String path = pattern.pattern().unwrapKey().map(key -> {
        Identifier id = key.identifier();
        return id.getNamespace() + "/" + id.getPath();
      }).orElse("minecraft/base");
      layer(poses, collector, model, "entity/" + path,
          color(pattern.color()), i + 1, light, overlay, outline);
    }
    layer(poses, collector, model, "entity/bed_base", -1, 17, light, overlay, outline);
    if (breaking != null) {
      collector.order(18).submitCrumblingOverlay(model, Unit.INSTANCE, poses,
          RenderTypes.entitySolid(Sheets.BANNER_SHEET), light, overlay, -1, breaking);
    }
    poses.popPose();
  }
}
