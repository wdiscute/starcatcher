package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.*;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.*;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCEffects;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.Utils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.List;

public class DGSCModifiers
{
    public static List<Modifier> defaultCatchModifiers()
    {
        return List.of(
                new FishMessagesModifier(0.05f, ""),
                new LittleJoysModifier(""),
                new FTBTeamsShareModifier(""),

                new QualityFoodModifier(""),

                new QualityFoodRollModifier(0, 1, false, false, 100, ""),
                new QualityFoodRollModifier(0, 4, true, false, 100, ""),
                new QualityFoodRollModifier(1, 0, false, true, 100, ""),
                new QualityFoodRollModifier(0.5f, 3, false, false, 20, ""),

                new ExtraGoldenChanceModifier(0.01f, false, ""),
                new ExtraGoldenChanceModifier(0.01f, true, ""),

                new FishOfTheDayModifier(0.1f, 5, "")
        );
    }

    public static List<Modifier> defaultMinigameModifiers()
    {
        return List.of(
                new KimbeMarkerModifier(""),
                new SpawnTreasureModifier(0.02f, "")
        );
    }

    public static void addItemModifiers(DataMapProvider.Builder<List<Modifier>, Item> modifiers)
    {
        modifiers.add(SCItems.SLIMEY_BOBBER, List.of(
                new BounceBackModifier("")
        ), false);

        modifiers.add(SCItems.CLEAR_BOBBER, List.of(
                new AdjustVanishingRate(0.3f, "")
        ), false);

        modifiers.add(SCItems.STEADY_BOBBER, List.of(
                new SteadyBobberModifier("")
        ), false);

        modifiers.add(SCItems.HEAVY_HOOK, List.of(
                new AdjustMovingModifier(0.75f, "")
        ), false);

        modifiers.add(SCItems.COPPER_HOOK, List.of(
                new AdjustBaseHandleSpeedModifier(1.5f, "")
        ), false);

        modifiers.add(SCItems.EXPOSED_COPPER_HOOK, List.of(
                new AdjustBaseHandleSpeedModifier(1.25f, "")
        ), false);

        modifiers.add(SCItems.WEATHERED_COPPER_HOOK, List.of(
                new AdjustBaseHandleSpeedModifier(0.75f, "")
        ), false);

        modifiers.add(SCItems.OXIDISED_COPPER_HOOK, List.of(
                new AdjustBaseHandleSpeedModifier(0.5f, "")
        ), false);

        modifiers.add(SCItems.LEAF_BOBBER, List.of(
                new AddLeavesSweetspotsModifier(0.025f, "")
        ), false);

        modifiers.add(SCItems.DRIPSTONE_BOBBER, List.of(
                new AddBasicSweetSpotModifier(Difficulty.SweetSpot.DRIPSTONE, "tooltip.modifier.starcatcher.dripstone_bobber")
        ), false);

        modifiers.add(SCItems.GLOWING_BOBBER, List.of(
                new AddBasicSweetSpotModifier(Difficulty.SweetSpot.GLOWING, "tooltip.modifier.starcatcher.glowing_bobber")
        ), false);

        modifiers.add(SCItems.MOSSY_HOOK, List.of(
                new AwardTreasureOnPerfectCatch(0.2f, "")
        ), false);

        modifiers.add(SCItems.FROZEN_HOOK, List.of(
                new PreventFrozenModifier("")
        ), false);

        modifiers.add(SCItems.RUSTY_HOOK, List.of(
                new AdjustPenaltyModifier(3, ""),
                new AdjustHPModifier(0.75f, "")
        ), false);

        modifiers.add(SCItems.WOOD_HOOK, List.of(
                new AllowedRaritiesModifier(List.of(Rarity.TRASH, Rarity.COMMON, Rarity.UNCOMMON), "")
        ), false);

        modifiers.add(SCItems.SHINY_HOOK, List.of(
                new HideCatchModifier(1, ""),
                new SpawnTreasureOnHitX(3, "")
        ), false);

        modifiers.add(SCItems.ECHOING_HOOK, List.of(
                new NewCatchIncreaseModifier(15, ""),
                new DeepDarkModifier("")
        ), false);

        modifiers.add(SCItems.AMETHYST_HOOK, List.of(
                new SurvivesLavaModifier("")
        ), false);

        modifiers.add(SCItems.GOLD_HOOK, List.of(
                new ExtraGoldenChanceModifier(0.05f, false, "")
        ), false);

        modifiers.add(SCItems.GOLDEN_BOBBER, List.of(
                new ExtraGoldenChanceModifier(0.05f, false, "")
        ), false);

        modifiers.add(SCItems.CLOUD_BOBBER, List.of(
                new NoGravityModifier("")
        ), false);

        modifiers.add(SCItems.STONE_HOOK, List.of(
                new AdjustLureTimeModifier(1.2f, 1.6f, 1f, ""),
                new StoneHookModifier("")
        ), false);

        modifiers.add(SCItems.SPLIT_HOOK, List.of(
                new ExtraBaseCatchModifier(1, true, "")
        ), false);

        modifiers.add(SCItems.VANILLA_BOBBER, List.of(
                new VanillaFishingLootModifier(1, ""),
                new TriggersSkipMinigameModifier("hide")
        ), false);

        modifiers.add(SCItems.VANILLA_HOOK, List.of(
                new SkipMinigameIfTriggerFoundModifier("tooltip.modifier.starcatcher.skip_minigame_if_vanilla_bobber")
        ), false);

        //templates
        modifiers.add(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE.builtInRegistryHolder(), List.of(
                new SurvivesLavaModifier(""),
                new ExtraGoldenChanceModifier(0.1f, true, ""),
                new QualityFoodRollModifier(0, 5, false, false, 100, ""),
                new AdjustHPModifier(0.75f, "")
        ), false);

        //worms
        modifiers.add(SCItems.WORM, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, "")
        ), false);

        modifiers.add(SCItems.ALMIGHTY_WORM, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new ForceFishEntityModifier(1, "")
        ), false);

        modifiers.add(SCItems.SEEKING_WORM, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new NewCatchIncreaseModifier(5, "")
        ), false);

        //alex's mobs worms
        modifiers.add(Utils.rl("alexsmobs", "maggot"), List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, "")
        ), false, new ModLoadedCondition("alexsmobs"));

        modifiers.add(Utils.rl("alexsmobs", "mosquito_larva"), List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, "")
        ), false, new ModLoadedCondition("alexsmobs"));

        modifiers.add(Utils.rl("alexsmobs", "mysterious_worm"), List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, "")
        ), false, new ModLoadedCondition("alexsmobs"));

        //baits
        modifiers.add(SCItems.GUNPOWDER_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.gunpowder_bait")
        ), false);

        modifiers.add(SCItems.CHERRY_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.cherry_bait")
        ), false);

        modifiers.add(SCItems.LUSH_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.lush_bait")
        ), false);

        modifiers.add(SCItems.SCULK_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.sculk_bait")
        ), false);

        modifiers.add(SCItems.DRIPSTONE_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.dripstone_bait")
        ), false);

        modifiers.add(SCItems.MURKWATER_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.murkwater_bait")
        ), false);

        modifiers.add(SCItems.LEGENDARY_BAIT, List.of(
                new AdjustLureTimeModifier(0.5f, 0.6f, 1.5f, ""),
                new ExtraGoldenChanceModifier(0.05f, false, ""),
                new EmptyModifier("tooltip.modifier.starcatcher.legendary_bait")
        ), false);

        modifiers.add(SCItems.METEOROLOGICAL_BAIT, List.of(
                new AdjustLureTimeModifier(0.7f, 0.8f, 1.3f, ""),
                new IgnoreDaytimeRestrictionsModifier(1f, ""),
                new IgnoreWeatherRestrictionsModifier(1f, "")
        ), false);


        //angler's hat (artifacts / reliquified artifacts compat)
        //modifiers.add(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("artifacts", "anglers_hat")),
        //        List.of(
        //                new AnglersHatModifier("")
        //        ), false);


        //hats
        modifiers.add(SCBlocks.FISHERMAN_HAT_CYAN.asItem().builtInRegistryHolder(),
                List.of(
                        new AdjustDecayRateModifier(0.6f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_PURPLE.asItem().builtInRegistryHolder(),
                List.of(
                        new AdjustBaseHandleSpeedModifier(0.75f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_MAGENTA.asItem().builtInRegistryHolder(),
                List.of(
                        new AdjustBaseHandleSpeedModifier(1.25f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_PINK.asItem().builtInRegistryHolder(),
                List.of(
                        new AdjustPenaltyModifier(0.4f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_BLACK.asItem().builtInRegistryHolder(),
                List.of(
                        new ExtraBaseCatchModifier(5, false, ""),
                        new CancelGoldenModifier(""),
                        new HideCatchModifier(1, ""),
                        new AdjustPenaltyModifier(5f, ""),
                        new AdjustDecayRateModifier(2f, ""),
                        new AdjustVanishingRate(1.5f, ""),
                        new AdjustMovingModifier(1.5f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_GRAY.asItem().builtInRegistryHolder(),
                List.of(
                        new ExtraBaseCatchModifier(3, true, ""),
                        new CancelGoldenModifier(""),
                        new HideCatchModifier(1, ""),
                        new AdjustPenaltyModifier(5, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_LIGHT_GRAY.asItem().builtInRegistryHolder(),
                List.of(
                        new ExtraBaseCatchModifier(1, false, ""),
                        new CancelGoldenModifier(""),
                        new HideCatchModifier(1, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_GREEN.asItem().builtInRegistryHolder(),
                List.of(
                        new RestrictedRaritiesModifier(List.of(Rarity.EPIC, Rarity.LEGENDARY), ""),
                        new AdjustHPModifier(0.5f, ""),
                        new ExtraExpBasedOnPerformanceModifier(""),
                        new AdjustDecayRateModifier(1.5f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_LIME.asItem().builtInRegistryHolder(),
                List.of(
                        new ForceSelectFishFromEntryModifier(
                                1,
                                Utils.rl("creeper"),
                                "tooltip.modifier.starcatcher.add_creeper"
                        ),

                        new AdjustLureTimeModifier(0.5f, 0.5f, 1, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_WHITE.asItem().builtInRegistryHolder(),
                List.of(
                        new RollPercentileModifier(2, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_BROWN.asItem().builtInRegistryHolder(),
                List.of(
                        new BoostThrowSpeedModifier(2.5f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_YELLOW.asItem().builtInRegistryHolder(),
                List.of(
                        new ExtraGoldenChanceModifier(0.05f, true, ""),
                        new AdjustLureTimeModifier(1.2f, 1.2f, 1.4f, ""),
                        new AdjustPenaltyModifier(1.5f, "")
                ), false);


        modifiers.add(SCBlocks.FISHERMAN_HAT_RED.asItem().builtInRegistryHolder(),
                List.of(
                        new IgnoreDaytimeRestrictionsModifier(0.5f, ""),
                        new FlipEveryHitModifier("")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_BLUE.asItem().builtInRegistryHolder(),
                List.of(
                        new IgnoreWeatherRestrictionsModifier(0.5f, ""),
                        new FlipEveryHitModifier(""),
                        new AdjustBaseHandleSpeedModifier(0.75f, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_LIGHT_BLUE.asItem().builtInRegistryHolder(),
                List.of(
                        new AdjustLureTimeModifier(1.4f, 1.4f, 1.4f, ""),
                        new AddBasicSweetSpotModifier(Difficulty.SweetSpot.DRIPSTONE, "tooltip.modifier.starcatcher.dripstone_bobber"),
                        new FreezeOnMissModifier(40, 10, "")
                ), false);

        modifiers.add(SCBlocks.FISHERMAN_HAT_ORANGE.asItem().builtInRegistryHolder(),
                List.of(
                        new AddBasicSweetSpotModifier(Difficulty.SweetSpot.GLOWING, "tooltip.modifier.starcatcher.glowing_bobber")
                ), false);
    }

    public static void addEffectModifiers(DataMapProvider.Builder<List<Modifier>, MobEffect> modifiers)
    {
        //angler's might
        modifiers.add(SCEffects.ANGLERS_MIGHT, List.of(
                new AdjustHPModifier(0.75f, ""),
                new ExtraGoldenChanceModifier(0.1f, false, "")
        ), false);

        //conch's call
        modifiers.add(SCEffects.CONCH_CALL, List.of(
                new AdjustLureTimeModifier(0.9f, 0.9f, 1.1f, "")
        ), false);

        //luck
        modifiers.add(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(MobEffects.LUCK.value()),
                List.of(
                        new ExtraGoldenChanceModifier(0.01f, false, "")
                ), false);
    }

    public static void addEnchantmentModifiers(DataMapProvider.Builder<List<Modifier>, Enchantment> modifiers)
    {
        modifiers.add(Enchantments.LUCK_OF_THE_SEA,
                List.of(
                        new SpawnTreasureModifier(0.02f, "hide")
                ), false);

        modifiers.add(Enchantments.LURE,
                List.of(
                        new AdjustLureTimeModifier(0.95f, 0.95f, 1f, "hide")
                ), false);
    }
}
