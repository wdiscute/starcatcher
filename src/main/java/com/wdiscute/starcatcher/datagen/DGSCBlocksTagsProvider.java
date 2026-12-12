package com.wdiscute.starcatcher.datagen;

import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.concurrent.CompletableFuture;

public class DGSCBlocksTagsProvider extends BlockTagsProvider
{

    public DGSCBlocksTagsProvider(PackOutput output,
                                  CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(output, lookupProvider, Starcatcher.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        for (DeferredHolder<Block, ? extends Block> entry : SCBlocks.TACKLE_BOXES.getEntries())
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(entry.getKey());

        for (DeferredHolder<Block, ? extends Block> entry : SCBlocks.FISH_PLAQUES.getEntries())
            tag(BlockTags.MINEABLE_WITH_AXE).add(entry.getKey());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(SCBlocks.AQUARIUM.getKey());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(SCBlocks.STAND.getKey())
                .add(SCBlocks.DISPLAY.getKey())
                .add(SCBlocks.FISH_OF_THE_DAY_CALENDAR.getKey())
                .add(SBBlocks.SELLING_BIN.getKey())
        ;
    }
}
