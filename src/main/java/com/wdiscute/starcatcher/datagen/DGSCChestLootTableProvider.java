package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.function.BiConsumer;

public class DGSCChestLootTableProvider implements LootTableSubProvider
{
    public static final ResourceKey<LootTable> SHIPWRECK_HATS = ResourceKey.create(Registries.LOOT_TABLE, Starcatcher.rl("chests/shipwreck_hats"));

    public DGSCChestLootTableProvider(HolderLookup.Provider registries)
    {
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output)
    {
        //random hat, half of the time
        output.accept(SHIPWRECK_HATS, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(0.5f))
                .add(TagEntry.expandTag(SCTags.HATS))));
    }
}
