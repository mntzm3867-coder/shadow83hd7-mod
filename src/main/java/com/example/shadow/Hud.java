package com.example.shadow;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class Hud implements ModInitializer {

	public static final String MOD_ID = "shadow";

	public record StatsPayload(int mana, int thirst, int counter) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<StatsPayload> TYPE =
			new CustomPacketPayload.Type<>(Hud.id("stats"));
		public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, StatsPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, StatsPayload::mana,
				ByteBufCodecs.VAR_INT, StatsPayload::thirst,
				ByteBufCodecs.VAR_INT, StatsPayload::counter, StatsPayload::new);

		@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
	}

	public static final Map<UUID, int[]> STATS = new HashMap<>();
	private static final int MANA_RATE = 40;
	private static final int THIRST_RATE = 240;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(StatsPayload.TYPE, StatsPayload.CODEC);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0 });
				if (player.tickCount % MANA_RATE == 0 && s[0] < 100) s[0]++;
				if (player.tickCount % THIRST_RATE == 0 && s[1] > 0) s[1]--;
				if (s[1] <= 0 && player.tickCount % 60 == 0 && player.getHealth() > 2.0F) {
					player.setHealth(player.getHealth() - 1.0F);
				}
				if (player.tickCount % 20 == 0) {
					ServerPlayNetworking.send(player, new StatsPayload(s[0], s[1], s[2]));
				}
			}
		});

		ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) -> {
			if (source.getEntity() instanceof ServerPlayer player) {
				int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0 });
				s[2]++;
			}
		});
	}

	public static void setMana(ServerPlayer player, int value) {
		int[] s = STATS.computeIfAbsent(player.getUUID(), u -> new int[] { 50, 100, 0 });
		s[0] = Math.max(0, Math.min(100, value));
		ServerPlayNetworking.send(player, new StatsPayload(s[0], s[1], s[2]));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
