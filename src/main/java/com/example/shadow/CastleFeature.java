package com.example.shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CastleFeature extends Feature<NoneFeatureConfiguration> {

	public CastleFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		buildVillage(level, origin, random);
		return true;
	}

	private static void set(WorldGenLevel level, BlockPos pos, Block block) {
		level.setBlock(pos, block.defaultBlockState(), 2);
	}

	private static void fillBox(WorldGenLevel level, BlockPos base, Block block, int x0, int y0, int z0, int x1, int y1, int z1) {
		for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) {
			set(level, base.offset(x, y, z), block);
		}
	}

	private static void hollowBox(WorldGenLevel level, BlockPos base, Block block, int half, int height) {
		for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) {
			for (int y = 0; y <= height; y++) {
				boolean wall = (Math.abs(x) == half) || (Math.abs(z) == half) || (y == 0) || (y == height);
				if (wall) set(level, base.offset(x, y, z), block);
			}
		}
	}

	private static void fillChest(WorldGenLevel level, BlockPos pos, RandomSource random) {
		if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
			ItemStack[] loot = {
				new ItemStack(Items.IRON_INGOT, 3 + random.nextInt(4)),
				new ItemStack(Items.GOLD_INGOT, 1 + random.nextInt(3)),
				new ItemStack(Items.EMERALD, random.nextInt(3)),
				new ItemStack(Items.DIAMOND, random.nextInt(2)),
				new ItemStack(Items.BREAD, 2 + random.nextInt(4))
			};
			int slot = 0;
			for (int i = 0; i < loot.length; i++) {
				if (loot[i].getCount() > 0) chest.setItem(slot++, loot[i]);
			}
		}
	}

	private static void buildVillage(WorldGenLevel level, BlockPos origin, RandomSource random) {
		/* بئر القرية 3×3 */
		fillBox(level, origin, Blocks.COBBLESTONE, -1, -1, -1, 1, 0, 1);
		set(level, origin, Blocks.AIR);
		set(level, origin.offset(1, 1, 1), Blocks.LANTERN);
		/* مسارات */
		for (int d = -10; d <= 10; d++) {
			set(level, origin.offset(d, 0, 0), Blocks.GRAVEL);
			set(level, origin.offset(0, 0, d), Blocks.GRAVEL);
		}
		/* منازل حول المركز */
		int[][] spots = { { 6, 0 }, { -6, 0 }, { 0, 6 }, { 0, -6 }, { 6, 6 }, { -6, -6 }, { 6, -6 }, { -6, 6 } };
		int count = Math.min(spots.length, 5);
		for (int i = 0; i < count; i++) {
			buildHouse(level, origin.offset(spots[i][0], 0, spots[i][1]), random);
		}
	}

	private static void buildHouse(WorldGenLevel level, BlockPos origin, RandomSource random) {
		fillBox(level, origin, Blocks.OAK_PLANKS, -2, 0, -2, 2, 0, 2);
		for (int y = 1; y <= 3; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			boolean wall = (Math.abs(x) == 2) || (Math.abs(z) == 2);
			boolean corner = (Math.abs(x) == 2 && Math.abs(z) == 2);
			if (wall) set(level, origin.offset(x, y, z), corner ? Blocks.OAK_LOG : Blocks.OAK_PLANKS);
			if (y == 2 && ((x + z) & 1) == 0 && !corner && Math.abs(x) == 2) set(level, origin.offset(x, y, z), Blocks.GLASS_PANE);
		}
		/* سقف من أنصاف الألواح */
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
			set(level, origin.offset(x, 4, z), Blocks.OAK_SLAB);
		}
		/* باب ونافذة */
		set(level, origin.offset(0, 1, 2), Blocks.AIR);
		set(level, origin.offset(0, 2, 2), Blocks.AIR);
		set(level, origin.offset(0, 3, 0), Blocks.LANTERN);
	}

}
