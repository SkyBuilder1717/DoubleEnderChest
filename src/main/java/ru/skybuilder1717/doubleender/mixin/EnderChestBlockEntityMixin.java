package ru.skybuilder1717.doubleender.mixin;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.skybuilder1717.doubleender.DoubleEnderChest;

@Mixin(EnderChestBlockEntity.class)
public class EnderChestBlockEntityMixin { // extends BlockEntity
    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"
            ),
            index = 0
    )
    private static BlockEntityType<?> replaceType(BlockEntityType<?> original) {
        if (ru.skybuilder1717.doubleender.Config.enableDouble) {
            return DoubleEnderChest.DOUBLE_ENDER_CHEST;
        }
        return original;
    }
}
