package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingCherryLeavesModifier;
import com.wdiscute.starcatcher.registry.fishrestrictions.BiomeRestriction;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;

public class DGEnvironmentalFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //,------.                     ,--.                                                        ,--.            ,--.
        //|  .---' ,--,--,  ,--.  ,--. `--' ,--.--.  ,---.  ,--,--,  ,--,--,--.  ,---.  ,--,--,  ,-'  '-.  ,--,--. |  |
        //|  `--,  |      \  \  `'  /  ,--. |  .--' | .-. | |      \ |        | | .-. : |      \ '-.  .-' ' ,-.  | |  |
        //|  `---. |  ||  |   \    /   |  | |  |    ' '-' ' |  ||  | |  |  |  | \   --. |  ||  |   |  |   \ '-'  | |  |
        //`------' `--''--'    `--'    `--' `--'     `---'  `--''--' `--`--`--'  `----' `--''--'   `--'    `--`--' `--'
        //

        //blossom biomes
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("environmental", "blossom_woods")).biome(Utils.rl("environmental", "blossom_valleys")))
                        .withFish("environmental", "koi")
                        .withBucketedFish("environmental", "koi_bucket")
                        .withEntityToSpawn("environmental", "koi")
                        .withSizeAndWeight(60, 20, 3000, 2000)
                        .withRarity(Rarity.COMMON)
                        .withDifficulty(Difficulty.EASY.moving().addModifier(new FallingCherryLeavesModifier(0.1f, ""))),
                "environmental"
        );
    }
}
