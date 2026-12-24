package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class Config implements ModInitializer {

	public static final String MOD_ID = "shadow";

	@Override
	public void onInitialize() {
		/* هذا القسم عميل بالكامل — الكود الحقيقي في com.example.shadow.client.ConfigClient */
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
