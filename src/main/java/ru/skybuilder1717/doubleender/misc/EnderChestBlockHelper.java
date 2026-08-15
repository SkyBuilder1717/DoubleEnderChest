package ru.skybuilder1717.doubleender.misc;

import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jspecify.annotations.NonNull;

public class EnderChestBlockHelper {
    public static @NonNull ChestType getChestType(EnderChestBlock block, BlockState state) {
        try {
            var properties = state.getProperties();
            for (var prop : properties) {
                if (prop.getName().equals("type") && prop instanceof net.minecraft.world.level.block.state.properties.EnumProperty) {
                    Object value = state.getValue(prop);
                    if (value instanceof ChestType) {
                        return (ChestType) value;
                    }
                }
            }
        } catch (Exception _) {}
        return ChestType.SINGLE;
    }

    @Deprecated
    public static boolean isDoubleChest(EnderChestBlock block, BlockState state) {
        ChestType type = getChestType(block, state);
        return type != ChestType.SINGLE;
    }
}

