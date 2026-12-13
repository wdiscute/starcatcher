package com.wdiscute.starcatcher;

import com.wdiscute.starcatcher.fish.SizeAndWeight;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import net.minecraftforge.common.ForgeConfigSpec;

//comments are written to the config file as is, so they stay in english
//the config screen and /starcatcher config use the translation key + ".tooltip" from the lang file instead
public interface SCConfig
{
    //---------------- client ----------------

    ForgeConfigSpec.Builder BUILDER_CLIENT = new ForgeConfigSpec.Builder();


    //ui moving & scale, the only pushed section, keys inside it are saved under [ui_settings]
    ForgeConfigSpec.DoubleValue MINIGAME_X_OFFSET = BUILDER_CLIENT
            .push("ui_settings")
            .comment("Horizontal offset of the fishing minigame")
            .translation("starcatcher.configuration.minigame_x_offset")
            .defineInRange("minigame_x_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue MINIGAME_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fishing minigame")
            .translation("starcatcher.configuration.minigame_y_offset")
            .defineInRange("minigame_y_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue MINIGAME_RENDER_SCALE = BUILDER_CLIENT
            .comment("Scale of the fishing minigame")
            .translation("starcatcher.configuration.minigame_scale")
            .defineInRange("minigame_scale", 1.5, 0.1, 6);

    ForgeConfigSpec.DoubleValue TOURNAMENT_X_OFFSET = BUILDER_CLIENT
            .comment("Horizontal offset of the tournament overlay")
            .translation("starcatcher.configuration.tournament_x_offset")
            .defineInRange("tournament_x_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue TOURNAMENT_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the tournament overlay")
            .translation("starcatcher.configuration.tournament_y_offset")
            .defineInRange("tournament_y_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue TOURNAMENT_SCALE = BUILDER_CLIENT
            .comment("Scale of the tournament overlay")
            .translation("starcatcher.configuration.tournament_scale")
            .defineInRange("tournament_scale", 1d, -10000, 10000);

    ForgeConfigSpec.DoubleValue RADAR_X_OFFSET = BUILDER_CLIENT
            .comment("Horizontal offset of the fish radar overlay")
            .translation("starcatcher.configuration.radar_x_offset")
            .defineInRange("radar_x_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue RADAR_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fish radar overlay")
            .translation("starcatcher.configuration.radar_y_offset")
            .defineInRange("radar_y_offset", 80d, -10000, 10000);

    ForgeConfigSpec.DoubleValue RADAR_SCALE = BUILDER_CLIENT
            .comment("Scale of the fish radar overlay")
            .translation("starcatcher.configuration.radar_scale")
            .defineInRange("radar_scale", 1d, -10000, 10000);

    ForgeConfigSpec.DoubleValue TRACKER_X_OFFSET = BUILDER_CLIENT
            .comment("Horizontal offset of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_x_offset")
            .defineInRange("tracker_x_offset", 0d, -10000, 10000);

    ForgeConfigSpec.DoubleValue TRACKER_Y_OFFSET = BUILDER_CLIENT
            .comment("Vertical offset of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_y_offset")
            .defineInRange("tracker_y_offset", -50d, -10000, 10000);

    ForgeConfigSpec.DoubleValue TRACKER_SCALE = BUILDER_CLIENT
            .comment("Scale of the fish tracker overlay")
            .translation("starcatcher.configuration.tracker_scale")
            .defineInRange("tracker_scale", 1d, -10000, 10000);


    //minigame, pop() closes ui_settings so everything after is top level again
    ForgeConfigSpec.DoubleValue HIT_DELAY = BUILDER_CLIENT
            .pop()
            .comment("Shifts when minigame hits are registered, to make up for input or display delay")
            .translation("starcatcher.configuration.hit_delay")
            .defineInRange("hit_delay", 0.0d, -20, 20);

    ForgeConfigSpec.BooleanValue DEBUG_MINIGAME = BUILDER_CLIENT
            .comment("Shows a bunch of extra text info during the minigame for debugging")
            .translation("starcatcher.configuration.debug")
            .define("debug", false);


    //sounds
    ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_SOUNDS = BUILDER_CLIENT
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
    ForgeConfigSpec.IntValue OVERLAY_UPDATE_FREQUENCY = BUILDER_CLIENT
            .comment("How many MS to wait before refreshing starcatcher's ui overlays (not in minigame)")
            .translation("starcatcher.configuration.overlay_update_frequency")
            .defineInRange("overlay_update_frequency", 1000, 100, Integer.MAX_VALUE);

    ForgeConfigSpec.BooleanValue SHOW_CAUGHT_FISH_OVERLAY = BUILDER_CLIENT
            .comment("Shows the caught fish, its size, weight and percentile above the hotbar after catching a fish")
            .translation("starcatcher.configuration.show_caught_fish_overlay")
            .define("show_caught_fish_overlay", true);


    //guide
    ForgeConfigSpec.BooleanValue REMOVE_NOTIFICATION_ON_HOVER = BUILDER_CLIENT
            .comment("If enabled the new fish notifications will be removed when hovering on the index, instead of only when visiting the specific fish entry")
            .translation("starcatcher.configuration.remove_notif_on_hover")
            .define("remove_notif_on_hover", true);

    ForgeConfigSpec.EnumValue<SizeAndWeight.Units> UNIT = BUILDER_CLIENT
            .comment("Units used to show fish size and weight")
            .translation("starcatcher.configuration.units")
            .defineEnum("units", SizeAndWeight.Units.METRIC);

    ForgeConfigSpec.EnumValue<FishingGuideScreen.Sort> SORT = BUILDER_CLIENT
            .comment("Order of the fish entries in the guide")
            .translation("starcatcher.configuration.sort")
            .defineEnum("sort", FishingGuideScreen.Sort.ALPHABETICAL_DOWN);


    ForgeConfigSpec SPEC = BUILDER_CLIENT.build();


    //---------------- server ----------------

    ForgeConfigSpec.Builder BUILDER_SERVER = new ForgeConfigSpec.Builder();


    //first join & vanilla rod
    ForgeConfigSpec.BooleanValue GIVE_GUIDE = BUILDER_SERVER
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
            .comment("Enables/disables the fishing minigame")
            .translation("starcatcher.configuration.enable_minigame")
            .define("enable_minigame", true);

    ForgeConfigSpec.BooleanValue HIDE_TREASURES = BUILDER_SERVER
            .comment("Hides the treasure item during minigame")
            .translation("starcatcher.configuration.hide_treasures")
            .define("hide_treasures", false);

    ForgeConfigSpec.BooleanValue HIDE_CATCHES = BUILDER_SERVER
            .comment("Hides the catch during minigame")
            .translation("starcatcher.configuration.hide_catches")
            .define("hide_catches", false);


    //global minigame difficulty
    ForgeConfigSpec.DoubleValue VANISHING_RATE_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the vanishing rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.vanishing_rate_multiplier")
            .defineInRange("vanishing_rate_multiplier", 1d, 0d, 10d);

    ForgeConfigSpec.DoubleValue MOVING_SPEED_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the moving sweet-spots speed, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.moving_speed_multiplier")
            .defineInRange("moving_speed_multiplier", 1d, 0d, 10d);

    ForgeConfigSpec.DoubleValue PENALTY_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the penalty for missing rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.penalty_multiplier")
            .defineInRange("penalty_multiplier", 1d, 0d, 10d);

    ForgeConfigSpec.DoubleValue DECAY_RATE_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the fish decay rate, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.decay_multiplier")
            .defineInRange("decay_multiplier", 1d, 0d, 10d);

    ForgeConfigSpec.DoubleValue HP_RATE_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the fish's HP, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.hp_multiplier")
            .defineInRange("hp_multiplier", 1d, 0d, 10d);

    ForgeConfigSpec.DoubleValue HANDLE_SPEED_MULTIPLIER = BUILDER_SERVER
            .comment("Adjusts the handle speed, useful if you want to adjust the fishes' difficulty globally.")
            .translation("starcatcher.configuration.handle_speed_multiplier")
            .defineInRange("handle_speed_multiplier", 1d, 0d, 10d);


    //bobber timing
    ForgeConfigSpec.IntValue BASE_MIN_TICKS_TO_FISH = BUILDER_SERVER
            .comment("How many ticks should the bobber bobble for before being allowed to catch a fish (excluding modifiers)")
            .translation("starcatcher.configuration.base_min_ticks")
            .defineInRange("base_min_ticks", 100, 0, 999999);

    ForgeConfigSpec.IntValue BASE_MAX_TICKS_TO_FISH = BUILDER_SERVER
            .comment("How many ticks at the maximum should the bobber bob for (excluding modifiers)")
            .translation("starcatcher.configuration.base_max_ticks")
            .defineInRange("base_max_ticks", 300, 0, 999999);

    ForgeConfigSpec.DoubleValue BASE_CHANCE_TO_FISH = BUILDER_SERVER
            .comment("The rod weight to fish every tick (out of 1)")
            .translation("starcatcher.configuration.base_chance")
            .defineInRange("base_chance", 0.005d, 0, 1);


    //guide
    ForgeConfigSpec.BooleanValue ENABLE_GUIDE_HELP_PAGES = BUILDER_SERVER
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
            .comment("If enabled the size, weight, percentile, rarity & golden values will be saved to the item for displaying")
            .translation("starcatcher.configuration.save_data_to_items")
            .define("save_data_to_items", true);

    ForgeConfigSpec.BooleanValue SINGLE_GOLDEN_CATCH = BUILDER_SERVER
            .comment("If enabled each golden fish can only be caught once per player. If disabled golden fish can be caught again.")
            .translation("starcatcher.configuration.single_golden_catch")
            .define("single_golden_catch", true);

    ForgeConfigSpec.DoubleValue FISH_MAX_SCALE = BUILDER_SERVER
            .comment("Controls the maximum scale of the fish model based on the size and weight percentile")
            .translation("starcatcher.configuration.fish_percentile_size_max_scale")
            .defineInRange("fish_percentile_size_max_scale", 1.5d, 0, 100);

    ForgeConfigSpec.DoubleValue FISH_MIN_SCALE = BUILDER_SERVER
            .comment("Controls the minimum scale of the fish model based on the size and weight percentile")
            .translation("starcatcher.configuration.fish_percentile_size_min_scale")
            .defineInRange("fish_percentile_size_min_scale", 0.5d, 0, 100);


    //items & blocks
    ForgeConfigSpec.BooleanValue ENABLE_ROD_DURABILITY = BUILDER_SERVER
            .comment("Enable Starcatcher's fishing rod durability")
            .translation("starcatcher.configuration.enable_rod_durability")
            .define("enable_rod_durability", false);

    ForgeConfigSpec.BooleanValue ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS = BUILDER_SERVER
            .comment("Enables/disables the ability to bonemeal block for worms.")
            .translation("starcatcher.configuration.enable_worms")
            .define("enable_worms", true);

    ForgeConfigSpec.BooleanValue RESTRICT_TACKLE_BOX_TO_TAG = BUILDER_SERVER
            .comment("Restricts items placeable inside the tackle box to #starcatcher:placeable_in_tacle_box")
            .translation("starcatcher.configuration.restrict_tackle_box_to_tag")
            .define("restrict_tackle_box_to_tag", true);

    ForgeConfigSpec.IntValue MAX_TACKLE_BOX_FISH_STORAGE = BUILDER_SERVER
            .comment("Sets the maximum number of fishes the tackle box can store in its 'infinite slot'")
            .translation("starcatcher.configuration.max_tackle_box_fish_storage")
            .defineInRange("max_tackle_box_fish_storage", 99999, 0, 99999);

    ForgeConfigSpec.IntValue AQUARIUM_FISH_MOVEMENT_COOLDOWN = BUILDER_SERVER
            .comment("Base cooldown in ticks between fish movements in the aquarium, a random 0-99 ticks is added on top")
            .translation("starcatcher.configuration.aquarium_fish_movement_cooldown")
            .defineInRange("aquarium_fish_movement_cooldown", 20, 0, 12000);


    ForgeConfigSpec SPEC_SERVER = BUILDER_SERVER.build();
}
