package com.wdiscute.starcatcher.datagen;

import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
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
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(entry.key());

        for (DeferredHolder<Block, ? extends Block> entry : SCBlocks.FISH_PLAQUES.getEntries())
            tag(BlockTags.MINEABLE_WITH_AXE).add(entry.key());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(SCBlocks.AQUARIUM.key())
                .add(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.key())
                .add(SCBlocks.TROPHY_DIAMOND.key())
                .add(SCBlocks.TROPHY_EMERALD.key())
                .add(SCBlocks.TROPHY_GOLD.key())
                .add(SCBlocks.TROPHY_IRON.key())
                .add(SCBlocks.TROPHY_COPPER.key());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(SCBlocks.STAND.key())
                .add(SCBlocks.DISPLAY.key())
                .add(SCBlocks.FISH_CRATE.key())
                .add(SCBlocks.MORA_JAI_BOX.key())
                .add(SCBlocks.FISH_OF_THE_DAY_CALENDAR.key())
                .add(SBBlocks.SELLING_BIN.key())
        ;

        //dyed tackle boxes and hats
        for (DyeColor color : DyeColor.values())
            tag(BlockTags.create(Utils.rl("c", "dyed/" + color.getName())))
                    .add(ResourceKey.create(Registries.BLOCK, Starcatcher.rl("tackle_box_" + color.getName())))
                    .add(ResourceKey.create(Registries.BLOCK, Starcatcher.rl("fisherman_hat_" + color.getName())));

        //multiblocks
        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED)
                .add(SCBlocks.STAND.getKey())
                .add(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.getKey());
    }
}
