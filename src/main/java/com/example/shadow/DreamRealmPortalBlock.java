package com.example.shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DreamRealmPortalBlock extends Block {

	public DreamRealmPortalBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return Shapes.block();
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return Shapes.empty();
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (level.isClientSide) return;
		if (!(entity instanceof ServerPlayer player)) return;
		if (player.isOnPortalCooldown()) return;
		ResourceKey<Level> targetKey = level.dimension() == DreamRealm.DREAM_REALM_KEY
				? Level.OVERWORLD : DreamRealm.DREAM_REALM_KEY;
		ServerLevel target = level.getServer().getLevel(targetKey);
		if (target == null) return;
		BlockPos arrive = target.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(8, 0, 8));
		target.setBlockAndUpdate(arrive.offset(3, 0, 0), DreamRealm.DREAM_REALM_PORTAL.defaultBlockState());
		player.teleportTo(target, arrive.getX() + 0.5, arrive.getY(), arrive.getZ() + 0.5, player.getYRot(), player.getXRot());
		player.setPortalCooldown();
	}
}
