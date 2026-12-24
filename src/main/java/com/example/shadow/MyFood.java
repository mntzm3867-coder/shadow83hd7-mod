package com.example.shadow;


import net.fabricmc.api.ModInitializer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;

public class MyFood implements ModInitializer {

	public static final String MOD_ID = "shadow";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) تغذية 4
	// النمط: طعام (تغذية 4، تشبع 0.6F، استدعاء عند الأكل: كريبر) + التأثير: بدون

	public static class MY_FOODFoodItem extends Item {
		public MY_FOODFoodItem(Item.Properties properties) { super(properties); }
		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
			if (!level.isClientSide && user instanceof ServerPlayer sp) {
				spawnEntityAt((ServerLevel) level, "minecraft:creeper", user.blockPosition(), 1);
			}
			return user.eat(level, stack);
		}
	}

	public static final Item MY_FOOD_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_food"),
			new MY_FOODFoodItem(new Item.Properties().food(new FoodProperties.Builder()
					.nutrition(4)
					.saturationModifier(0.6F)
					.build())));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(MY_FOOD_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void spawnEntityAt(ServerLevel level, String entityId, BlockPos pos, int count) {
		for (int i = 0; i < count; i++) {
			EntityType.byString(entityId).ifPresent(type -> {
				Entity e = type.create(level);
				if (e != null) {
					e.moveTo(pos, 0.0F, 0.0F);
					level.addFreshEntity(e);
				}
			});
		}
	}
}
