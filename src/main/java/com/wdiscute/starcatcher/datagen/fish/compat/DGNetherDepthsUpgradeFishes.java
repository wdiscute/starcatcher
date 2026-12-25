package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.fishrestrictions.BiomeRestriction;
import com.wdiscute.starcatcher.registry.fishrestrictions.StructureRestriction;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DGNetherDepthsUpgradeFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //,--.  ,--.           ,--.   ,--.                          ,------.                     ,--.   ,--.
        //|  ,'.|  |  ,---.  ,-'  '-. |  ,---.   ,---.  ,--.--.     |  .-.  \   ,---.   ,---.  ,-'  '-. |  ,---.   ,---.
        //|  |' '  | | .-. : '-.  .-' |  .-.  | | .-. : |  .--'     |  |  \  : | .-. : | .-. | '-.  .-' |  .-.  | (  .-'
        //|  | `   | \   --.   |  |   |  | |  | \   --. |  |        |  '--'  / \   --. | '-' '   |  |   |  | |  | .-'  `)
        //`--'  `--'  `----'   `--'   `--' `--'  `----' `--'        `-------'   `----' |  |-'    `--'   `--' `--' `----'
        //                                                                             `--'
        //
        //,--. ,--.                                     ,--.
        //|  | |  |  ,---.   ,---.  ,--.--.  ,--,--.  ,-|  |  ,---.
        //|  | |  | | .-. | | .-. | |  .--' ' ,-.  | ' .-. | | .-. :
        //'  '-'  ' | '-' ' ' '-' ' |  |    \ '-'  | \ `-' | \   --.
        // `-----'  |  |-'  .`-  /  `--'     `--`--'  `---'   `----'
        //          `--'    `---'


        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "bonefish")
                        .withBucketedFish("netherdepthsupgrade", "bonefish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "bonefish")
                        .withSizeAndWeight(120, 40, 700, 200)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM.moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "blazefish")
                        .withBucketedFish("netherdepthsupgrade", "blazefish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "blazefish")
                        .withSizeAndWeight(160, 29, 5200, 1200)
                        .withRarity(Rarity.LEGENDARY)
                        .addRestriction(new StructureRestriction(List.of(Utils.rl("netherdepthsupgrade", "nether_fortress_piece"), BuiltinStructures.FORTRESS.location()), ""))
                        .withDifficulty(Difficulty.HARD.vanishing()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "eyeball_fish")
                        .withBucketedFish("netherdepthsupgrade", "eyeball_fish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "eyeball_fish")
                        .addRestriction(biome("is_eyeball_fish_biome"))
                        .withSizeAndWeight(70, 40, 700, 200)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.HARD.moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "glowdine")
                        .withBucketedFish("netherdepthsupgrade", "glowdine_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "glowdine")
                        .addRestriction(biome("is_glowdine_biome"))
                        .withSizeAndWeight(130, 30, 3400, 900)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.vanishing().moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "lava_pufferfish")
                        .withBucketedFish("netherdepthsupgrade", "lava_pufferfish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "lava_pufferfish")
                        .addRestriction(biome("is_lava_pufferfish_biome"))
                        .withSizeAndWeight(90, 30, 3700, 900)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "magmacubefish")
                        .withBucketedFish("netherdepthsupgrade", "magmacubefish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "magmacubefish")
                        .addRestriction(biome("is_magmacubefish_biome"))
                        .withSizeAndWeight(120, 40, 3000, 400)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.EASY.moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "obsidianfish")
                        .withBucketedFish("netherdepthsupgrade", "obsidianfish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "obsidianfish")
                        .addRestriction(biome("is_obsidianfish_biome"))
                        .withSizeAndWeight(200, 50, 500000, 68000)
                        .withRarity(Rarity.UNCOMMON)
                , "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "searing_cod")
                        .withBucketedFish("netherdepthsupgrade", "searing_cod_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "searing_cod")
                        .withSizeAndWeight(500, 50, 80000, 20000)
                        .withRarity(Rarity.UNCOMMON)
                , "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "soulsucker")
                        .withBucketedFish("netherdepthsupgrade", "soulsucker_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "soulsucker")
                        .addRestriction(biome("is_soulsucker_biome"))
                        .withSizeAndWeight(140, 30, 12000, 3000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.MEDIUM.vanishing()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "wither_bonefish")
                        .withBucketedFish("netherdepthsupgrade", "wither_bonefish_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "wither_bonefish")
                        .addRestriction(biome("is_wither_bonefish_biome"))
                        .withSizeAndWeight(400, 100, 32000, 7000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.moving()),
                "netherdepthsupgrade"
        );

        FishRegistration.register(context,
                PresetRestrictions.netherLava(context)
                        .withFish("netherdepthsupgrade", "fortress_grouper")
                        .withBucketedFish("netherdepthsupgrade", "fortress_grouper_bucket")
                        .withEntityToSpawn("netherdepthsupgrade", "fortressgrouper")
                        .addRestriction(biome("is_fortress_grouper_biome"))
                        .withSizeAndWeight(180, 40, 90000, 25000)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.withHP(220)),
                "netherdepthsupgrade"
        );
    }

    //one of the mod's biome tags
    private static BiomeRestriction biome(String tag)
    {
        return BiomeRestriction.empty().tag(Utils.rl("netherdepthsupgrade", tag));
    }
}
