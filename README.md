# Magic Mob Jars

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
- The server and every player need the mod and Fabric API (or, on Forge, the Forge jar for their Minecraft version).

## Forge

There's also a Forge version for **Minecraft 26.1 to 26.4**, in the `forge/` folder. It works the same as the Fabric
one, because it uses the same code, textures, recipes and text. Only the part that hooks into the game is Forge's own.

Each Minecraft drop needs its own jar:

| Jar | Minecraft | Forge |
|---|---|---|
| `magic-mob-jars-forge-1.0.0+26.1.jar` | 26.1, 26.1.1, 26.1.2 | 62 or newer |
| `magic-mob-jars-forge-1.0.0+26.2.jar` | 26.2 | 65 or newer |
| `magic-mob-jars-forge-1.0.0+26.3.jar` | 26.3 | 66 or newer |
| `magic-mob-jars-forge-1.0.0+26.4.jar` | 26.4, 26.4.1 | 67 or newer |

To build one yourself (Java 25), run this in the `forge/` folder. The jar lands in `forge/build/libs/`.

```
./gradlew build -Pmc=26.4
```

Use `-Pmc=26.1.2`, `26.2` or `26.3` for the other drops. `./gradlew runClient -Pmc=26.4` starts a game with the mod in it.

The `forge` workflow builds every version from 26.1 to 26.4.1 on each push, starts a server and a client with each one,
and attaches the four jars to the run.

When you change the mod, edit the files in `src/main/`: both versions pick them up. `forge/build.gradle` lists the Forge
build used for each Minecraft version, if you want to move to a newer one.

## Changing things

- **Which mobs are refused:** `src/main/resources/data/zacs_mob_jars/tags/entity_type/cannot_jar.json`. A data pack can change it too.
- **Recipes:** `src/main/resources/data/zacs_mob_jars/recipe/`
- **Text:** `src/main/resources/assets/zacs_mob_jars/lang/en_us.json`
