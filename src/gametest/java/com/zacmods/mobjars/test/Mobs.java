package com.zacmods.mobjars.test;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;

/**
 * The vanilla mobs the tests use. They're looked up by name so the same tests work on every Minecraft version:
 * Minecraft 26.2 moved them from {@code EntityType} to {@code EntityTypes}.
 */
final class Mobs {
	static final EntityType<Cow> COW = get("cow");
	static final EntityType<Creeper> CREEPER = get("creeper");
	static final EntityType<Donkey> DONKEY = get("donkey");
	static final EntityType<Mob> ELDER_GUARDIAN = get("elder_guardian");
	static final EntityType<Mob> PIG = get("pig");
	static final EntityType<Villager> VILLAGER = get("villager");
	static final EntityType<Mob> WARDEN = get("warden");
	static final EntityType<Mob> WITHER = get("wither");
	static final EntityType<Wolf> WOLF = get("wolf");
	static final EntityType<Zombie> ZOMBIE = get("zombie");

	private Mobs() {
	}

	@SuppressWarnings("unchecked")
	private static <T extends Entity> EntityType<T> get(String name) {
		return (EntityType<T>) BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.withDefaultNamespace(name))
				.orElseThrow(() -> new IllegalStateException("No mob called " + name));
	}
}
