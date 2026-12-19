package com.zacmods.mobjars;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;

/** Putting a mob in a jar. */
public final class Catching {
	/** Short pause after each use (20 ticks = 1 second), so a slightly long click doesn't let the mob straight back out. */
	static final int COOLDOWN_TICKS = 8;

	/** Far more than any normal mob needs. Stops overstuffed mobs from making an item too big to send to players. */
	private static final int MAX_DATA_BYTES = 256 * 1024;

	private Catching() {
	}

	public static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity) {
		ItemStack held = player.getItemInHand(hand);

		if (!(held.getItem() instanceof MobJarItem) || MobJarItem.isFilled(held) || !(entity instanceof Mob mob)
				|| player.isSpectator() || !player.getAbilities().mayBuild) {
			return InteractionResult.PASS;
		}

		if (player.getCooldowns().isOnCooldown(held)) {
			return InteractionResult.FAIL;
		}

		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS; // tells the server, which makes the real decision
		}

		return catchMob(serverLevel, serverPlayer, hand, mob);
	}

	private static InteractionResult catchMob(ServerLevel level, ServerPlayer player, InteractionHand hand, Mob mob) {
		Component refusal = whyNot(player, mob);

		if (refusal != null) {
			player.sendOverlayMessage(refusal);
			return InteractionResult.FAIL;
		}

		Component name = mob.getName().copy();
		CompoundTag data = save(level, mob);

		if (data == null) {
			player.sendOverlayMessage(Component.translatable("message.zacs_mob_jars.too_much", name));
			return InteractionResult.FAIL;
		}

		ItemStack held = player.getItemInHand(hand);
		ItemStack filled = MobJarItem.fill(held, new JarredMob(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), name, data));

		Effects.caught(level, mob);
		letGo(mob);
		mob.discard();

		player.awardStat(Stats.ITEM_USED.get(held.getItem()));
		player.getCooldowns().addCooldown(filled, COOLDOWN_TICKS);
		giveFilledJar(player, hand, held, filled);
		return InteractionResult.SUCCESS;
	}

	/** Why this mob can't go in a jar, or null if it can. */
	static @Nullable Component whyNot(Player player, Mob mob) {
		Component name = mob.getName();

		if (!mob.isAlive() || mob.isRemoved()) {
			return Component.translatable("message.zacs_mob_jars.not_this", name);
		}

		if (mob.getType().builtInRegistryHolder().is(MobJars.CANNOT_JAR)) {
			return Component.translatable("message.zacs_mob_jars.too_powerful", name);
		}

		// Map makers and server shops use invulnerable mobs. A creaking tied to its heart crumbles without it.
		if ((mob.isInvulnerable() && !player.isCreative()) || (mob instanceof Creaking creaking && creaking.isHeartBound())) {
			return Component.translatable("message.zacs_mob_jars.not_this", name);
		}

		if (mob instanceof OwnableEntity pet && pet.getOwnerReference() != null
				&& !pet.getOwnerReference().getUUID().equals(player.getUUID())) {
			return Component.translatable("message.zacs_mob_jars.not_yours", name);
		}

		// Otherwise a donkey in a jar would be a chest that fits in one slot.
		if (mob instanceof AbstractChestedHorse animal && animal.hasChest()) {
			return Component.translatable("message.zacs_mob_jars.has_chest", name);
		}

		if ((mob instanceof AbstractVillager villager && villager.isTrading())
				|| mob.getPassengers().stream().anyMatch(Player.class::isInstance)) {
			return Component.translatable("message.zacs_mob_jars.busy", name);
		}

		return null;
	}

	/** The mob's full save data, or null if it's carrying too much. Leaves the mob as it was if it returns null. */
	private static @Nullable CompoundTag save(ServerLevel level, Mob mob) {
		// Sleeping mobs would otherwise wake up back at their old bed.
		if (mob.isSleeping()) {
			mob.stopSleeping();
		}

		CompoundTag data = write(level, mob);

		// A mob that picked up a filled jar stays out, or jars could be nested inside each other without end.
		if (data.sizeInBytes() > MAX_DATA_BYTES || data.toString().contains(MobJars.MOD_ID + ":jarred_mob")) {
			return null;
		}

		// Save again without riders, leads or claimed beds, which belong to the place it's leaving.
		letGo(mob);
		return write(level, mob);
	}

	private static CompoundTag write(ServerLevel level, Mob mob) {
		try (ProblemReporter.ScopedCollector problems = new ProblemReporter.ScopedCollector(MobJars.LOGGER)) {
			TagValueOutput output = TagValueOutput.createWithContext(problems, level.registryAccess());
			mob.saveWithoutId(output);
			return output.buildResult();
		}
	}

	private static void letGo(Mob mob) {
		mob.ejectPassengers();
		mob.stopRiding();

		if (mob.isLeashed()) {
			mob.dropLeash();
		}

		// Frees the villager's bed and workstation, so another villager can use them and this one can find new
		// ones where it's going. Its profession, level and trades stay.
		if (mob instanceof Villager villager) {
			for (MemoryModuleType<GlobalPos> place : List.of(MemoryModuleType.HOME, MemoryModuleType.JOB_SITE,
					MemoryModuleType.POTENTIAL_JOB_SITE, MemoryModuleType.MEETING_POINT)) {
				villager.releasePoi(place);
				villager.getBrain().eraseMemory(place);
			}
		}
	}

	private static void giveFilledJar(ServerPlayer player, InteractionHand hand, ItemStack held, ItemStack filled) {
		if (held.getCount() <= 1) {
			player.setItemInHand(hand, filled);
			return;
		}

		held.shrink(1);

		// Checked first because adding to a full inventory in creative mode silently deletes the item.
		if (player.getInventory().getFreeSlot() < 0 || !player.getInventory().add(filled)) {
			player.drop(filled, false, Prediction.SERVER_ONLY);
		}
	}
}
