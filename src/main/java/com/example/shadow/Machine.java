package com.example.shadow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class Machine implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public static Block MACHINE_CHEST;
	public static Item MACHINE_CHEST_ITEM;
	public static Block MACHINE_MACHINE;
	public static Item MACHINE_MACHINE_ITEM;
	public static BlockEntityType<MachineChestBlockEntity> MACHINE_CHEST_BE;
	public static BlockEntityType<MachineMachineBlockEntity> MACHINE_MACHINE_BE;

	@Override
	public void onInitialize() {
		MACHINE_CHEST = Registry.register(BuiltInRegistries.BLOCK, id("machine_chest"), new MachineChestBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD)));
		MACHINE_CHEST_ITEM = Registry.register(BuiltInRegistries.ITEM, id("machine_chest"), new BlockItem(MACHINE_CHEST, new Item.Properties()));
		MACHINE_MACHINE = Registry.register(BuiltInRegistries.BLOCK, id("machine_machine"), new MachineMachineBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL)));
		MACHINE_MACHINE_ITEM = Registry.register(BuiltInRegistries.ITEM, id("machine_machine"), new BlockItem(MACHINE_MACHINE, new Item.Properties()));
		MACHINE_CHEST_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("machine_chest"),
			BlockEntityType.Builder.of(MachineChestBlockEntity::new, MACHINE_CHEST).build(null));
		MACHINE_MACHINE_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("machine_machine"),
			BlockEntityType.Builder.of(MachineMachineBlockEntity::new, MACHINE_MACHINE).build(null));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(entries -> { entries.accept(MACHINE_CHEST_ITEM); entries.accept(MACHINE_MACHINE_ITEM); });
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public static Item outputItem() {
		return Items.DIAMOND;
	}
}
