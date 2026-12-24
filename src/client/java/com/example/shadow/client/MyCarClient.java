package com.example.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import com.example.shadow.MyCarEntity;

public class MyCarClient implements ClientModInitializer {

	public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("shadow", "my_car"), "main");

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(LAYER, MyCarModel::createBodyLayer);
		EntityRendererRegistry.register(MyCarEntity.TYPE, MyCarRenderer::new);
	}
}
