package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.item.CreativeModeTabs;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Feature implements ModInitializer {
	public static final String MOD_ID = "shadow";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Holder<ArmorMaterial> FEATURE_MATERIAL = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL,
			ResourceKey.create(Registries.ARMOR_MATERIAL, id("feature")),
			new ArmorMaterial(
					Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
					12,
					SoundEvents.ARMOR_EQUIP_IRON,
					() -> Ingredient.of(Items.NETHERITE_SCRAP),
					List.of(new ArmorMaterial.Layer(id("feature"))),
					3F, 0.1F));

	public static final Item FEATURE_HELMET_ITEM = Registry.register(BuiltInRegistries.ITEM,
			ResourceKey.create(Registries.ITEM, id("feature_helmet")),
			new ArmorItem(FEATURE_MATERIAL, ArmorItem.Type.HELMET,
					new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(20))));
	public static final Item FEATURE_CHESTPLATE_ITEM = Registry.register(BuiltInRegistries.ITEM,
			ResourceKey.create(Registries.ITEM, id("feature_chestplate")),
			new ArmorItem(FEATURE_MATERIAL, ArmorItem.Type.CHESTPLATE,
					new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(20))));
	public static final Item FEATURE_LEGGINGS_ITEM = Registry.register(BuiltInRegistries.ITEM,
			ResourceKey.create(Registries.ITEM, id("feature_leggings")),
			new ArmorItem(FEATURE_MATERIAL, ArmorItem.Type.LEGGINGS,
					new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(20))));
	public static final Item FEATURE_BOOTS_ITEM = Registry.register(BuiltInRegistries.ITEM,
			ResourceKey.create(Registries.ITEM, id("feature_boots")),
			new ArmorItem(FEATURE_MATERIAL, ArmorItem.Type.BOOTS,
					new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(20))));

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		/* [armor] القطع تظهر في تبويب القتال */
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> {
					entries.accept(FEATURE_HELMET_ITEM);
					entries.accept(FEATURE_CHESTPLATE_ITEM);
					entries.accept(FEATURE_LEGGINGS_ITEM);
					entries.accept(FEATURE_BOOTS_ITEM);
				});
		LOGGER.info("[ModForge] armor kit ready: kit=feature pieces=helmet,chestplate,leggings,boots toughness=3 kbr=0.1");
	}
}
