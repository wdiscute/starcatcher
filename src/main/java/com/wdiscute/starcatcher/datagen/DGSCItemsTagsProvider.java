package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.CreateCompat;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.fish.CatchInfo;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

import static com.wdiscute.starcatcher.registry.SCItems.*;
import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCItemsTagsProvider extends ItemTagsProvider
{

    public DGSCItemsTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                 CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper)
    {
        super(output, lookupProvider, blockTags, Starcatcher.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        //fishes, cat_food, foods/raw_fish
        for (var item : BUCKETABLE_FISHES_REGISTRY.getEntries())
            tag(SCTags.BUCKETABLE_FISHES).addOptional(BuiltInRegistries.ITEM.getKey(item.value()));

        //fishes with a model that can go on displays, plaques and be held above head
        tag(SCTags.DISPLAYABLE_FISHES)
                .addTag(SCTags.BUCKETABLE_FISHES)
                .addOptional(BuiltInRegistries.ITEM.getKey(CreateCompat.EEL_DYNAMO.value()));

        for (var item : NON_FISH_FISH_REGISTRY.getEntries())
            tag(SCTags.DISPLAYABLE_FISHES).add(item.value());

        //starcatcher fishes to minecraft and common tags
        tag(ItemTags.CAT_FOOD).addTag(SCTags.STARCAUGHT_FISHABLE_FISH);
        tag(ItemTags.FISHES).addTag(SCTags.STARCAUGHT_FISHABLE_FISH);
        tag(Tags.Items.FOODS_RAW_FISH).addTag(SCTags.STARCAUGHT_FISHABLE_FISH);

        //add every starcatcher FP of STARCAUGHT_FISHABLES to STARCAUGHT_FISHABLES item tag
        for (FishProperties fp : FishRegistration.STARCATCHER_FISHABLE)
        {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(fp.catchInfo().fish().toItem());
            tag(SCTags.STARCAUGHT_FISHABLE).addOptional(key);
        }

        //starcaught fishable fish
        tag(SCTags.STARCAUGHT_FISHABLE_FISH)
                .addTag(SCTags.STARCAUGHT_FISHABLE)
                .remove(SCTags.CRABS)
                .remove(SCTags.EELS)
                .remove(SCTags.SHRIMPS)
        ;

        //fish that can be crafted into targeted bait
        tag(SCTags.HAS_TARGETED_BAIT)
                .addTag(SCTags.STARCAUGHT_FISHABLE)
                .add(Items.COD, Items.SALMON, Items.PUFFERFISH, Items.TROPICAL_FISH)
        ;

        //cycle every FP
        for (FishProperties fp : FishRegistration.ALL_FISHABLE)
        {
            ResourceLocation key = fp.catchInfo().fish().identifier();

            //add all non-trophy non-message non-extra to rarity tags
            if (fp.hasGuideEntry() && fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH) && !fp.catchInfo().alwaysSpawnEntity())
            {
                //fishable for tackle box
                tag(SCTags.FISHABLE).addOptional(key);

                switch (fp.rarity())
                {
                    case COMMON -> tag(SCTags.COMMON_FISHES).addOptional(key);
                    case UNCOMMON -> tag(SCTags.UNCOMMON_FISHES).addOptional(key);
                    case RARE -> tag(SCTags.RARE_FISHES).addOptional(key);
                    case EPIC -> tag(SCTags.EPIC_FISHES).addOptional(key);
                    case LEGENDARY -> tag(SCTags.LEGENDARY_FISHES).addOptional(key);
                }

                if (key.getNamespace().equals("starcatcher"))
                    switch (fp.rarity())
                    {
                        case COMMON -> tag(SCTags.COMMON_STARCAUGHT_FISHES).addOptional(key);
                        case UNCOMMON -> tag(SCTags.UNCOMMON_STARCAUGHT_FISHES).addOptional(key);
                        case RARE -> tag(SCTags.RARE_STARCAUGHT_FISHES).addOptional(key);
                        case EPIC -> tag(SCTags.EPIC_STARCAUGHT_FISHES).addOptional(key);
                        case LEGENDARY -> tag(SCTags.LEGENDARY_STARCAUGHT_FISHES).addOptional(key);
                    }
            }
        }

        //crabs
        tag(SCTags.CRABS)
                .add(CHORUS_CRAB.get())
                .add(LAVA_CRAB.get())
                .add(MOLTEN_DEEPSLATE_CRAB.get())
                .add(OBSIDIAN_CRAB.get());

        //eels
        tag(SCTags.EELS)
                .add(BLACK_EEL.get())
                .add(GEODE_EEL.get())
                .add(OBSIDIAN_EEL.get())
                .addOptional(BuiltInRegistries.ITEM.getKey(CreateCompat.EEL_DYNAMO.value()))
        ;

        //shrimps
        tag(SCTags.SHRIMPS)
                .add(MOLTEN_SHRIMP.get())
                .add(SCORCHED_BLOODSUCKER.get())
        ;

        //worms
        tag(SCTags.WORMS)
                .add(WORM.get())
                .add(ALMIGHTY_WORM.get())
                .add(SEEKING_WORM.get());

        //baits tag
        tag(SCTags.BAITS)
                .add(WORM.get())
                .add(ALMIGHTY_WORM.get())
                .add(SEEKING_WORM.get())
                .add(GUNPOWDER_BAIT.get())
                .add(CHERRY_BAIT.get())
                .add(LUSH_BAIT.get())
                .add(SCULK_BAIT.get())
                .add(DRIPSTONE_BAIT.get())
                .add(MURKWATER_BAIT.get())
                .add(LEGENDARY_BAIT.get())
                .add(METEOROLOGICAL_BAIT.get())
                .add(TARGETED_BAIT.get())
                .add(LILAC_MINNOW.get())
                .add(Items.WITHER_SKELETON_SKULL)
                .addTag(Tags.Items.BUCKETS_EMPTY)

                .addOptional(rl("fishofthieves", "earthworms"))
                .addOptional(rl("fishofthieves", "grubs"))
                .addOptional(rl("fishofthieves", "leeches"))

                .addOptional(rl("alexsmobs", "maggot"))
                .addOptional(rl("alexsmobs", "mosquito_larva"))
                .addOptional(rl("alexsmobs", "mysterious_worm"))

                .addOptional(rl("tfc", "food/bluegill"))
                .addOptional(rl("tfc", "food/cod"))
                .addOptional(rl("tfc", "food/salmon"))
                .addOptional(rl("tfc", "food/tropical_fish"))
        ;

        //templates tag
        TEMPLATES_REGISTRY.getEntries().forEach(o -> tag(SCTags.TEMPLATES).add(o.get()));

        //tackle skins
        tag(SCTags.TACKLE_SKINS)
                .add(PEARL_SMITHING_TEMPLATE.get())
                .add(KING_SMITHING_TEMPLATE.get())
                .add(COLORFUL_SMITHING_TEMPLATE.get())
                .add(CLEAR_SMITHING_TEMPLATE.get())
                .add(FROG_SMITHING_TEMPLATE.get())
                .add(PEARL_SMITHING_TEMPLATE.get())
        ;

        //Equipment tag
        RODS_REGISTRY.getEntries().forEach(o -> tag(SCTags.EQUIPMENTS).add(o.get()));

        //gadgets
        tag(SCTags.GADGETS).add(FISH_RADAR.get());

        //hooks tag
        HOOKS_REGISTRY.getEntries().forEach(o -> tag(SCTags.HOOKS).add(o.get()));
        tag(SCTags.HOOKS).addOptional(rl("tide", "void_fishing_hook"));

        //bobbers tag
        BOBBERS_REGISTRY.getEntries().forEach(o -> tag(SCTags.BOBBERS).add(o.get()));

        //rods and tools/fishing_rod
        RODS_REGISTRY.getEntries().forEach(o -> tag(SCTags.RODS).add(o.get()));
        RODS_REGISTRY.getEntries().forEach(o -> tag(Tags.Items.TOOLS_FISHING_ROD).add(o.get()));

        tag(SCTags.AQUARIUM_GROUND)
                .add(Items.COBBLESTONE)
                .add(Items.AMETHYST_BLOCK)
                .add(Items.DEEPSLATE)
                .add(Items.MOSS_BLOCK)
                .add(Items.MOSSY_COBBLESTONE)
                .add(Items.MOSSY_STONE_BRICKS)
                .addTag(ItemTags.WOOL)
                .addTag(ItemTags.TERRACOTTA)
                .addTag(ItemTags.LOGS)
                .addTag(ItemTags.LEAVES)
                .addTag(Tags.Items.GLAZED_TERRACOTTAS)
                .addTag(Tags.Items.CONCRETES)
                .addTag(Tags.Items.CONCRETE_POWDERS)
                .addTag(Tags.Items.GRAVELS)
                .addTag(Tags.Items.SANDS)
                .addTag(Tags.Items.STONES)
                .addTag(Tags.Items.ORES)
                .addTag(Tags.Items.NETHERRACKS)
                .addTag(Tags.Items.GLASS_BLOCKS)
                .addTag(Tags.Items.STRIPPED_LOGS)
                .addTag(Tags.Items.STRIPPED_WOODS)
                .addTag(ItemTags.PLANKS)
                .addTag(ItemTags.STONE_BRICKS)
                .addTag(Tags.Items.SANDSTONE_BLOCKS)
                .addTag(Tags.Items.COBBLESTONES)
                .add(Items.DIRT)
                .add(Items.COARSE_DIRT)
                .add(Items.ROOTED_DIRT)
                .add(Items.PODZOL)
                .add(Items.GRASS_BLOCK)
                .add(Items.MUD)
                .add(Items.PACKED_MUD)
                .add(Items.MUD_BRICKS)
                .add(Items.CLAY)
                .add(Items.BRICKS)
                .add(Items.SMOOTH_STONE)
                .add(Items.TUFF)
                .add(Items.CALCITE)
                .add(Items.BASALT)
                .add(Items.SMOOTH_BASALT)
                .add(Items.BLACKSTONE)
                .add(Items.POLISHED_BLACKSTONE)
                .add(Items.END_STONE)
                .add(Items.QUARTZ_BLOCK)
                .add(Items.SMOOTH_QUARTZ)
                .add(Items.PRISMARINE)
                .add(Items.PRISMARINE_BRICKS)
                .add(Items.DARK_PRISMARINE)
                .add(Items.BONE_BLOCK)
                .add(Items.SNOW_BLOCK)
                .add(Items.COPPER_BLOCK)
                .add(Items.IRON_BLOCK)
                .add(Items.GOLD_BLOCK)
        ;

        //hats
        HATS.getEntries().forEach(o -> tag(SCTags.HATS).add(((DeferredBlock<?>) o).asItem()));

        //equippable hats
        tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                .addTag(SCTags.HATS);

        //enchantable rods
        tag(ItemTags.FISHING_ENCHANTABLE)
                .addTag(SCTags.RODS);

        tag(SCTags.PLACEABLE_IN_DISPLAY)
                .addTag(SCTags.DISPLAYABLE_FISHES)
                .add(GUIDE.get())
        ;

        tag(SCTags.PLACEABLE_IN_TACKLE_BOX)
                .addTag(SCTags.BAITS)
                .addTag(SCTags.HOOKS)
                .addTag(SCTags.BOBBERS)
                .addTag(SCTags.FISHABLE)
                .addTag(SCTags.HATS)
                .addTag(ItemTags.FISHES)
                .add(GUIDE.get())
                .add(FISH_RADAR.get())
        ;

        //tackle boxes
        tag(SCTags.TACKLE_BOXES)
                .add(TACKLE_BOX.asItem())
                .add(TACKLE_BOX_BLACK.asItem())
                .add(TACKLE_BOX_BLUE.asItem())
                .add(TACKLE_BOX_LIGHT_BLUE.asItem())
                .add(TACKLE_BOX_ORANGE.asItem())
                .add(TACKLE_BOX_YELLOW.asItem())
                .add(TACKLE_BOX_RED.asItem())
                .add(TACKLE_BOX_BROWN.asItem())
                .add(TACKLE_BOX_CYAN.asItem())
                .add(TACKLE_BOX_GREEN.asItem())
                .add(TACKLE_BOX_LIME.asItem())
                .add(TACKLE_BOX_GRAY.asItem())
                .add(TACKLE_BOX_LIGHT_GRAY.asItem())
                .add(TACKLE_BOX_PINK.asItem())
                .add(TACKLE_BOX_MAGENTA.asItem())
                .add(TACKLE_BOX_PURPLE.asItem())
                .add(TACKLE_BOX_WHITE.asItem())
        ;

        //tackle box boats
        for (var item : TACKLE_BOX_BOAT_REGISTRY.getEntries())
            tag(SCTags.TACKLE_BOX_BOATS).add(item.value());

        //fish plaques
        tag(SCTags.FISH_PLAQUES)
                .add(OAK_FISH_PLAQUE.asItem())
                .add(DARK_OAK_FISH_PLAQUE.asItem())
                .add(JUNGLE_FISH_PLAQUE.asItem())
                .add(ACACIA_FISH_PLAQUE.asItem())
                .add(MANGROVE_FISH_PLAQUE.asItem())
                .add(BAMBOO_FISH_PLAQUE.asItem())
                .add(SPRUCE_FISH_PLAQUE.asItem())
                .add(BIRCH_FISH_PLAQUE.asItem())
                .add(CHERRY_FISH_PLAQUE.asItem())
        ;


        tag(ItemTags.BOOKSHELF_BOOKS)
                .add(GUIDE.get());

        tag(SCTags.HAS_RADAR_LAYER)
                .add(FISH_RADAR.get());

        tag(SCTags.HAS_TRACKER_LAYER)
                .add(GUIDE.get())
                .addTag(SCTags.RODS);

        tag(SCTags.HAS_FARMLAND_INTERACTION)
                .add(Items.BONE_MEAL);

        this.tag(ItemTags.DURABILITY_ENCHANTABLE)
                .addTag(SCTags.RODS);
    }


    public static ResourceLocation rl(String ns, String path)
    {
        return Utils.rl(ns, path);
    }
}
