# Mending Exploration

A server-authoritative Fabric mod that makes Mending an exploration reward:

- Librarians cannot generate Mending-book trades.
- Every newly generated woodland mansion has one dedicated Mending chest in its entrance hall.
- Selected structure containers gain an independent, configurable-in-source chance to contain one Mending book.

Clients joining a modded server should install the same mod for the normal Fabric handshake and resource behavior.

## Version assumptions

This release targets **Minecraft Java Edition 26.2**, **Fabric Loader 0.19.3**, **Fabric API 0.155.2+26.2**, **Loom 1.17.16**, **Gradle 9.5.1**, and **Java 25**.

Minecraft 26.1 made villager trades data-driven and removed the old obfuscation/mapping workflow; 26.2 retains that model and adds further platform changes. This project deliberately targets 26.2 and is not binary-compatible with 26.1.2 or earlier. Dependency versions are pinned in `gradle.properties`.

## Design

### Villager trades

`data/minecraft/tags/enchantment/tradeable.json` uses Fabric's additive tag-removal extension to remove `minecraft:mending` from the vanilla `minecraft:tradeable` enchantment tag. Both ordinary and trade-rebalance librarian book trades draw from this tag, so the rule is applied without a mixin and without removing other treasure enchantments.

### Woodland mansion guarantee

The mod overrides only the always-present `woodland_mansion/entrance.nbt` structure template. It adds one clearly discoverable chest near the inside wall. That chest uses a dedicated loot table containing exactly one Mending book. It does not modify the ordinary woodland-mansion chest table, so it cannot create one guaranteed book per ordinary chest.

Only mansions generated after installing the mod receive this chest. Already-generated chunks are unchanged. A different mod or data pack that replaces the same entrance template will conflict by normal resource-pack priority rules.

### Extra structure loot

Fabric's `LootTableEvents.MODIFY` appends a small independent pool to built-in loot tables. Vanilla tables are not replaced, preserving compatibility with other additive loot mods and data packs. Chances are per eligible container:

| Structure/table group | Chance |
| --- | ---: |
| Dungeon | 2% |
| Abandoned mineshaft | 2% |
| Desert pyramid | 4% |
| Shipwreck supply/map | 2% |
| Shipwreck treasure | 4% |
| Nether fortress | 4% |
| Bastion bridge/stable/other | 5% |
| Bastion treasure | 7% |
| Stronghold corridor/crossing | 3% |
| Stronghold library | 8% |
| End city | 10% |
| Trial chamber ordinary containers | 4% |
| Trial chamber reward | 5% |
| Trial chamber ominous reward | 7% |
| Ancient city | 12% |

Change these values in `MendingExploration.STRUCTURE_CHANCES`, then rebuild.

## Build

Windows:

```text
gradlew.bat build
```

macOS/Linux:

```text
./gradlew build
```

The supplied distributable is `build/libs/mending-exploration-1.1.0+mc26.2.jar`. A normal local build writes `build/libs/mending-exploration-1.1.0.jar`. Install it with the matching Fabric Loader and Fabric API.

## Testing checklist

Use a disposable world with cheats enabled.

1. Run `gradlew.bat runServer` (or `./gradlew runServer`) and accept the development server EULA when prompted.
2. Create or summon fresh librarians at each profession level and cycle many offers. Confirm no enchanted-book offer contains Mending. Repeat with the trade-rebalance experiment enabled if that experiment is available in the target build.
3. Use `/locate structure minecraft:mansion`, travel far enough to generate a new mansion, and inspect the entrance hall. Confirm exactly one added chest exists and contains exactly one Mending book.
4. Generate fresh examples of each listed structure. Use `/loot give @s loot <table>` repeatedly for quick probability smoke tests (for example, `minecraft:chests/ancient_city`), and confirm Mending appears at approximately the documented rate.
5. Confirm ordinary vanilla loot is still present and a second additive loot mod can modify the same table.
6. Restart the server and reopen previously generated containers to confirm loot does not reroll.

For deterministic validation during development, temporarily set one selected chance to `1.0f`, rebuild, generate a new container, verify the book, then restore the documented value.

## License

MIT
