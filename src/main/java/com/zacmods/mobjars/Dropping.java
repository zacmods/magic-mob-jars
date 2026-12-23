package com.zacmods.mobjars;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

/**
 * Drops an item at a player's feet.
 *
 * <p>This is its own class because the call changed in Minecraft 26.3. The Forge build swaps this file for
 * {@code forge/src/before26_3/java/com/zacmods/mobjars/Dropping.java} when it builds for 26.1 or 26.2.
 */
final class Dropping {
	private Dropping() {
	}

	static void atFeet(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false, Prediction.SERVER_ONLY);
	}
}
