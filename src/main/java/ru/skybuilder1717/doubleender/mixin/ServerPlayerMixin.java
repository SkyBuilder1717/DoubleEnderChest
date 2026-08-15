package ru.skybuilder1717.doubleender.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skybuilder1717.doubleender.misc.PlayerAccessMixin;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends PlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void restoreFrom(final ServerPlayer oldPlayer, final boolean restoreAll, final CallbackInfo ci) {
        this.extendedEnderChestInventory = ((PlayerAccessMixin) oldPlayer).double_ender_chest$getExtendedEnderChestInventory();
    }
}
