package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.wdiscute.starcatcher.registry.SCItems.*;
import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCItemModelProvider extends ItemModelProvider
{
    public DGSCItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper)
    {
        super(output, Starcatcher.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels()
    {
        //bucket fishes
        for (DeferredHolder<Item, ? extends Item> item : BUCKETABLE_FISHES_REGISTRY.getEntries())
            simpleItem((DeferredItem<? extends Item>) item);

        //non bucket fishes
        for (DeferredHolder<Item, ? extends Item> item : NON_BUCKETABLE_FISH_REGISTRY.getEntries())
            simpleItem((DeferredItem<? extends Item>) item);

        //non fish fishes
        for (DeferredHolder<Item, ? extends Item> item : NON_FISH_FISH_REGISTRY.getEntries())
            simpleItem((DeferredItem<? extends Item>) item);

        //trash
        simpleItem(BOOT);
        simpleItem(DRIED_SEAWEED);
        simpleItem(LAVA_CRAB_CLAW);
        simpleItem(MOSSY_BOOT);
        simpleItem(OCULI);

        //items
        simpleItem(MISSINGNO);
        simpleItem(UNKNOWN_FISH);
        simpleItem(GUIDE);
        simpleItem(FISH_RADAR);
        simpleItem(FISH_BONES);
        simpleItem(PEARL);
        simpleItem(STARCAUGHT_BUCKET);
        simpleItem(STARCAUGHT_LAVA_BUCKET);
        simpleItem(STARCAUGHT_FISH);
        simpleItem(COOKED_STARCAUGHT_FISH);
        simpleItem(SETTINGS);
        simpleItem(TREASURE);

        //notes & messages
        simpleItem(LETTER);
        simpleItem(BOTTLED_LETTER);

        simpleItem(MESSAGE_IN_A_BOTTLE);
        //simpleItem(MESSAGE);

        simpleItem(BROKEN_BOTTLE);

        //hooks
        simpleItem(HOOK);
        simpleItem(AMETHYST_HOOK);
        simpleItem(SHINY_HOOK);
        simpleItem(GOLD_HOOK);
        simpleItem(MOSSY_HOOK);
        simpleItem(STONE_HOOK);
        simpleItem(SPLIT_HOOK);
        simpleItem(HEAVY_HOOK);
        simpleItem(VANILLA_HOOK);
        simpleItem(COPPER_HOOK);
        simpleItem(EXPOSED_COPPER_HOOK);
        simpleItem(WEATHERED_COPPER_HOOK);
        simpleItem(OXIDISED_COPPER_HOOK);
        simpleItem(FROZEN_HOOK);
        simpleItem(RUSTY_HOOK);
        simpleItem(WOOD_HOOK);
        simpleItem(ECHOING_HOOK);

        //bobbers
        simpleItem(BOBBER);
        simpleItem(STEADY_BOBBER);
        simpleItem(CLEAR_BOBBER);
        simpleItem(DRIPSTONE_BOBBER);
        simpleItem(VANILLA_BOBBER);
        simpleItem(LEAF_BOBBER);
        simpleItem(SLIMEY_BOBBER);
        simpleItem(GLOWING_BOBBER);
        simpleItem(GOLDEN_BOBBER);
        simpleItem(CLOUD_BOBBER);

        //baits
        simpleItem(WORM);
        simpleItem(ALMIGHTY_WORM);
        simpleItem(SEEKING_WORM);
        simpleItem(GUNPOWDER_BAIT);
        simpleItem(CHERRY_BAIT);
        simpleItem(LUSH_BAIT);
        simpleItem(SCULK_BAIT);
        simpleItem(DRIPSTONE_BAIT);
        simpleItem(MURKWATER_BAIT);
        simpleItem(LEGENDARY_BAIT);
        simpleItem(METEOROLOGICAL_BAIT);
        simpleItem(TARGETED_BAIT);

        //templates
        TEMPLATES_REGISTRY.getEntries().forEach(o -> simpleItem(((DeferredItem) o)));

        //rods
        //custom model

        simpleItem(DeferredItem.createItem(Starcatcher.rl("clam")));
        simpleItem(DeferredItem.createItem(Starcatcher.rl("conch")));

        //trophies block item
        simpleBlockItem(TROPHY_COPPER.get());
        simpleBlockItem(TROPHY_IRON.get());
        simpleBlockItem(TROPHY_GOLD.get());
        simpleBlockItem(TROPHY_EMERALD.get());
        simpleBlockItem(TROPHY_DIAMOND.get());
        simpleBlockItem(TROPHY_OF_THE_OLDER_ANGLER.get());

        //aquarium
        simpleBlockItem(AQUARIUM.get());

        //fish crate
        simpleBlockItem(FISH_CRATE.get());

        //mora jai, with the tiles and gems
        withExistingParent("mora_jai_box", modLoc("block/mora_jai_box_item"));


        //hats model, just parents to block
        simpleBlockItem(FISHERMAN_HAT_WHITE.get());
        simpleBlockItem(FISHERMAN_HAT_LIME.get());
        simpleBlockItem(FISHERMAN_HAT_ORANGE.get());
        simpleBlockItem(FISHERMAN_HAT_RED.get());
        simpleBlockItem(FISHERMAN_HAT_GRAY.get());
        simpleBlockItem(FISHERMAN_HAT_LIGHT_GRAY.get());
        simpleBlockItem(FISHERMAN_HAT_BLACK.get());
        simpleBlockItem(FISHERMAN_HAT_BROWN.get());
        simpleBlockItem(FISHERMAN_HAT_YELLOW.get());
        simpleBlockItem(FISHERMAN_HAT_PINK.get());
        simpleBlockItem(FISHERMAN_HAT_MAGENTA.get());
        simpleBlockItem(FISHERMAN_HAT_PURPLE.get());
        simpleBlockItem(FISHERMAN_HAT_BLUE.get());
        simpleBlockItem(FISHERMAN_HAT_LIGHT_BLUE.get());
        simpleBlockItem(FISHERMAN_HAT_CYAN.get());
        simpleBlockItem(FISHERMAN_HAT_GREEN.get());

        //tacklebox
        tackleBoxItem(TACKLE_BOX.get());
        tackleBoxItem(TACKLE_BOX_WHITE.get());
        tackleBoxItem(TACKLE_BOX_LIME.get());
        tackleBoxItem(TACKLE_BOX_ORANGE.get());
        tackleBoxItem(TACKLE_BOX_RED.get());
        tackleBoxItem(TACKLE_BOX_GRAY.get());
        tackleBoxItem(TACKLE_BOX_LIGHT_GRAY.get());
        tackleBoxItem(TACKLE_BOX_BLACK.get());
        tackleBoxItem(TACKLE_BOX_BROWN.get());
        tackleBoxItem(TACKLE_BOX_YELLOW.get());
        tackleBoxItem(TACKLE_BOX_PINK.get());
        tackleBoxItem(TACKLE_BOX_MAGENTA.get());
        tackleBoxItem(TACKLE_BOX_PURPLE.get());
        tackleBoxItem(TACKLE_BOX_BLUE.get());
        tackleBoxItem(TACKLE_BOX_LIGHT_BLUE.get());
        tackleBoxItem(TACKLE_BOX_CYAN.get());
        tackleBoxItem(TACKLE_BOX_GREEN.get());

        //tacklebox
        simpleBlockItem(OAK_FISH_PLAQUE.get());
        simpleBlockItem(DARK_OAK_FISH_PLAQUE.get());
        simpleBlockItem(BIRCH_FISH_PLAQUE.get());
        simpleBlockItem(SPRUCE_FISH_PLAQUE.get());
        simpleBlockItem(JUNGLE_FISH_PLAQUE.get());
        simpleBlockItem(CHERRY_FISH_PLAQUE.get());
        simpleBlockItem(BAMBOO_FISH_PLAQUE.get());
        simpleBlockItem(ACACIA_FISH_PLAQUE.get());
        simpleBlockItem(MANGROVE_FISH_PLAQUE.get());

        simpleBlockItem(FISH_OF_THE_DAY_CALENDAR.get());

    }

    private ItemModelBuilder simpleItem(DeferredItem<? extends Item> item)
    {
        return withExistingParent(item.getId().getPath(), mcLoc("item/generated")).texture("layer0", modLoc("item/" + item.getId().getPath()));
    }

    private void tackleBoxItem(Block block)
    {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();

        //held in third person with the handle standing up
        withExistingParent(name, modLoc("block/" + name))
                .customLoader(SeparateTransformsModelBuilder::begin)
                .base(nested().parent(getExistingFile(modLoc("block/" + name))))
                .perspective(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, nested().parent(getExistingFile(modLoc("block/tackle_box_held"))).texture("0", modLoc("block/tackle_box/" + name)))
                .perspective(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, nested().parent(getExistingFile(modLoc("block/tackle_box_held"))).texture("0", modLoc("block/tackle_box/" + name)))
                .end();
    }
}
