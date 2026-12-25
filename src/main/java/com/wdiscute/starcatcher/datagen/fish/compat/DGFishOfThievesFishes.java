package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.fishrestrictions.*;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

import java.util.List;

public class DGFishOfThievesFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //  ,---. ,--.         ,--.                   ,---.
        // /  .-' `--'  ,---.  |  ,---.       ,---.  /  .-'
        // |  `-, ,--. (  .-'  |  .-.  |     | .-. | |  `-,
        // |  .-' |  | .-'  `) |  | |  |     ' '-' ' |  .-'
        // `--'   `--' `----'  `--' `--'      `---'  `--'
        //   ,--.   ,--.      ,--.
        // ,-'  '-. |  ,---.  `--'  ,---.  ,--.  ,--.  ,---.   ,---.
        // '-.  .-' |  .-.  | ,--. | .-. :  \  `'  /  | .-. : (  .-'
        //   |  |   |  | |  | |  | \   --.   \    /   \   --. .-'  `)
        //   `--'   `--' `--' `--'  `----'    `--'     `----' `----'
        //

        //oceans
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.ALL_OCEANS)
                        .withFish("fishofthieves", "splashtail")
                        .withBucketedFish("fishofthieves", "splashtail_bucket")
                        .withEntityToSpawn("fishofthieves", "splashtail")
                        .withSizeAndWeight(250, 70, 7600, 2000)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "fishofthieves"
        );

        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "plentifin")
                        .withBucketedFish("fishofthieves", "plentifin_bucket")
                        .withEntityToSpawn("fishofthieves", "plentifin")
                        .addRestriction(BiomeRestriction.empty().tag(SCTags.Biomes.IS_WARM_OCEAN).tag(SCTags.Biomes.IS_LUSH_CAVES).tag(SCTags.Biomes.IS_DRIPSTONE_CAVES))
                        .withSizeAndWeight(90, 10, 4300, 2500)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY)
                        .withWeather(WeatherRestriction.CLEAR),
                "fishofthieves"
        );

        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "ancientscale")
                        .withBucketedFish("fishofthieves", "ancientscale_bucket")
                        .withEntityToSpawn("fishofthieves", "ancientscale")
                        .addRestriction(new AnyOfRestriction(List.of(
                                List.of(BiomeRestriction.empty().tag(SCTags.Biomes.IS_LUKEWARM_OCEAN).tag(SCTags.Biomes.IS_LUSH_CAVES).tag(SCTags.Biomes.IS_DRIPSTONE_CAVES)),
                                List.of(new StructureRestriction(List.of(BuiltinStructures.OCEAN_RUIN_COLD.identifier(), BuiltinStructures.OCEAN_RUIN_WARM.identifier()), ""))
                        ), ""))
                        .withSizeAndWeight(70, 10, 4000, 2000)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.vanishing())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "fishofthieves"
        );

        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "wildsplash")
                        .withBucketedFish("fishofthieves", "wildsplash_bucket")
                        .withEntityToSpawn("fishofthieves", "wildsplash")
                        .addRestriction(BiomeRestriction.empty().tag(SCTags.Biomes.IS_OCEAN).tag(SCTags.Biomes.IS_BEACH).tag(SCTags.Biomes.IS_JUNGLE).tag(SCTags.Biomes.IS_SWAMP).tag(SCTags.Biomes.IS_LUSH_CAVES))
                        .withSizeAndWeight(120, 30, 8000, 2200)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.moving().withHP(150))
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "fishofthieves"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().tag(SCTags.Biomes.IS_OCEAN).biome(Utils.rl("minecraft", "sparse_jungle")).biome(Utils.rl("fishofthieves", "tropical_island")))
                        .withFish("fishofthieves", "stormfish")
                        .withBucketedFish("fishofthieves", "stormfish_bucket")
                        .withEntityToSpawn("fishofthieves", "stormfish")
                        .withSizeAndWeight(150, 30, 14000, 2000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().moving())
                        .withWeather(WeatherRestriction.THUNDER),
                "fishofthieves"
        );

        //rivers and forests
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().tag(SCTags.Biomes.IS_RIVER).tag(SCTags.Biomes.IS_FOREST))
                        .withFish("fishofthieves", "pondie")
                        .withBucketedFish("fishofthieves", "pondie_bucket")
                        .withEntityToSpawn("fishofthieves", "pondie")
                        .withSizeAndWeight(190, 30, 9000, 3600)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "fishofthieves"
        );

        //coasts and deep caves
        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "islehopper")
                        .withBucketedFish("fishofthieves", "islehopper_bucket")
                        .withEntityToSpawn("fishofthieves", "islehopper")
                        .addRestriction(new AnyOfRestriction(List.of(
                                List.of(BiomeRestriction.empty().tag(SCTags.Biomes.IS_BEACH).biome(Utils.rl("fishofthieves", "tropical_island")), ElevationRestriction.ABOVE_FIFTY),
                                List.of(ElevationRestriction.BELOW_ZERO)
                        ), ""))
                        .withSizeAndWeight(300, 20, 23000, 3600)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().withHP(150)),
                "fishofthieves"
        );

        FishRegistration.register(context,
                PresetRestrictions.deepslate(context)
                        .withFish("fishofthieves", "devilfish")
                        .withBucketedFish("fishofthieves", "devilfish_bucket")
                        .withEntityToSpawn("fishofthieves", "devilfish")
                        .addRestriction(BiomeRestriction.empty()
                                .blacklistedTag(SCTags.Biomes.IS_LUSH_CAVES)
                                .blacklistedTag(SCTags.Biomes.IS_DEEP_DARK)
                                .translation("gui.guide.caves"))
                        .withSizeAndWeight(180, 80, 20000, 2200)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.MEDIUM_DEEPSLATE.moving().withHP(400)),
                "fishofthieves"
        );

        //structures
        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "battlegill")
                        .withBucketedFish("fishofthieves", "battlegill_bucket")
                        .withEntityToSpawn("fishofthieves", "battlegill")
                        .addRestriction(new StructureRestriction(List.of(
                                BuiltinStructures.OCEAN_MONUMENT.identifier(),
                                BuiltinStructures.PILLAGER_OUTPOST.identifier(),
                                BuiltinStructures.TRIAL_CHAMBERS.identifier()), ""))
                        .withSizeAndWeight(100, 10, 19000, 4200)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving().withHP(200)),
                "fishofthieves"
        );

        FishRegistration.register(context,
                water(context)
                        .withFish("fishofthieves", "wrecker")
                        .withBucketedFish("fishofthieves", "wrecker_bucket")
                        .withEntityToSpawn("fishofthieves", "wrecker")
                        .addRestriction(new StructureRestriction(List.of(
                                BuiltinStructures.SHIPWRECK.identifier(),
                                BuiltinStructures.RUINED_PORTAL_OCEAN.identifier()), ""))
                        .withSizeAndWeight(100, 10, 19000, 4200)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.HARD),
                "fishofthieves"
        );
    }

    //overworld water at any height
    private static FishProperties water(@Nullable BootstrapContext<FishProperties> context)
    {
        return PresetRestrictions.empty(context)
                .addRestriction(DimensionRestriction.OVERWORLD)
                .addRestriction(FluidRestriction.WATER);
    }
}
