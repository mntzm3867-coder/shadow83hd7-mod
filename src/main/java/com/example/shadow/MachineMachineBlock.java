package com.example.shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MachineMachineBlock extends BaseEntityBlock {

	public MachineMachineBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
		return simpleCodec(MachineMachineBlock::new);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MachineMachineBlockEntity(pos, state);
	}

	@Override
	protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
			Player player, BlockHitResult hit) {
		if (!level.isClientSide) {
			if (level.getBlockEntity(pos) instanceof MenuProvider menu) {
				if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
					serverPlayer.openMenu(menu);
				}
			}
		}
		return net.minecraft.world.InteractionResult.SUCCESS;
	}

	@Override
	public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
			net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
		if (level.isClientSide) return null;
		return createTickerHelper(type, Machine.MACHINE_MACHINE_BE, MachineMachineBlockEntity::serverTick);
	}
}
