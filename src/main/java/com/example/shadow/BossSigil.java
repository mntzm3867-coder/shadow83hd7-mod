package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

public class BossSigil implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static class BossSigilItem extends Item {
		public BossSigilItem(Item.Properties properties) { super(properties); }
		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide) {
				spawnBoss((net.minecraft.server.level.ServerLevel) level, player.blockPosition());
				stack.shrink(1);
				player.getCooldowns().addCooldown(this, 600);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}
	}

	public static final Item BOSS_SIGIL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("boss_sigil"),
			new BossSigilItem(new Item.Properties().stacksTo(16)));
	@Override
	public void onInitialize() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(BOSS_SIGIL_ITEM));
	}

	private static void spawnBoss(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
		EntityType.byString("minecraft:wither").ifPresent(type -> {
			Entity e = type.create(level);
			if (e != null) {
				e.moveTo(pos, 0.0F, 0.0F);
				level.addFreshEntity(e);
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
