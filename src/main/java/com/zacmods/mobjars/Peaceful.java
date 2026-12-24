package com.zacmods.mobjars;

import net.minecraft.world.entity.Mob;

/**
 * Whether a world on Peaceful would remove a mob the moment it appeared.
 *
 * <p>This is its own class because the check changed in Minecraft 1.21.9. Older versions use
 * {@code src/before1_21_9/java/com/zacmods/mobjars/Peaceful.java} instead.
 */
final class Peaceful {
	private Peaceful() {
	}

	static boolean removes(Mob mob) {
		return !mob.getType().isAllowedInPeaceful();
	}
}
