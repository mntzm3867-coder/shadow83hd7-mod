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

public class MyPet implements ModInitializer {

	public static final String MOD_ID = "shadow";
	public static Item MYPET_EGG;

	@Override
	public void onInitialize() {
		MyPetEntity.TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("my_pet"),
			EntityType.Builder.of(MyPetEntity::new, MobCategory.CREATURE)
				.sized(0.60F, 0.85F).clientTrackingRange(10).build("my_pet"));
		FabricDefaultAttributeRegistry.register(MyPetEntity.TYPE, MyPetEntity.createAttributes());
		MYPET_EGG = Registry.register(BuiltInRegistries.ITEM, id("my_pet_spawn_egg"),
			new SpawnEggItem(MyPetEntity.TYPE, 0x7C5CFF, 0x5740B3, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
			.register(entries -> entries.accept(MYPET_EGG));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
