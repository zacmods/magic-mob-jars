package com.zacmods.mobjars;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Shows a player a short message above the hotbar, for Minecraft 1.21.11 and older.
 *
 * <p>The Fabric, Forge and NeoForge builds use this instead of {@code src/main/java/com/zacmods/mobjars/Messages.java}
 * for those versions, because {@code sendOverlayMessage} only took over from {@code displayClientMessage} in 26.1.
 */
final class Messages {
	private Messages() {
	}

	static void show(ServerPlayer player, Component message) {
		player.displayClientMessage(message, true);
	}
}
