package com.zacmods.mobjars;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

/**
 * Whether a world on Peaceful would remove a mob the moment it appeared, for Minecraft 1.21.6 to 1.21.8.
 *
 * <p>The Fabric, Forge and NeoForge builds use this instead of {@code src/main/java/com/zacmods/mobjars/Peaceful.java}
 * for those versions. Before 1.21.9 each mob decides for itself, in a method other mods can't call, so this counts
 * every hostile mob. That may keep a few (a shulker, say) in the jar on Peaceful that could have come out.
 */
final class Peaceful {
	private Peaceful() {
	}

	static boolean removes(Mob mob) {
		return mob instanceof Enemy;
	}
}
