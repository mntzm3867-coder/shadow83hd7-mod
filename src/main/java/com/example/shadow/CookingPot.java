package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CookingPot implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Block COOKINGPOT_BLOCK;
	public static Item COOKINGPOT_ITEM;
	public static BlockEntityType<CookingPotBlockEntity> COOKINGPOT_BE;

	@Override
	public void onInitialize() {
		COOKINGPOT_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("cooking_pot"),
				new CookingPotBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(net.minecraft.world.level.block.SoundType.WOOD)));
		COOKINGPOT_ITEM = Registry.register(BuiltInRegistries.ITEM, id("cooking_pot"), new BlockItem(COOKINGPOT_BLOCK, new Item.Properties()));
		COOKINGPOT_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("cooking_pot"),
				BlockEntityType.Builder.of(CookingPotBlockEntity::new, COOKINGPOT_BLOCK).build(null));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(entries -> entries.accept(COOKINGPOT_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
