package ru.skybuilder1717.doubleender.misc;

import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class PlayerEnderChestExtendedContainer extends SimpleContainer {
    private @Nullable DoubleEnderChestBlockEntity activeChest;

    public PlayerEnderChestExtendedContainer() {
        super(ru.skybuilder1717.doubleender.Config.doubleSize);
    }

    public void setActiveChest(final @Nullable DoubleEnderChestBlockEntity activeChest) {
        this.activeChest = activeChest;
    }

    public boolean isActiveChest(final DoubleEnderChestBlockEntity chest) {
        return this.activeChest == chest;
    }

    @Override
    public boolean stillValid(final Player player) {
        return (this.activeChest == null || this.activeChest.stillValid(player)) && super.stillValid(player);
    }

    public void fromSlots(final ValueInput.TypedInputList<ItemStackWithSlot> list) {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.setItem(i, ItemStack.EMPTY);
        }

        for (ItemStackWithSlot item : list) {
            if (item.isValidInContainer(this.getContainerSize())) {
                this.setItem(item.slot(), item.stack());
            }
        }
    }

    public void storeAsSlots(final ValueOutput.TypedOutputList<ItemStackWithSlot> output) {
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack itemStack = this.getItem(i);
            if (!itemStack.isEmpty()) {
                output.add(new ItemStackWithSlot(i, itemStack));
            }
        }
    }

    public void startOpen(final ContainerUser containerUser) {
        if (this.activeChest != null) {
            this.activeChest.startOpen(containerUser);
        }

        super.startOpen(containerUser);
    }

    public void stopOpen(final ContainerUser containerUser) {
        if (this.activeChest != null) {
            this.activeChest.stopOpen(containerUser);
        }

        super.stopOpen(containerUser);
        this.activeChest = null;
    }
}
