package com.zacmods.mobjars;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

/**
 * Zac's Mob Jars: catch a mob in a jar, carry it in your inventory, let it out somewhere else.
 *
 * <ul>
 *   <li>Amethyst Jar (glass bottle + amethyst shards): works once, then shatters.</li>
 *   <li>Echo Jar (Amethyst Jar + echo shard): comes back empty, ready to use again.</li>
 * </ul>
 */
public class MobJars implements ModInitializer {
	public static final String MOD_ID = "zacs_mob_jars";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** How many empty jars fit in one slot. A jar with a mob inside never stacks. */
	private static final int EMPTY_STACK_SIZE = 16;

	/** Mobs that can't be put in any jar. Edit data/zacs_mob_jars/tags/entity_type/cannot_jar.json to change it. */
	public static final TagKey<EntityType<?>> CANNOT_JAR = TagKey.create(Registries.ENTITY_TYPE, id("cannot_jar"));

	/** The mob inside a jar. An empty jar doesn't have this. */
	public static final DataComponentType<JarredMob> JARRED_MOB = DataComponentType.<JarredMob>builder()
			.persistent(JarredMob.CODEC)
			.networkSynchronized(JarredMob.STREAM_CODEC)
			.build();

	public static final ResourceKey<Item> AMETHYST_JAR_KEY = ResourceKey.create(Registries.ITEM, id("amethyst_jar"));
	public static final MobJarItem AMETHYST_JAR =
			new MobJarItem(new Item.Properties().stacksTo(EMPTY_STACK_SIZE).setId(AMETHYST_JAR_KEY), false);

	public static final ResourceKey<Item> ECHO_JAR_KEY = ResourceKey.create(Registries.ITEM, id("echo_jar"));
	public static final MobJarItem ECHO_JAR =
			new MobJarItem(new Item.Properties().stacksTo(EMPTY_STACK_SIZE).setId(ECHO_JAR_KEY), true);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("jarred_mob"), JARRED_MOB);
		Registry.register(BuiltInRegistries.ITEM, AMETHYST_JAR_KEY, AMETHYST_JAR);
		Registry.register(BuiltInRegistries.ITEM, ECHO_JAR_KEY, ECHO_JAR);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
			output.accept(AMETHYST_JAR);
			output.accept(ECHO_JAR);
		});

		// Catching runs before the mob's own right-click (a villager's trades, getting on a horse), but after
		// every other mod's check, so land-claim mods can still protect someone's animals.
		Identifier last = id("after_other_mods");
		UseEntityCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, last);
		UseEntityCallback.EVENT.register(last, (player, level, hand, entity, hit) -> Catching.onUseEntity(player, level, hand, entity));
	}
}
