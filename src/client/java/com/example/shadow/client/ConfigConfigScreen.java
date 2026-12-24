package com.example.shadow.client;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigConfigScreen extends Screen {

	public static final Logger LOGGER = LoggerFactory.getLogger("shadow.config");
	public static final Properties STATE = new Properties();
	private EditBox greetingBox;

	public ConfigConfigScreen() {
		super(Component.literal("Settings: ملك ظل"));
		loadConfig();
	}

	private static Path configFile() {
		return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("shadow-config.properties");
	}

	private static void loadConfig() {
		try {
			Path file = configFile();
			STATE.clear();
			if (Files.exists(file)) {
				try (Reader r = Files.newBufferedReader(file)) {
					STATE.load(r);
				}
			} else {
				STATE.setProperty("greeting", "Welcome to ملك ظل");
				STATE.setProperty("showWelcome", "true");
			}
		} catch (Exception e) {
			LOGGER.error("Failed to load config", e);
			STATE.setProperty("greeting", "ملك ظل");
			STATE.setProperty("showWelcome", "true");
		}
	}

	private static void saveConfig() {
		try {
			Path file = configFile();
			try (Writer w = Files.newBufferedWriter(file)) {
				STATE.store(w, "ModForge config for shadow");
			}
		} catch (Exception e) {
			LOGGER.error("Failed to save config", e);
		}
	}

	@Override
	protected void init() {
		int cx = this.width / 2 - 100;
		greetingBox = new EditBox(this.font, cx, this.height / 2 - 40, 200, 20, Component.literal("Greeting"));
		greetingBox.setValue(STATE.getProperty("greeting", ""));
		greetingBox.setMaxLength(60);
		this.addRenderableWidget(greetingBox);
		this.addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
			STATE.setProperty("greeting", greetingBox.getValue());
			saveConfig();
			this.onClose();
		}).bounds(cx, this.height / 2 + 4, 200, 20).build());
	}

	@Override
	public void render(GuiGraphics gui, int mouseX, int mouseY, float tickDelta) {
		super.render(gui, mouseX, mouseY, tickDelta);
		gui.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
