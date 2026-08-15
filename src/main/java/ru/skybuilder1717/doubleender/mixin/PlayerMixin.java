package ru.skybuilder1717.doubleender.mixin;

import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skybuilder1717.doubleender.misc.PlayerAccessMixin;
import ru.skybuilder1717.doubleender.misc.PlayerEnderChestExtendedContainer;

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerAccessMixin {
    @Unique
    protected PlayerEnderChestExtendedContainer extendedEnderChestInventory;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void initExtendedEnderChest(CallbackInfo ci) {
        this.extendedEnderChestInventory = new PlayerEnderChestExtendedContainer();
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readExtendedEnderChestData(final ValueInput input, CallbackInfo ci) {
        if (this.extendedEnderChestInventory != null) {
            this.extendedEnderChestInventory.fromSlots(input.listOrEmpty("DoubleEnderItems", ItemStackWithSlot.CODEC));
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeExtendedEnderChestData(final ValueOutput output, CallbackInfo ci) {
        if (this.extendedEnderChestInventory != null) {
            this.extendedEnderChestInventory.storeAsSlots(output.list("DoubleEnderItems", ItemStackWithSlot.CODEC));
        }
    }

    @Unique
    @Override
    public PlayerEnderChestExtendedContainer double_ender_chest$getExtendedEnderChestInventory() {
        if (this.extendedEnderChestInventory == null) {
            this.extendedEnderChestInventory = new PlayerEnderChestExtendedContainer();
        }
        return this.extendedEnderChestInventory;
    }
}
