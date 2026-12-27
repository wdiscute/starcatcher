package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Treasure;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.List;
import java.util.function.BiConsumer;

public class DGSCTreasureLootTableProvider implements LootTableSubProvider
{
    public DGSCTreasureLootTableProvider(HolderLookup.Provider registries)
    {
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output)
    {
        //empty for trash
        output.accept(Treasure.getRarityLootTable(Rarity.TRASH), LootTable.lootTable());

        //vanilla fishing treasure for each rarity
        for (Rarity rarity : List.of(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY))
        {
            output.accept(Treasure.getRarityLootTable(rarity), LootTable.lootTable()
                    .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .add(NestedLootTable.lootTableReference(BuiltInLootTables.FISHING_TREASURE))));
        }
    }
}
