package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.morajai.MoraJaiTintSource;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.wdiscute.starcatcher.registry.SCItems.*;
import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCModelProvider extends ModelProvider
{
    public DGSCModelProvider(PackOutput output)
    {
        super(output, Starcatcher.MOD_ID);
    }

    private ItemModelGenerators itemModels;
    private BlockModelGenerators blockModels;

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks()
    {
        List<Holder<Block>> list = new ArrayList<>();
        list.addAll(HATS.getEntries().stream().toList());
        list.addAll(TACKLE_BOXES.getEntries().stream().toList());
        list.addAll(FISH_PLAQUES.getEntries().stream().toList());

        list.add(TROPHY_COPPER);
        list.add(TROPHY_IRON);
        list.add(TROPHY_GOLD);
        list.add(TROPHY_EMERALD);
        list.add(TROPHY_DIAMOND);

        return list.stream();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems()
    {
        List<Holder<Item>> list = new ArrayList<>();

        list.addAll(BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList());
        list.addAll(TEMPLATES_REGISTRY.getEntries().stream().toList());
        list.addAll(HOOKS_REGISTRY.getEntries().stream().toList());
        list.addAll(BOBBERS_REGISTRY.getEntries().stream().toList());
        list.addAll(HATS.getEntries().stream().map(o -> o.get().asItem().builtInRegistryHolder()).toList());
        list.addAll(TACKLE_BOXES.getEntries().stream().map(o -> o.get().asItem().builtInRegistryHolder()).toList());
        list.addAll(FISH_PLAQUES.getEntries().stream().map(o -> o.get().asItem().builtInRegistryHolder()).toList());

        list.add(TROPHY_COPPER.asItem().builtInRegistryHolder());
        list.add(TROPHY_IRON.asItem().builtInRegistryHolder());
        list.add(TROPHY_GOLD.asItem().builtInRegistryHolder());
        list.add(TROPHY_EMERALD.asItem().builtInRegistryHolder());
        list.add(TROPHY_DIAMOND.asItem().builtInRegistryHolder());

        return list.stream();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels)
    {
        this.itemModels = itemModels;
        this.blockModels = blockModels;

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
        simpleBlockItem(TROPHY_COPPER);
        simpleBlockItem(TROPHY_IRON);
        simpleBlockItem(TROPHY_GOLD);
        simpleBlockItem(TROPHY_EMERALD);
        simpleBlockItem(TROPHY_DIAMOND);

        //hats model, just parents to block
        simpleBlockItem(FISHERMAN_HAT_WHITE);
        simpleBlockItem(FISHERMAN_HAT_LIME);
        simpleBlockItem(FISHERMAN_HAT_ORANGE);
        simpleBlockItem(FISHERMAN_HAT_RED);
        simpleBlockItem(FISHERMAN_HAT_GRAY);
        simpleBlockItem(FISHERMAN_HAT_LIGHT_GRAY);
        simpleBlockItem(FISHERMAN_HAT_BLACK);
        simpleBlockItem(FISHERMAN_HAT_BROWN);
        simpleBlockItem(FISHERMAN_HAT_YELLOW);
        simpleBlockItem(FISHERMAN_HAT_PINK);
        simpleBlockItem(FISHERMAN_HAT_MAGENTA);
        simpleBlockItem(FISHERMAN_HAT_PURPLE);
        simpleBlockItem(FISHERMAN_HAT_BLUE);
        simpleBlockItem(FISHERMAN_HAT_LIGHT_BLUE);
        simpleBlockItem(FISHERMAN_HAT_CYAN);
        simpleBlockItem(FISHERMAN_HAT_GREEN);

        //tacklebox, rendered by TackleBoxRenderer for the open/close animation
        for (DeferredHolder<Block, ? extends Block> block : TACKLE_BOXES.getEntries())
            tackleBox(block);

        //mora jai, with the tiles and gems
        ItemTintSource[] tints = new ItemTintSource[14];
        for (int i = 0; i < 14; i++)
            tints[i] = new MoraJaiTintSource(i);
        itemModels.itemModelOutput.accept(SCItems.MORA_JAI_BOX.get(), ItemModelUtils.tintedModel(Starcatcher.rl("block/mora_jai_box_item"), tints));

        //plaque
        simpleBlockItem(OAK_FISH_PLAQUE);
        simpleBlockItem(DARK_OAK_FISH_PLAQUE);
        simpleBlockItem(BIRCH_FISH_PLAQUE);
        simpleBlockItem(SPRUCE_FISH_PLAQUE);
        simpleBlockItem(JUNGLE_FISH_PLAQUE);
        simpleBlockItem(CHERRY_FISH_PLAQUE);
        simpleBlockItem(BAMBOO_FISH_PLAQUE);
        simpleBlockItem(ACACIA_FISH_PLAQUE);
        simpleBlockItem(MANGROVE_FISH_PLAQUE);
        simpleBlockItem(PALE_OAK_FISH_PLAQUE);
        simpleBlockItem(POPLAR_FISH_PLAQUE);

    }

    private void simpleItem(DeferredItem<? extends Item> item)
    {
        itemModels.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM);
    }

    //blockstate only has the particle texture like vanilla chests, the item still uses the full json model
    private void tackleBox(Holder<? extends Block> block)
    {
        DyeColor color = TackleBoxBlock.getColorFromBlock(block.value());
        Block concrete = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace((color == null ? DyeColor.CYAN : color).getName() + "_concrete"));

        Identifier model = ModelTemplates.PARTICLE_ONLY.createWithSuffix(block.value(), "_particle", TextureMapping.particle(concrete), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block.value(), BlockModelGenerators.plainVariant(model)));

        //held in third person with the handle standing up
        String name = block.unwrapKey().get().identifier().getPath();
        TextureSlot slot = TextureSlot.create("0");
        Identifier held = new ModelTemplate(Optional.of(Starcatcher.rl("block/tackle_box_held")), Optional.of("_held"), slot)
                .create(block.value().asItem(), TextureMapping.singleSlot(slot, new Material(Starcatcher.rl("block/tackle_box/" + name))), itemModels.modelOutput);
        itemModels.itemModelOutput.accept(block.value().asItem(), ItemModelUtils.select(new DisplayContext(),
                ItemModelUtils.plainModel(Starcatcher.rl("block/" + name)),
                ItemModelUtils.when(List.of(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ItemDisplayContext.THIRD_PERSON_LEFT_HAND), ItemModelUtils.plainModel(held))));
    }

    private void simpleBlockItem(Holder<Block> block)
    {
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block.value(),
                        BlockModelGenerators.plainVariant(Starcatcher.rl("block/" + block.key().identifier().getPath())))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
    }
}
