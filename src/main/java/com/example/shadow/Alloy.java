package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.SwordItem;
import net.minecraft.core.registries.Registries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

public class Alloy implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static final Item ALLOY_INGOT_1 = Registry.register(BuiltInRegistries.ITEM,
			id("alloy_ingot_1"),
			new Item(new Item.Properties()));

	public static final Tier ALLOY_TIER_L1 = new Tier() {
		// طبقة أعلى من النيثرايت — متانة 2400 سرعة 9.5 ضرر+4.5
		public int getUses() { return 2400; }
		public float getSpeed() { return 9.5F; }
		public float getAttackDamageBonus() { return 4.5F; }
		public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
		public int getEnchantmentValue() { return 15; }
		public Ingredient getRepairIngredient() { return Ingredient.of(ALLOY_INGOT_1); }
	};

	public static final Item ALLOY_INGOT_1_SWORD = Registry.register(BuiltInRegistries.ITEM,
			id("alloy_sword_1"),
			new SwordItem(ALLOY_TIER_L1, new Item.Properties()
					.attributes(SwordItem.createAttributes(ALLOY_TIER_L1, 3, -2.4F))));
	public static final Item ALLOY_INGOT_2 = Registry.register(BuiltInRegistries.ITEM,
			id("alloy_ingot_2"),
			new Item(new Item.Properties()));

	public static final Tier ALLOY_TIER_L2 = new Tier() {
		// طبقة أعلى من الطبقة 1 — متانة 2600 سرعة 10 ضرر+5
		public int getUses() { return 2600; }
		public float getSpeed() { return 10.0F; }
		public float getAttackDamageBonus() { return 5.0F; }
		public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
		public int getEnchantmentValue() { return 15; }
		public Ingredient getRepairIngredient() { return Ingredient.of(ALLOY_INGOT_2); }
	};

	public static final Item ALLOY_INGOT_2_SWORD = Registry.register(BuiltInRegistries.ITEM,
			id("alloy_sword_2"),
			new SwordItem(ALLOY_TIER_L2, new Item.Properties()
					.attributes(SwordItem.createAttributes(ALLOY_TIER_L2, 3, -2.4F))));

	@Override
	public void onInitialize() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
				.register(entries -> { entries.accept(ALLOY_INGOT_1); entries.accept(ALLOY_INGOT_1_SWORD); });
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
				.register(entries -> { entries.accept(ALLOY_INGOT_2); entries.accept(ALLOY_INGOT_2_SWORD); });
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

}
