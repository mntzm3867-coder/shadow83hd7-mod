package com.example.shadow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

public class CuttingBoard implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Block CUTTINGBOARD_BLOCK;
	/* وصفات القطع: data/shadow/cutting/cutting_board.json */
	public record CutRecipe(String input, String output, int count) {}
	private static final List<CutRecipe> RECIPES = new ArrayList<>();
	private static boolean loaded = false;

	private static void ensureRecipes() {
		if (loaded) return;
		loaded = true;
		try {
			Path p = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(MOD_ID).get()
					.findPath("data/" + MOD_ID + "/cutting/cutting_board.json").get();
			com.google.gson.JsonArray arr = com.google.gson.JsonParser.parseString(Files.readString(p))
					.getAsJsonObject().getAsJsonArray("recipes");
			arr.forEach(el -> {
				var o = el.getAsJsonObject();
				RECIPES.add(new CutRecipe(o.get("input").getAsString(), o.get("output").getAsString(),
						o.has("count") ? o.get("count").getAsInt() : 1));
			});
		} catch (Exception e) { /* بلا وصفات = بلا قطع */ }
	}

	public static class CuttingBoardBlock extends Block {
		public CuttingBoardBlock(BlockBehaviour.Properties properties) { super(properties); }

	@Override
	protected com.mojang.serialization.MapCodec<? extends Block> codec() {
		return simpleCodec(CuttingBoardBlock::new);
	}

		@Override
		protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
				Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
			if (level.isClientSide) {
			return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			}
			ensureRecipes();
			String held = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
			for (CutRecipe r : RECIPES) {
				if (r.input().equals(held)) {
					stack.shrink(1);
					BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(r.output())).ifPresent(item -> {
						ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, new ItemStack(item, r.count()));
						level.addFreshEntity(drop);
					});
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, 6, 0.2D, 0.1D, 0.2D, 0.01D);
					}
					level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8F, 1.2F);
				return net.minecraft.world.ItemInteractionResult.SUCCESS;
				}
			}
			return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
	}

	@Override
	public void onInitialize() {
		CUTTINGBOARD_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("cutting_board"),
				new CuttingBoardBlock(BlockBehaviour.Properties.of().strength(1.5F, 3.0F).sound(net.minecraft.world.level.block.SoundType.WOOD)));
		Registry.register(BuiltInRegistries.ITEM, id("cutting_board"), new BlockItem(CUTTINGBOARD_BLOCK, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(entries -> entries.accept(CUTTINGBOARD_BLOCK.asItem()));
	}
	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
