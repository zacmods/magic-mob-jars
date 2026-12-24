package com.zacmods.mobjars;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Magic Mob Jars for NeoForge: catch a mob in a jar, carry it in your inventory, let it out somewhere else.
 *
 * <p>This copy is for Minecraft 1.21.11 and older. It's the same as {@code src/main/java/.../MobJars.java} except
 * for how the jars' item properties are given to NeoForge.
 *
 * <p>Only this class and {@code client/MobJarsClient} are NeoForge-specific. Catching, releasing and everything else
 * comes from the Fabric version's code in {@code ../src/main/java}, so every version behaves the same.
 *
 * <ul>
 *   <li>Amethyst Jar (glass bottle + amethyst shards): works once, then shatters.</li>
 *   <li>Echo Jar (Amethyst Jar + echo shard): comes back empty, ready to use again.</li>
 * </ul>
 */
@Mod(MobJars.MOD_ID)
public final class MobJars {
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

	private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

	static {
		DATA_COMPONENTS.register("jarred_mob", () -> JARRED_MOB);
	}

	public static final DeferredItem<MobJarItem> AMETHYST_JAR = jar("amethyst_jar", false);
	public static final DeferredItem<MobJarItem> ECHO_JAR = jar("echo_jar", true);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static DeferredItem<MobJarItem> jar(String name, boolean reusable) {
		// Before Minecraft 26.1, not every NeoForge build can adjust the properties it makes, so they're passed in.
		return ITEMS.registerItem(name, properties -> new MobJarItem(properties, reusable), new Item.Properties().stacksTo(EMPTY_STACK_SIZE));
	}

	public MobJars(IEventBus modBus) {
		DATA_COMPONENTS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener(MobJars::addToCreativeTab);

		// Catching runs before the mob's own right-click (a villager's trades, getting on a horse), but after
		// every other mod's check, so land-claim mods can still protect someone's animals. A mod that cancels
		// the click stops it before it gets here.
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MobJars::onRightClickEntity);
	}

	private static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
		Player player = event.getEntity();
		InteractionResult result = Catching.onUseEntity(player, player.level(), event.getHand(), event.getTarget());

		if (result != InteractionResult.PASS) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(AMETHYST_JAR);
			event.accept(ECHO_JAR);
		}
	}
}
