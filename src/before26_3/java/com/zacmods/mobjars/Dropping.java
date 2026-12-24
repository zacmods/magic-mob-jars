package com.zacmods.mobjars;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Drops an item at a player's feet, for Minecraft 26.2 and older.
 *
 * <p>The Fabric, Forge and NeoForge builds use this instead of {@code src/main/java/com/zacmods/mobjars/Dropping.java} for those
 * versions, because {@code Player#drop} only gained its {@code Prediction} argument in 26.3.
 */
final class Dropping {
	private Dropping() {
	}

	static void atFeet(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false);
	}
}
