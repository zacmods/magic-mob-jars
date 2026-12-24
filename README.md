# Magic Mob Jars

By **ZacMods**. A mod for **Minecraft 26.1 to 26.4** (Fabric, Forge and NeoForge) that lets you put a mob in a jar, carry it in your inventory, and let it out somewhere else.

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
- The server and every player need the mod and Fabric API (or, on Forge or NeoForge, that loader's jar for their Minecraft version).

## Fabric

Each Minecraft drop needs its own jar. Every one needs Fabric API for the same Minecraft version.

| Jar | Minecraft |
|---|---|
| `magic-mob-jars-1.0.0+26.1.jar` | 26.1, 26.1.1, 26.1.2 |
| `magic-mob-jars-1.0.0+26.2.jar` | 26.2 |
| `magic-mob-jars-1.0.0+26.3.jar` | 26.3 |
| `magic-mob-jars-1.0.0+26.4.jar` | 26.4, 26.4.1 |

To build one yourself (Java 25), run this in the main folder. The jar lands in `build/libs/`.

```
./gradlew build -Pmc=26.4
```

Use `-Pmc=26.1.2`, `26.2` or `26.3` for the other drops. `./gradlew runClient -Pmc=26.4` starts a game with the mod in it.

The `build` workflow runs on each push. For every version from 26.1 to 26.4.1 it runs the game tests (catching and
letting out mobs in a real server and with real clicks in a real client), starts a real Fabric server with the jar
players would download, and attaches the four jars to the run. `build.gradle` lists the Fabric API used for each
Minecraft version.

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

When you change the mod, edit the files in `src/main/`: every version picks them up. `forge/build.gradle` lists the Forge
build used for each Minecraft version, if you want to move to a newer one.

## NeoForge

There's also a NeoForge version for **Minecraft 26.1 to 26.4**, in the `neoforge/` folder. Like the Forge one, it uses
the same code, textures, recipes and text as the Fabric version. Only the part that hooks into the game is NeoForge's own.

Each Minecraft drop needs its own jar:

| Jar | Minecraft | NeoForge |
|---|---|---|
| `magic-mob-jars-neoforge-1.0.0+26.1.jar` | 26.1, 26.1.1, 26.1.2 | any 26.1 build |
| `magic-mob-jars-neoforge-1.0.0+26.2.jar` | 26.2 | any 26.2 build |
| `magic-mob-jars-neoforge-1.0.0+26.3.jar` | 26.3 | any 26.3 build |
| `magic-mob-jars-neoforge-1.0.0+26.4.jar` | 26.4, 26.4.1 | any 26.4 build |

To build one yourself (Java 25), run this in the `neoforge/` folder. The jar lands in `neoforge/build/libs/`.

```
./gradlew build -Pmc=26.4
```

Use `-Pmc=26.1.2`, `26.2` or `26.3` for the other drops. `./gradlew runClient -Pmc=26.4` starts a game with the mod in it.

The `neoforge` workflow runs on each push. For every version from 26.1 to 26.4.1 it installs a real NeoForge server,
starts it with the jar players would download, and starts a client with the mod. It attaches the four jars to the run.
`neoforge/build.gradle` lists the NeoForge build used for each Minecraft version.

Files that changed format in Minecraft 26.3 have older copies in `src/before26_3/`, which the Fabric, Forge and
NeoForge versions use for 26.1 and 26.2.

## Changing things

- **Which mobs are refused:** `src/main/resources/data/zacs_mob_jars/tags/entity_type/cannot_jar.json`. A data pack can change it too.
- **Recipes:** `src/main/resources/data/zacs_mob_jars/recipe/`
- **Text:** `src/main/resources/assets/zacs_mob_jars/lang/en_us.json`
