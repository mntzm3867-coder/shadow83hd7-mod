package com.example.shadow;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyBlock implements ModInitializer {

	public static final String MOD_ID = "shadow";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) 
	// النمط: بلوك (سلوك المشي فوقه: حرق 5 ثانية) + التأثير: بدون + سلوك المشي فوق البلوك

	public static final Block MY_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
			id("my_block"),
			new Block(BlockBehaviour.Properties.of().strength(50.0F, 33.0F).lightLevel(state -> 15).requiresCorrectToolForDrops().sound(SoundType.STONE)));
	public static final BlockItem MY_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_block"),
			new BlockItem(MY_BLOCK, new Item.Properties()));
	public static final Block MY_STAIRS = Registry.register(BuiltInRegistries.BLOCK,
			id("my_block_stairs"),
			new StairBlock(MY_BLOCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MY_BLOCK)));
	public static final BlockItem MY_STAIRS_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_block_stairs"),
			new BlockItem(MY_STAIRS, new Item.Properties()));
	public static final Block MY_SLAB = Registry.register(BuiltInRegistries.BLOCK,
			id("my_block_slab"),
			new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MY_BLOCK)));
	public static final BlockItem MY_SLAB_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_block_slab"),
			new BlockItem(MY_SLAB, new Item.Properties()));

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// تبويب إبداع مخصص — كل عناصر المود تُعرض هنا بدل تبويبات اللعبة الافتراضية
	public static final CreativeModeTab CUSTOM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
			id("main"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup." + MOD_ID + ".main"))
					.icon(() -> new ItemStack(MY_BLOCK))
					.displayItems((parameters, output) -> {
						output.accept(MY_BLOCK);
					})
					.build());

	@Override
	public void onInitialize() {
		// تحقق بيانات التسجيل — المفتاح في سجل التبويبات الرسمي + عدد التبويبات
		LOGGER.info("[ModForge] custom creative tab registered: {} order={} — registryKey={} allTabs={} serverTabs={}", MOD_ID + ":main", "auto", BuiltInRegistries.CREATIVE_MODE_TAB.getKey(CUSTOM_TAB), CreativeModeTabs.allTabs().size(), CreativeModeTabs.tabs().size());
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> entries.accept(MY_STAIRS_ITEM));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> entries.accept(MY_SLAB_ITEM));
		// سلوك البلوك عند المشي/الوقوف فوقه
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				if (player.level().getBlockState(player.blockPosition().below()).is(MY_BLOCK)) {
					player.igniteForSeconds(5);
				}
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
