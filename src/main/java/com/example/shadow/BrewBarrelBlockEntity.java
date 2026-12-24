package com.example.shadow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BrewBarrelBlockEntity extends BaseContainerBlockEntity {

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int fermentTicks = 0;
	private int targetTicks = -1;

	public BrewBarrelBlockEntity(BlockPos pos, BlockState state) {
		super(BrewBarrel.BREWBARREL_BE, pos, state);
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
		return Component.translatable("block.shadow.brew_barrel");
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

	/* وصفات البيانات: data/shadow/fermenting/brew_barrel.json — تُقرأ من حزمة المود مرة واحدة */
	private static final List<SimpleRecipe> MF_FERMENT_RECIPES = new ArrayList<>();
	private static boolean recipesLoaded = false;

	private static void ensureRecipes() {
		if (recipesLoaded) return;
		recipesLoaded = true;
		try {
			Path p = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(BrewBarrel.MOD_ID).get().findPath("data/" + BrewBarrel.MOD_ID + "/fermenting/brew_barrel.json").get();
			String json = Files.readString(p);
			com.google.gson.JsonArray arr = com.google.gson.JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("recipes");
			arr.forEach(el -> {
				var o = el.getAsJsonObject();
				SimpleRecipe r = new SimpleRecipe();
				o.getAsJsonArray("inputs").forEach(in -> r.inputs.add(in.getAsString()));
				r.output = o.get("output").getAsString();
				r.count = o.has("count") ? o.get("count").getAsInt() : 1;
				r.minutes = o.has("minutes") ? o.get("minutes").getAsDouble() : 1.0D;
				MF_FERMENT_RECIPES.add(r);
			});
		} catch (Exception e) {
			/* ملف وصفات مفقود — الآلة تعمل بلا وصفات ولا تكسر شيئاً */
		}
	}

	private static class SimpleRecipe {
		final List<String> inputs = new ArrayList<>();
		String output = "minecraft:stone";
		int count = 1;
		double minutes = 1.0D;
	}

	private Optional<SimpleRecipe> matchRecipe() {
		ensureRecipes();
		List<String> have = new ArrayList<>();
		for (int i = 0; i < 1; i++) {
			ItemStack s = items.get(i);
			if (!s.isEmpty()) have.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
		}
		for (SimpleRecipe r : MF_FERMENT_RECIPES) {
			List<String> need = new ArrayList<>(r.inputs);
			List<String> got = new ArrayList<>(have);
			boolean ok = need.size() == got.size();
			if (ok) {
				for (String n : need) {
					if (!got.remove(n)) { ok = false; break; }
				}
			}
			if (ok) return Optional.of(r);
		}
		return Optional.empty();
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, BrewBarrelBlockEntity be) {
		if (be.targetTicks < 0) {
			Optional<SimpleRecipe> r = be.matchRecipe();
			be.targetTicks = r.map(rr -> (int) Math.max(20.0D, rr.minutes * 60.0D * 20.0D)).orElse(0);
			if (be.targetTicks > 0) be.fermentTicks = 0;
		}
		if (be.targetTicks <= 0) return;
		be.fermentTicks++;
		if (be.fermentTicks >= be.targetTicks) {
			be.fermentTicks = 0;
			be.targetTicks = -1;
			Optional<SimpleRecipe> r = be.matchRecipe();
			if (r.isPresent()) {
				SimpleRecipe rr = r.get();
				for (int i = 0; i < 1; i++) {
					ItemStack in = be.items.get(i);
					if (!in.isEmpty()) in.shrink(1);
				}
				ItemStack outSlot = be.items.get(1);
				ItemStack result = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(rr.output))
						.map(item -> new ItemStack(item, rr.count)).orElse(ItemStack.EMPTY);
				if (outSlot.isEmpty()) {
					be.items.set(1, result);
				} else if (ItemStack.isSameItemSameComponents(outSlot, result)) {
					outSlot.grow(result.getCount());
				}
				be.setChanged();
			}
		}
	}

	@Override
	protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.loadAllItems(tag, this.items, registries);
		this.fermentTicks = tag.getInt("mf_progress");
	}

	@Override
	protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		net.minecraft.world.ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("mf_progress", this.fermentTicks);
	}
}
