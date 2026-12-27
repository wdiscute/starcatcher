package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Treasure;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;

public class DGSCTreasureLootTableProvider implements LootTableSubProvider
{
    LootTableSubProvider.Context output;
    HolderGetter<LootTable> lootTables;

    public DGSCTreasureLootTableProvider(LootTableSubProvider.Context output)
    {
        this.output = output;
        this.lootTables = output.lookup(Registries.LOOT_TABLE);
    }

    @Override
    public void run()
    {
        //empty for trash
        output.accept(Treasure.getRarityLootTable(Rarity.TRASH), LootTable.lootTable());

        //vanilla fishing treasure for each rarity
        for (Rarity rarity : List.of(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY))
        {
            output.accept(Treasure.getRarityLootTable(rarity), LootTable.lootTable()
                    .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                            .add(NestedLootTable.lootTableReference(lootTables.getOrThrow(BuiltInLootTables.FISHING_TREASURE)))));
        }
    }
}
