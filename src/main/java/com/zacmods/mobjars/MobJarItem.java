package com.zacmods.mobjars;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** A jar, empty or with a mob inside. Catching is in {@link Catching}, letting out is in {@link Releasing}. */
public class MobJarItem extends Item {
	private final boolean reusable;

	public MobJarItem(Properties properties, boolean reusable) {
		super(properties);
		this.reusable = reusable;
	}

	/** True for the Echo Jar, which comes back empty. The Amethyst Jar shatters when the mob gets out. */
	public boolean isReusable() {
		return reusable;
	}

	public static boolean isFilled(ItemStack stack) {
		return stack.has(MobJars.JARRED_MOB);
	}

	/** One jar like {@code empty}, with the mob inside. */
	public static ItemStack fill(ItemStack empty, JarredMob mob) {
		ItemStack filled = empty.copyWithCount(1);
		filled.set(MobJars.JARRED_MOB, mob);
		filled.set(DataComponents.MAX_STACK_SIZE, 1);
		return filled;
	}

	/** The same jar with nothing in it. It stacks with other empty jars again. */
	public static ItemStack emptied(ItemStack filled) {
		ItemStack empty = filled.copyWithCount(1);
		empty.remove(MobJars.JARRED_MOB);
		// Setting the normal size (instead of removing it) makes the jar identical to a fresh one.
		empty.set(DataComponents.MAX_STACK_SIZE, new ItemStack(filled.getItem()).getMaxStackSize());
		return empty;
	}

	@Override
	public Component getName(ItemStack stack) {
		JarredMob mob = stack.get(MobJars.JARRED_MOB);
		return mob == null ? super.getName(stack) : Component.translatable("item.zacs_mob_jars.filled", mob.name(), super.getName(stack));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!isFilled(context.getItemInHand())) {
			return InteractionResult.PASS;
		}

		if (context.getLevel() instanceof ServerLevel level) {
			return context.getPlayer() instanceof ServerPlayer player ? Releasing.release(level, player, context) : InteractionResult.FAIL;
		}

		return InteractionResult.SUCCESS;
	}
}
