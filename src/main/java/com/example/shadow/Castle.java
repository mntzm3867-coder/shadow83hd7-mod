package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;

public class Castle implements ModInitializer {

	public static final String MOD_ID = "shadow";

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.FEATURE, id("castle"), new CastleFeature());
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.SURFACE_STRUCTURES,
				ResourceKey.create(Registries.PLACED_FEATURE, id("castle")));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
