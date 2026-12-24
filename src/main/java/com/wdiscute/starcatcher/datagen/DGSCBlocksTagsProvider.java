package com.wdiscute.starcatcher.datagen;

import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DGSCBlocksTagsProvider extends BlockTagsProvider
{

    public DGSCBlocksTagsProvider(PackOutput output,
                                  CompletableFuture<HolderLookup.Provider> lookupProvider,
                                  @Nullable ExistingFileHelper existingFileHelper)
    {
        super(output, lookupProvider, Starcatcher.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        for (DeferredHolder<Block, ? extends Block> entry : SCBlocks.TACKLE_BOXES.getEntries())
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(entry.value());

        for (DeferredHolder<Block, ? extends Block> entry : SCBlocks.FISH_PLAQUES.getEntries())
            tag(BlockTags.MINEABLE_WITH_AXE).add(entry.value());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(SCBlocks.AQUARIUM.get())
                .add(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.get())
                .add(SCBlocks.TROPHY_DIAMOND.get())
                .add(SCBlocks.TROPHY_EMERALD.get())
                .add(SCBlocks.TROPHY_GOLD.get())
                .add(SCBlocks.TROPHY_IRON.get())
                .add(SCBlocks.TROPHY_COPPER.get());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(SCBlocks.STAND.value())
                .add(SCBlocks.DISPLAY.value())
                .add(SCBlocks.FISH_CRATE.value())
                .add(SCBlocks.MORA_JAI_BOX.value())
                .add(SCBlocks.FISH_OF_THE_DAY_CALENDAR.value())
                .add(SBBlocks.SELLING_BIN.value())
        ;

        //dyed tackle boxes and hats
        for (DyeColor color : DyeColor.values())
            tag(BlockTags.create(Utils.rl("c", "dyed/" + color.getName())))
                    .add(BuiltInRegistries.BLOCK.get(Starcatcher.rl("tackle_box_" + color.getName())))
                    .add(BuiltInRegistries.BLOCK.get(Starcatcher.rl("fisherman_hat_" + color.getName())));

        //multiblocks
        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED)
                .add(SCBlocks.STAND.get())
                .add(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.get());
    }
}
