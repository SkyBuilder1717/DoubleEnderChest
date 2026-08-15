package ru.skybuilder1717.doubleender.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.ChestType;

public class DoubleEnderChestRenderState extends BlockEntityRenderState {
    public ChestType type = ChestType.SINGLE;
    public Direction facing = Direction.NORTH;
    public float open;
    public int lightCoords;
}