package ru.skybuilder1717.doubleender.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import ru.skybuilder1717.doubleender.DoubleEnderChest;

public class DoubleEnderChestClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, DoubleEnderChest.DOUBLE_ENDER_CHEST, DoubleEnderChestRenderer::new);
	}
}