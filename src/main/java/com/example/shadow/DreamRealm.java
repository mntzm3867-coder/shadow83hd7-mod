package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class DreamRealm implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static final ResourceKey<Level> DREAM_REALM_KEY =
			ResourceKey.create(Registries.DIMENSION, id("dream_realm"));

	public static final Block DREAM_REALM_PORTAL = Registry.register(BuiltInRegistries.BLOCK,
			id("dream_realm_portal"),
			new DreamRealmPortalBlock(BlockBehaviour.Properties.of().strength(3.0F, 9.0F).lightLevel(state -> 11)));
	public static final Item DREAM_REALM_PORTAL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("dream_realm_portal"), new BlockItem(DREAM_REALM_PORTAL, new Item.Properties()));

	@Override
	public void onInitialize() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(entries -> entries.accept(DREAM_REALM_PORTAL_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
