package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.fishrestrictions.BiomeRestriction;
import com.wdiscute.starcatcher.registry.fishrestrictions.DaytimeRestriction;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import org.jetbrains.annotations.Nullable;

public class DGUpgradeAquaticFishes
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //,--. ,--.                                     ,--.               ,---.                               ,--.   ,--.
        //|  | |  |  ,---.   ,---.  ,--.--.  ,--,--.  ,-|  |  ,---.       /  O  \   ,---.  ,--.,--.  ,--,--. ,-'  '-. `--'  ,---.
        //|  | |  | | .-. | | .-. | |  .--' ' ,-.  | ' .-. | | .-. :     |  .-.  | | .-. | |  ||  | ' ,-.  | '-.  .-' ,--. | .--'
        //'  '-'  ' | '-' ' ' '-' ' |  |    \ '-'  | \ `-' | \   --.     |  | |  | ' '-' | '  ''  ' \ '-'  |   |  |   |  | \ `--.
        // `-----'  |  |-'  .`-  /  `--'     `--`--'  `---'   `----'     `--' `--'  `-|  |  `----'   `--`--'   `--'   `--'  `---'
        //          `--'    `---'                                                     `--'

        //rivers and swamps
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("minecraft", "river")).tag(SCTags.Biomes.IS_SWAMP))
                        .withFish("upgrade_aquatic", "pike")
                        .withBucketedFish("upgrade_aquatic", "pike_bucket")
                        .withEntityToSpawn("upgrade_aquatic", "pike")
                        .withSizeAndWeight(75, 20, 5000, 3000)
                        .withRarity(Rarity.RARE)
                        .withDifficulty(Difficulty.MEDIUM.moving().withHP(150))
                        .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK),
                "upgrade_aquatic"
        );

        FishRegistration.register(context,
                PresetRestrictions.swamp(context)
                        .withFish("upgrade_aquatic", "perch")
                        .withBucketedFish("upgrade_aquatic", "perch_bucket")
                        .withEntityToSpawn("upgrade_aquatic", "perch")
                        .withSizeAndWeight(27, 11, 500, 350)
                        .withRarity(Rarity.UNCOMMON)
                        .withDifficulty(Difficulty.MEDIUM)
                        .withDaytimeRestriction(DaytimeRestriction.DAY),
                "upgrade_aquatic"
        );

        //warm ocean
        FishRegistration.register(context,
                PresetRestrictions.surfaceWater(context, BiomeRestriction.empty().biome(Utils.rl("minecraft", "warm_ocean")))
                        .withFish("upgrade_aquatic", "lionfish")
                        .withBucketedFish("upgrade_aquatic", "lionfish_bucket")
                        .withEntityToSpawn("upgrade_aquatic", "lionfish")
                        .withSizeAndWeight(30, 8, 700, 350)
                        .withRarity(Rarity.EPIC)
                        .withDifficulty(Difficulty.HARD.vanishing().withHP(200))
                        .withDaytimeRestriction(DaytimeRestriction.NIGHT),
                "upgrade_aquatic"
        );
    }
}
