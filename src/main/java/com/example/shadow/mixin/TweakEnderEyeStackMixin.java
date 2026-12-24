package com.example.shadow.mixin;

import com.example.shadow.TweakEnderEye;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class TweakEnderEyeStackMixin {
	@Shadow public abstract Item getItem();

	@Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
	private void tweakendereye$maxStack(CallbackInfoReturnable<Integer> cir) {
		if (TweakEnderEye.MAX_STACK > 0 && this.getItem() == TweakEnderEye.TARGET_ITEM) {
			cir.setReturnValue(TweakEnderEye.MAX_STACK);
		}
	}
}
