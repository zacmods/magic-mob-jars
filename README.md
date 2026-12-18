# Zac's Mob Jars

By **ZacMods**. A Fabric mod for **Minecraft 26.4** that lets you put a mob in a jar, carry it in your inventory, and let it out somewhere else.

| Jar | Recipe | Uses |
|---|---|---|
| **Amethyst Jar** | Glass bottle with an amethyst shard above, below, left and right | One. It shatters when the mob gets out |
| **Echo Jar** | Amethyst Jar + echo shard, anywhere in the grid | Unlimited. You get the empty jar back |

- **Right-click a mob** with an empty jar to catch it.
- **Right-click a block** with a full jar to let it out.

The mob comes back exactly as it was: health, name, colour, age, owner, gear and trades. You can add an echo shard to an Amethyst Jar that already has a mob in it.

## What can't go in a jar

- The Wither, Ender Dragon, Warden and Elder Guardian
- Pets and horses that belong to someone else
- Donkeys, mules and llamas wearing a chest (take the chest off first)
- A mob holding a full jar
- A villager who is trading, or an animal someone is riding
- Invulnerable mobs, and creakings tied to a Creaking Heart

A mob also stays in its jar if there's no room for it, or if it's a monster and the world is on Peaceful.

## Good to know

- Monsters you let out don't despawn.
- A villager gives up its old bed and workstation when caught, and finds new ones where you let it out.
- If a full jar is destroyed, for example in lava, the mob is lost with it.
- The server and every player need the mod and Fabric API.

## Changing things

- **Which mobs are refused:** `src/main/resources/data/zacs_mob_jars/tags/entity_type/cannot_jar.json`. A data pack can change it too.
- **Recipes:** `src/main/resources/data/zacs_mob_jars/recipe/`
- **Text:** `src/main/resources/assets/zacs_mob_jars/lang/en_us.json`
