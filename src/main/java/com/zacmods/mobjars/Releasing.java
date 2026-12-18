package com.zacmods.mobjars;

import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

/** Letting a mob out of a jar. If anything goes wrong, the mob stays safely inside. */
public final class Releasing {
	private Releasing() {
	}

	static InteractionResult release(ServerLevel level, ServerPlayer player, UseOnContext context) {
		InteractionHand hand = context.getHand();
		ItemStack jar = context.getItemInHand();
		JarredMob contents = jar.get(MobJars.JARRED_MOB);

		if (contents == null || !(jar.getItem() instanceof MobJarItem jarItem)) {
			return InteractionResult.PASS;
		}

		if (!player.mayUseItemAt(context.getClickedPos().relative(context.getClickedFace()), context.getClickedFace(), jar)) {
			return InteractionResult.FAIL;
		}

		Mob mob = recreate(level, contents);

		if (mob == null) {
			return refuse(player, "message.zacs_mob_jars.unknown", contents);
		}

		// Peaceful removes monsters the moment they appear, which would waste the jar and the mob.
		if (level.getDifficulty() == Difficulty.PEACEFUL && !mob.getType().isAllowedInPeaceful()) {
			return refuse(player, "message.zacs_mob_jars.peaceful", contents);
		}

		Vec3 spot = standingSpot(level, context, mob);
		float facingPlayer = player.getYRot() + 180.0F;
		mob.snapTo(spot.x, spot.y, spot.z, facingPlayer, 0.0F);
		mob.setYHeadRot(facingPlayer);
		mob.setYBodyRot(facingPlayer);

		if (!level.noCollision(mob, mob.getBoundingBox().deflate(0.01))) {
			return refuse(player, "message.zacs_mob_jars.no_room", contents);
		}

		if (!level.addFreshEntity(mob)) {
			return refuse(player, "message.zacs_mob_jars.unknown", contents);
		}

		Effects.released(level, mob, jarItem.isReusable());
		player.awardStat(Stats.ITEM_USED.get(jarItem));
		player.getCooldowns().addCooldown(jar, Catching.COOLDOWN_TICKS);
		// Swapping the held item (instead of shrinking it) matters in creative mode, where a shrunken item is put back.
		player.setItemInHand(hand, jarItem.isReusable() ? MobJarItem.emptied(jar) : ItemStack.EMPTY);
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult refuse(ServerPlayer player, String message, JarredMob contents) {
		player.sendOverlayMessage(Component.translatable(message, contents.name()));
		return InteractionResult.FAIL;
	}

	private static @Nullable Mob recreate(ServerLevel level, JarredMob contents) {
		Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(contents.type());

		// Checked again here in case the list changed while the mob was in the jar, or the jar came from a command.
		if (type.isEmpty() || type.get().builtInRegistryHolder().is(MobJars.CANNOT_JAR)) {
			return null;
		}

		Entity entity = type.get().create(level, EntitySpawnReason.LOAD);

		if (!(entity instanceof Mob mob)) {
			return null;
		}

		try (ProblemReporter.ScopedCollector problems = new ProblemReporter.ScopedCollector(MobJars.LOGGER)) {
			mob.load(TagValueInput.create(problems, level.registryAccess(), contents.data().copy()));
		} catch (RuntimeException e) {
			MobJars.LOGGER.error("Couldn't let a {} out of its jar", contents.type(), e);
			return null;
		}

		// A jar copied in creative mode holds the same mob twice. The second one becomes its own animal.
		for (ServerLevel world : level.getServer().getAllLevels()) {
			if (world.getEntity(mob.getUUID()) != null) {
				mob.setUUID(UUID.randomUUID());
				break;
			}
		}

		mob.setDeltaMovement(Vec3.ZERO);
		mob.resetFallDistance();

		// Monsters normally vanish when you walk away. One you went to the trouble of moving stays put.
		if (mob instanceof Enemy) {
			mob.setPersistenceRequired();
		}

		return mob;
	}

	/** Where the mob's feet go: against the face that was clicked, far enough out that wide mobs don't end up in the wall. */
	private static Vec3 standingSpot(ServerLevel level, UseOnContext context, Mob mob) {
		BlockPos clicked = context.getClickedPos();
		Direction face = context.getClickedFace();

		// Tall grass, flowers and the like: the mob goes in the same spot.
		if (level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()) {
			return Vec3.atBottomCenterOf(clicked);
		}

		BlockPos next = clicked.relative(face);
		Vec3 spot = Vec3.atBottomCenterOf(next);

		if (face == Direction.DOWN) {
			return new Vec3(spot.x, clicked.getY() - mob.getBbHeight(), spot.z);
		}

		double extra = Math.max(0.0, (mob.getBbWidth() - 1.0) / 2.0);
		return spot.add(face.getStepX() * extra, 0.0, face.getStepZ() * extra);
	}
}
