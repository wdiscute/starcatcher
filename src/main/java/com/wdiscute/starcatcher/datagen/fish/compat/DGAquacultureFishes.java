package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Textures;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingSnowModifier;
import com.wdiscute.starcatcher.registry.fishrestrictions.*;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;
import net.minecraft.resources.Identifier;

public class DGAquacultureFishes
{
    static final Identifier HOT = Utils.rl("c", "is_hot");
    static final Identifier SNOWY = Utils.rl("c", "is_snowy");

    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //                                                   ,--.   ,--.                                 ,---.
        // ,--,--.  ,---.  ,--.,--.  ,--,--.  ,---. ,--.,--. |  | ,-'  '-. ,--.,--. ,--.--.  ,---.      '.-.  \
        //' ,-.  | | .-. | |  ||  | ' ,-.  | | .--' |  ||  | |  | '-.  .-' |  ||  | |  .--' | .-. :      .-' .'
        //\ '-'  | ' '-' | '  ''  ' \ '-'  | \ `--. '  ''  ' |  |   |  |   '  ''  ' |  |    \   --.     /   '-.
        // `--`--'  `-|  |  `----'   `--`--'  `---'  `----'  `--'   `--'    `----'  `--'     `----'     '-----'
        //            `--'

        //inland
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(HOT).blacklistedTag(SNOWY))
                        .withFish("aquaculture", "smallmouth_bass")
                        .withBucketedFish("aquaculture", "smallmouth_bass_bucket")
                        .withEntityToSpawn("aquaculture", "smallmouth_bass")
                        .withSizeAndWeight(30, 10, 1500, 500)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(Utils.rl("c", "is_cold")).blacklistedTag(SNOWY))
                        .withFish("aquaculture", "largemouth_bass")
                        .withBucketedFish("aquaculture", "largemouth_bass_bucket")
                        .withEntityToSpawn("aquaculture", "largemouth_bass")
                        .withSizeAndWeight(45, 15, 2500, 1500)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland())
                        .withFish("aquaculture", "bluegill")
                        .withBucketedFish("aquaculture", "bluegill_bucket")
                        .withEntityToSpawn("aquaculture", "bluegill")
                        .withSizeAndWeight(15, 3, 300, 200)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(HOT))
                        .withFish("aquaculture", "brown_trout")
                        .withBucketedFish("aquaculture", "brown_trout_bucket")
                        .withEntityToSpawn("aquaculture", "brown_trout")
                        .withSizeAndWeight(45, 15, 3000, 2000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT)
                        .withWeather(WeatherRestriction.CLEAR),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland())
                        .withFish("aquaculture", "carp")
                        .withBucketedFish("aquaculture", "carp_bucket")
                        .withEntityToSpawn("aquaculture", "carp")
                        .withSizeAndWeight(60, 20, 10000, 4000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withWeather(WeatherRestriction.RAIN),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(SNOWY))
                        .withFish("aquaculture", "catfish")
                        .withBucketedFish("aquaculture", "catfish_bucket")
                        .withEntityToSpawn("aquaculture", "catfish")
                        .withSizeAndWeight(150, 40, 100000, 25000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.vanishing().withHP(200))
                        .withWeather(WeatherRestriction.RAIN),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(SNOWY))
                        .withFish("aquaculture", "gar")
                        .withBucketedFish("aquaculture", "gar_bucket")
                        .withEntityToSpawn("aquaculture", "gar")
                        .withSizeAndWeight(160, 30, 160000, 20000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland())
                        .withFish("aquaculture", "minnow")
                        .withBucketedFish("aquaculture", "minnow_bucket")
                        .withEntityToSpawn("aquaculture", "minnow")
                        .withSizeAndWeight(6, 4, 10, 4)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(HOT))
                        .withFish("aquaculture", "muskellunge")
                        .withBucketedFish("aquaculture", "muskellunge_bucket")
                        .withEntityToSpawn("aquaculture", "muskellunge")
                        .withSizeAndWeight(100, 10, 7000, 3000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().withHP(150))
                        .withDaytimeRestriction(DaytimeRestriction.MIDNIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, inland().blacklistedTag(HOT))
                        .withFish("aquaculture", "perch")
                        .withBucketedFish("aquaculture", "perch_bucket")
                        .withEntityToSpawn("aquaculture", "perch")
                        .withSizeAndWeight(20, 5, 500, 200)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY)
                        .withWeather(WeatherRestriction.CLEAR),
                "aquaculture"
        );

        //deserts, badlands and savannas
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, dryLands())
                        .withFish("aquaculture", "bayad")
                        .withBucketedFish("aquaculture", "bayad_bucket")
                        .withEntityToSpawn("aquaculture", "bayad")
                        .withSizeAndWeight(170, 30, 150000, 20000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM_MIRAGE)
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, dryLands())
                        .withFish("aquaculture", "boulti")
                        .withBucketedFish("aquaculture", "boulti_bucket")
                        .withEntityToSpawn("aquaculture", "boulti")
                        .withSizeAndWeight(40, 10, 4000, 300)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM_MIRAGE)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, dryLands())
                        .withFish("aquaculture", "capitaine")
                        .withBucketedFish("aquaculture", "capitaine_bucket")
                        .withEntityToSpawn("aquaculture", "capitaine")
                        .withSizeAndWeight(130, 50, 12000, 3000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD_MIRAGE)
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, dryLands())
                        .withFish("aquaculture", "synodontis")
                        .withBucketedFish("aquaculture", "synodontis_bucket")
                        .withEntityToSpawn("aquaculture", "synodontis")
                        .withSizeAndWeight(35, 15, 1000, 300)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY_MIRAGE),
                "aquaculture"
        );

        //cold oceans and beaches
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas())
                        .withFish("aquaculture", "atlantic_cod")
                        .withBucketedFish("aquaculture", "atlantic_cod_bucket")
                        .withEntityToSpawn("aquaculture", "atlantic_cod")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(100, 50, 15000, 10000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM_FROZEN.moving().withHP(200).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas())
                        .withFish("aquaculture", "blackfish")
                        .withBucketedFish("aquaculture", "blackfish_bucket")
                        .withEntityToSpawn("aquaculture", "blackfish")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(50, 20, 5000, 3000)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY_FROZEN.withHP(150).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas())
                        .withFish("aquaculture", "pacific_halibut")
                        .withBucketedFish("aquaculture", "pacific_halibut_bucket")
                        .withEntityToSpawn("aquaculture", "pacific_halibut")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(150, 50, 80000, 5000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM_FROZEN.vanishing().withHP(200).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas())
                        .withFish("aquaculture", "pollock")
                        .withBucketedFish("aquaculture", "pollock_bucket")
                        .withEntityToSpawn("aquaculture", "pollock")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(70, 30, 5000, 4000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM_FROZEN.withHP(150).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas().tag(SCTags.Biomes.IS_COLD_RIVER))
                        .withFish("aquaculture", "pink_salmon")
                        .withBucketedFish("aquaculture", "pink_salmon_bucket")
                        .withEntityToSpawn("aquaculture", "pink_salmon")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(50, 10, 2000, 1000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM_FROZEN.withHP(150).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withWeather(WeatherRestriction.RAIN),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, coldSeas().tag(SCTags.Biomes.IS_RIVER))
                        .withFish("aquaculture", "rainbow_trout")
                        .withBucketedFish("aquaculture", "rainbow_trout_bucket")
                        .withEntityToSpawn("aquaculture", "rainbow_trout")
                        .withSizeAndWeight(60, 20, 2000, 1500)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.moving())
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "aquaculture"
        );

        //oceans and beaches
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, seas().blacklistedTag(HOT))
                        .withFish("aquaculture", "atlantic_halibut")
                        .withBucketedFish("aquaculture", "atlantic_halibut_bucket")
                        .withEntityToSpawn("aquaculture", "atlantic_halibut")
                        .withSizeAndWeight(200, 80, 150000, 10000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.HARD)
                        .withDaytimeRestriction(DaytimeRestriction.DAY)
                        .withWeather(WeatherRestriction.RAIN),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, seas().blacklistedTag(HOT))
                        .withFish("aquaculture", "atlantic_herring")
                        .withBucketedFish("aquaculture", "atlantic_herring_bucket")
                        .withEntityToSpawn("aquaculture", "atlantic_herring")
                        .withSizeAndWeight(25, 5, 200, 100)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, seas())
                        .withFish("aquaculture", "jellyfish")
                        .withBucketedFish("aquaculture", "jellyfish_bucket")
                        .withEntityToSpawn("aquaculture", "jellyfish")
                        .withSizeAndWeight(100, 70, 50, 10)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.vanishing())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, seas())
                        .withFish("aquaculture", "red_grouper")
                        .withBucketedFish("aquaculture", "red_grouper_bucket")
                        .withEntityToSpawn("aquaculture", "red_grouper")
                        .withSizeAndWeight(100, 50, 15000, 10000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withWeather(WeatherRestriction.CLEAR),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, seas())
                        .withFish("aquaculture", "tuna")
                        .withBucketedFish("aquaculture", "tuna_bucket")
                        .withEntityToSpawn("aquaculture", "tuna")
                        .withSizeAndWeight(200, 100, 200000, 150000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving())
                        .withDaytimeRestriction(DaytimeRestriction.DAY)
                        .withWeather(WeatherRestriction.CLEAR),
                "aquaculture"
        );

        //jungle
        FishRegistration.register(context,
                PresetRestrictions.jungle(context)
                        .withFish("aquaculture", "arapaima")
                        .withBucketedFish("aquaculture", "arapaima_bucket")
                        .withEntityToSpawn("aquaculture", "arapaima")
                        .withSizeAndWeight(250, 50, 150000, 50000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving().withHP(200))
                        .withWeather(WeatherRestriction.RAIN),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.jungle(context)
                        .withFish("aquaculture", "piranha")
                        .withBucketedFish("aquaculture", "piranha_bucket")
                        .withEntityToSpawn("aquaculture", "piranha")
                        .withSizeAndWeight(30, 10, 500, 300)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving()),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.jungle(context)
                        .withFish("aquaculture", "tambaqui")
                        .withBucketedFish("aquaculture", "tambaqui_bucket")
                        .withEntityToSpawn("aquaculture", "tambaqui")
                        .withSizeAndWeight(100, 30, 150000, 10000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM),
                "aquaculture"
        );

        //mushroom fields
        FishRegistration.register(context,
                PresetRestrictions.mushroomFields(context)
                        .withFish("aquaculture", "brown_shrooma")
                        .withBucketedFish("aquaculture", "brown_shrooma_bucket")
                        .withEntityToSpawn("aquaculture", "brown_shrooma")
                        .withSizeAndWeight(100, 20, 3000, 500)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.mushrooms())
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "aquaculture"
        );

        FishRegistration.register(context,
                PresetRestrictions.mushroomFields(context)
                        .withFish("aquaculture", "red_shrooma")
                        .withBucketedFish("aquaculture", "red_shrooma_bucket")
                        .withEntityToSpawn("aquaculture", "red_shrooma")
                        .withSizeAndWeight(100, 20, 3000, 500)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.mushrooms())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "aquaculture"
        );
    }

    private static BiomeRestriction inland()
    {
        return BiomeRestriction.empty()
                .translation("gui.guide.inland")
                .blacklistedTag(SCTags.Biomes.IS_OCEAN)
                .blacklistedTag(SCTags.Biomes.IS_BEACH)
                .blacklistedTag(SCTags.Biomes.IS_JUNGLE)
                .blacklistedTag(SCTags.Biomes.IS_CHERRY_GROVE)
                .blacklistedTag(SCTags.Biomes.IS_MUSHROOM_FIELDS)
                .blacklistedTag(Utils.rl("c", "is_desert"));
    }

    private static BiomeRestriction dryLands()
    {
        return BiomeRestriction.empty()
                .tag(SCTags.Biomes.IS_WARM_LAKE)
                .tag(SCTags.Biomes.IS_SAVANNA);
    }

    private static BiomeRestriction coldSeas()
    {
        return BiomeRestriction.empty()
                .tag(SCTags.Biomes.IS_COLD_OCEAN)
                .tag(SCTags.Biomes.IS_FROZEN_OCEAN)
                .biome(Utils.rl("minecraft", "snowy_beach"));
    }

    private static BiomeRestriction seas()
    {
        return BiomeRestriction.empty()
                .tag(SCTags.Biomes.IS_OCEAN)
                .tag(SCTags.Biomes.IS_BEACH);
    }
}
