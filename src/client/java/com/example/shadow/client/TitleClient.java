package com.example.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;

public class TitleClient implements ClientModInitializer {

	private static final int BG_TOP = 0x1B1030;
	private static final int BG_BOT = 0x0D6A3F;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, sw, sh) -> {
			if (!(screen instanceof TitleScreen)) return;
			ScreenEvents.beforeRender(screen).register((s, gui, mouseX, mouseY, tickDelta) -> {
				gui.fillGradient(0, 0, s.width, s.height, BG_TOP, BG_BOT);
			});
			ScreenEvents.afterRender(screen).register((s, gui, mouseX, mouseY, tickDelta) -> {
				int w = s.width;
				gui.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, "ModForge", w / 2, s.height / 4 - 12, 0xFFFFFF);
				gui.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, "Custom Title Screen", w / 2, s.height / 4 + 6, 0xC9C9E8);
				/* نص متحرك — يتمايل بالزمن */
				long t = System.currentTimeMillis() / 600;
				int bob = (int) (Math.sin(t) * 2.0);
				gui.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, "Works on both versions!", w / 2, s.height / 4 + 30 + bob, 0xFFFF55);
			});
		});
	}
}
