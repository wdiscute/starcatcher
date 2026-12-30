package com.wdiscute.starcatcher.datagen.fish.compat;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.datagen.fish.FishRegistration;
import com.wdiscute.starcatcher.datagen.fish.PresetRestrictions;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.fishrestrictions.*;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import java.util.List;

import java.util.Map;

public class DGTrophies
{
    public static void bootstrap(@Nullable BootstrapContext<FishProperties> context)
    {

        //
        //   ,--.                           ,--.      ,--.
        // ,-'  '-. ,--.--.  ,---.   ,---.  |  ,---.  `--'  ,---.   ,---.
        // '-.  .-' |  .--' | .-. | | .-. | |  .-.  | ,--. | .-. : (  .-'
        //   |  |   |  |    ' '-' ' | '-' ' |  | |  | |  | \   --. .-'  `)
        //   `--'   `--'     `---'  |  |-'  `--' `--' `--'  `----' `----'
        //                          `--'

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_COPPER)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withRarity(Rarity.COMMON)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 10, RarityCountRestriction.RarityCount.CountType.UNIQUE)
                        )
                        .trophy()
        );

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_IRON)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withRarity(Rarity.UNCOMMON)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 25, RarityCountRestriction.RarityCount.CountType.UNIQUE)
                        )
                        .trophy()
        );

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_GOLD)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withRarity(Rarity.RARE)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 100, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 50, RarityCountRestriction.RarityCount.CountType.UNIQUE),
                                new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 2, RarityCountRestriction.RarityCount.CountType.UNIQUE),
                                new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 5, RarityCountRestriction.RarityCount.CountType.UNIQUE)
                        )
                        .trophy()
        );

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_EMERALD)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withRarity(Rarity.EPIC)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 200, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 75, RarityCountRestriction.RarityCount.CountType.UNIQUE),
                                new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 6, RarityCountRestriction.RarityCount.CountType.UNIQUE),
                                new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 15, RarityCountRestriction.RarityCount.CountType.UNIQUE)
                        )
                        .trophy()
        );

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_DIAMOND)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withRarity(Rarity.LEGENDARY)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 500, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                new RarityCountRestriction.RarityCount(Rarity.NONE, 0, RarityCountRestriction.RarityCount.CountType.ALL),
                                new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 50, RarityCountRestriction.RarityCount.CountType.UNIQUE)
                        )
                        .trophy()
        );

        FishRegistration.register(
                context,
                FishProperties.empty()
                        .withFish(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withRarity(Rarity.LEGENDARY)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(
                                new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 0, RarityCountRestriction.RarityCount.CountType.ALL)
                        )
                        .trophy()
        );

        //
        //                      ,--.
        //  ,---.  ,--.  ,--. ,-'  '-. ,--.--.  ,--,--.  ,---.
        // | .-. :  \  `'  /  '-.  .-' |  .--' ' ,-.  | (  .-'
        // \   --.  /  /.  \    |  |   |  |    \ '-'  | .-'  `)
        //  `----' '--'  '--'   `--'   `--'     `--`--' `----'
        //

        FishRegistration.register(
                context,
                PresetRestrictions.deepslate(context)
                        .withFish(Items.DIAMOND)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLava(context)
                        .withFish(Items.NETHERITE_SCRAP)
                        .withMaxLimit(3)
                        .withDifficulty(Difficulty.TRASH)
                        .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                        .withHasGuideEntry(false)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLava(context)
                        .withFish(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                        .withMaxLimit(1)
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.GOLDEN, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                        .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 5, RarityCountRestriction.RarityCount.CountType.TOTAL))
                        .extra()
        );

        //skin/tackle templates
        FishRegistration.register(
                context,
                PresetRestrictions.empty(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.VALLEY_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .addRestriction(DimensionRestriction.OVERWORLD)
                        .addRestriction(StructureRestriction.VILLAGES)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.swamp(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.FROG_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLavaBasaltDeltas(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.SURVIVOR_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.river(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.HUMBLE_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.forest(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.NATURALIST_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLavaBasaltDeltas(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.MAGMAFORGED_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.swamp(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.SLIMED_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.bambooJungle(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.BAMBOO_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.surfaceLava(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.OBSIDIAN_SKIN_SMITHING_TEMPLATE)))
                        .withWeather(WeatherRestriction.RAIN)
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.soulSandValley(context)
                        .withFish(MoraJaiItem.withTreasure(new MaybeStack(SCItems.BONER_SKIN_SMITHING_TEMPLATE)))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        //                                         ,--.
        // ,---.   ,---.   ,---. ,--.--.  ,---.  ,-'  '-.  ,---.
        //(  .-'  | .-. : | .--' |  .--' | .-. : '-.  .-' (  .-'
        //.-'  `) \   --. \ `--. |  |    \   --.   |  |   .-'  `)
        //`----'   `----'  `---' `--'     `----'   `--'   `----'
        //

        //amethyst hook
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/amethyst_hook"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.AMETHYST_HOOK).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(
                                    new RarityCountRestriction.RarityCount(Rarity.EPIC, 10, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                    new RarityCountRestriction.RarityCount(Rarity.NONE, 60, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //hopeful
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/hopeful"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.HOPEFUL).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.RARE, 10, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //hopeless
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/hopeless"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.HOPELESS).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(
                                    new RarityCountRestriction.RarityCount(Rarity.RARE, 15, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                    new RarityCountRestriction.RarityCount(Rarity.NONE, 145, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/hopeful")))
                            .message()
            );
        }

        //lava
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/lava_1"),
                    PresetRestrictions.surfaceLava(context)
                            .withDaytimeRestriction(DaytimeRestriction.NIGHT)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LAVA_PROOF_1).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //lava 2
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/lava_2"),
                    PresetRestrictions.surfaceLava(context)
                            .withDaytimeRestriction(DaytimeRestriction.DAY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LAVA_PROOF_2).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 2, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/lava_1")))
                            .message()
            );
        }


        //true blue
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/true_blue"),
                    PresetRestrictions.empty(context)
                            .withPercentageChance(0.004f)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.TRUE_BLUE).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //wither
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/wither"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.WITHER).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
                            .withBaseChance(0)
                            .addBait(BaitRestriction.WITHER_SKELETON_SKULL)
            );
        }

        //the end
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/the_end"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.THE_END).build()))
                            .addRestriction(DimensionRestriction.END)
                            .withPercentageChance(0.0001f)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //cloud bobber
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/cloud_bobber"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.CLOUD_BOBBER).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(
                                    new RarityCountRestriction.RarityCount(Rarity.EPIC, 15, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                    new RarityCountRestriction.RarityCount(Rarity.NONE, 165, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/amethyst_hook")))
                            .message()
            );
        }

        //frozen hook
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/frozen_hook"),
                    PresetRestrictions.lake(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.FROZEN_HOOK).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(
                                    new RarityCountRestriction.RarityCount(Rarity.EPIC, 20, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                    new RarityCountRestriction.RarityCount(Rarity.NONE, 200, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/cloud_bobber")))
                            .message()
            );
        }

        //echoing hook
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/echoing_hook"),
                    PresetRestrictions.river(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.ECHOING_HOOK).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 240, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/frozen_hook")))
                            .message()
            );
        }

        //heart of the sea
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/heart_of_the_sea"),
                    PresetRestrictions.allOceans(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.HEART_OF_THE_SEA).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 220, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/hopeless")))
                            .message()
            );
        }

        //king of the frost
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/king_of_the_frost"),
                    PresetRestrictions.frozenOceans(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.KING_OF_THE_FROST).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.EPIC, 5, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //trial key
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/trial_key"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(ElevationRestriction.BELOW_FIFTY)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.TRIAL_KEY).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(
                                    new RarityCountRestriction.RarityCount(Rarity.RARE, 15, RarityCountRestriction.RarityCount.CountType.TOTAL),
                                    new RarityCountRestriction.RarityCount(Rarity.NONE, 100, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //trident
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/trident"),
                    PresetRestrictions.allOceans(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.TRIDENT).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.EPIC, 3, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //void proof
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/void_proof"),
                    PresetRestrictions.endVoid(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.VOID_PROOF).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/lava_2")))
                            .message()
            );
        }

        //gunpowder
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/gunpowder"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.GUNPOWDER).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
                            .withBaseChance(0)
                            .addBait(new BaitRestriction(Map.of(SCItems.GUNPOWDER_BAIT.getId(), 50), false, ""))
            );
        }

        //pen pal, warm ocean
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_1"),
                    PresetRestrictions.warmOcean(context)
                            .withPercentageChance(0.05f)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.PEN_PAL_1).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //pen pal, frozen ocean
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_2"),
                    PresetRestrictions.frozenOceans(context)
                            .withPercentageChance(0.05f)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.PEN_PAL_2).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_1")))
                            .message()
            );
        }

        //pen pal, warm ocean
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_3"),
                    PresetRestrictions.warmOcean(context)
                            .withPercentageChance(0.05f)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.PEN_PAL_3).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_2")))
                            .message()
            );
        }

        //pen pal, frozen ocean
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_4"),
                    PresetRestrictions.frozenOceans(context)
                            .withPercentageChance(0.05f)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.PEN_PAL_4).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_3")))
                            .message()
            );
        }

        //older anglers, first cast
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_1"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.OLDER_ANGLERS_1).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 105, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/amethyst_hook")))
                            .message()
            );
        }

        //older anglers, boxes
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_boxes"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.OLDER_ANGLERS_BOXES).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 190, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/older_anglers_1")))
                            .message()
            );
        }

        //older anglers, might
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_2"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .addRestriction(MoonPhaseRestriction.FULL_MOON)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.OLDER_ANGLERS_2).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 2, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/older_anglers_1")))
                            .message()
            );
        }

        //older anglers, descendants
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_3"),
                    PresetRestrictions.endVoid(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.OLDER_ANGLERS_3).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/older_anglers_2"), Starcatcher.rl("voidbiter")))
                            .message()
            );
        }

        //last mora jai box, older anglers trophy letter
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("last_mora_jai_box"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MORA_JAI_BOX.getId(), 1, DataComponentPatch.builder()
                                    .set(SCDataComponents.MORA_JAI.get(), MoraJai.LAST_BOX)
                                    .set(SCDataComponents.MORA_JAI_TREASURE.get(), List.of(new MaybeStack(SCItems.MESSAGE.getId(), 1,
                                            DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.OLDER_ANGLERS_TROPHY).build())))
                                    .build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withRarity(Rarity.LEGENDARY)
                            .withHasGuideEntry(false)
                            .addRestriction(new AdvancementRestriction(Starcatcher.rl("obtain_older_angler_trophy"), ""))
                            .extra()
            );
        }

        //fish complaint
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/fish_complaint"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.FISH_COMPLAINT).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 500, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //rival
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/rival_1"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.RIVAL_1).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 1, RarityCountRestriction.RarityCount.CountType.UNIQUE))
                            .message()
            );
        }

        //rival 2
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/rival_2"),
                    PresetRestrictions.frozenOceans(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.RIVAL_2).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/rival_1"), Starcatcher.rl("king_of_the_frost")))
                            .message()
            );
        }

        //locksmith, black, gray and purple tiles
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_1"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LOCKSMITH_1).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new AdvancementRestriction(Starcatcher.rl("obtain_mora_jai_box"), ""))
                            .withPercentageChance(0.2f)
                            .message()
            );
        }

        //locksmith, orange tiles
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_2"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LOCKSMITH_2).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new MoraJaiCountRestriction(2, ""))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/locksmith_1")))
                            .withPercentageChance(0.2f)
                            .message()
            );
        }

        //locksmith, pink and yellow tiles
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_3"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LOCKSMITH_3).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new MoraJaiCountRestriction(6, ""))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/locksmith_2")))
                            .withPercentageChance(0.2f)
                            .message()
            );
        }

        //locksmith, green tiles
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_4"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LOCKSMITH_4).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new MoraJaiCountRestriction(13, ""))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/locksmith_3")))
                            .withPercentageChance(0.2f)
                            .message()
            );
        }

        //locksmith, blue tiles
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_5"),
                    PresetRestrictions.empty(context)
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.LOCKSMITH_5).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new MoraJaiCountRestriction(20, ""))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/locksmith_4")))
                            .withPercentageChance(0.2f)
                            .message()
            );
        }

        //67
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/67"),
                    PresetRestrictions.empty(context)
                            .addRestriction(new PositionRestriction(67, 67, 67, 67, ""))
                            //anywhere inside block 67
                            .addRestriction(new ElevationRestriction(67, 68, ""))
                            .withFish(new MaybeStack(SCItems.MESSAGE_IN_A_BOTTLE.getId(), 1,
                                    DataComponentPatch.builder().set(SCDataComponents.MESSAGE.get(), Message.BuiltIn.SIXTY_SEVEN).build()))
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //
        //  ,-----.                               ,--.
        // '  .-.  '   ,--.,--.  ,---.   ,---.  ,-'  '-.
        // |  | |  |   |  ||  | | .-. : (  .-'  '-.  .-'
        // '  '-'  '-. '  ''  ' \   --. .-'  `)   |  |
        //  `-----'--'  `----'   `----' `----'    `--'
        //

        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/amethyst_hook"),
                    PresetRestrictions.deepslate(context)
                            .withFish(SCItems.AMETHYST_HOOK)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.EPIC, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/amethyst_hook")))
                            .extra()
            );
        }

        //cloud bobber
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/cloud_bobber"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(ElevationRestriction.ABOVE_TWO_HUNDRED)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(SCItems.CLOUD_BOBBER)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/cloud_bobber")))
                            .extra()
            );
        }

        //frozen hook
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/frozen_hook"),
                    PresetRestrictions.iceSpikes(context)
                            .withWeather(WeatherRestriction.RAIN)
                            .withFish(SCItems.FROZEN_HOOK)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/frozen_hook")))
                            .extra()
            );
        }

        //echoing hook
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/echoing_hook"),
                    PresetRestrictions.deepDark(context)
                            .addRestriction(LightLevelRestriction.DARKNESS)
                            .withFish(SCItems.ECHOING_HOOK)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/echoing_hook")))
                            .extra()
            );
        }

        //heart of the sea
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/heart_of_the_sea"),
                    PresetRestrictions.deepOcean(context)
                            .addRestriction(MoonPhaseRestriction.NEW_MOON)
                            .withFish(Items.HEART_OF_THE_SEA)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/heart_of_the_sea")))
                            .extra()
            );
        }

        //ominous trial key
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/ominous_trial_key"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(StructureRestriction.TRIAL_CHAMBERS)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(Items.OMINOUS_TRIAL_KEY)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/trial_key")))
                            .extra()
            );
        }

        //trident
        {
            FishRegistration.registerRaw(context,
                    FishRegistration.key("quest/trident"),
                    PresetRestrictions.allOceans(context)
                            .withWeather(WeatherRestriction.THUNDER)
                            .withDaytimeRestriction(DaytimeRestriction.NIGHT)
                            .withFish(Items.TRIDENT)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/trident")))
                            .extra()
            );
        }

    }
}
