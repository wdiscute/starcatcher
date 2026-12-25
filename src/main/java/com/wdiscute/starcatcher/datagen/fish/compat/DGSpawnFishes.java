package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Textures;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingSnowModifier;
import com.wdiscute.starcatcher.registry.fishrestrictions.BiomeRestriction;
import com.wdiscute.starcatcher.registry.fishrestrictions.DaytimeRestriction;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;

public class DGSpawnFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        // ,---.
        //'   .-'   ,---.   ,--,--. ,--.   ,--. ,--,--,
        //`.  `-.  | .-. | ' ,-.  | |  |.'.|  | |      \
        //.-'    | | '-' ' \ '-'  | |   .'.   | |  ||  |
        //`-----'  |  |-'   `--`--' '--'   '--' `--''--'
        //         `--'

        //oceans
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("minecraft", "ocean")).biome(Utils.rl("minecraft", "deep_ocean")).biome(Utils.rl("minecraft", "lukewarm_ocean")).biome(Utils.rl("minecraft", "deep_lukewarm_ocean")).biome(Utils.rl("spawn", "seagrass_meadow")))
                        .withFish("spawn", "herring")
                        .withBucketedFish("spawn", "herring_bucket")
                        .withEntityToSpawn("spawn", "herring")
                        .withSizeAndWeight(30, 8, 200, 80)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving())
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "spawn"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("minecraft", "ocean")).biome(Utils.rl("minecraft", "deep_ocean")).biome(Utils.rl("minecraft", "cold_ocean")).biome(Utils.rl("minecraft", "deep_cold_ocean")))
                        .withFish("spawn", "bluefish")
                        .withBucketedFish("spawn", "bluefish_bucket")
                        .withEntityToSpawn("spawn", "bluefish")
                        .withSizeAndWeight(60, 15, 4000, 1500)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "spawn"
        );

        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("minecraft", "deep_cold_ocean")).biome(Utils.rl("minecraft", "deep_frozen_ocean")))
                        .withFish("spawn", "angler_fish")
                        .withBucketedFish("spawn", "angler_fish_bucket")
                        .withEntityToSpawn("spawn", "angler_fish")
                        .withTextures(Textures.DEFAULT.withTank(Textures.ICY))
                        .withSizeAndWeight(80, 40, 12000, 7000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD_FROZEN.vanishing().withHP(200).addModifier(new FallingSnowModifier(0.2f, "")))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "spawn"
        );
    }
}
