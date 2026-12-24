package com.zacmods.mobjars.test;

import net.minecraft.client.KeyMapping;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.zacmods.mobjars.MobJarItem;

/** Plays the real game: catches a cow with an actual right-click, lets it out again, and takes screenshots. */
public class MobJarsClientGameTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(creator -> creator.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL)).create()) {
			ClientWorld.waitForChunksRender(world);
			world.getServer().runCommand("time set noon");
			BlockPos spot = context.computeOnClient(client -> BlockPos.containing(client.player.position()).south(2));
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				Cow cow = Mobs.COW.create(level, EntitySpawnReason.COMMAND);
				cow.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90.0F, 0.0F);
				cow.setNoAi(true);
				level.addFreshEntity(cow);
			});
			world.getServer().runCommand("item replace entity @a weapon.mainhand with zacs_mob_jars:echo_jar");
			world.getServer().runCommand("item replace entity @a hotbar.1 with zacs_mob_jars:amethyst_jar 3");
			context.waitFor(client -> !client.level.getEntitiesOfClass(Cow.class, AABB.encapsulatingFullBlocks(spot, spot).inflate(2)).isEmpty());
			lookAt(context, spot);
			context.waitTicks(20);
			context.takeScreenshot("mobjars_1_before");

			KeyMapping use = context.computeOnClient(client -> client.options.keyUse);
			// Held long enough for the game to repeat the click, to prove the cow doesn't jump straight back out.
			context.getInput().holdKey(use);
			context.waitTicks(6);
			context.getInput().releaseKey(use);
			context.waitTicks(10);
			expectFilled(context, true);
			context.takeScreenshot("mobjars_2_caught");

			// Fetched first: before 26.2, Fabric builds the screen on the game's own thread, where computeOnClient isn't allowed.
			LocalPlayer player = context.computeOnClient(client -> client.player);
			context.setScreen(() -> new InventoryScreen(player));
			context.waitTicks(5);
			context.takeScreenshot("mobjars_3_inventory");

			// A few seconds of the creature in the jar, to see it blink and look around.
			for (int i = 0; i < 12; i++) {
				context.waitTicks(16);
				context.takeScreenshot("mobjars_eyes_" + (char) ('a' + i));
			}

			context.setScreen(() -> null);
			context.waitTicks(20);

			lookAt(context, spot.below());
			context.waitTicks(5);
			context.getInput().holdKey(use);
			context.waitTicks(3);
			context.getInput().releaseKey(use);
			context.waitTicks(10);
			expectFilled(context, false);
			context.takeScreenshot("mobjars_4_released");
		}
	}

	/** Turns the player to face the middle of a block, the same way Fabric's own lookAt does on 26.1.2 and newer. */
	private static void lookAt(ClientGameTestContext context, BlockPos pos) {
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(pos)));
	}

	private static void expectFilled(ClientGameTestContext context, boolean expected) {
		boolean filled = context.computeOnClient(client -> MobJarItem.isFilled(client.player.getMainHandItem()));

		if (filled != expected) {
			throw new AssertionError(expected ? "Right-clicking the cow didn't put it in the jar" : "Right-clicking the ground didn't let the cow out");
		}
	}
}
