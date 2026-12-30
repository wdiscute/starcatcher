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
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.wdiscute.starcatcher.registry.SCItems.*;
import static com.wdiscute.starcatcher.registry.SCBlocks.*;

public class DGSCItemsTagsProvider extends ItemTagsProvider
{

    public DGSCItemsTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        //mora jai rewards
        tag(SCTags.MORA_JAI_EASY)
                .addOptional(rk(rl("aquaculture", "neptunium_nugget")))
                .addOptional(rk(rl("tide", "wooden_crate")))
                .addOptional(rk(rl("create", "experience_nugget")));

        tag(SCTags.MORA_JAI_MEDIUM)
                .addOptional(rk(rl("aquaculture", "neptunium_ingot")))
                .addOptional(rk(rl("tide", "obsidian_crate")))
                .addOptional(rk(rl("create", "brass_ingot")));

        tag(SCTags.MORA_JAI_HARD)
                .addOptional(rk(rl("aquaculture", "neptunes_bounty")))
                .addOptional(rk(rl("tide", "purpur_crate")))
                .addOptional(rk(rl("create", "precision_mechanism")));

        //fishes, cat_food, foods/raw_fish
        for (var item : BUCKETABLE_FISHES_REGISTRY.getEntries())
            tag(SCTags.BUCKETABLE_FISHES).addOptional(rk(BuiltInRegistries.ITEM.getKey(item.value())));

        //fishes with a model that can go on displays, plaques and be held above head
        tag(SCTags.DISPLAYABLE_FISHES)
                .addTag(SCTags.BUCKETABLE_FISHES)
                .add(rk(Items.COD), rk(Items.SALMON), rk(Items.PUFFERFISH), rk(Items.TROPICAL_FISH))
                .addOptional(rk(BuiltInRegistries.ITEM.getKey(CreateCompat.EEL_DYNAMO.value())));

        for (var item : NON_FISH_FISH_REGISTRY.getEntries())
            tag(SCTags.DISPLAYABLE_FISHES).add(rk(item.value()));

        //starcatcher fishes to minecraft and common tags
        tag(ItemTags.CAT_FOOD).addTag(SCTags.STARCAUGHT_FISHABLE_FISH).add(rk(STARCAUGHT_FISH.get()));
        tag(ItemTags.FISHES).addTag(SCTags.STARCAUGHT_FISHABLE_FISH).add(rk(STARCAUGHT_FISH.get())).add(rk(COOKED_STARCAUGHT_FISH.get()));
        tag(Tags.Items.FOODS_RAW_FISH).addTag(SCTags.STARCAUGHT_FISHABLE_FISH).add(rk(STARCAUGHT_FISH.get()));
        tag(Tags.Items.FOODS_COOKED_FISH).add(rk(COOKED_STARCAUGHT_FISH.get()));

        //add every starcatcher FP of STARCAUGHT_FISHABLES to STARCAUGHT_FISHABLES item tag
        FishRegistration.STARCATCHER_FISHABLE.entrySet().stream()
                .sorted(Comparator.comparing(
                        entry -> entry.getValue()
                                .catchInfo().fish().identifier().toLanguageKey()
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                )).forEach((o, fp) ->
                {
                    Identifier key = BuiltInRegistries.ITEM.getKey(fp.catchInfo().fish().toItem());
                    tag(SCTags.STARCAUGHT_FISHABLE).addOptional(rk(key));
                });

        //starcaught fishable fish
        tag(SCTags.STARCAUGHT_FISHABLE_FISH)
                .addOptionalTag(SCTags.STARCAUGHT_FISHABLE)
                .remove(SCTags.CRABS)
                .remove(SCTags.EELS)
                .remove(SCTags.SHRIMPS)
                .remove(rk(CINDER_SQUID.get()))
                .remove(rk(NEBULA_SQUID.get()))
                .remove(rk(FROSTBIT_JELLY.get()))
                .remove(rk(SPACEJELLY.get()))
                .remove(rk(KING_OF_THE_FROST.get()))
        ;

        //fish that can be crafted into targeted bait
        tag(SCTags.HAS_TARGETED_BAIT)
                .addOptionalTag(SCTags.STARCAUGHT_FISHABLE)
        ;

        //modded fishes for tackle box
        tag(SCTags.STORABLE_FISHES).addTag(Tags.Items.FOODS_RAW_FISH);

        //cycle every FP
        FishRegistration.ALL_FISHABLE.entrySet().stream()
                .sorted(Comparator.comparing(
                        entry -> entry.getValue()
                                .catchInfo().fish().identifier().toLanguageKey()
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                )).forEach((o, fp) ->
                {
                    Identifier key = fp.catchInfo().fish().identifier();

                    //add all non-trophy non-message non-extra to rarity tags
                    if (fp.hasGuideEntry() && fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH) && !fp.catchInfo().alwaysSpawnEntity())
                    {
                        //fishable for tackle box
                        tag(SCTags.STORABLE_FISHES).addOptional(rk(key));

                        //vanilla and compat fish that can be crafted into targeted bait
                        if (!key.getNamespace().equals("starcatcher"))
                            tag(SCTags.HAS_TARGETED_BAIT).addOptional(rk(key));

                        switch (fp.rarity())
                        {
                            case COMMON -> tag(SCTags.COMMON_FISHES).addOptional(rk(key));
                            case UNCOMMON -> tag(SCTags.UNCOMMON_FISHES).addOptional(rk(key));
                            case RARE -> tag(SCTags.RARE_FISHES).addOptional(rk(key));
                            case EPIC -> tag(SCTags.EPIC_FISHES).addOptional(rk(key));
                            case LEGENDARY -> tag(SCTags.LEGENDARY_FISHES).addOptional(rk(key));
                        }

                        if (key.getNamespace().equals("starcatcher"))
                            switch (fp.rarity())
                            {
                                case COMMON -> tag(SCTags.COMMON_STARCAUGHT_FISHES).addOptional(rk(key));
                                case UNCOMMON -> tag(SCTags.UNCOMMON_STARCAUGHT_FISHES).addOptional(rk(key));
                                case RARE -> tag(SCTags.RARE_STARCAUGHT_FISHES).addOptional(rk(key));
                                case EPIC -> tag(SCTags.EPIC_STARCAUGHT_FISHES).addOptional(rk(key));
                                case LEGENDARY -> tag(SCTags.LEGENDARY_STARCAUGHT_FISHES).addOptional(rk(key));
                            }
                    }
                });

        //crabs
        tag(SCTags.CRABS)
                .add(rk(CHORUS_CRAB.get()))
                .add(rk(LAVA_CRAB.get()))
                .add(rk(MOLTEN_DEEPSLATE_CRAB.get()))
                .add(rk(OBSIDIAN_CRAB.get()));

        //eels
        tag(SCTags.EELS)
                .add(rk(BLACK_EEL.get()))
                .add(rk(GEODE_EEL.get()))
                .add(rk(OBSIDIAN_EEL.get()))
                .addOptional(rk(BuiltInRegistries.ITEM.getKey(CreateCompat.EEL_DYNAMO.value())))
        ;

        //shrimps
        tag(SCTags.SHRIMPS)
                .add(rk(MOLTEN_SHRIMP.get()))
                .add(rk(SCORCHED_BLOODSUCKER.get()))
        ;

        //worms
        tag(SCTags.WORMS)
                .add(rk(WORM.get()))
                .add(rk(ALMIGHTY_WORM.get()))
                .add(rk(SEEKING_WORM.get()));

        //baits tag
        tag(SCTags.BAITS)
                .add(rk(WORM.get()))
                .add(rk(ALMIGHTY_WORM.get()))
                .add(rk(SEEKING_WORM.get()))
                .add(rk(GUNPOWDER_BAIT.get()))
                .add(rk(CHERRY_BAIT.get()))
                .add(rk(LUSH_BAIT.get()))
                .add(rk(SCULK_BAIT.get()))
                .add(rk(DRIPSTONE_BAIT.get()))
                .add(rk(MURKWATER_BAIT.get()))
                .add(rk(LEGENDARY_BAIT.get()))
                .add(rk(METEOROLOGICAL_BAIT.get()))
                .add(rk(TARGETED_BAIT.get()))
                .add(rk(LILAC_MINNOW.get()))
                .add(rk(BLUE_HERRING.get()))
                .add(rk(Items.WITHER_SKELETON_SKULL))
                .addTag(Tags.Items.BUCKETS_EMPTY)

                .addOptional(rk(rl("alexsmobs", "maggot")))
                .addOptional(rk(rl("alexsmobs", "mosquito_larva")))
                .addOptional(rk(rl("alexsmobs", "mysterious_worm")))

                .addOptional(rk(rl("tfc", "food/bluegill")))
                .addOptional(rk(rl("tfc", "food/cod")))
                .addOptional(rk(rl("tfc", "food/salmon")))
                .addOptional(rk(rl("tfc", "food/tropical_fish")))
        ;

        //templates tag
        TEMPLATES_REGISTRY.getEntries().forEach(o -> tag(SCTags.TEMPLATES).add(rk(o.get())));

        //tackle skins
        tag(SCTags.TACKLE_SKINS)
                .add(rk(PEARL_SMITHING_TEMPLATE.get()))
                .add(rk(KING_SMITHING_TEMPLATE.get()))
                .add(rk(COLORFUL_SMITHING_TEMPLATE.get()))
                .add(rk(CLEAR_SMITHING_TEMPLATE.get()))
                .add(rk(FROG_SMITHING_TEMPLATE.get()))
                .add(rk(KIMBE_SMITHING_TEMPLATE.get()))
                .add(rk(VALLEY_SMITHING_TEMPLATE.get()))
                .add(rk(SURVIVOR_SMITHING_TEMPLATE.get()))
        ;

        //hooks tag
        HOOKS_REGISTRY.getEntries().forEach(o -> tag(SCTags.HOOKS).add(rk(o.get())));

        //bobbers tag
        BOBBERS_REGISTRY.getEntries().forEach(o -> tag(SCTags.BOBBERS).add(rk(o.get())));

        //rods and tools/fishing_rod
        RODS_REGISTRY.getEntries().forEach(o -> tag(SCTags.RODS).add(rk(o.get())));
        RODS_REGISTRY.getEntries().forEach(o -> tag(Tags.Items.TOOLS_FISHING_ROD).add(rk(o.get())));


        //hats
        HATS.getEntries().forEach(o -> tag(SCTags.HATS).add(rk(((DeferredBlock<?>) o).asItem())));

        //hats in common armors
        tag(Tags.Items.ARMORS)
                .addTag(SCTags.HATS);

        //equippable hats
        tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                .addTag(SCTags.HATS);

        //helmet enchantments on hats
        tag(ItemTags.HEAD_ARMOR_ENCHANTABLE)
                .addTag(SCTags.HATS);

        tag(ItemTags.VANISHING_ENCHANTABLE)
                .addTag(SCTags.HATS);

        //enchantable rods
        tag(ItemTags.FISHING_ENCHANTABLE)
                .addTag(SCTags.RODS);

        tag(SCTags.PLACEABLE_IN_TACKLE_BOX)
                .addTag(SCTags.BAITS)
                .addTag(SCTags.HOOKS)
                .addTag(SCTags.BOBBERS)
                .addOptionalTag(SCTags.STORABLE_FISHES)
                .addTag(SCTags.HATS)
                .addTag(ItemTags.FISHES)
                .add(rk(GUIDE.get()))
                .add(rk(FISH_RADAR.get()))
        ;

        //tackle boxes
        tag(SCTags.TACKLE_BOXES)
                .add(rk(TACKLE_BOX.asItem()))
                .add(rk(TACKLE_BOX_BLACK.asItem()))
                .add(rk(TACKLE_BOX_BLUE.asItem()))
                .add(rk(TACKLE_BOX_LIGHT_BLUE.asItem()))
                .add(rk(TACKLE_BOX_ORANGE.asItem()))
                .add(rk(TACKLE_BOX_YELLOW.asItem()))
                .add(rk(TACKLE_BOX_RED.asItem()))
                .add(rk(TACKLE_BOX_BROWN.asItem()))
                .add(rk(TACKLE_BOX_CYAN.asItem()))
                .add(rk(TACKLE_BOX_GREEN.asItem()))
                .add(rk(TACKLE_BOX_LIME.asItem()))
                .add(rk(TACKLE_BOX_GRAY.asItem()))
                .add(rk(TACKLE_BOX_LIGHT_GRAY.asItem()))
                .add(rk(TACKLE_BOX_PINK.asItem()))
                .add(rk(TACKLE_BOX_MAGENTA.asItem()))
                .add(rk(TACKLE_BOX_PURPLE.asItem()))
                .add(rk(TACKLE_BOX_WHITE.asItem()))
        ;

        //dyed tackle boxes and hats
        for (DyeColor color : DyeColor.values())
            tag(color.getDyedTag())
                    .add(rk(Starcatcher.rl("tackle_box_" + color.getName())))
                    .add(rk(Starcatcher.rl("fisherman_hat_" + color.getName())));

        //fish buckets
        tag(Tags.Items.BUCKETS_ENTITY_WATER)
                .add(rk(STARCAUGHT_BUCKET.get()));

        tag(Tags.Items.BUCKETS)
                .add(rk(STARCAUGHT_LAVA_BUCKET.get()));

        //tackle box boats
        for (var item : TACKLE_BOX_BOAT_REGISTRY.getEntries())
            tag(SCTags.TACKLE_BOX_BOATS).add(rk(item.value()));

        //fish plaques
        tag(SCTags.FISH_PLAQUES)
                .add(rk(OAK_FISH_PLAQUE.asItem()))
                .add(rk(DARK_OAK_FISH_PLAQUE.asItem()))
                .add(rk(JUNGLE_FISH_PLAQUE.asItem()))
                .add(rk(ACACIA_FISH_PLAQUE.asItem()))
                .add(rk(MANGROVE_FISH_PLAQUE.asItem()))
                .add(rk(BAMBOO_FISH_PLAQUE.asItem()))
                .add(rk(SPRUCE_FISH_PLAQUE.asItem()))
                .add(rk(BIRCH_FISH_PLAQUE.asItem()))
                .add(rk(CHERRY_FISH_PLAQUE.asItem()))
                .add(rk(PALE_OAK_FISH_PLAQUE.asItem()))
                .add(rk(POPLAR_FISH_PLAQUE.asItem()))
        ;


        tag(ItemTags.BOOKSHELF_BOOKS)
                .add(rk(GUIDE.get()));

        tag(SCTags.HAS_RADAR_LAYER)
                .add(rk(FISH_RADAR.get()));

        tag(SCTags.HAS_STAR_SKY)
                .add(rk(Items.SPYGLASS));

        tag(SCTags.HAS_TRACKER_LAYER)
                .add(rk(GUIDE.get()))
                .addTag(SCTags.RODS);

        tag(SCTags.HAS_FARMLAND_INTERACTION)
                .add(rk(Items.BONE_MEAL));

        this.tag(ItemTags.DURABILITY_ENCHANTABLE)
                .addTag(SCTags.RODS);
    }

    private static ResourceKey<Item> rk(Identifier id)
    {
        return ResourceKey.create(Registries.ITEM, id);
    }

    private static ResourceKey<Item> rk(Item item)
    {
        return ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item));
    }


    public static Identifier rl(String ns, String path)
    {
        return Utils.rl(ns, path);
    }
}
