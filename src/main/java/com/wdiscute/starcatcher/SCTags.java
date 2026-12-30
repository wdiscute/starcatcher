package com.wdiscute.starcatcher;

import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class SCTags
{
    public static class Biomes
    {
        public static final ResourceLocation IS_COLD_LAKE = Starcatcher.rl("is_cold_lake");
        public static final ResourceLocation IS_COLD_RIVER = Starcatcher.rl("is_cold_river");
        public static final ResourceLocation IS_FROZEN_OCEAN = Starcatcher.rl("is_frozen_ocean");
        public static final ResourceLocation IS_COLD_OCEAN = Starcatcher.rl("is_cold_ocean");
        public static final ResourceLocation IS_ICE_SPIKES = Starcatcher.rl("is_ice_spikes");

        public static final ResourceLocation IS_WARM_LAKE = Starcatcher.rl("is_warm_lake");
        public static final ResourceLocation IS_WARM_RIVER = Starcatcher.rl("is_warm_river");
        public static final ResourceLocation IS_WARM_OCEAN = Starcatcher.rl("is_warm_ocean");

        public static final ResourceLocation IS_OCEAN = Starcatcher.rl("is_ocean");
        public static final ResourceLocation IS_NORMAL_OCEAN = Starcatcher.rl("is_normal_ocean");
        public static final ResourceLocation IS_LUKEWARM_OCEAN = Starcatcher.rl("is_lukewarm_ocean");
        public static final ResourceLocation IS_DEEP_OCEAN = Starcatcher.rl("is_deep_ocean");
        public static final ResourceLocation IS_RIVER = Starcatcher.rl("is_river");

        public static final ResourceLocation IS_BEACH = Starcatcher.rl("is_beach");
        public static final ResourceLocation IS_SWAMP = Starcatcher.rl("is_swamp");
        public static final ResourceLocation IS_NORMAL_SWAMP = Starcatcher.rl("is_normal_swamp");
        public static final ResourceLocation IS_MANGROVE_SWAMP = Starcatcher.rl("is_mangrove_swamp");
        public static final ResourceLocation IS_CHERRY_GROVE = Starcatcher.rl("is_cherry_grove");
        public static final ResourceLocation IS_MUSHROOM_FIELDS = Starcatcher.rl("is_mushroom_fields");
        public static final ResourceLocation IS_SUNFLOWER_PLAINS = Starcatcher.rl("is_sunflower_plains");
        public static final ResourceLocation IS_SAVANNA = Starcatcher.rl("is_savanna");
        public static final ResourceLocation IS_TAIGA = Starcatcher.rl("is_taiga");

        public static final ResourceLocation IS_FOREST = Starcatcher.rl("is_forest");
        public static final ResourceLocation IS_FLOWER_FOREST = Starcatcher.rl("is_flower_forest");
        public static final ResourceLocation IS_BIRCH_FOREST = Starcatcher.rl("is_birch_forest");
        public static final ResourceLocation IS_DARK_FOREST = Starcatcher.rl("is_dark_forest");
        public static final ResourceLocation IS_PALE_GARDEN = Starcatcher.rl("is_pale_garden");
        public static final ResourceLocation IS_JUNGLE = Starcatcher.rl("is_jungle");
        public static final ResourceLocation IS_BAMBOO_JUNGLE = Starcatcher.rl("is_bamboo_jungle");

        public static final ResourceLocation IS_LUSH_CAVES = Starcatcher.rl("is_lush_caves");
        public static final ResourceLocation IS_DRIPSTONE_CAVES = Starcatcher.rl("is_dripstone_caves");
        public static final ResourceLocation IS_DEEP_DARK = Starcatcher.rl("is_deep_dark");

        public static final ResourceLocation IS_CRIMSON_FOREST = Starcatcher.rl("is_crimson_forest");
        public static final ResourceLocation IS_WARPED_FOREST = Starcatcher.rl("is_warped_forest");
        public static final ResourceLocation IS_SOUL_SAND_VALLEY = Starcatcher.rl("is_soul_sand_valley");
        public static final ResourceLocation IS_BASALT_DELTAS = Starcatcher.rl("is_basalt_deltas");

        public static final ResourceLocation IS_END = Starcatcher.rl("is_end");
        public static final ResourceLocation IS_END_MAIN_ISLAND = Starcatcher.rl("is_end_main_island");
    }

    public static final TagKey<Item> FISH_PLAQUES = ItemTags.create(Starcatcher.rl("fish_plaques"));
    public static final TagKey<Item> TACKLE_BOXES = ItemTags.create(Starcatcher.rl("tackle_boxes"));
    public static final TagKey<Item> TACKLE_BOX_BOATS = ItemTags.create(Starcatcher.rl("tackle_box_boats"));
    public static final TagKey<Item> HOOKS = ItemTags.create(Starcatcher.rl("hooks"));
    public static final TagKey<Item> BOBBERS = ItemTags.create(Starcatcher.rl("bobbers"));
    public static final TagKey<Item> BAITS = ItemTags.create(Starcatcher.rl("baits"));
    public static final TagKey<Item> TACKLE_SKINS = ItemTags.create(Starcatcher.rl("tackle_skins"));
    public static final TagKey<Item> TEMPLATES = ItemTags.create(Starcatcher.rl("templates"));
    public static final TagKey<Item> HATS = ItemTags.create(Starcatcher.rl("hats"));


    public static final TagKey<Item> MORA_JAI_EASY = ItemTags.create(Starcatcher.rl("mora_jai/easy"));
    public static final TagKey<Item> MORA_JAI_MEDIUM = ItemTags.create(Starcatcher.rl("mora_jai/medium"));
    public static final TagKey<Item> MORA_JAI_HARD = ItemTags.create(Starcatcher.rl("mora_jai/hard"));

    public static final TagKey<Item> PLACEABLE_IN_TACKLE_BOX = ItemTags.create(Starcatcher.rl("placeable_in_tackle_box"));
    public static final TagKey<Item> WORMS = ItemTags.create(Starcatcher.rl("worms"));

    public static final TagKey<Item> HAS_TARGETED_BAIT = ItemTags.create(Starcatcher.rl("has_targeted_bait"));

    public static final TagKey<Item> RODS = ItemTags.create(Starcatcher.rl("rods"));

    public static final TagKey<Item> BUCKETABLE_FISHES = ItemTags.create(Starcatcher.rl("bucketable_fishes"));
    public static final TagKey<Item> DISPLAYABLE_FISHES = ItemTags.create(Starcatcher.rl("displayable_fishes"));
    public static final TagKey<Item> STARCAUGHT_FISHABLE = ItemTags.create(Starcatcher.rl("starcaught_fishable"));
    public static final TagKey<Item> STARCAUGHT_FISHABLE_FISH = ItemTags.create(Starcatcher.rl("starcaught_fishable_fish"));
    public static final TagKey<Item> STORABLE_FISHES = ItemTags.create(Starcatcher.rl("storable_fishes"));

    public static final TagKey<Item> CRABS = ItemTags.create(Starcatcher.rl("crabs"));
    public static final TagKey<Item> EELS = ItemTags.create(Starcatcher.rl("eels"));
    public static final TagKey<Item> SHRIMPS = ItemTags.create(Starcatcher.rl("shrimps"));

    public static final TagKey<Item> COMMON_FISHES = ItemTags.create(Starcatcher.rl("common_fishes"));
    public static final TagKey<Item> COMMON_STARCAUGHT_FISHES = ItemTags.create(Starcatcher.rl("common_starcaught_fishes"));
    public static final TagKey<Item> UNCOMMON_FISHES = ItemTags.create(Starcatcher.rl("uncommon_fishes"));
    public static final TagKey<Item> UNCOMMON_STARCAUGHT_FISHES = ItemTags.create(Starcatcher.rl("uncommon_starcaught_fishes"));
    public static final TagKey<Item> RARE_FISHES = ItemTags.create(Starcatcher.rl("rare_fishes"));
    public static final TagKey<Item> RARE_STARCAUGHT_FISHES = ItemTags.create(Starcatcher.rl("rare_starcaught_fishes"));
    public static final TagKey<Item> EPIC_FISHES = ItemTags.create(Starcatcher.rl("epic_fishes"));
    public static final TagKey<Item> EPIC_STARCAUGHT_FISHES = ItemTags.create(Starcatcher.rl("epic_starcaught_fishes"));
    public static final TagKey<Item> LEGENDARY_FISHES = ItemTags.create(Starcatcher.rl("legendary_fishes"));
    public static final TagKey<Item> LEGENDARY_STARCAUGHT_FISHES = ItemTags.create(Starcatcher.rl("legendary_starcaught_fishes"));

    public static final TagKey<Item> HAS_RADAR_LAYER = ItemTags.create(Starcatcher.rl("has_radar_layer"));
    public static final TagKey<Item> HAS_STAR_SKY = ItemTags.create(Starcatcher.rl("has_star_sky"));
    public static final TagKey<Item> HAS_TRACKER_LAYER = ItemTags.create(Starcatcher.rl("has_tracker_layer"));
    public static final TagKey<Item> HAS_FARMLAND_INTERACTION = ItemTags.create(Starcatcher.rl("has_farmland_interaction"));

    public static final TagKey<FishProperties> TRASH_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("trash_entries"));
    public static final TagKey<FishProperties> COMMON_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("common_entries"));
    public static final TagKey<FishProperties> UNCOMMON_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("uncommon_entries"));
    public static final TagKey<FishProperties> RARE_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("rare_entries"));
    public static final TagKey<FishProperties> EPIC_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("epic_entries"));
    public static final TagKey<FishProperties> LEGENDARY_ENTRIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("legendary_entries"));

    //can't be golden and aren't counted by trophies
    public static final TagKey<FishProperties> EXCLUDED_FROM_TROPHIES_FP = TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl("excluded_from_trophies"));
}
