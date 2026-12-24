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
import net.minecraft.world.level.block.state.BlockBehaviour;

public class HangingLamp implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Block HANGINGLAMP_BLOCK;
	public static Item HANGINGLAMP_ITEM;

	@Override
	public void onInitialize() {
		HANGINGLAMP_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("hanging_lamp"), new HangingLampBlock(BlockBehaviour.Properties.of().strength(1.0F, 3.0F).sound(net.minecraft.world.level.block.SoundType.LANTERN)));
		HANGINGLAMP_ITEM = Registry.register(BuiltInRegistries.ITEM, id("hanging_lamp"), new BlockItem(HANGINGLAMP_BLOCK, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(entries -> entries.accept(HANGINGLAMP_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
