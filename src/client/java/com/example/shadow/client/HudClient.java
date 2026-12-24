package com.example.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import com.example.shadow.Hud;

public class HudClient implements ClientModInitializer {

	public static int mana = 50;
	public static int thirst = 100;
	public static int counter = 0;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(Hud.StatsPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				mana = payload.mana();
				thirst = payload.thirst();
				counter = payload.counter();
			});
		});
		net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((gui, tickCounter) -> drawHud(gui));
	}
	private static void drawHud(net.minecraft.client.gui.GuiGraphics gui) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;
		int x = 4, y = 4;
		gui.drawString(mc.font, "Mana " + mana, x, y - 2, 0xC5B3FF);
		gui.fill(x, y + 8, x + 62, y + 11, 0xAA000000);
		gui.fill(x, y + 8, x + 2 + (int) (mana * 0.6F), y + 11, 0xFF7C5CFF);

		gui.drawString(mc.font, "Thirst " + thirst, x, y + 15, 0xA5D8FF);
		gui.fill(x, y + 25, x + 62, y + 28, 0xAA000000);
		gui.fill(x, y + 25, x + 2 + (int) (thirst * 0.6F), y + 28, 0xFF38BDF8);

		gui.drawString(mc.font, "Score " + counter, x, y + 32, 0xFFE08A);
	}

}
