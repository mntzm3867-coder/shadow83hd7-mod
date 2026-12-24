package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class MyCar implements ModInitializer {

	public static final String MOD_ID = "shadow";
	public static Item MYCAR_EGG;

	@Override
	public void onInitialize() {
		MyCarEntity.TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("my_car"),
			EntityType.Builder.of(MyCarEntity::new, MobCategory.CREATURE)
				.sized(1.40F, 1.10F).clientTrackingRange(10).build("my_car"));
		FabricDefaultAttributeRegistry.register(MyCarEntity.TYPE, MyCarEntity.createAttributes());
		MYCAR_EGG = Registry.register(BuiltInRegistries.ITEM, id("my_car_spawn_egg"),
			new SpawnEggItem(MyCarEntity.TYPE, 0x7C5CFF, 0x5740B3, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
			.register(entries -> entries.accept(MYCAR_EGG));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
