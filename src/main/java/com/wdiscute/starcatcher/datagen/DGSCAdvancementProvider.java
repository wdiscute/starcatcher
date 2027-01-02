package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCEffects;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.trigger.FishCaughtTrigger;
import com.wdiscute.starcatcher.trigger.TournamentFinishedTrigger;
import net.minecraft.advancements.*;
import net.minecraft.advancements.triggers.*;
import net.minecraft.advancements.predicates.*;
import net.minecraft.advancements.predicates.entity.*;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class DGSCAdvancementProvider extends AdvancementProvider
{
    public DGSCAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, List.of(new Generator()));
    }

    private static class Generator implements AdvancementSubProvider
    {
        @Override
        public void generate(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer)
        {
            HolderGetter<Item> items = provider.lookupOrThrow(Registries.ITEM);
            HolderGetter<Block> blocks = provider.lookupOrThrow(Registries.BLOCK);

            //root
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(SCItems.ROD.get(), title("root"), description("root"),
                            Identifier.withDefaultNamespace("block/dark_prismarine"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("rod", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items, SCTags.RODS)))
                    .addCriterion("guide", InventoryChangeTrigger.TriggerInstance.hasItems(SCItems.GUIDE.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(consumer, Starcatcher.rl("root").toString());



            //perfect catch
            AdvancementHolder perfectCatch = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.OBIDONTIEE.get(), title("perfect_catch"), description("perfect_catch"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("perfect_catch", FishCaughtTrigger.builder().perfect().build())
                    .save(consumer, Starcatcher.rl("perfect_catch").toString());

            //perfect streak 5
            AdvancementHolder perfectStreak5 = Advancement.Builder.advancement()
                    .parent(perfectCatch)
                    .display(SCItems.SILVERVEIL_PERCH.get(), title("perfect_streak_5"), description("perfect_streak_5"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("perfect_streak", FishCaughtTrigger.builder().perfectStreak(5).build())
                    .save(consumer, Starcatcher.rl("perfect_streak_5").toString());

            //perfect streak 10
            Advancement.Builder.advancement()
                    .parent(perfectStreak5)
                    .display(SCItems.TWILIGHT_KOI.get(), title("perfect_streak_10"), description("perfect_streak_10"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("perfect_streak", FishCaughtTrigger.builder().perfectStreak(10).build())
                    .save(consumer, Starcatcher.rl("perfect_streak_10").toString());

            //quick catch
            AdvancementHolder quickCatch = Advancement.Builder.advancement()
                    .parent(perfectCatch)
                    .display(SCItems.DRIFTFIN.get(), title("quick_catch"), description("quick_catch"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("quick_catch", FishCaughtTrigger.builder().maxTime(80).build())
                    .save(consumer, Starcatcher.rl("quick_catch").toString());

            //quick perfect epic catch
            Advancement.Builder.advancement()
                    .parent(quickCatch)
                    .display(SCItems.LIGHTNING_BASS.get(), title("quick_perfect_epic_catch"), description("quick_perfect_epic_catch"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("epic", FishCaughtTrigger.builder().rarity(Rarity.EPIC).perfect().maxTime(200).build())
                    .addCriterion("legendary", FishCaughtTrigger.builder().rarity(Rarity.LEGENDARY).perfect().maxTime(200).build())
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(consumer, Starcatcher.rl("quick_perfect_epic_catch").toString());


            //place tackle box
            AdvancementHolder placeTackleBox = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCBlocks.TACKLE_BOX.get(), title("place_tackle_box"), description("place_tackle_box"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("placed_tackle_box", placedBlock(blocks, SCBlocks.TACKLE_BOXES.getEntries().stream().map(o -> o.get()).toArray(Block[]::new)))
                    .save(consumer, Starcatcher.rl("place_tackle_box").toString());

            //obtain fish radar
            Advancement.Builder.advancement()
                    .parent(placeTackleBox)
                    .display(SCItems.FISH_RADAR.get(), title("obtain_fish_radar"), description("obtain_fish_radar"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("fish_radar", InventoryChangeTrigger.TriggerInstance.hasItems(SCItems.FISH_RADAR.get()))
                    .save(consumer, Starcatcher.rl("obtain_fish_radar").toString());

            //obtain legendary bait
            AdvancementHolder obtainLegendaryBait = Advancement.Builder.advancement()
                    .parent(placeTackleBox)
                    .display(SCItems.LEGENDARY_BAIT.get(), title("obtain_legendary_bait"), description("obtain_legendary_bait"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("legendary_bait", InventoryChangeTrigger.TriggerInstance.hasItems(SCItems.LEGENDARY_BAIT.get()))
                    .save(consumer, Starcatcher.rl("obtain_legendary_bait").toString());

            //catch legendary fish
            AdvancementHolder catchLegendaryFish = Advancement.Builder.advancement()
                    .parent(obtainLegendaryBait)
                    .display(SCItems.JOEL.get(), title("catch_legendary_fish"), description("catch_legendary_fish"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("legendary", FishCaughtTrigger.builder().rarity(Rarity.LEGENDARY).build())
                    .save(consumer, Starcatcher.rl("catch_legendary_fish").toString());

            //catch golden fish
            Advancement.Builder.advancement()
                    .parent(catchLegendaryFish)
                    .display(SCItems.GOLD_FAN.get(), title("catch_golden_fish"), description("catch_golden_fish"),
                            null, AdvancementType.CHALLENGE, true, true, true)
                    .addCriterion("golden", FishCaughtTrigger.builder().golden().build())
                    .save(consumer, Starcatcher.rl("catch_golden_fish").toString());


            //
            //cosmetics & decoration
            //

            //wear hat
            AdvancementHolder wearHat = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCBlocks.FISHERMAN_HAT_BLUE.get(), title("wear_hat"), description("wear_hat"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("wear_hat", CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(
                            Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().equipment(
                                    EntityEquipmentPredicate.Builder.equipment().head(ItemPredicate.Builder.item().of(items, SCTags.HATS))))),
                            InventoryChangeTrigger.TriggerInstance.Slots.ANY,
                            List.of())))
                    .save(consumer, Starcatcher.rl("wear_hat").toString());

            //obtain rod skin
            Advancement.Builder.advancement()
                    .parent(wearHat)
                    .display(SCItems.NATURALIST_SKIN_SMITHING_TEMPLATE.get(), title("obtain_rod_skin"), description("obtain_rod_skin"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("rod_skin", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items,
                            SCItems.NATURALIST_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.ICEBORN_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.MAGMAFORGED_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.SLIMED_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.SHARKTOOTH_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.AZURE_CRYSTAL_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.BAMBOO_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.OBSIDIAN_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.BONER_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.SKY_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.LUSH_GLOWBERRY_SKIN_SMITHING_TEMPLATE.get(),
                            SCItems.HUMBLE_SKIN_SMITHING_TEMPLATE.get())))
                    .save(consumer, Starcatcher.rl("obtain_rod_skin").toString());

            //place showcase
            List<Block> placeShowcaseBlocks = new ArrayList<>();
            placeShowcaseBlocks.add(SCBlocks.AQUARIUM.get());
            placeShowcaseBlocks.add(SCBlocks.DISPLAY.get());
            SCBlocks.FISH_PLAQUES.getEntries().forEach(o -> placeShowcaseBlocks.add(o.get()));

            Advancement.Builder.advancement()
                    .parent(wearHat)
                    .display(SCBlocks.AQUARIUM.get(), title("place_showcase"), description("place_showcase"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("placed_showcase", placedBlock(blocks, placeShowcaseBlocks.toArray(Block[]::new)))
                    .save(consumer, Starcatcher.rl("place_showcase").toString());


            //
            //catches
            //

            //catch trash
            AdvancementHolder catchTrash = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.BOOT.get(), title("catch_trash"), description("catch_trash"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("trash", FishCaughtTrigger.builder().rarity(Rarity.TRASH).build())
                    .save(consumer, Starcatcher.rl("catch_trash").toString());

            //obtain message in a bottle
            Advancement.Builder.advancement()
                    .parent(catchTrash)
                    .display(SCItems.MESSAGE_IN_A_BOTTLE.get(), title("obtain_message_in_a_bottle"), description("obtain_message_in_a_bottle"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("message_in_a_bottle", InventoryChangeTrigger.TriggerInstance.hasItems(SCItems.MESSAGE_IN_A_BOTTLE.get()))
                    .save(consumer, Starcatcher.rl("obtain_message_in_a_bottle").toString());

            //obtain mora jai box
            AdvancementHolder obtainMoraJaiBox = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.MORA_JAI_BOX.get(), title("obtain_mora_jai_box"), description("obtain_mora_jai_box"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("mora_jai_box", InventoryChangeTrigger.TriggerInstance.hasItems(SCItems.MORA_JAI_BOX.get()))
                    .save(consumer, Starcatcher.rl("obtain_mora_jai_box"));

            //open mora jai box
            //impossible criterion, awarded from MoraJaiBlock#awardOpened to every player within 32 blocks
            AdvancementHolder openMoraJaiBox = Advancement.Builder.advancement()
                    .parent(obtainMoraJaiBox)
                    .display(SCItems.MORA_JAI_BOX.get(), title("open_mora_jai_box"), description("open_mora_jai_box"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("open_mora_jai_box", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(consumer, Starcatcher.rl("open_mora_jai_box"));

            //open hard mora jai box
            Advancement.Builder.advancement()
                    .parent(openMoraJaiBox)
                    .display(SCItems.MORA_JAI_BOX.get(), title("open_hard_mora_jai_box"), description("open_hard_mora_jai_box"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("open_hard_mora_jai_box", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(consumer, Starcatcher.rl("open_hard_mora_jai_box"));

            //catch living fish
            AdvancementHolder catchLivingFish = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.PINK_KOI.get(), title("catch_living_fish"), description("catch_living_fish"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("entity", FishCaughtTrigger.builder().entity().build())
                    .save(consumer, Starcatcher.rl("catch_living_fish").toString());

            //bucket fish
            Advancement.Builder.advancement()
                    .parent(catchLivingFish)
                    .display(SCItems.STARCAUGHT_BUCKET.get(), title("bucket_fish"), description("bucket_fish"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("starcaught_bucket", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items,
                            SCItems.STARCAUGHT_BUCKET.get(), SCItems.STARCAUGHT_LAVA_BUCKET.get())))
                    .save(consumer, Starcatcher.rl("bucket_fish").toString());

            //catch big fish
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.BIGEYE_TUNA.get(), title("catch_big_fish"), description("catch_big_fish"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("common", FishCaughtTrigger.builder().rarity(Rarity.COMMON).maxPercentile(5).notGolden().build())
                    .addCriterion("uncommon", FishCaughtTrigger.builder().rarity(Rarity.UNCOMMON).maxPercentile(5).notGolden().build())
                    .addCriterion("rare", FishCaughtTrigger.builder().rarity(Rarity.RARE).maxPercentile(5).notGolden().build())
                    .addCriterion("epic", FishCaughtTrigger.builder().rarity(Rarity.EPIC).maxPercentile(5).notGolden().build())
                    .addCriterion("legendary", FishCaughtTrigger.builder().rarity(Rarity.LEGENDARY).maxPercentile(5).notGolden().build())
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(consumer, Starcatcher.rl("catch_big_fish").toString());

            //catch storm basses
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.THUNDER_BASS.get(), title("catch_storm_basses"), description("catch_storm_basses"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("thunder_bass", FishCaughtTrigger.builder().fish(SCItems.THUNDER_BASS.getId()).build())
                    .addCriterion("lightning_bass", FishCaughtTrigger.builder().fish(SCItems.LIGHTNING_BASS.getId()).build())
                    .requirements(AdvancementRequirements.Strategy.AND)
                    .save(consumer, Starcatcher.rl("catch_storm_basses").toString());


            //
            //vanilla fishing, overrides the vanilla files
            //

            //fishy business, any starcatcher catch except trash
            AdvancementHolder fishyBusiness = Advancement.Builder.advancement()
                    .parent(root)
                    .display(Items.FISHING_ROD, vanillaTitle("fishy_business"), vanillaDescription("fishy_business"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("cod", fishedItem(items, Items.COD))
                    .addCriterion("tropical_fish", fishedItem(items, Items.TROPICAL_FISH))
                    .addCriterion("pufferfish", fishedItem(items, Items.PUFFERFISH))
                    .addCriterion("salmon", fishedItem(items, Items.SALMON))
                    .addCriterion("starcatcher_common", FishCaughtTrigger.builder().rarity(Rarity.COMMON).build())
                    .addCriterion("starcatcher_uncommon", FishCaughtTrigger.builder().rarity(Rarity.UNCOMMON).build())
                    .addCriterion("starcatcher_rare", FishCaughtTrigger.builder().rarity(Rarity.RARE).build())
                    .addCriterion("starcatcher_epic", FishCaughtTrigger.builder().rarity(Rarity.EPIC).build())
                    .addCriterion("starcatcher_legendary", FishCaughtTrigger.builder().rarity(Rarity.LEGENDARY).build())
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(consumer, "minecraft:husbandry/fishy_business");

            //tactical fishing, vanilla and starcatcher fish buckets
            Advancement.Builder.advancement()
                    .parent(fishyBusiness)
                    .display(Items.PUFFERFISH_BUCKET, vanillaTitle("tactical_fishing"), vanillaDescription("tactical_fishing"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("cod_bucket", filledBucket(items, Items.COD_BUCKET))
                    .addCriterion("tropical_fish_bucket", filledBucket(items, Items.TROPICAL_FISH_BUCKET))
                    .addCriterion("pufferfish_bucket", filledBucket(items, Items.PUFFERFISH_BUCKET))
                    .addCriterion("salmon_bucket", filledBucket(items, Items.SALMON_BUCKET))
                    .addCriterion("starcaught_bucket", filledBucket(items, SCItems.STARCAUGHT_BUCKET.get()))
                    .addCriterion("starcaught_lava_bucket", filledBucket(items, SCItems.STARCAUGHT_LAVA_BUCKET.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(consumer, "minecraft:husbandry/tactical_fishing");

            //axolotl in a bucket, stays in the husbandry tab
            Advancement.Builder.advancement()
                    .parent(AdvancementSubProvider.createPlaceholder("minecraft:husbandry/root"))
                    .display(Items.AXOLOTL_BUCKET, vanillaTitle("axolotl_in_a_bucket"), vanillaDescription("axolotl_in_a_bucket"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("axolotl_bucket", filledBucket(items, Items.AXOLOTL_BUCKET))
                    .save(consumer, "minecraft:husbandry/axolotl_in_a_bucket");


            //
            //exploration
            //

            //catch lava fish
            Advancement.Builder catchLavaFishBuilder = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.MAGMA_FISH.get(), title("catch_lava_fish"), description("catch_lava_fish"),
                            null, AdvancementType.TASK, true, true, false)
                    .requirements(AdvancementRequirements.Strategy.OR);
            addFishCriteria(catchLavaFishBuilder, new ArrayList<>(), "", List.of(
                    SCItems.OBSIDIAN_EEL, SCItems.PYROTROUT, SCItems.SUNEATER,
                    SCItems.MOLTEN_SHRIMP, SCItems.OBSIDIAN_CRAB,
                    SCItems.MOLTEN_DEEPSLATE_CRAB, SCItems.SCORCHED_BLOODSUCKER,
                    SCItems.CERBERAY, SCItems.CINDER_SQUID, SCItems.EMBERGILL, SCItems.GLOWSTONE_PUFFERFISH,
                    SCItems.GLOWSTONE_SEEKER, SCItems.LAVA_CRAB, SCItems.MAGMA_FISH, SCItems.SCALDING_PIKE,
                    SCItems.WILLISH));
            AdvancementHolder catchLavaFish = catchLavaFishBuilder.save(consumer, Starcatcher.rl("catch_lava_fish").toString());

            //catch deep dark fish
            Advancement.Builder catchDeepDarkFishBuilder = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.SCULKFISH.get(), title("catch_deep_dark_fish"), description("catch_deep_dark_fish"),
                            null, AdvancementType.TASK, true, true, false)
                    .requirements(AdvancementRequirements.Strategy.OR);
            addFishCriteria(catchDeepDarkFishBuilder, new ArrayList<>(), "", List.of(
                    SCItems.GLOWING_DARK, SCItems.SCULKFISH, SCItems.WARD));
            catchDeepDarkFishBuilder.save(consumer, Starcatcher.rl("catch_deep_dark_fish").toString());

            //catch every biome, one fish from every group
            Advancement.Builder catchEveryBiomeBuilder = Advancement.Builder.advancement()
                    .parent(catchLavaFish)
                    .display(SCItems.AURORA.get(), title("catch_every_biome"), description("catch_every_biome"),
                            null, AdvancementType.CHALLENGE, true, true, false);

            List<List<String>> catchEveryBiomeRequirements = new ArrayList<>();

            //snowy
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "snowy_", List.of(
                    SCItems.FROSTJAW_TROUT, SCItems.CRYSTALBACK_TROUT, SCItems.CRYSTALBACK_BOREAL, SCItems.WINTERY_PIKE,
                    SCItems.BLUE_ICE_PIKE, SCItems.BOREAL, SCItems.CRYSTALBACK_STURGEON, SCItems.ICETOOTH_STURGEON,
                    SCItems.AURORA, SCItems.CRYOSPINE, SCItems.FROSTBIT_JELLY, SCItems.GLIMMERGILL,
                    SCItems.KING_OF_THE_FROST, SCItems.LILAC_MINNOW, SCItems.AZURE_CRYSTALBACK_MINNOW,
                    SCItems.BLUE_CRYSTAL_FIN, SCItems.CRYSTALBACK_MINNOW, SCItems.FROSTGILL_CHUB, SCItems.MOTHFISH));

            //warm
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "warm_", List.of(
                    SCItems.AGAVE_BREAM, SCItems.CACTIFISH, SCItems.MIRAGE_CARP, SCItems.OASIS_STURGEON,
                    SCItems.SANDTAIL, SCItems.SCORCHFISH));

            //cherry
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "cherry_", List.of(
                    SCItems.BLOSSOMFISH, SCItems.PETALDRIFT_CARP, SCItems.PINK_KOI, SCItems.ROSE_SIAMESE_FISH,
                    SCItems.VESANI));

            //swamp
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "swamp_", List.of(
                    SCItems.LILY_SNAPPER, SCItems.SAGE_CATFISH, SCItems.SLUDGE_CATFISH));

            //caves
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "caves_", List.of(
                    SCItems.BLACK_EEL, SCItems.GEODE_EEL, SCItems.GOLD_FAN, SCItems.MORGANITE, SCItems.STONEFISH,
                    SCItems.WHITEVEIL, SCItems.DRIPFIN, SCItems.FOSSILIZED_ANGELFISH, SCItems.YELLOWSTONE_FISH,
                    SCItems.LUSH_PIKE, SCItems.MOSSFIN, SCItems.SHADOWFIN, SCItems.THE_QUARRISH, SCItems.VIVID_MOSS,
                    SCItems.AQUAMARINE_PIKE, SCItems.BRIGHT_AMETHYST_SNAPPER, SCItems.DARK_AMETHYST_SNAPPER,
                    SCItems.DEEPSLATEFISH, SCItems.GARNET_MACKEREL, SCItems.GHOSTLY_PIKE,
                    SCItems.GLOWING_DARK, SCItems.SCULKFISH, SCItems.WARD));

            //nether
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "nether_", List.of(
                    SCItems.CERBERAY, SCItems.CINDER_SQUID, SCItems.EMBERGILL, SCItems.GLOWSTONE_PUFFERFISH,
                    SCItems.GLOWSTONE_SEEKER, SCItems.LAVA_CRAB, SCItems.MAGMA_FISH, SCItems.SCALDING_PIKE,
                    SCItems.WILLISH));

            //end
            addFishCriteria(catchEveryBiomeBuilder, catchEveryBiomeRequirements, "end_", List.of(
                    SCItems.CHARFISH, SCItems.CHORUS_CRAB, SCItems.DREAMLINER, SCItems.END_GLOW, SCItems.PURPLE_CARP,
                    SCItems.VOIDBITER, SCItems.VOIDFIN, SCItems.CHORUS_MINNOW, SCItems.NEBULA_SQUID,
                    SCItems.SPACEJELLY));

            catchEveryBiomeBuilder
                    .requirements(new AdvancementRequirements(catchEveryBiomeRequirements))
                    .save(consumer, Starcatcher.rl("catch_every_biome").toString());


            //
            //tournaments
            //

            //tournament top 3
            AdvancementHolder tournamentTop3 = Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCBlocks.TROPHY_IRON.get(), title("tournament_top_3"), description("tournament_top_3"),
                            null, AdvancementType.GOAL, true, true, false)
                    //2nd and 3rd only, winning gives the win advancement instead
                    .addCriterion("top_3", TournamentFinishedTrigger.placedBetween(2, 3))
                    .save(consumer, Starcatcher.rl("tournament_top_3").toString());

            //tournament win
            Advancement.Builder.advancement()
                    .parent(tournamentTop3)
                    .display(SCBlocks.TROPHY_GOLD.get(), title("tournament_win"), description("tournament_win"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("first", TournamentFinishedTrigger.placedBetween(1, 1))
                    .save(consumer, Starcatcher.rl("tournament_win").toString());


            //
            //misc
            //

            //anglers might effect
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.SUNNY_STURGEON.get(), title("anglers_might_effect"), description("anglers_might_effect"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("anglers_might_effect", EffectsChangedTrigger.TriggerInstance.hasEffects(
                            MobEffectsPredicate.Builder.effects().and(SCEffects.ANGLERS_MIGHT)))
                    .save(consumer, Starcatcher.rl("anglers_might_effect").toString());

            //obtain older angler trophy
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.get(), title("obtain_older_angler_trophy"), description("obtain_older_angler_trophy"),
                            null, AdvancementType.CHALLENGE, true, true, true)
                    .addCriterion("trophy", InventoryChangeTrigger.TriggerInstance.hasItems(SCBlocks.TROPHY_OF_THE_OLDER_ANGLER.get()))
                    .save(consumer, Starcatcher.rl("obtain_older_angler_trophy").toString());

            //speed reader, scroll from the guide's cover to its last page within 3 seconds
            //impossible criterion, awarded from SBSpeedReaderPayload
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.GUIDE.get(), title("speed_reader"), description("speed_reader"),
                            null, AdvancementType.GOAL, true, true, true)
                    .addCriterion("speed_reader", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(consumer, Starcatcher.rl("speed_reader").toString());

            //revive a fish, lightning striking a display with a fish in it
            //impossible criterion, awarded from DisplayBlock#reviveFish to every player within 32 blocks
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCBlocks.DISPLAY.get(), title("revive_fish"), description("revive_fish"),
                            null, AdvancementType.GOAL, true, true, true)
                    .addCriterion("revive_fish", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(consumer, Starcatcher.rl("revive_fish").toString());

            //miss vesani, losing or canceling the minigame while vesani is on the line
            //impossible criterion, awarded from FishApi#completeMinigame
            Advancement.Builder.advancement()
                    .parent(root)
                    .display(SCItems.VESANI.get(), title("miss_vesani"), description("miss_vesani"),
                            null, AdvancementType.TASK, true, true, true)
                    .addCriterion("miss_vesani", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(consumer, Starcatcher.rl("miss_vesani").toString());
        }

        //adds one fish_caught criterion per fish, and adds them all as one OR group to requirements
        private static void addFishCriteria(Advancement.Builder builder, List<List<String>> requirements, String prefix, List<DeferredItem<Item>> fishes)
        {
            List<String> group = new ArrayList<>();
            for (DeferredItem<Item> fish : fishes)
            {
                String name = prefix + fish.getId().getPath();
                builder.addCriterion(name, FishCaughtTrigger.builder().fish(fish.getId()).build());
                group.add(name);
            }
            requirements.add(group);
        }

        private static Criterion<ItemUsedOnLocationTrigger.TriggerInstance> placedBlock(HolderGetter<Block> lookup, Block... blocks)
        {
            return ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(
                    LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(lookup, blocks))));
        }

        private static Criterion<FishingRodHookedTrigger.TriggerInstance> fishedItem(HolderGetter<Item> items, Item item)
        {
            return FishingRodHookedTrigger.TriggerInstance.fishedItem(
                    Optional.empty(), Optional.empty(), Optional.of(ItemPredicate.Builder.item().of(items, item).build()));
        }

        private static Criterion<FilledBucketTrigger.TriggerInstance> filledBucket(HolderGetter<Item> items, Item item)
        {
            return FilledBucketTrigger.TriggerInstance.filledBucket(ItemPredicate.Builder.item().of(items, item));
        }

        private static Component vanillaTitle(String name)
        {
            return Component.translatable("advancements.husbandry." + name + ".title");
        }

        private static Component vanillaDescription(String name)
        {
            return Component.translatable("advancements.husbandry." + name + ".description");
        }

        private static Component title(String name)
        {
            return Component.translatable("advancements.starcatcher." + name + ".title");
        }

        private static Component description(String name)
        {
            return Component.translatable("advancements.starcatcher." + name + ".description");
        }
    }
}
