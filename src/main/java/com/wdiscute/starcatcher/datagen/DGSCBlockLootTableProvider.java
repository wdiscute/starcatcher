package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.blocks.clam.ClamBlock;
import com.wdiscute.starcatcher.blocks.stand.StandBlock;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCBlockLootTableProvider extends BlockLootSubProvider
{
    public DGSCBlockLootTableProvider(LootTableSubProvider.Context output)
    {
        super(
                Set.of(),
                FeatureFlags.REGISTRY.allFlags(),
                output
        );
    }

    @Override
    protected void generate()
    {
        //keeps enchantments and name
        HATS.getEntries().forEach(o ->
                add(o.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                        .when(ExplosionCondition.survivesExplosion())
                        .add(LootItem.lootTableItem(o.get())
                                .apply(
                                        CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                ))))
        );
        TACKLE_BOXES.getEntries().forEach(o ->
                add(o.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(o.get())
                                .apply(
                                        CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                                .include(DataComponents.CUSTOM_NAME)
                                                .include(DataComponents.LOCK)
                                                .include(DataComponents.CONTAINER_LOOT)
                                                .include(SCDataComponents.TACKLE_BOX_FISHES.get())
                                                .include(SCDataComponents.TACKLE_BOX_ITEMS.get())
                                )))
                )
        );

        FISH_PLAQUES.getEntries().forEach(o -> dropSelf(o.get()));

        dropSelf(AQUARIUM.get());

        //keeps the fish and name
        add(FISH_CRATE.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(FISH_CRATE.get())
                        .apply(CopyComponentsFunction
                                .copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(DataComponents.CUSTOM_NAME)
                                .include(SCDataComponents.FISH_CRATE_FISHES.get())
                        ))));

        //keeps the puzzle, treasure and name
        add(MORA_JAI_BOX.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(MORA_JAI_BOX.get())
                        .apply(CopyComponentsFunction
                                .copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(DataComponents.CUSTOM_NAME)
                                .include(SCDataComponents.MORA_JAI.get())
                                .include(SCDataComponents.MORA_JAI_TREASURE.get())
                        ))));

        dropSelf(DISPLAY.get());

        add(TROPHY_COPPER.get(), dropSelfAlways(TROPHY_COPPER.get()));
        add(TROPHY_IRON.get(), dropSelfAlways(TROPHY_IRON.get()));
        add(TROPHY_GOLD.get(), dropSelfAlways(TROPHY_GOLD.get()));
        add(TROPHY_EMERALD.get(), dropSelfAlways(TROPHY_EMERALD.get()));
        add(TROPHY_DIAMOND.get(), dropSelfAlways(TROPHY_DIAMOND.get()));

        add(CLAM.get(), dropSelfWithCaughtFishInfo(CLAM.get()));
        add(CONCH.get(), dropSelfWithCaughtFishInfo(CONCH.get()));

        //golden pearl when golden
        add(PEARL_BLOCK.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .when(ExplosionCondition.survivesExplosion())
                .add(LootItem.lootTableItem(PEARL_BLOCK.get())
                        .apply(SetComponentsFunction
                                .setComponent(SCDataComponents.CAUGHT_FISH_INFO.get(), CaughtFishInfo.GOLDEN)
                                .when(MatchBlock.blockMatches(blocks, PEARL_BLOCK.get(),
                                        StatePropertiesPredicate.Builder.properties().hasProperty(ClamBlock.GOLDEN, true)))
                        ))));

        dropSelf(FISH_OF_THE_DAY_CALENDAR.get());

        //one drop per multiblock, explosions never delete it
        add(STAND.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(STAND.get())
                        .when(MatchBlock.blockMatches(blocks, STAND.get(),
                                StatePropertiesPredicate.Builder.properties().hasProperty(StandBlock.PART, StandBlock.StandPart.BOTTOM_LEFT)))
                )));
    }

    //explosions never delete the drop
    LootTable.Builder dropSelfAlways(Block block)
    {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(block)));
    }

    LootTable.Builder dropSelfWithCaughtFishInfo(Block block)
    {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .when(ExplosionCondition.survivesExplosion())
                .add(LootItem.lootTableItem(block)
                        .apply(CopyComponentsFunction
                                .copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(SCDataComponents.CAUGHT_FISH_INFO.get())
                        )));
    }

    @Override
    protected Iterable<Block> getKnownBlocks()
    {
        List<Block> list = new ArrayList<>();
        list.addAll(HATS.getEntries().stream().map(Holder::value).toList());
        list.addAll(TACKLE_BOXES.getEntries().stream().map(Holder::value).toList());
        list.addAll(FISH_PLAQUES.getEntries().stream().map(Holder::value).toList());

        list.add(TROPHY_COPPER.get());
        list.add(TROPHY_IRON.get());
        list.add(TROPHY_GOLD.get());
        list.add(TROPHY_EMERALD.get());
        list.add(TROPHY_DIAMOND.get());

        list.add(AQUARIUM.get());
        list.add(FISH_CRATE.get());
        list.add(MORA_JAI_BOX.get());
        list.add(DISPLAY.get());

        list.add(CLAM.get());
        list.add(CONCH.get());
        list.add(PEARL_BLOCK.get());

        list.add(FISH_OF_THE_DAY_CALENDAR.get());
        list.add(STAND.get());
        return list::iterator;
    }
}
