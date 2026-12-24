package com.example.shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MachineChestBlockEntity extends BaseContainerBlockEntity {

	private final NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

	public MachineChestBlockEntity(BlockPos pos, BlockState state) {
		super(Machine.MACHINE_CHEST_BE, pos, state);
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> list) {
		for (int i = 0; i < Math.min(list.size(), this.items.size()); i++) this.items.set(i, list.get(i));
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.shadow.machine_chest");
	}

	@Override
	protected AbstractContainerMenu createMenu(int windowId, Inventory inventory) {
		return ChestMenu.threeRows(windowId, inventory, this);
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level != null && this.level.getBlockEntity(this.worldPosition) == this
				&& player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.loadAllItems(tag, this.items, registries);
	}

	@Override
	protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.saveAllItems(tag, this.items, registries);
	}
}
