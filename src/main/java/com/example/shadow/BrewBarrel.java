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

public class BrewBarrel implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Block BREWBARREL_BLOCK;
	public static Item BREWBARREL_ITEM;
	public static BlockEntityType<BrewBarrelBlockEntity> BREWBARREL_BE;

	@Override
	public void onInitialize() {
		BREWBARREL_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("brew_barrel"),
				new BrewBarrelBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(net.minecraft.world.level.block.SoundType.WOOD)));
		BREWBARREL_ITEM = Registry.register(BuiltInRegistries.ITEM, id("brew_barrel"), new BlockItem(BREWBARREL_BLOCK, new Item.Properties()));
		BREWBARREL_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("brew_barrel"),
				BlockEntityType.Builder.of(BrewBarrelBlockEntity::new, BREWBARREL_BLOCK).build(null));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(entries -> entries.accept(BREWBARREL_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
