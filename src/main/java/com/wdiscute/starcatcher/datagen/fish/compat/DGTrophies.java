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
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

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
                        .withFish(MoraJaiItem.withTreasure(SCItems.VALLEY_SMITHING_TEMPLATE.toStack()))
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
                        .withFish(MoraJaiItem.withTreasure(SCItems.FROG_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLavaBasaltDeltas(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.SURVIVOR_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.river(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.HUMBLE_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.forest(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.NATURALIST_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.netherLavaBasaltDeltas(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.MAGMAFORGED_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.swamp(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.SLIMED_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.bambooJungle(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.BAMBOO_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.surfaceLava(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.OBSIDIAN_SKIN_SMITHING_TEMPLATE.toStack()))
                        .withWeather(WeatherRestriction.RAIN)
                        .withDifficulty(Difficulty.TRASH)
                        .withHasGuideEntry(false)
                        .withPercentageChance(0.01f)
                        .extra()
        );

        FishRegistration.register(
                context,
                PresetRestrictions.soulSandValley(context)
                        .withFish(MoraJaiItem.withTreasure(SCItems.BONER_SKIN_SMITHING_TEMPLATE.toStack()))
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.AMETHYST_HOOK);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/amethyst_hook"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.HOPEFUL);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/hopeful"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.RARE, 10, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //hopeless
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.HOPELESS);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/hopeless"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LAVA_PROOF_1);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/lava_1"),
                    PresetRestrictions.surfaceLava(context)
                            .withDaytimeRestriction(DaytimeRestriction.NIGHT)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 1, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //lava 2
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LAVA_PROOF_2);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/lava_2"),
                    PresetRestrictions.surfaceLava(context)
                            .withDaytimeRestriction(DaytimeRestriction.DAY)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.TRUE_BLUE);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/true_blue"),
                    PresetRestrictions.empty(context)
                            .withPercentageChance(0.004f)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //wither
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.WITHER);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/wither"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.THE_END);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/the_end"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.END)
                            .withFish(stack)
                            .withPercentageChance(0.0001f)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //cloud bobber
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.CLOUD_BOBBER);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/cloud_bobber"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.FROZEN_HOOK);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/frozen_hook"),
                    PresetRestrictions.lake(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.ECHOING_HOOK);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/echoing_hook"),
                    PresetRestrictions.river(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.HEART_OF_THE_SEA);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/heart_of_the_sea"),
                    PresetRestrictions.allOceans(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.KING_OF_THE_FROST);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/king_of_the_frost"),
                    PresetRestrictions.frozenOceans(context)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.EPIC, 5, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //trial key
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.TRIAL_KEY);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/trial_key"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(ElevationRestriction.BELOW_FIFTY)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.TRIDENT);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/trident"),
                    PresetRestrictions.allOceans(context)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.EPIC, 3, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //void proof
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.VOID_PROOF);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/void_proof"),
                    PresetRestrictions.endVoid(context)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/lava_2")))
                            .message()
            );
        }

        //gunpowder
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.GUNPOWDER);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/gunpowder"),
                    PresetRestrictions.empty(context)
                            .addRestriction(DimensionRestriction.OVERWORLD)
                            .addRestriction(FluidRestriction.WATER)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.PEN_PAL_1);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_1"),
                    PresetRestrictions.warmOcean(context)
                            .withPercentageChance(0.05f)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .message()
            );
        }

        //pen pal, frozen ocean
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.PEN_PAL_2);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_2"),
                    PresetRestrictions.frozenOceans(context)
                            .withPercentageChance(0.05f)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_1")))
                            .message()
            );
        }

        //pen pal, warm ocean
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.PEN_PAL_3);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_3"),
                    PresetRestrictions.warmOcean(context)
                            .withPercentageChance(0.05f)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_2")))
                            .message()
            );
        }

        //pen pal, frozen ocean
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.PEN_PAL_4);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/pen_pal_4"),
                    PresetRestrictions.frozenOceans(context)
                            .withPercentageChance(0.05f)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/pen_pal_3")))
                            .message()
            );
        }

        //older anglers, first cast
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.OLDER_ANGLERS_1);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_1"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.OLDER_ANGLERS_BOXES);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_boxes"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withDaytimeRestriction(DaytimeRestriction.DAWN_AND_DUSK)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.OLDER_ANGLERS_2);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_2"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .addRestriction(MoonPhaseRestriction.FULL_MOON)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.OLDER_ANGLERS_3);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/older_anglers_3"),
                    PresetRestrictions.endVoid(context)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/older_anglers_2"), Starcatcher.rl("voidbiter")))
                            .message()
            );
        }

        //last mora jai box, older anglers trophy letter
        {
            ItemStack letter = SCItems.MESSAGE.toStack();
            SCDataComponents.set(letter, SCDataComponents.MESSAGE, Message.BuiltIn.OLDER_ANGLERS_TROPHY);
            ItemStack stack = MoraJaiItem.withTreasure(letter);
            SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.LAST_BOX);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("last_mora_jai_box"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.FISH_COMPLAINT);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/fish_complaint"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.NONE, 500, RarityCountRestriction.RarityCount.CountType.TOTAL))
                            .message()
            );
        }

        //rival
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.RIVAL_1);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/rival_1"),
                    PresetRestrictions.empty(context)
                            .addRestriction(ElevationRestriction.ABOVE_FIFTY)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRarityRestriction(new RarityCountRestriction.RarityCount(Rarity.LEGENDARY, 1, RarityCountRestriction.RarityCount.CountType.UNIQUE))
                            .message()
            );
        }

        //rival 2
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.RIVAL_2);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/rival_2"),
                    PresetRestrictions.frozenOceans(context)
                            .withFish(stack)
                            .withMaxLimit(1)
                            .withDifficulty(Difficulty.TRASH)
                            .withHasGuideEntry(false)
                            .addRestriction(new CaughtFishRestriction(Starcatcher.rl("message/rival_1"), Starcatcher.rl("king_of_the_frost")))
                            .message()
            );
        }

        //locksmith, black, gray and purple tiles
        {
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LOCKSMITH_1);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_1"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LOCKSMITH_2);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_2"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LOCKSMITH_3);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_3"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LOCKSMITH_4);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_4"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.LOCKSMITH_5);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/locksmith_5"),
                    PresetRestrictions.empty(context)
                            .withFish(stack)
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
            ItemStack stack = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, Message.BuiltIn.SIXTY_SEVEN);
            FishRegistration.registerRaw(context,
                    FishRegistration.key("message/67"),
                    PresetRestrictions.empty(context)
                            .addRestriction(new PositionRestriction(67, 67, 67, 67, ""))
                            //anywhere inside block 67
                            .addRestriction(new ElevationRestriction(67, 68, ""))
                            .withFish(stack)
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
