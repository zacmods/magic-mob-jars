package com.zacmods.mobjars.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** The one client game test call that Fabric API changed in Minecraft 26.2. This copy is for 26.2 and newer. */
final class ClientWorld {
	private ClientWorld() {
	}

	static void waitForChunksRender(TestSingleplayerContext world) {
		world.getConnection().waitForChunksRender();
	}
}
