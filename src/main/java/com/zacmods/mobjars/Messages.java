package com.zacmods.mobjars;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Shows a player a short message above the hotbar.
 *
 * <p>This is its own class because the call changed in Minecraft 26.1. Older versions use
 * {@code src/before26_1/java/com/zacmods/mobjars/Messages.java} instead.
 */
final class Messages {
	private Messages() {
	}

	static void show(ServerPlayer player, Component message) {
		player.sendOverlayMessage(message);
	}
}
