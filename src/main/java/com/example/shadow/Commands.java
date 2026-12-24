package com.example.shadow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class Commands implements ModInitializer {

	public static final String MOD_ID = "shadow";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, double[]> HOMES = new HashMap<>();
	public static final Map<UUID, double[]> LAST_POS = new HashMap<>();
	public static final Map<UUID, UUID> TPA_PENDING = new HashMap<>();
	public static final Map<UUID, Long> TPA_TIME = new HashMap<>();

	@Override
	public void onInitialize() {
		loadHomes();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("mf")
					.then(Commands.literal("sethome").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						savePos("home:" + p.getStringUUID(), p);
						ctx.getSource().sendSuccess(() -> Component.literal("تم حفظ منزلك هنا."), false);
						return 1;
					}))
					.then(Commands.literal("home").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						if (tpTo(p, "home:" + p.getStringUUID())) return 1;
						ctx.getSource().sendFailure(Component.literal("لا يوجد منزل محفوظ — استخدم /mf sethome أولاً."));
						return 0;
					}))
					.then(Commands.literal("back").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						double[] last = LAST_POS.get(p.getUUID());
						if (last == null) {
							ctx.getSource().sendFailure(Component.literal("لا يوجد مكان سابق محفوظ."));
							return 0;
						}
						p.teleportTo(last[0], last[1], last[2]);
						ctx.getSource().sendSuccess(() -> Component.literal("عدت لآخر مكان."), false);
						return 1;
					}))
					.then(Commands.literal("setwarp")
							.then(Commands.argument("name", StringArgumentType.string())
									// صلاحية setwarp تُفحص داخل المتن (بصيغة كل إصدار)
									.executes(ctx -> {
										ServerPlayer p = ctx.getSource().getPlayerOrException();
										String name = StringArgumentType.getString(ctx, "name");
									if (!player.getServer().getPlayerList().isOp(player.getGameProfile())) {
										ctx.getSource().sendFailure(Component.literal("setwarp للمشرفين فقط."));
										return 0;
									}
									savePos("warp:" + name, p);
										ctx.getSource().sendSuccess(() -> Component.literal("تم إنشاء وارب " + name + "."), true);
										return 1;
									})))
					.then(Commands.literal("warp")
							.then(Commands.argument("name", StringArgumentType.string())
									.executes(ctx -> {
										ServerPlayer p = ctx.getSource().getPlayerOrException();
										String name = StringArgumentType.getString(ctx, "name");
										if (tpTo(p, "warp:" + name)) return 1;
										ctx.getSource().sendFailure(Component.literal("لا يوجد وارب بهذا الاسم."));
										return 0;
									})))
					.then(Commands.literal("rtp").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						Level lv = p.level();
						Random rnd = new Random();
						double x = (rnd.nextDouble() - 0.5D) * 20000.0D;
						double z = (rnd.nextDouble() - 0.5D) * 20000.0D;
						int y = 190;
						remember(p);
						p.teleportTo(x, y, z);
						ctx.getSource().sendSuccess(() -> Component.literal("انتقلت لموقع عشوائي!"), false);
						return 1;
					}))
					.then(Commands.literal("tpa")
							.then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
									.executes(ctx -> {
										ServerPlayer me = ctx.getSource().getPlayerOrException();
										ServerPlayer target = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "player");
										TPA_PENDING.put(target.getUUID(), me.getUUID());
										TPA_TIME.put(target.getUUID(), System.currentTimeMillis());
										target.sendSystemMessage(Component.literal(me.getName().getString() + " يطلب الانتقال إليك — اكتب /mf tpaccept خلال دقيقة."));
										me.sendSystemMessage(Component.literal("تم إرسال الطلب."), false);
										return 1;
									})))
					.then(Commands.literal("tpaccept").executes(ctx -> {
						ServerPlayer me = ctx.getSource().getPlayerOrException();
						UUID from = TPA_PENDING.remove(me.getUUID());
						Long t = TPA_TIME.remove(me.getUUID());
						if (from == null || t == null || System.currentTimeMillis() - t > 60000L) {
							ctx.getSource().sendFailure(Component.literal("لا يوجد طلب ساري."));
							return 0;
						}
						var fromPlayer = me.getServer().getPlayerList().getPlayer(from);
						if (fromPlayer != null) {
							fromPlayer.teleportTo(me.getServer().getLevel(me.level().dimension()), me.getX(), me.getY(), me.getZ(), me.getYRot(), me.getXRot());
							me.sendSystemMessage(Component.literal("تم قبول الانتقال."));
						}
						return 1;
					}))
					.then(Commands.literal("nick")
							.then(Commands.argument("name", StringArgumentType.greedyString())
									.executes(ctx -> {
										ServerPlayer p = ctx.getSource().getPlayerOrException();
										String nick = StringArgumentType.getString(ctx, "name");
										if (nick.length() > 20) {
											ctx.getSource().sendFailure(Component.literal("الاسم طويل جداً (حتى 20 حرفاً)."));
											return 0;
										}
										p.setCustomName(Component.literal(nick));
										ctx.getSource().sendSuccess(() -> Component.literal("تم تغيير اسمك الظاهر."), false);
										return 1;
									})))
			);
		});
	}

	private static void remember(ServerPlayer p) {
		LAST_POS.put(p.getUUID(), new double[] { p.getX(), p.getY(), p.getZ() });
	}

	private static void savePos(String key, ServerPlayer p) {
		remember(p);
		HOMES.put(key, new double[] { p.getX(), p.getY(), p.getZ() });
		persistHomes();
	}

	private static boolean tpTo(ServerPlayer p, String key) {
		double[] pos = HOMES.get(key);
		if (pos == null) return false;
		remember(p);
		p.teleportTo(pos[0], pos[1], pos[2]);
		return true;
	}

	private static void persistHomes() {
		try {
			Path file = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + "-homes.json");
			Files.writeString(file, GSON.toJson(HOMES));
		} catch (Exception e) { /* التخزين غير حرج */ }
	}

	private static void loadHomes() {
		try {
			Path file = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + "-homes.json");
			if (Files.exists(file)) {
				Map<String, double[]> loaded = GSON.fromJson(Files.readString(file), Map.class);
				if (loaded != null) HOMES.putAll(loaded);
			}
		} catch (Exception e) { /* بداية نظيفة */ }
	}
}
