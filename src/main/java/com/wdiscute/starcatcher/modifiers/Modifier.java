package com.wdiscute.starcatcher.modifiers;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.*;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.compat.curios.CuriosCompat;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.*;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.*;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface Modifier
{
    Map<Identifier, MapCodec<? extends Modifier>> MODIFIERS = new HashMap<>();

    static List<AbstractMinigameModifier> getDefaultMinigameModifiers()
    {
        List<Modifier> data = SCDataEntries.DEFAULT_MINIGAME_MODIFIERS.get();

        if (data == null) data = List.of();

        return data.stream()
                .filter(Modifier::isEnabled)
                .filter(AbstractMinigameModifier.class::isInstance)
                .map(o -> (AbstractMinigameModifier) o).toList();
    }

    static List<AbstractCatchModifier> getDefaultCatchModifiers()
    {
        List<Modifier> data = SCDataEntries.DEFAULT_CATCH_MODIFIERS.get();

        if (data == null) data = List.of();

        return data.stream()
                .filter(Modifier::isEnabled)
                .filter(AbstractCatchModifier.class::isInstance)
                .map(o -> (AbstractCatchModifier) o).toList();
    }

    static void addModifierToItem(ItemStack stack, Modifier modifier)
    {
        List<Modifier> modifiers = new ArrayList<>(stack.getOrDefault(SCDataComponents.MODIFIERS, List.of()));

        modifiers.add(modifier);

        stack.set(SCDataComponents.MODIFIERS, modifiers);
    }

    static Tag encode(Modifier modifier)
    {
        return CODEC.encodeStart(NbtOps.INSTANCE, modifier).result().orElse(null);
    }

    List<Component> getDescription(boolean shift);

    Identifier getIdentifier();

    MapCodec<? extends Modifier> getCodec();

    default boolean isEnabled()
    {
        return true;
    }

    //added to the config chance of a treasure when the minigame is skipped, 0 to 1
    default float skippedMinigameTreasureChance(FishingBobEntity fbe)
    {
        return 0;
    }

    Codec<Modifier> CODEC = Identifier.CODEC
            .partialDispatch(
                    "type",
                    o -> DataResult.success(o.getIdentifier()),
                    rl ->
                    {
                        if (MODIFIERS.containsKey(rl))
                            return DataResult.success(MODIFIERS.get(rl));

                        return DataResult.error(() -> "Modifier [" + rl + "] not found. Double check your spelling.");
                    }
            );

    //skips modifiers that can't be read, used for modifiers saved on items and players
    Codec<List<Modifier>> LENIENT_LIST_CODEC = CODEC.listOf().promotePartial(
            o -> LogUtils.getLogger().warn("Starcatcher skipped a saved modifier: {}", o));

    static List<AbstractCatchModifier> getCatchModifiers(Player player)
    {
        return getModifiers(player).stream().filter(o -> o instanceof AbstractCatchModifier).map(o -> (AbstractCatchModifier) o).toList();
    }

    static List<AbstractMinigameModifier> getMinigameModifiers(Player player)
    {
        return getModifiers(player).stream().filter(o -> o instanceof AbstractMinigameModifier).map(o -> (AbstractMinigameModifier) o).toList();
    }

    static List<Modifier> getModifiers(Player player)
    {
        List<Modifier> modifiers = new ArrayList<>();

        //rod
        ItemStack rod = FishApi.getHeldRod(player);
        if (!rod.isEmpty())
            modifiers.addAll(getModifiers(rod));

        //armor
        modifiers.addAll(getModifiers(player.getItemBySlot(EquipmentSlot.FEET)));
        modifiers.addAll(getModifiers(player.getItemBySlot(EquipmentSlot.LEGS)));
        modifiers.addAll(getModifiers(player.getItemBySlot(EquipmentSlot.CHEST)));
        modifiers.addAll(getModifiers(player.getItemBySlot(EquipmentSlot.HEAD)));

        //curios
        if (ModList.get().isLoaded("curios"))
            CuriosCompat.getItems(player).forEach(o -> modifiers.addAll(getModifiers(o)));

        //data attachments
        modifiers.addAll(SCDataAttachments.get(player, SCDataAttachments.MODIFIERS));

        //potion effects
        for (MobEffectInstance activeEffect : player.getActiveEffects())
        {
            List<Modifier> list = activeEffect.getEffect().getData(SCDataMaps.EFFECT_MODIFIERS);

            if(list != null && !list.isEmpty())
                for (int i = 0; i <= activeEffect.getAmplifier(); i++)
                    modifiers.addAll(list);
        }

        return modifiers.stream().filter(Modifier::isEnabled).toList();
    }

    static List<Modifier> getModifiers(ItemStack itemStack)
    {
        List<Modifier> modifiers = new ArrayList<>();

        //add all modifiers stored directly in the item, in the data component
        modifiers.addAll(SCDataComponents.getOrDefault(itemStack, SCDataComponents.MODIFIERS, List.of()));

        //add all modifiers from rod data map
        modifiers.addAll(SCDataMaps.getOrDefault(itemStack, SCDataMaps.ITEM_MODIFIERS, List.of()));

        //enchants
        if(itemStack.isEnchanted())
        {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemStack.getTagEnchantments().entrySet())
            {
                List<Modifier> list = entry.getKey().getData(SCDataMaps.ENCHANTMENT_MODIFIERS);
                if(list != null && !list.isEmpty())
                {
                    for (int i = 0; i < entry.getIntValue(); i++)
                    {
                        modifiers.addAll(list);
                    }
                }
            }
        }

        //if not rod, end pipeline
        if (!itemStack.is(SCTags.RODS)) return modifiers;

        //if rod, add hook bobber and bait slot modifiers too
        var hook = FishApi.getHook(itemStack);
        var bait = FishApi.getBait(itemStack);
        var bobber = FishApi.getBobber(itemStack);

        modifiers.addAll(getModifiers(hook));
        modifiers.addAll(getModifiers(bait));
        modifiers.addAll(getModifiers(bobber));

        return modifiers;
    }

    static void registerCatch()
    {
        //for translation override & non registered modifiers
        Modifier.MODIFIERS.put(Starcatcher.rl("empty"), EmptyModifier.CODEC);

        //defaults
        Modifier.MODIFIERS.put(Starcatcher.rl("fish_messages"), FishMessagesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("little_joys"), LittleJoysModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("ftb_teams_share"), FTBTeamsShareModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("fish_of_the_day"), FishOfTheDayModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("luck_attribute"), LuckAttributeModifier.CODEC);

        //others
        Modifier.MODIFIERS.put(Starcatcher.rl("increase_chance"), IncreaseChanceModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("restricted_rarities"), RestrictedRaritiesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("allowed_rarities"), AllowedRaritiesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_lure_time"), AdjustLureTimeModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("remove_base_fished_item"), RemoveBaseFishedItemModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("vanilla_fishing_loot"), VanillaFishingLootModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("trigger_skip_minigame"), TriggersSkipMinigameModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("skip_minigame_if_trigger_found"), SkipMinigameIfTriggerFoundModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("new_catch_increase"), NewCatchIncreaseModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("new_golden_increase"), NewGoldenIncreaseModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("force_fish_entity"), ForceFishEntityModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("extra_base_catch"), ExtraBaseCatchModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("extra_exp_based_on_performance"), ExtraExpBasedOnPerformanceModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("ignore_daytime_restrictions"), IgnoreDaytimeRestrictionsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("ignore_weather_restrictions"), IgnoreWeatherRestrictionsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("skip_minigame"), SkipMinigameModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("survives_lava"), SurvivesLavaModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("extra_golden_chance"), ExtraGoldenChanceModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("cancel_golden"), CancelGoldenModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("hide_catch"), HideCatchModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("award_treasure_on_perfect_catch"), AwardTreasureOnPerfectCatch.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("no_gravity"), NoGravityModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("boost_throw_speed"), BoostThrowSpeedModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("force_select_fish_from_entry"), ForceSelectFishFromEntryModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("force_select_fish"), ForceSelectFishModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("roll_percentile"), RollPercentileModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("faster_lure_on_perfect_streak"), FasterLureOnPerfectStreakModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("bigger_fish_on_hits"), BiggerFishOnHitsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("treasure_on_distance"), TreasureOnDistanceModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("storm_chaser"), StormChaserModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("familiar_fish"), FamiliarFishModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("one_that_got_away"), OneThatGotAwayModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("extra_catch_on_perfect_streak"), ExtraCatchOnPerfectStreakModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("fishing_frenzy"), FishingFrenzyModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("mora_jai_treasure"), MoraJaiTreasureModifier.CODEC);
    }

    static void registerMinigame()
    {
        //defaults
        Modifier.MODIFIERS.put(Starcatcher.rl("kimbe_marker"), KimbeMarkerModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("base_spawn_treasure"), BaseSpawnTreasureModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("spawn_treasure"), SpawnTreasureModifier.CODEC);

        //minigame modifier
        Modifier.MODIFIERS.put(Starcatcher.rl("freeze_on_miss"), FreezeOnMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("burn_on_miss"), BurnOnMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("mycelium"), MyceliumModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("teleport"), TeleportModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("spawn_treasure_on_hit_x"), SpawnTreasureOnHitX.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("stop_decay_on_hit"), StoneHookModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("bigger_green_sweetspots"), SteadyBobberModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("multi_layer"), Nikdo53Modifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("flip_every_hit"), FlipEveryHitModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("spawn_sweetspots"), SpawnSweetSpotsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("add_leaves_spots"), AddLeavesSweetspotsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("bounce_back"), BounceBackModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("rebound"), ReboundModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("never_lose"), NeverLoseModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("prevent_frozen"), PreventFrozenModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("deep_dark"), DeepDarkModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("add_basic_sweetspot"), AddBasicSweetSpotModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("pull_down"), PullDownModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_moving_sweetspots"), AdjustMovingModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_vanishing_rate"), AdjustVanishingRate.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_handle_speed"), AdjustBaseHandleSpeedModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_decay_rate"), AdjustDecayRateModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_penalty_rate"), AdjustPenaltyModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("adjust_hp"), AdjustHPModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("disable_miss_sounds"), DisableMissSoundsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("disable_hit_sounds"), DisableHitSoundsModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("flip_sweetspots_on_miss"), FlipSweetSpotsOnMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("move_sweetspots_on_miss"), MoveSweetSpotsOnMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("freeze_fish_on_miss"), FreezeFishOnMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("forgive_first_miss"), ForgiveFirstMissModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("combo"), ComboModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("hot_spot"), HotSpotModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("last_stand"), LastStandModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("extra_starting_progress"), ExtraStartingProgressModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("falling_cherry_leaves"), FallingCherryLeavesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("falling_spores"), FallingSporesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("falling_snow"), FallingSnowModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("fireflies"), FirefliesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("mycelium_particles"), MyceliumParticlesModifier.CODEC);
        Modifier.MODIFIERS.put(Starcatcher.rl("split_sweetspots"), SplitSweetSpotsModifier.CODEC);
    }
}