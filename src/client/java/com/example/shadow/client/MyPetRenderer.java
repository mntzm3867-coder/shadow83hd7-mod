package com.example.shadow.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.example.shadow.MyPetEntity;

public class MyPetRenderer extends MobRenderer<MyPetEntity, MyPetModel> {

	private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("shadow", "textures/entity/my_pet.png");

	public MyPetRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new MyPetModel(ctx.bakeLayer(MyPetClient.LAYER)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(MyPetEntity entity) {
		return TEX;
	}
}
