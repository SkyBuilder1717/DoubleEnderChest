package ru.skybuilder1717.doubleender.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import ru.skybuilder1717.doubleender.DoubleEnderChest;

public class DoubleEnderChestClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(DoubleEnderChest.DOUBLE_ENDER_CHEST, DoubleEnderChestRenderer::new);
	}
}