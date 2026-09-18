package ru.skybuilder1717.doubleender.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import ru.skybuilder1717.doubleender.misc.DoubleEnderChestBlockEntity;
import java.util.Map;

public class DoubleEnderChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<@NonNull T, DoubleEnderChestRenderState> {
    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public static final SpriteId ENDER_SINGLE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("minecraft", "entity/chest/ender"));
    public static final SpriteId ENDER_LEFT = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("double-ender-chest", "entity/chest/ender_left"));
    public static final SpriteId ENDER_RIGHT = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("double-ender-chest", "entity/chest/ender_right"));

    public DoubleEnderChestRenderer(final Context context) {
        this.sprites = context.sprites();
        this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
    }

    @Override
    public void submit(DoubleEnderChestRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(DoubleEnderChestRenderer.modelTransformation(state.facing));

        float open = state.open;
        open = 1.0F - open;
        open = 1.0F - open * open * open;

        SpriteId spriteId = switch (state.type) {
            case SINGLE -> ENDER_SINGLE;
            case LEFT -> ENDER_LEFT;
            case RIGHT -> ENDER_RIGHT;
        };

        ChestModel model = this.models.select(state.type);
        submitNodeCollector.submitModel(
                model, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0
        );

        if (state.breakProgress != null)
            submitNodeCollector.order(1).submitCrumblingOverlay(model, open, poseStack, spriteId.renderType(model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);

        poseStack.popPose();
    }

    @Override
    public DoubleEnderChestRenderState createRenderState() {
        return new DoubleEnderChestRenderState();
    }

    @Override
    public void extractRenderState(
            final T blockEntity,
            final DoubleEnderChestRenderState state,
            final float partialTicks,
            final Vec3 cameraPosition,
            final @Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(
                blockEntity,
                state,
                partialTicks,
                cameraPosition,
                breakProgress
        );

        boolean hasLevel = blockEntity.getLevel() != null;

        BlockState blockState = hasLevel
                ? blockEntity.getBlockState()
                : Blocks.ENDER_CHEST.defaultBlockState();

        state.type = blockState.hasProperty(ChestBlock.TYPE)
                ? blockState.getValue(ChestBlock.TYPE)
                : ChestType.SINGLE;

        state.facing = blockState.hasProperty(ChestBlock.FACING)
                ? blockState.getValue(ChestBlock.FACING)
                : Direction.SOUTH;

        DoubleBlockCombiner.NeighborCombineResult<? extends BlockEntity> combineResult;

        if (hasLevel && blockState.getBlock() instanceof EnderChestBlock enderChestBlock) {
            combineResult = enderChestBlock.combine(
                    blockState,
                    blockEntity.getLevel(),
                    blockEntity.getBlockPos(),
                    true
            );
        } else {
            combineResult = DoubleBlockCombiner.Combiner::acceptNone;
        }

        state.open = combineResult.apply(
                new DoubleBlockCombiner.Combiner<BlockEntity, Float>() {

                    @Override
                    public Float acceptDouble(BlockEntity first, BlockEntity second) {
                        DoubleEnderChestBlockEntity a = (DoubleEnderChestBlockEntity) first;
                        DoubleEnderChestBlockEntity b = (DoubleEnderChestBlockEntity) second;

                        return Math.max(
                                a.getOpenNess(partialTicks),
                                b.getOpenNess(partialTicks)
                        );
                    }

                    @Override
                    public Float acceptSingle(BlockEntity single) {
                        return ((DoubleEnderChestBlockEntity) single)
                                .getOpenNess(partialTicks);
                    }

                    @Override
                    public Float acceptNone() {
                        return 0.0F;
                    }
                }
        );

        state.lightCoords = combineResult.apply(
                new DoubleBlockCombiner.Combiner<BlockEntity, Integer>() {

                    @Override
                    public Integer acceptDouble(BlockEntity first, BlockEntity second) {

                        int blockA = first.getLevel().getBrightness(
                                LightLayer.BLOCK,
                                first.getBlockPos()
                        );

                        int skyA = first.getLevel().getBrightness(
                                LightLayer.SKY,
                                first.getBlockPos()
                        );

                        int blockB = second.getLevel().getBrightness(
                                LightLayer.BLOCK,
                                second.getBlockPos()
                        );

                        int skyB = second.getLevel().getBrightness(
                                LightLayer.SKY,
                                second.getBlockPos()
                        );

                        int maxBlock = Math.max(blockA, blockB);
                        int maxSky = Math.max(skyA, skyB);

                        return (maxSky << 20) | (maxBlock << 4);
                    }

                    @Override
                    public Integer acceptSingle(BlockEntity single) {

                        int block = single.getLevel().getBrightness(
                                LightLayer.BLOCK,
                                single.getBlockPos()
                        );

                        int sky = single.getLevel().getBrightness(
                                LightLayer.SKY,
                                single.getBlockPos()
                        );

                        return (sky << 20) | (block << 4);
                    }

                    @Override
                    public Integer acceptNone() {
                        return state.lightCoords;
                    }
                }
        );
    }

    private static final Map<Direction, Transformation> TRANSFORMATIONS = Util.makeEnumMap(Direction.class, DoubleEnderChestRenderer::createModelTransformation);

    public static Transformation modelTransformation(final Direction facing) {
        return TRANSFORMATIONS.get(facing);
    }

    private static Transformation createModelTransformation(final Direction facing) {
        return new Transformation(new Matrix4f().rotationAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.5F, 0.0F, 0.5F));
    }
}