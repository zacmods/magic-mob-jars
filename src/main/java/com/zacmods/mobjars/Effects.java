package com.zacmods.mobjars;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/** Sounds and particles, all vanilla ones. */
final class Effects {
	private Effects() {
	}

	static void caught(ServerLevel level, Entity mob) {
		puff(level, mob, ParticleTypes.POOF);
		sound(level, mob, "item.bottle.fill", 1.0F, 0.8F);
		sound(level, mob, "block.amethyst_block.chime", 1.0F, 1.2F);
	}

	static void released(ServerLevel level, Entity mob, boolean reusable) {
		puff(level, mob, reusable ? ParticleTypes.SCULK_SOUL : ParticleTypes.POOF);
		sound(level, mob, reusable ? "item.bottle.empty" : "block.glass.break", 1.0F, 1.0F);
	}

	private static void puff(ServerLevel level, Entity mob, SimpleParticleType particle) {
		double spread = mob.getBbWidth() / 3.0;
		level.sendParticles(particle, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0, mob.getZ(), 12, spread, mob.getBbHeight() / 4.0, spread, 0.02);
	}

	private static void sound(ServerLevel level, Entity mob, String name, float volume, float pitch) {
		BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.withDefaultNamespace(name))
				.ifPresent(sound -> level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, SoundSource.PLAYERS, volume, pitch));
	}
}
