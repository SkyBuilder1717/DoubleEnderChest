package ru.skybuilder1717.doubleender.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class DoubleEnderChestBlockEntity extends EnderChestBlockEntity implements LidBlockEntity {
    public float openness;
    public float oOpenness;
    public int viewers;
    private final ChestLidController chestLidController = new ChestLidController();

    public DoubleEnderChestBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(worldPosition, blockState);
    }

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int prev, int current) {
            DoubleEnderChestBlockEntity.this.signalOpenCount(level, pos, state, prev, current);
        }

        @Override
        public boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu;
        }

        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            DoubleEnderChestBlockEntity.playSound(level, pos, state, SoundEvents.ENDER_CHEST_OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            DoubleEnderChestBlockEntity.playSound(level, pos, state, SoundEvents.ENDER_CHEST_CLOSE);
        }
    };

    public void startOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter
                    .incrementOpeners(
                            containerUser.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), containerUser.getContainerInteractionRange()
                    );
        }
    }

    public void stopOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.decrementOpeners(containerUser.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    protected void signalOpenCount(final Level level, final BlockPos pos, final BlockState blockState, final int previous, final int current) {
        Block block = blockState.getBlock();
        level.blockEvent(pos, block, 1, current);
    }

    public static void lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final DoubleEnderChestBlockEntity entity) {
        entity.chestLidController.tickLid();
    }

    private static void playSound(final Level level, final BlockPos worldPosition, final BlockState blockState, final SoundEvent event) {
        ChestType type = blockState.getValue(ChestBlock.TYPE);
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + 0.5;
        double z = worldPosition.getZ() + 0.5;
        if (type == ChestType.RIGHT) {
            Direction direction = ChestBlock.getConnectedDirection(blockState);
            x += direction.getStepX() * 0.5;
            z += direction.getStepZ() * 0.5;
        }

        level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public boolean triggerEvent(final int b0, final int b1) {
        if (b0 == 1) {
            this.chestLidController.shouldBeOpen(b1 > 0);
            return true;
        } else {
            return super.triggerEvent(b0, b1);
        }
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            DoubleEnderChestBlockEntity blockEntity
    ) {
        blockEntity.chestLidController.tickLid();
    }

    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public float getOpenNess(final float a) {
        return this.chestLidController.getOpenness(a);
    }
}
