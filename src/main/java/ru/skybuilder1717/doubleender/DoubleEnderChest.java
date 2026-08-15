package ru.skybuilder1717.doubleender;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.skybuilder1717.doubleender.misc.DoubleEnderChestBlockEntity;

public class DoubleEnderChest implements ModInitializer {
	public static final String MOD_ID = "real-double-ender-chest";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final BlockEntityType<DoubleEnderChestBlockEntity> DOUBLE_ENDER_CHEST =
			register("ender_block", DoubleEnderChestBlockEntity::new, Blocks.ENDER_CHEST);

	private static <T extends BlockEntity> BlockEntityType<T> register(
			String name,
			FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
			Block... blocks
	) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
	}

	@Override
	public void onInitialize() {
		Config.load();
		LOGGER.info("Double Ender Chest mixin loaded! Config: enableDouble={}, shareWithVanilla={}, doubleSize={}", Config.enableDouble, Config.shareWithVanilla, Config.doubleSize);
	}
}