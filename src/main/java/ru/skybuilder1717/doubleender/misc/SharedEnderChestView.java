package ru.skybuilder1717.doubleender.misc;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class SharedEnderChestView extends SimpleContainer {
    private final PlayerEnderChestExtendedContainer underlying;

    public SharedEnderChestView(final PlayerEnderChestExtendedContainer underlying) {
        super(27);
        this.underlying = underlying;
    }

    @Override
    public int getContainerSize() {
        return 27;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItem(int index) {
        return underlying.getItem(index);
    }

    @Override
    public net.minecraft.world.item.ItemStack removeItem(int index, int count) {
        return underlying.removeItem(index, count);
    }

    @Override
    public net.minecraft.world.item.ItemStack removeItemNoUpdate(int index) {
        return underlying.removeItemNoUpdate(index);
    }

    @Override
    public void setItem(int index, net.minecraft.world.item.ItemStack stack) {
        underlying.setItem(index, stack);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < getContainerSize(); i++) underlying.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
    }

    @Override
    public void startOpen(net.minecraft.world.entity.ContainerUser user) {
        underlying.startOpen(user);
        super.startOpen(user);
    }

    @Override
    public void stopOpen(net.minecraft.world.entity.ContainerUser user) {
        underlying.stopOpen(user);
        super.stopOpen(user);
    }

    @Override
    public boolean stillValid(final Player player) {
        return underlying.stillValid(player) && super.stillValid(player);
    }
}

