package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

public class StormSpear implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Item STORM_SPEAR_ITEM;

	public static class StormSpearWeaponItem extends SwordItem {
		public StormSpearWeaponItem(Item.Properties properties) {
			super(Tiers.DIAMOND, properties);
		}
	}

	@Override
	public void onInitialize() {
		STORM_SPEAR_ITEM = Registry.register(BuiltInRegistries.ITEM, id("storm_spear"),
				new StormSpearWeaponItem(new Item.Properties().durability(Tiers.DIAMOND.getUses())));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
				.register(entries -> entries.accept(STORM_SPEAR_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
