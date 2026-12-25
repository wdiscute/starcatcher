package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.blocks.clam.ClamBlock;
import com.wdiscute.starcatcher.blocks.stand.StandBlock;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCBlockLootTableProvider extends BlockLootSubProvider
{
    protected DGSCBlockLootTableProvider()
    {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate()
    {
        //enchantments and name are kept in HatBlock#getDrops
        HATS.getEntries().forEach(o -> dropSelf(o.get()));

        //name and contents are kept in TackleBoxBlock#getDrops
        TACKLE_BOXES.getEntries().forEach(o -> add(o.get(), dropSelfAlways(o.get())));

        FISH_PLAQUES.getEntries().forEach(o -> dropSelf(o.get()));

        dropSelf(AQUARIUM.get());

        //fish and name are kept in FishCrateBlock#getDrops
        add(FISH_CRATE.get(), dropSelfAlways(FISH_CRATE.get()));

        //puzzle, treasure and name are kept in MoraJaiBlock#getDrops
        add(MORA_JAI_BOX.get(), dropSelfAlways(MORA_JAI_BOX.get()));

        dropSelf(DISPLAY.get());

        add(TROPHY_COPPER.get(), dropSelfAlways(TROPHY_COPPER.get()));
        add(TROPHY_IRON.get(), dropSelfAlways(TROPHY_IRON.get()));
        add(TROPHY_GOLD.get(), dropSelfAlways(TROPHY_GOLD.get()));
        add(TROPHY_EMERALD.get(), dropSelfAlways(TROPHY_EMERALD.get()));
        add(TROPHY_DIAMOND.get(), dropSelfAlways(TROPHY_DIAMOND.get()));

        //size and percentile are kept in ClamBlock#getDrops and ConchBlock#getDrops
        dropSelf(CLAM.get());
        dropSelf(CONCH.get());

        //golden pearl when golden
        ItemStack goldenPearl = new ItemStack(PEARL_BLOCK.get());
        SCDataComponents.set(goldenPearl, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
        add(PEARL_BLOCK.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .when(ExplosionCondition.survivesExplosion())
                .add(LootItem.lootTableItem(PEARL_BLOCK.get())
                        .apply(SetNbtFunction.setTag(goldenPearl.getTag())
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(PEARL_BLOCK.get())
                                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(ClamBlock.GOLDEN, true)))
                        ))));

        dropSelf(FISH_OF_THE_DAY_CALENDAR.get());

        //one drop per multiblock, explosions never delete it
        add(STAND.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(STAND.get())
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(STAND.get())
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(StandBlock.PART, StandBlock.StandPart.BOTTOM_LEFT)))
                )));
    }

    //explosions never delete the drop
    LootTable.Builder dropSelfAlways(Block block)
    {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(block)));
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
