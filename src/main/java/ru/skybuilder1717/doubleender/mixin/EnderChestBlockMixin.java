package ru.skybuilder1717.doubleender.mixin;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skybuilder1717.doubleender.DoubleEnderChest;
import ru.skybuilder1717.doubleender.misc.DoubleEnderChestBlockEntity;
import ru.skybuilder1717.doubleender.misc.PlayerAccessMixin;
import ru.skybuilder1717.doubleender.misc.PlayerEnderChestExtendedContainer;
import java.util.Map;
import static net.minecraft.world.level.block.EnderChestBlock.WATERLOGGED;
import static net.minecraft.world.level.block.EnderChestBlock.FACING;

@Mixin(EnderChestBlock.class)
public abstract class EnderChestBlockMixin extends BaseEntityBlock implements SimpleWaterloggedBlock {
    @Shadow @Final private static Component CONTAINER_TITLE;

    @Unique private static final EnumProperty<ChestType> TYPE = BlockStateProperties.CHEST_TYPE;
    @Unique private static final Map<Direction, VoxelShape> HALF_SHAPES = Shapes.rotateHorizontal(Block.boxZ(14.0, 0.0, 14.0, 0.0, 15.0));

    protected EnderChestBlockMixin(Properties properties) {
        super(properties);
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - return custom block entity that can handle both single and double chest logic
     */
    @Overwrite
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new DoubleEnderChestBlockEntity(worldPosition, blockState);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void initDefaultChestType(Properties properties, CallbackInfo ci) {
        this.registerDefaultState(this.defaultBlockState().setValue(TYPE, ChestType.SINGLE));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void injectChestTypeProperty(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(TYPE);
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - adjust shape based on chest type
     */
    @Overwrite
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(TYPE)) {
            case SINGLE -> Block.column(14.0, 0.0, 14.0);
            case LEFT, RIGHT -> HALF_SHAPES.get(ChestBlock.getConnectedDirection(state));
        };
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - determine chest type and facing based on context and neighbors
     */
    @Overwrite
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ChestType chestType = ChestType.SINGLE;
        Direction facing = context.getHorizontalDirection().getOpposite();
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        boolean secondaryUse = context.isSecondaryUseActive();
        Direction clickedFace = context.getClickedFace();

        if (clickedFace.getAxis().isHorizontal() && secondaryUse) {
            Direction partnerFacing = this.candidatePartnerFacing(context.getLevel(), context.getClickedPos(), clickedFace.getOpposite());
            if (partnerFacing != null && partnerFacing.getAxis() != clickedFace.getAxis()) {
                facing = partnerFacing;
                chestType = partnerFacing.getCounterClockWise() == clickedFace.getOpposite() ? ChestType.RIGHT : ChestType.LEFT;
            }
        }

        if (chestType == ChestType.SINGLE && !secondaryUse) {
            chestType = this.getChestType(context.getLevel(), context.getClickedPos(), facing);
        }

        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(TYPE, chestType)
                .setValue(WATERLOGGED, fluidState.is(Fluids.WATER));
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - update chest type based on neighbor changes and maintain waterlogging
     */
    @Overwrite
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (neighbourState.is(this) && directionToNeighbour.getAxis().isHorizontal()) {
            ChestType neighbourType = neighbourState.getValue(TYPE);
            if (state.getValue(TYPE) == ChestType.SINGLE
                    && neighbourType != ChestType.SINGLE
                    && state.getValue(FACING) == neighbourState.getValue(FACING)
                    && ChestBlock.getConnectedDirection(neighbourState) == directionToNeighbour.getOpposite()) {
                return state.setValue(TYPE, neighbourType.getOpposite());
            }
        } else if (ChestBlock.getConnectedDirection(state) == directionToNeighbour) {
            return state.setValue(TYPE, ChestType.SINGLE);
        }

        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - use DoubleBlockCombiner to determine combined chest state and entity
     */
    @Overwrite
    public DoubleBlockCombiner.NeighborCombineResult combine(BlockState state, Level level, BlockPos pos, boolean ignoreBeingBlocked) {
        return DoubleBlockCombiner.combineWithNeigbour(
                DoubleEnderChest.DOUBLE_ENDER_CHEST,
                ChestBlock::getBlockType,
                ChestBlock::getConnectedDirection,
                FACING,
                state,
                level,
                pos,
                (levelAccessor, blockPos) -> false
        );
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - open appropriate container size based on chest type and maintain vanilla behavior for redstone conductor above
     */
    @Overwrite
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, Level level, @NonNull BlockPos pos, Player player, @NonNull BlockHitResult hitResult) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (
                entity instanceof DoubleEnderChestBlockEntity chest
        ) {
            BlockPos above = pos.above();
            if (level.getBlockState(above).isRedstoneConductor(level, above)) {
                return InteractionResult.SUCCESS;
            } else {
                if (level instanceof ServerLevel serverLevel) {
                    ChestType currentType = state.getValue(TYPE);
                    if (currentType == ChestType.SINGLE) {
                        if (ru.skybuilder1717.doubleender.Config.shareWithVanilla) {
                            PlayerEnderChestExtendedContainer containerEx = ((PlayerAccessMixin) player).double_ender_chest$getExtendedEnderChestInventory();
                            containerEx.setActiveChest(chest);
                            ru.skybuilder1717.doubleender.misc.SharedEnderChestView view = new ru.skybuilder1717.doubleender.misc.SharedEnderChestView(containerEx);
                            player.openMenu(new SimpleMenuProvider((containerId, inventory, p) ->
                                    ChestMenu.threeRows(containerId, inventory, view), CONTAINER_TITLE));
                        } else {
                            PlayerEnderChestContainer container = player.getEnderChestInventory();
                            container.setActiveChest(chest);
                            player.openMenu(new SimpleMenuProvider((containerId, inventory, p) ->
                                    ChestMenu.threeRows(containerId, inventory, container), CONTAINER_TITLE));
                        }
                    } else {
                        PlayerEnderChestExtendedContainer containerEx = ((PlayerAccessMixin) player).double_ender_chest$getExtendedEnderChestInventory();
                        containerEx.setActiveChest(chest);
                        player.openMenu(new SimpleMenuProvider((containerId, inventory, p) ->
                                ChestMenu.sixRows(containerId, inventory, containerEx), CONTAINER_TITLE));
                    }

                    player.awardStat(Stats.OPEN_ENDERCHEST);
                    PiglinAi.angerNearbyPiglins(serverLevel, player, true);
                }
                return InteractionResult.SUCCESS;
            }
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    /**
     * @author SkyBuilder1717
     * @reason double chest support - intercept ticker to prevent ClassCastException and handle custom animations
     */
    @Inject(method = "getTicker", at = @At("HEAD"), cancellable = true)
    private <T extends BlockEntity> void onGetTicker(Level level, BlockState block, BlockEntityType<T> type, CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        if (level.isClientSide()) {
            cir.setReturnValue((lvl, pos, blockState, blockEntity) -> {
                if (blockEntity instanceof DoubleEnderChestBlockEntity doubleChest) {
                    DoubleEnderChestBlockEntity.clientTick(lvl, pos, blockState, doubleChest);
                }
            });
        } else {
            cir.setReturnValue(null);
        }
    }

    @Unique
    private static DoubleBlockCombiner.Combiner<DoubleEnderChestBlockEntity, Float2FloatFunction> opennessCombiner(final LidBlockEntity entity) {
        return new DoubleBlockCombiner.Combiner<>() {
            public Float2FloatFunction acceptDouble(final DoubleEnderChestBlockEntity first, final DoubleEnderChestBlockEntity second) {
                return partialTickTime -> Math.max(first.getOpenNess(partialTickTime), second.getOpenNess(partialTickTime));
            }

            public Float2FloatFunction acceptSingle(final DoubleEnderChestBlockEntity single) {
                return single::getOpenNess;
            }

            public Float2FloatFunction acceptNone() {
                return entity::getOpenNess;
            }
        };
    }

    @Unique
    private ChestType getChestType(Level level, BlockPos pos, Direction facingDirection) {
        if (facingDirection == this.candidatePartnerFacing(level, pos, facingDirection.getClockWise())) {
            return ChestType.LEFT;
        } else {
            return facingDirection == this.candidatePartnerFacing(level, pos, facingDirection.getCounterClockWise()) ? ChestType.RIGHT : ChestType.SINGLE;
        }
    }

    @Unique
    private @Nullable Direction candidatePartnerFacing(Level level, BlockPos pos, Direction neighbourDirection) {
        BlockState state = level.getBlockState(pos.relative(neighbourDirection));
        return state.is(this) && state.getValue(TYPE) == ChestType.SINGLE ? state.getValue(FACING) : null;
    }
}