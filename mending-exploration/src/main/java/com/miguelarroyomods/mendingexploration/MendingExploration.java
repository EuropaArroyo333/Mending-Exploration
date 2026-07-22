package com.miguelarroyomods.mendingexploration;

import java.util.Map;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class MendingExploration implements ModInitializer {
    public static final String MOD_ID = "mending_exploration";

    private static final ResourceKey<LootTable> MENDING_BOOK = key(MOD_ID, "chests/mending_book");

    // Chance per container. More dangerous and later-game locations are intentionally better.
    private static final Map<ResourceKey<LootTable>, Float> STRUCTURE_CHANCES = Map.ofEntries(
        entry("simple_dungeon", 0.02f),
        entry("abandoned_mineshaft", 0.02f),
        entry("desert_pyramid", 0.04f),
        entry("shipwreck_supply", 0.02f),
        entry("shipwreck_map", 0.02f),
        entry("shipwreck_treasure", 0.04f),
        entry("nether_bridge", 0.04f),
        entry("bastion_bridge", 0.05f),
        entry("bastion_hoglin_stable", 0.05f),
        entry("bastion_other", 0.05f),
        entry("bastion_treasure", 0.07f),
        entry("stronghold_corridor", 0.03f),
        entry("stronghold_crossing", 0.03f),
        entry("stronghold_library", 0.08f),
        entry("end_city_treasure", 0.10f),
        entry("trial_chambers/entrance", 0.04f),
        entry("trial_chambers/corridor", 0.04f),
        entry("trial_chambers/intersection", 0.04f),
        entry("trial_chambers/intersection_barrel", 0.04f),
        entry("trial_chambers/supply", 0.04f),
        entry("trial_chambers/reward", 0.05f),
        entry("trial_chambers/reward_ominous", 0.07f),
        entry("ancient_city", 0.12f)
    );

    @Override
    public void onInitialize() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) {
                return;
            }

            Float chance = STRUCTURE_CHANCES.get(key);
            if (chance == null) {
                return;
            }

            tableBuilder.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(NestedLootTable.lootTableReference(MENDING_BOOK)));
        });
    }

    private static Map.Entry<ResourceKey<LootTable>, Float> entry(String path, float chance) {
        return Map.entry(key("minecraft", "chests/" + path), chance);
    }

    private static ResourceKey<LootTable> key(String namespace, String path) {
        return ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(namespace, path));
    }
}
