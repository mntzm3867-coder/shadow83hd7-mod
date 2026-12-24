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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MachineMachineBlockEntity extends BaseContainerBlockEntity {

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int progress = 0;
	private static final int TARGET = 100;

	public MachineMachineBlockEntity(BlockPos pos, BlockState state) {
		super(Machine.MACHINE_MACHINE_BE, pos, state);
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
		return Component.translatable("block.shadow.machine_machine");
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

	static void serverTick(Level level, BlockPos pos, BlockState state, MachineMachineBlockEntity be) {
		ItemStack fuel = be.items.get(0);
		ItemStack out = be.items.get(1);
		ItemStack result = new ItemStack(Items.DIAMOND, 8);
		if (be.progress > 0) {
			be.progress++;
			if (be.progress >= TARGET) {
				be.progress = 0;
				if (out.isEmpty()) {
					be.items.set(1, result);
				} else if (ItemStack.isSameItemSameComponents(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize()) {
					out.grow(result.getCount());
				} else {
					return;
				}
				be.setChanged();
			}
		} else if (!fuel.isEmpty() && (be.items.get(0).is(Items.COAL))) {
			be.progress = 1;
			fuel.shrink(1);
			be.setChanged();
		}
	}

	@Override
	protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.loadAllItems(tag, this.items, registries);
		this.progress = tag.getInt("mf_progress");
	}

	@Override
	protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("mf_progress", this.progress);
	}
}
