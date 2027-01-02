package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.clam.ClamFeature;
import com.wdiscute.starcatcher.datagen.fish.DGSCFishProperties;
import com.wdiscute.starcatcher.registry.SCFeatures;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = Starcatcher.MOD_ID)
public class DGSCDataGenerators
{
    @SubscribeEvent
    public static void gatherData(GatherDataRegistryEntriesEvent event)
    {
        //fish properties
        DatapackRegistryGatherer gatherer = event.gatherFor("minecraft", Starcatcher.MOD_ID);
        gatherer.add(Starcatcher.FISH_REGISTRY_KEY, DGSCFishProperties::bootstrap);

        //biome modifiers
        event.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, DGSCBiomeModifiers::bootstrap);

        //block sounds
        event.add(Registries.BLOCK_SOUND_SET, bootstrap -> {
            bootstrap.register(
                    SCSounds.PEARL,
                    new BlockSoundSet(SCSounds.PEARL_BREAK, SCSounds.PEARL_STEP, SCSounds.PEARL_PLACE, SCSounds.PEARL_HIT, SCSounds.PEARL_FALL)
            );
        });

        //clams feature
        event.add(Registries.FEATURE, bootstrap -> {
            bootstrap.register(
                    SCFeatures.CLAM,
                    new ClamFeature()
            );
        });

        //clams placed feature
        event.add(Registries.PLACED_FEATURE, bootstrap -> {
            HolderGetter<Feature> features =
                    bootstrap.lookup(Registries.FEATURE);

            bootstrap.register(
                    SCFeatures.CLAMS,
                    new PlacedFeature(
                            features.getOrThrow(SCFeatures.CLAM),
                            List.of()
                    )
            );
        });

        //recipes
        event.add(DGSCRecipeProvider.create());

        //advancements
        gatherer.add(Registries.ADVANCEMENT, DGSCAdvancementProvider.create());

        //loot tables
        event.add(Registries.LOOT_TABLE,
                new LootTableProvider(
                        Set.of(),
                        List.of(
                                new LootTableProvider.SubProviderEntry(DGSCBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                                new LootTableProvider.SubProviderEntry(DGSCChestLootTableProvider::new, LootContextParamSets.CHEST),
                                new LootTableProvider.SubProviderEntry(DGSCTreasureLootTableProvider::new, LootContextParamSets.FISHING)
                        )
                ));
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event)
    {
        //fp tags
        event.addProvider(DGSCFPTagsProvider::new);

        //fish models
        event.addProvider(DGSCModelProvider::new);

        //block tags
        event.addProvider(DGSCBlocksTagsProvider::new);

        //item tags
        event.addProvider(DGSCItemsTagsProvider::new);

        //entity type tags
        event.addProvider(DGSCEntityTypeTagsProvider::new);

        //loot modifiers
        event.addProvider(DGSCLootModifiers::new);

        //biome tags
        event.addProvider(DGSCBiomeTagsProvider::new);

        //data maps
        event.addProvider(DGSCDataMapsProvider::new);

        //data entries
        DGSCDataEntriesProvider.start(event);

    }
}
