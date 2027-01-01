package com.wdiscute.starcatcher;

import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.SizeAndWeight;
import com.wdiscute.starcatcher.guide.Sort;
import com.wdiscute.utils.ConfigColor;
import com.wdiscute.utils.ConfigOptIn;
import net.minecraftforge.common.ForgeConfigSpec;

public interface SCConfig
{
    ForgeConfigSpec.Builder BUILDER_CLIENT = new ForgeConfigSpec.Builder();

    //minigame
    ForgeConfigSpec.DoubleValue HIT_DELAY = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Minigame timing and debug info")
            .translation("starcatcher.configuration.minigame")
            .push("minigame")
            .comment("Shifts when minigame hits are registered, to make up for input or display delay")
            .translation("starcatcher.configuration.hit_delay")
            .defineInRange("hit_delay", 0.0d, -20, 20), "starcatcher.configuration.unit.ticks");

    ForgeConfigSpec.BooleanValue DEBUG_MINIGAME = BUILDER_CLIENT
            .comment("Shows a bunch of extra text info during the minigame for debugging")
            .translation("starcatcher.configuration.debug")
            .define("debug", false);


    //sounds
    ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_SOUNDS = BUILDER_CLIENT
            .pop()
            .comment("Minigame sounds")
            .translation("starcatcher.configuration.sounds")
            .push("sounds")
            .comment("Controls whether villager sounds for winning and losing the minigame should play. Does not affect tackle skins with custom sounds.")
            .translation("starcatcher.configuration.enable_villager_sounds")
            .define("enable_villager_sound", true);

    ForgeConfigSpec.BooleanValue ENABLE_HIT_SOUNDS = BUILDER_CLIENT
            .comment("Should sweet-spots play the hit sounds")
            .translation("starcatcher.configuration.enable_hit_sounds")
            .define("enable_hit_sounds", true);

    ForgeConfigSpec.BooleanValue ENABLE_MISS_SOUND = BUILDER_CLIENT
            .comment("Should missing a sweet-spot play the miss sound")
            .translation("starcatcher.configuration.enable_miss_sound")
            .define("enable_miss_sound", true);


    //overlays
    ForgeConfigSpec.IntValue OVERLAY_UPDATE_FREQUENCY = ConfigOptIn.unit(BUILDER_CLIENT
            .pop()
            .comment("Overlays shown outside the minigame")
            .translation("starcatcher.configuration.overlays")
            .push("overlays")
            .comment("How many MS to wait before refreshing starcatcher's ui overlays (not in minigame)")
            .translation("starcatcher.configuration.overlay_update_frequency")
            .defineInRange("overlay_update_frequency", 1000, 100, Integer.MAX_VALUE), "ms");

    ForgeConfigSpec.BooleanValue SHOW_CAUGHT_FISH_OVERLAY = BUILDER_CLIENT
            .comment("Shows the caught fish, its size, weight and percentile above the hotbar after catching a fish")
            .translation("starcatcher.configuration.show_caught_fish_overlay")
            .define("show_caught_fish_overlay", true);

    ForgeConfigSpec.BooleanValue CONSTELLATIONS_REQUIRE_SPYGLASS = BUILDER_CLIENT
            .comment("Constellations only show while holding a spyglass, turn off to always show them at night")
            .translation("starcatcher.configuration.constellations_require_spyglass")
            .define("constellations_require_spyglass", true);

    ForgeConfigSpec.IntValue STAR_TERRAIN_CHECK_DELAY = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("How many ticks between checks for terrain in front of each constellation star, lower hides them faster but costs more performance")
            .translation("starcatcher.configuration.star_terrain_check_delay")
            .defineInRange("star_terrain_check_delay", 10, 1, 100), "starcatcher.configuration.unit.ticks");


    //holding poses
    ForgeConfigSpec.BooleanValue ENABLE_FISH_HOLDING = BUILDER_CLIENT
            .pop()
            .comment("Third person poses for holding fish and rods")
            .translation("starcatcher.configuration.holding_poses")
            .push("holding_poses")
            .comment("Players hold fish above their head, showing the fish model")
            .translation("starcatcher.configuration.enable_fish_holding")
            .define("enable_fish_holding", true);

    ForgeConfigSpec.BooleanValue ENABLE_ROD_HOLDING = BUILDER_CLIENT
            .comment("Players hold a cast rod with both hands when the other hand is empty")
            .translation("starcatcher.configuration.enable_rod_holding")
            .define("enable_rod_holding", true);


    //guide
    ConfigColor GUIDE_SILHOUETTE = ConfigColor.define(BUILDER_CLIENT
            .pop()
            .comment("Fishing guide settings")
            .translation("starcatcher.configuration.guide")
            .push("guide")
            .comment("Color of the silhouette of fish that haven't been caught yet")
            .translation("starcatcher.configuration.guide_silhouette"), "guide_silhouette", 0x81303030, true);

    ForgeConfigSpec.BooleanValue SHOW_GOLDEN_IN_GUIDE = BUILDER_CLIENT
            .comment("Shows fish in the guide index and entries as golden once a golden one has been caught")
            .translation("starcatcher.configuration.show_golden_in_guide")
            .define("show_golden_in_guide", true);

    ForgeConfigSpec.EnumValue<SizeAndWeight.SizeUnit> SIZE_UNIT = BUILDER_CLIENT
            .comment("Unit used to show fish size")
            .translation("starcatcher.configuration.size_unit")
            .defineEnum("size_unit", SizeAndWeight.SizeUnit.METRIC);

    ForgeConfigSpec.EnumValue<SizeAndWeight.WeightUnit> WEIGHT_UNIT = BUILDER_CLIENT
            .comment("Unit used to show fish weight")
            .translation("starcatcher.configuration.weight_unit")
            .defineEnum("weight_unit", SizeAndWeight.WeightUnit.METRIC);

    ForgeConfigSpec.EnumValue<Sort> SORT = BUILDER_CLIENT
            .comment("Order of the fish entries in the guide")
            .translation("starcatcher.configuration.sort")
            .defineEnum("sort", Sort.ALPHABETICAL_DOWN);

    ForgeConfigSpec.BooleanValue REMOVE_NOTIFICATION_ON_HOVER = BUILDER_CLIENT
            .comment("If enabled the new fish notifications will be removed when hovering on the index, instead of only when visiting the specific fish entry")
            .translation("starcatcher.configuration.remove_notif_on_hover")
            .define("remove_notif_on_hover", true);


    //accessibility
    ForgeConfigSpec.BooleanValue MORA_JAI_ICONS = BUILDER_CLIENT
            .pop()
            .comment("Accessibility settings")
            .translation("starcatcher.configuration.accessibility")
            .push("accessibility")
            .comment("Shows an icon for each color on the tiles of mora jai boxes")
            .translation("starcatcher.configuration.mora_jai_icons")
            .define("mora_jai_icons", true);


    //ui moving & scale
    ForgeConfigSpec.IntValue MINIGAME_X_OFFSET = BUILDER_CLIENT
            .pop()
            .comment("Position and scale of the ui overlays")
            .translation("starcatcher.configuration.ui_settings")
            .push("ui_settings")
            .translation("starcatcher.configuration.ui_minigame")
            .push("minigame")
            .comment("Horizontal offset of the fishing minigame")
            .translation("starcatcher.configuration.minigame_x_offset")
            .defineInRange("minigame_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue MINIGAME_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fishing minigame")
            .translation("starcatcher.configuration.minigame_y_offset")
            .defineInRange("minigame_y_offset", 0, -10000, 10000);

    ForgeConfigSpec.DoubleValue MINIGAME_RENDER_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the fishing minigame")
            .translation("starcatcher.configuration.minigame_scale")
            .defineInRange("minigame_scale", 1.5, 0.1, 6), "x");

    ForgeConfigSpec.IntValue TOURNAMENT_X_OFFSET = BUILDER_CLIENT
            .pop()
            .translation("starcatcher.configuration.ui_tournament")
            .push("tournament")
            .comment("Horizontal offset of the tournament overlay")
            .translation("starcatcher.configuration.tournament_x_offset")
            .defineInRange("tournament_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue TOURNAMENT_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the tournament overlay")
            .translation("starcatcher.configuration.tournament_y_offset")
            .defineInRange("tournament_y_offset", 0, -10000, 10000);

    ForgeConfigSpec.DoubleValue TOURNAMENT_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the tournament overlay")
            .translation("starcatcher.configuration.tournament_scale")
            .defineInRange("tournament_scale", 1d, -10000, 10000), "x");

    ForgeConfigSpec.IntValue RADAR_X_OFFSET = BUILDER_CLIENT
            .pop()
            .translation("starcatcher.configuration.ui_radar")
            .push("radar")
            .comment("Horizontal offset of the fish radar overlay")
            .translation("starcatcher.configuration.radar_x_offset")
            .defineInRange("radar_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue RADAR_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fish radar overlay")
            .translation("starcatcher.configuration.radar_y_offset")
            .defineInRange("radar_y_offset", 80, -10000, 10000);

    ForgeConfigSpec.DoubleValue RADAR_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the fish radar overlay")
            .translation("starcatcher.configuration.radar_scale")
            .defineInRange("radar_scale", 1d, -10000, 10000), "x");

    ForgeConfigSpec.IntValue TRACKER_X_OFFSET = BUILDER_CLIENT
            .pop()
            .translation("starcatcher.configuration.ui_tracker")
            .push("tracker")
            .comment("Horizontal offset of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_x_offset")
            .defineInRange("tracker_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue TRACKER_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_y_offset")
            .defineInRange("tracker_y_offset", -50, -10000, 10000);

    ForgeConfigSpec.DoubleValue TRACKER_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_scale")
            .defineInRange("tracker_scale", 1d, -10000, 10000), "x");

    ForgeConfigSpec.IntValue NOTIFICATION_X_OFFSET = BUILDER_CLIENT
            .pop()
            .translation("starcatcher.configuration.ui_notification")
            .push("notification")
            .comment("Horizontal offset of the caught fish notification")
            .translation("starcatcher.configuration.notification_x_offset")
            .defineInRange("notification_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue NOTIFICATION_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the caught fish notification")
            .translation("starcatcher.configuration.notification_y_offset")
            .defineInRange("notification_y_offset", 0, -10000, 10000);

    ForgeConfigSpec.DoubleValue NOTIFICATION_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the caught fish notification")
            .translation("starcatcher.configuration.notification_scale")
            .defineInRange("notification_scale", 1d, 0.1, 6), "x");

    ForgeConfigSpec.IntValue ANNOUNCEMENT_X_OFFSET = BUILDER_CLIENT
            .pop()
            .translation("starcatcher.configuration.ui_announcement")
            .push("announcement")
            .comment("Horizontal offset of the tournament announcement")
            .translation("starcatcher.configuration.announcement_x_offset")
            .defineInRange("announcement_x_offset", 0, -10000, 10000);

    ForgeConfigSpec.IntValue ANNOUNCEMENT_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the tournament announcement")
            .translation("starcatcher.configuration.announcement_y_offset")
            .defineInRange("announcement_y_offset", 0, -10000, 10000);

    ForgeConfigSpec.DoubleValue ANNOUNCEMENT_SCALE = ConfigOptIn.unit(BUILDER_CLIENT
            .comment("Scale of the tournament announcement")
            .translation("starcatcher.configuration.announcement_scale")
            .defineInRange("announcement_scale", 1d, 0.1, 6), "x");


    ForgeConfigSpec SPEC = BUILDER_CLIENT.pop(2).build();


    ForgeConfigSpec.Builder BUILDER_SERVER = new ForgeConfigSpec.Builder();


    //first join & vanilla rod
    ForgeConfigSpec.BooleanValue GIVE_GUIDE = BUILDER_SERVER
            .comment("Guide and rod awarding, and the vanilla rod")
            .translation("starcatcher.configuration.first_join")
            .push("first_join")
            .comment("Award guide when joining the world/server once per player")
            .translation("starcatcher.configuration.give_guide")
            .define("give_guide", true);

    ForgeConfigSpec.BooleanValue GIVE_ROD = BUILDER_SERVER
            .comment("Award rod & guide the first time a player fishes with a vanilla fishing rod")
            .translation("starcatcher.configuration.give_rod")
            .define("give_rod", true);

    ForgeConfigSpec.BooleanValue DISABLE_VANILLA_ROD = BUILDER_SERVER
            .comment("Disables the vanilla rod, it can still be used for crafting")
            .translation("starcatcher.configuration.disable_vanilla_rod")
            .define("disable_vanilla_rod", true);


    //minigame
    ForgeConfigSpec.BooleanValue ENABLE_MINIGAME = BUILDER_SERVER
            .pop()
            .comment("Minigame toggles")
            .translation("starcatcher.configuration.minigame")
            .push("minigame")
            .comment("Enables/disables the fishing minigame")
            .translation("starcatcher.configuration.enable_minigame")
            .define("enable_minigame", true);

    ConfigRarity MINIGAME_TREASURE_CHANCES = ConfigRarity.define(BUILDER_SERVER
            .comment("Base chance to spawn a treasure on each hit")
            .translation("starcatcher.configuration.minigame_treasure_chances"), "minigame_treasure_chances", 2,
            Rarity.TRASH, Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY);

    ConfigRarity SKIPPED_MINIGAME_TREASURE_CHANCES = ConfigRarity.define(BUILDER_SERVER
            .comment("Base treasure chance when the minigame is skipped")
            .translation("starcatcher.configuration.skipped_minigame_treasure_chances"), "skipped_minigame_treasure_chances", 5,
            Rarity.TRASH, Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY);

    ForgeConfigSpec.BooleanValue HIDE_TREASURES = BUILDER_SERVER
            .comment("Hides the treasure item during minigame")
            .translation("starcatcher.configuration.hide_treasures")
            .define("hide_treasures", false);

    ForgeConfigSpec.BooleanValue HIDE_CATCHES = ConfigOptIn.requires(BUILDER_SERVER
            .comment("Hides the catch during minigame")
            .translation("starcatcher.configuration.hide_catches")
            .define("hide_catches", false), ENABLE_MINIGAME);


    //global minigame difficulty
    ForgeConfigSpec.DoubleValue VANISHING_RATE_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .pop()
            .comment("Global minigame difficulty multipliers")
            .translation("starcatcher.configuration.difficulty")
            .push("difficulty")
            .comment("Adjusts the vanishing rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.vanishing_rate_multiplier")
            .defineInRange("vanishing_rate_multiplier", 1d, 0d, 10d), "x");

    ForgeConfigSpec.DoubleValue MOVING_SPEED_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Adjusts the moving sweet-spots speed, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.moving_speed_multiplier")
            .defineInRange("moving_speed_multiplier", 1d, 0d, 10d), "x");

    ForgeConfigSpec.DoubleValue PENALTY_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Adjusts the penalty for missing rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.penalty_multiplier")
            .defineInRange("penalty_multiplier", 1d, 0d, 10d), "x");

    ForgeConfigSpec.DoubleValue DECAY_RATE_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Adjusts the fish decay rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.decay_multiplier")
            .defineInRange("decay_multiplier", 1d, 0d, 10d), "x");

    ForgeConfigSpec.DoubleValue HP_RATE_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Adjusts the fish's HP, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.hp_multiplier")
            .defineInRange("hp_multiplier", 1d, 0d, 10d), "x");

    ForgeConfigSpec.DoubleValue HANDLE_SPEED_MULTIPLIER = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Adjusts the handle speed, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.handle_speed_multiplier")
            .defineInRange("handle_speed_multiplier", 1d, 0d, 10d), "x");


    //bobber timing
    ForgeConfigSpec.IntValue BASE_MIN_TICKS_TO_FISH = ConfigOptIn.unit(BUILDER_SERVER
            .pop()
            .comment("How long the bobber takes to get a bite")
            .translation("starcatcher.configuration.bobber")
            .push("bobber")
            .comment("How many ticks should the bobber bobble for before being allowed to catch a fish (excluding modifiers)")
            .translation("starcatcher.configuration.base_min_ticks")
            .defineInRange("base_min_ticks", 100, 0, 999999), "starcatcher.configuration.unit.ticks");

    ForgeConfigSpec.IntValue BASE_MAX_TICKS_TO_FISH = ConfigOptIn.unit(BUILDER_SERVER
            .comment("How many ticks at the maximum should the bobber bob for (excluding modifiers)")
            .translation("starcatcher.configuration.base_max_ticks")
            .defineInRange("base_max_ticks", 500, 0, 999999), "starcatcher.configuration.unit.ticks");

    ForgeConfigSpec.DoubleValue BASE_CHANCE_TO_FISH = ConfigOptIn.unit(BUILDER_SERVER
            .comment("The % chance to get a bite every second")
            .translation("starcatcher.configuration.base_chance_per_second")
            .defineInRange("base_chance_per_second", 9.5d, 0, 100), "%");


    //guide
    ForgeConfigSpec.BooleanValue ENABLE_GUIDE_HELP_PAGES = BUILDER_SERVER
            .pop()
            .comment("Fishing guide settings")
            .translation("starcatcher.configuration.guide")
            .push("guide")
            .comment("Whether players should see and access the guide help pages")
            .translation("starcatcher.configuration.enable_guide_help_pages")
            .define("enable_guide_help_pages", true);

    ForgeConfigSpec.BooleanValue HIDE_ENTRIES_UNTIL_FOUND = BUILDER_SERVER
            .comment("Hides entries in the guide book until one has been caught.")
            .translation("starcatcher.configuration.hide_entries_until_found")
            .define("hide_entries_until_found", true);

    ForgeConfigSpec.BooleanValue ALLOW_GUIDE_KEYBIND = BUILDER_SERVER
            .comment("Allows players to use a keybind to open the guide without having the item")
            .translation("starcatcher.configuration.allow_guide_keybind")
            .define("allow_guide_keybind", true);

    ForgeConfigSpec.BooleanValue ENABLE_FTB_TEAM_SHARING = BUILDER_SERVER
            .comment("Enables/disables fishes caught being unlocked for all online team members.")
            .comment("Offline players won't be awarded the entry.")
            .translation("starcatcher.configuration.enable_ftb_team_sharing")
            .define("enable_ftb_team_sharing", true);


    //caught fish
    ForgeConfigSpec.BooleanValue SAVE_DATA_TO_ITEMS = BUILDER_SERVER
            .pop()
            .comment("Caught fish data and model scale")
            .translation("starcatcher.configuration.caught_fish")
            .push("caught_fish")
            .comment("If enabled the size, weight, percentile, rarity & golden values will be saved to the item for displaying")
            .translation("starcatcher.configuration.save_data_to_items")
            .define("save_data_to_items", true);

    ForgeConfigSpec.BooleanValue SINGLE_GOLDEN_CATCH = BUILDER_SERVER
            .comment("If enabled each golden fish can only be caught once per player. If disabled golden fish can be caught again.")
            .translation("starcatcher.configuration.single_golden_catch")
            .define("single_golden_catch", true);

    ForgeConfigSpec.DoubleValue FISH_MAX_SCALE = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Controls the maximum scale of the fish model based on the size and weight percentile")
            .translation("starcatcher.configuration.fish_percentile_size_max_scale")
            .defineInRange("fish_percentile_size_max_scale", 1.5d, 0, 10), "x");

    ForgeConfigSpec.DoubleValue FISH_MIN_SCALE = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Controls the minimum scale of the fish model based on the size and weight percentile")
            .translation("starcatcher.configuration.fish_percentile_size_min_scale")
            .defineInRange("fish_percentile_size_min_scale", 0.5d, 0, 10), "x");


    //items & blocks
    ForgeConfigSpec.BooleanValue ENABLE_ROD_DURABILITY = BUILDER_SERVER
            .pop()
            .comment("Rods, worms, tackle box and aquarium")
            .translation("starcatcher.configuration.items_and_blocks")
            .push("items_and_blocks")
            .comment("Enable Starcatcher's fishing rod durability")
            .translation("starcatcher.configuration.enable_rod_durability")
            .define("enable_rod_durability", false);

    ForgeConfigSpec.BooleanValue ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS = BUILDER_SERVER
            .comment("Enables/disables the ability to bonemeal block for worms.")
            .translation("starcatcher.configuration.enable_worms")
            .define("enable_worms", true);

    ForgeConfigSpec.BooleanValue RESTRICT_TACKLE_BOX_TO_TAG = BUILDER_SERVER
            .comment("Restricts items placeable inside the tackle box to #starcatcher:placeable_in_tackle_box")
            .translation("starcatcher.configuration.restrict_tackle_box_to_tag")
            .define("restrict_tackle_box_to_tag", true);

    ForgeConfigSpec.IntValue MAX_TACKLE_BOX_FISH_STORAGE = BUILDER_SERVER
            .comment("Sets the maximum number of fishes the tackle box can store in its 'infinite slot'")
            .translation("starcatcher.configuration.max_tackle_box_fish_storage")
            .defineInRange("max_tackle_box_fish_storage", 1000, 0, 99999);

    ForgeConfigSpec.ConfigValue<Integer> MAX_FISH_CRATE_STORAGE = BUILDER_SERVER
            .comment("Sets the maximum number of fish a fish crate can store, from 1 to 1000")
            .translation("starcatcher.configuration.max_fish_crate_storage")
            .define("max_fish_crate_storage", 1000, o -> o instanceof Integer i && i >= 1 && i <= 1000);

    ForgeConfigSpec.IntValue AQUARIUM_FISH_MOVEMENT_COOLDOWN = ConfigOptIn.unit(BUILDER_SERVER
            .comment("Base cooldown in ticks between fish movements in the aquarium, a random 0-99 ticks is added on top")
            .translation("starcatcher.configuration.aquarium_fish_movement_cooldown")
            .defineInRange("aquarium_fish_movement_cooldown", 20, 0, 12000), "starcatcher.configuration.unit.ticks");


    //mora jai boxes
    ConfigMoraJai ANGLERS_MIGHT_DURATION = ConfigMoraJai.define(BUILDER_SERVER
            .pop()
            .comment("Rewards for solving Mora Jai boxes")
            .translation("starcatcher.configuration.mora_jai")
            .push("mora_jai")
            .comment("Duration of Angler's Might in seconds, 0 disables the effect")
            .translation("starcatcher.configuration.anglers_might_duration"), "anglers_might_duration",
            30, 120, 600, 3600, "starcatcher.configuration.unit.seconds");

    ConfigMoraJai MORA_JAI_LOOT_ROLLS = ConfigMoraJai.define(BUILDER_SERVER
            .comment("Number of main loot rolls, 0 disables main rewards")
            .translation("starcatcher.configuration.mora_jai_loot_rolls"), "mora_jai_loot_rolls",
            1, 1, 1, 10, "");

    ConfigMoraJai MORA_JAI_MIN_EXTRA_ROLLS = ConfigMoraJai.define(BUILDER_SERVER
            .comment("Minimum number of extra loot rolls")
            .translation("starcatcher.configuration.mora_jai_min_extra_rolls"), "mora_jai_min_extra_rolls",
            1, 1, 2, 10, "");

    ConfigMoraJai MORA_JAI_MAX_EXTRA_ROLLS = ConfigMoraJai.define(BUILDER_SERVER
            .comment("Maximum number of extra loot rolls, at least the minimum")
            .translation("starcatcher.configuration.mora_jai_max_extra_rolls"), "mora_jai_max_extra_rolls",
            1, 2, 3, 10, "");


    //natural spawning
    ForgeConfigSpec.BooleanValue ENABLE_NATURAL_SPAWNING = BUILDER_SERVER
            .pop()
            .comment("Fish entities spawning naturally in water and lava")
            .translation("starcatcher.configuration.natural_spawning")
            .push("natural_spawning")
            .comment("Bucketable fish spawn naturally in water and lava where they can be caught")
            .translation("starcatcher.configuration.enable_natural_spawning")
            .define("enable_natural_spawning", false);

    ForgeConfigSpec.EnumValue<Rarity> NATURAL_SPAWNING_MAX_RARITY = ConfigOptIn.requires(BUILDER_SERVER
            .comment("Highest rarity that can spawn naturally")
            .translation("starcatcher.configuration.natural_spawning_max_rarity")
            .defineEnum("natural_spawning_max_rarity", Rarity.UNCOMMON, Rarity.TRASH, Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY), ENABLE_NATURAL_SPAWNING);

    ForgeConfigSpec.BooleanValue NATURAL_SPAWNING_DROP_STARCAUGHT_FISH = ConfigOptIn.requires(BUILDER_SERVER
            .comment("Naturally spawned fish drop a Starcaught Fish when killed, instead of the actual fish")
            .translation("starcatcher.configuration.natural_spawning_drop_starcaught_fish")
            .define("natural_spawning_drop_starcaught_fish", false), ENABLE_NATURAL_SPAWNING);

    ForgeConfigSpec.BooleanValue NATURAL_SPAWNING_SIZE_AND_WEIGHT = ConfigOptIn.requires(BUILDER_SERVER
            .comment("Naturally spawned fish have a random size and weight")
            .translation("starcatcher.configuration.natural_spawning_size_and_weight")
            .define("natural_spawning_size_and_weight", false), ENABLE_NATURAL_SPAWNING);

    ForgeConfigSpec.IntValue NATURAL_SPAWNING_MAX_SIZE_AND_WEIGHT = ConfigOptIn.requires(ConfigOptIn.unit(BUILDER_SERVER
            .comment("Biggest percentile naturally spawned fish can have, 0% is the biggest and heaviest, 50% is average")
            .translation("starcatcher.configuration.natural_spawning_max_size_and_weight")
            .defineInRange("natural_spawning_max_size_and_weight", 50, 0, 100), "%"), NATURAL_SPAWNING_SIZE_AND_WEIGHT);

    ForgeConfigSpec.DoubleValue NATURAL_SPAWNING_GOLDEN_CHANCE = ConfigOptIn.requires(ConfigOptIn.unit(BUILDER_SERVER
            .comment("The % chance for naturally spawned fish to be golden, golden fish are always the biggest")
            .translation("starcatcher.configuration.natural_spawning_golden_chance")
            .defineInRange("natural_spawning_golden_chance", 1d, 0, 100), "%"), ENABLE_NATURAL_SPAWNING);

    ForgeConfigSpec.BooleanValue ENABLE_TARGETED_BAIT_THROWING = BUILDER_SERVER
            .comment("Right clicking targeted bait throws it, with a chance to spawn its fish when it lands on water or lava")
            .translation("starcatcher.configuration.enable_targeted_bait_throwing")
            .define("enable_targeted_bait_throwing", true);


    ForgeConfigSpec SPEC_SERVER = BUILDER_SERVER.pop().build();


    ForgeConfigSpec.Builder BUILDER_COMMON = new ForgeConfigSpec.Builder();

    //compat
    ForgeConfigSpec.BooleanValue CREATE_FISH_WITHOUT_CREATE = BUILDER_COMMON
            .comment("Fish made for other mods")
            .translation("starcatcher.configuration.compat")
            .push("compat")
            .comment("Allows the Create fish to be caught without Create installed. On servers, only the server's setting matters.")
            .translation("starcatcher.configuration.create_fish_without_create")
            .worldRestart()
            .define("create_fish_without_create", false);


    ForgeConfigSpec SPEC_COMMON = BUILDER_COMMON.pop().build();
}
