package com.zacmods.mobjars.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * The one client game test call that Fabric API changed in Minecraft 26.2. This copy is for 26.1.2 and older
 * (before 26.1, Fabric API called it {@code getClientWorld}; the build puts that name back).
 */
final class ClientWorld {
	private ClientWorld() {
	}

	static void waitForChunksRender(TestSingleplayerContext world) {
		world.getClientLevel().waitForChunksRender();
	}
}
