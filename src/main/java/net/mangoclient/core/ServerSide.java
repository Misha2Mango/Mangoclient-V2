package net.mangoclient.core;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.function.Consumer;

/**
 * Single player runs an integrated server in the same process. These helpers reach the server-side copy of
 * the player or an entity so cheats are not undone by the server. They do nothing when not in single player.
 */
public final class ServerSide {
	private ServerSide() {}

	public static boolean available() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return mc.getServer() != null && mc.player != null;
	}

	public static void withPlayer(Consumer<ServerPlayerEntity> action) {
		MinecraftClient mc = MinecraftClient.getInstance();
		MinecraftServer server = mc.getServer();
		if (server == null || mc.player == null) return;
		java.util.UUID id = mc.player.getUuid();
		server.execute(() -> {
			ServerPlayerEntity sp = server.getPlayerManager().getPlayer(id);
			if (sp != null) action.accept(sp);
		});
	}

	public static void withEntity(Entity clientEntity, Consumer<Entity> action) {
		MinecraftClient mc = MinecraftClient.getInstance();
		MinecraftServer server = mc.getServer();
		if (server == null || mc.world == null || clientEntity == null) return;
		int id = clientEntity.getId();
		var key = mc.world.getRegistryKey();
		server.execute(() -> {
			ServerWorld world = server.getWorld(key);
			if (world == null) return;
			Entity e = world.getEntityById(id);
			if (e != null) action.accept(e);
		});
	}
}
