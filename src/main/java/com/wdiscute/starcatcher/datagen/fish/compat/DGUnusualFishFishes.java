package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Textures;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingSnowModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FirefliesModifier;
import com.wdiscute.starcatcher.registry.fishrestrictions.*;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;

public class DGUnusualFishFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //,--. ,--.                                             ,--.
        //|  | |  | ,--,--,  ,--.,--.  ,---.  ,--.,--.  ,--,--. |  |
        //|  | |  | |      \ |  ||  | (  .-'  |  ||  | ' ,-.  | |  |
        //'  '-'  ' |  ||  | '  ''  ' .-'  `) '  ''  ' \ '-'  | |  |
        // `-----'  `--''--'  `----'  `----'   `----'   `--`--' `--'
        //,------. ,--.         ,--.
        //|  .---' `--'  ,---.  |  ,---.   ,---.   ,---.
        //|  `--,  ,--. (  .-'  |  .-.  | | .-. : (  .-'
        //|  |`    |  | .-'  `) |  | |  | \   --. .-'  `)
        //`--'     `--' `----'  `--' `--'  `----' `----'
        //

        //oceans
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("ocean"))
                        .withFish("unusualfishmod", "raw_aero_mono")
                        .withBucketedFish("unusualfishmod", "aero_mono_bucket")
                        .withEntityToSpawn("unusualfishmod", "aero_mono")
                        .withSizeAndWeight(35, 10, 900, 250)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("ocean"))
                        .withFish("unusualfishmod", "raw_beaked_herring")
                        .withBucketedFish("unusualfishmod", "beaked_herring_bucket")
                        .withEntityToSpawn("unusualfishmod", "beaked_herring")
                        .withSizeAndWeight(30, 8, 350, 100)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("deep_ocean"))
                        .withFish("unusualfishmod", "raw_demon_herring")
                        .withBucketedFish("unusualfishmod", "demon_herring_bucket")
                        .withEntityToSpawn("unusualfishmod", "demon_herring")
                        .withSizeAndWeight(30, 8, 400, 120)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.vanishing())
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "unusualfishmod"
        );

        //frozen ocean
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("frozen_ocean"))
                        .withFish("unusualfishmod", "raw_frosty_fin")
                        .withBucketedFish("unusualfishmod", "frosty_fin_fish_bucket")
                        .withEntityToSpawn("unusualfishmod", "frostyfin")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(25, 6, 300, 80)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY_FROZEN.withHP(150).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        //lukewarm ocean
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("lukewarm_ocean"))
                        .withFish("unusualfishmod", "raw_circus_fish")
                        .withBucketedFish("unusualfishmod", "circus_fish_bucket")
                        .withEntityToSpawn("unusualfishmod", "circus")
                        .withSizeAndWeight(45, 12, 2200, 600)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().moving())
                        .withDaytimeRestriction(DaytimeRestriction.DAY)
                        .withWeather(WeatherRestriction.CLEAR),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("lukewarm_ocean"))
                        .withFish("unusualfishmod", "raw_copperflame_anthias")
                        .withBucketedFish("unusualfishmod", "copperflame_bucket")
                        .withEntityToSpawn("unusualfishmod", "copperflame")
                        .withSizeAndWeight(15, 4, 120, 40)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.vanishing())
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("lukewarm_ocean"))
                        .withFish("unusualfishmod", "raw_forkfish")
                        .withBucketedFish("unusualfishmod", "forkfish_bucket")
                        .withEntityToSpawn("unusualfishmod", "forkfish")
                        .withSizeAndWeight(40, 10, 1800, 500)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.HARD)
                        .withWeather(WeatherRestriction.RAIN),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("lukewarm_ocean"))
                        .withFish("unusualfishmod", "raw_picklefish")
                        .withBucketedFish("unusualfishmod", "picklefish_bucket")
                        .withEntityToSpawn("unusualfishmod", "picklefish")
                        .withSizeAndWeight(20, 6, 250, 80)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving().withHP(200))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        //warm ocean
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("warm_ocean"))
                        .withFish("unusualfishmod", "raw_amber_goby")
                        .withBucketedFish("unusualfishmod", "amber_goby_bucket")
                        .withEntityToSpawn("unusualfishmod", "amber_goby")
                        .withSizeAndWeight(12, 4, 60, 20)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("warm_ocean"))
                        .withFish("unusualfishmod", "raw_sneep_snorp")
                        .withBucketedFish("unusualfishmod", "sneepsnorp_bucket")
                        .withEntityToSpawn("unusualfishmod", "sneep_snorp")
                        .withSizeAndWeight(18, 5, 150, 50)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("warm_ocean"))
                        .withFish("unusualfishmod", "raw_duality_damselfish")
                        .withBucketedFish("unusualfishmod", "duality_damselfish_bucket")
                        .withEntityToSpawn("unusualfishmod", "duality_damselfish")
                        .withSizeAndWeight(22, 6, 350, 100)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.vanishing().withHP(200))
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("warm_ocean"))
                        .withFish("unusualfishmod", "raw_spindlefish")
                        .withBucketedFish("unusualfishmod", "spindlefish_bucket")
                        .withEntityToSpawn("unusualfishmod", "spindlefish")
                        .withSizeAndWeight(50, 15, 2500, 800)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().withHP(150))
                        .withWeather(WeatherRestriction.RAIN),
                "unusualfishmod"
        );

        //river
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, biome("river"))
                        .withFish("unusualfishmod", "raw_triple_twirl_pleco")
                        .withBucketedFish("unusualfishmod", "triple_twirl_pleco_bucket")
                        .withEntityToSpawn("unusualfishmod", "triple_twirl_pleco")
                        .withSizeAndWeight(40, 12, 1500, 500)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.moving().withHP(150))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        //swamps
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.SWAMP_ONLY)
                        .withFish("unusualfishmod", "raw_bark_angelfish")
                        .withBucketedFish("unusualfishmod", "bark_angelfish_bucket")
                        .withEntityToSpawn("unusualfishmod", "bark_angelfish")
                        .withSizeAndWeight(20, 6, 300, 90)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.addModifier(new FirefliesModifier(0.06f, "")))
                        .addRestriction(BaitRestriction.MURKWATER_BAIT)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.MANGROVE_SWAMP)
                        .withFish("unusualfishmod", "raw_drooping_gourami")
                        .withBucketedFish("unusualfishmod", "drooping_gourami_bucket")
                        .withEntityToSpawn("unusualfishmod", "drooping_gourami")
                        .withSizeAndWeight(25, 7, 400, 120)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.addModifier(new FirefliesModifier(0.06f, "")))
                        .addRestriction(BaitRestriction.MURKWATER_BAIT)
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.swamp(context)
                        .withFish("unusualfishmod", "raw_sailor_barb")
                        .withBucketedFish("unusualfishmod", "sailor_barb_bucket")
                        .withEntityToSpawn("unusualfishmod", "sailor_barb")
                        .withSizeAndWeight(18, 5, 180, 60)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withWeather(WeatherRestriction.CLEAR),
                "unusualfishmod"
        );

        //jungle
        FishRegistration.register(context,
                PresetRestrictions.jungle(context)
                        .withFish("unusualfishmod", "raw_eyelash")
                        .withBucketedFish("unusualfishmod", "eyelash_fish_bucket")
                        .withEntityToSpawn("unusualfishmod", "eyelash")
                        .withSizeAndWeight(14, 4, 90, 30)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY),
                "unusualfishmod"
        );

        //caves
        FishRegistration.register(context,
                PresetRestrictions.empty(context)
                        .withFish("unusualfishmod", "raw_blind_sailfin")
                        .withBucketedFish("unusualfishmod", "blind_sailfin_bucket")
                        .withEntityToSpawn("unusualfishmod", "blindsailfin")
                        .withTextures(Textures.DEFAULT.withTank(Textures.CAVE))
                        .addRestriction(DimensionRestriction.OVERWORLD)
                        .addRestriction(underground())
                        .addRestriction(new ElevationRestriction(Integer.MIN_VALUE, 30, ""))
                        .addRestriction(FluidRestriction.WATER)
                        .withSizeAndWeight(35, 10, 1100, 300)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM_STONE.vanishing().withHP(200)),
                "unusualfishmod"
        );

        FishRegistration.register(context,
                PresetRestrictions.deepslate(context)
                        .withFish("unusualfishmod", "raw_hatchetfish")
                        .withBucketedFish("unusualfishmod", "hatchet_fish_bucket")
                        .withEntityToSpawn("unusualfishmod", "hatchet_fish")
                        .addRestriction(underground())
                        .withSizeAndWeight(12, 4, 50, 20)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY_DEEPSLATE.moving()),
                "unusualfishmod"
        );
    }

    private static BiomeRestriction biome(String biome)
    {
        return BiomeRestriction.empty().biome(Utils.rl("minecraft", biome));
    }

    //caves without the deep dark
    private static BiomeRestriction underground()
    {
        return BiomeRestriction.empty()
                .blacklistedTag(SCTags.Biomes.IS_DEEP_DARK)
                .translation("gui.guide.caves");
    }
}
