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

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import com.zacmods.mobjars.client.MobJarsClient;

/**
 * Magic Mob Jars for Forge: catch a mob in a jar, carry it in your inventory, let it out somewhere else.
 *
 * <p>This copy is for Minecraft 1.21.6 to 1.21.8. It's the same as {@code src/main/java/.../MobJars.java} except
 * for where it listens for the creative tab being filled in.
 *
 * <p>Only this class and {@code client/MobJarsClient} are Forge-specific. Catching, releasing and everything else
 * comes from the Fabric version's code in {@code ../src/main/java}, so both versions behave the same.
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
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);

	static {
		DATA_COMPONENTS.register("jarred_mob", () -> JARRED_MOB);
	}

	public static final RegistryObject<MobJarItem> AMETHYST_JAR = jar("amethyst_jar", false);
	public static final RegistryObject<MobJarItem> ECHO_JAR = jar("echo_jar", true);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static RegistryObject<MobJarItem> jar(String name, boolean reusable) {
		return ITEMS.register(name, () -> new MobJarItem(new Item.Properties().stacksTo(EMPTY_STACK_SIZE).setId(ITEMS.key(name)), reusable));
	}

	public MobJars(FMLJavaModLoadingContext context) {
		BusGroup modBus = context.getModBusGroup();
		DATA_COMPONENTS.register(modBus);
		ITEMS.register(modBus);

		// Before Minecraft 1.21.9, Forge sends this event on the mod's own bus.
		BuildCreativeModeTabContentsEvent.getBus(modBus).addListener(MobJars::addToCreativeTab);

		// Catching runs before the mob's own right-click (a villager's trades, getting on a horse), but after
		// every other mod's check, so land-claim mods can still protect someone's animals. A mod that cancels
		// the click stops it before it gets here.
		PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(Priority.LOWEST, event -> {
			Player player = event.getEntity();
			InteractionResult result = Catching.onUseEntity(player, player.level(), event.getHand(), event.getTarget());

			if (result == InteractionResult.PASS) {
				return false;
			}

			event.setCancellationResult(result);
			return true;
		});

		if (FMLEnvironment.dist == Dist.CLIENT) {
			MobJarsClient.init();
		}
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(AMETHYST_JAR);
			event.accept(ECHO_JAR);
		}
	}
}
