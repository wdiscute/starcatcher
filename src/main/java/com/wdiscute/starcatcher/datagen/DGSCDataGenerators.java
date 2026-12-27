package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.datagen.fish.DGSCFishProperties;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Starcatcher.MOD_ID)
public class DGSCDataGenerators
{
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Starcatcher.FISH_REGISTRY_KEY, DGSCFishProperties::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, DGSCBiomeModifiers::bootstrap)
            ;

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event)
    {
        DataGenerator gen = event.getGenerator();

        PackOutput output = gen.getPackOutput();
        //ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        //fish properties
        DGSCFishProperties provider = new DGSCFishProperties(output, event.getLookupProvider());
        CompletableFuture<HolderLookup.Provider> lookupProvider = provider.getRegistryProvider();
        gen.addProvider(true, provider);

        //fp tags
        gen.addProvider(true, new DGSCFPTagsProvider(output, lookupProvider));

        //fish models
        gen.addProvider(true, new DGSCModelProvider(output));

        //block tags
        event.createProvider(DGSCBlocksTagsProvider::new);

        //item tags
        event.createProvider(DGSCItemsTagsProvider::new);

        //entity type tags
        event.createProvider(DGSCEntityTypeTagsProvider::new);

        //advancements
        event.createProvider(DGSCAdvancementProvider::new);

        //loot modifiers
        gen.addProvider(true, new DGSCLootModifiers(output, lookupProvider));

        //biome tags
        gen.addProvider(true, new DGSCBiomeTagsProvider(output, lookupProvider));

        //loot table
        gen.addProvider(true, new LootTableProvider(output, Collections.emptySet(),
                List.of(
                        new LootTableProvider.SubProviderEntry(DGSCBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(DGSCChestLootTableProvider::new, LootContextParamSets.CHEST),
                        new LootTableProvider.SubProviderEntry(DGSCTreasureLootTableProvider::new, LootContextParamSets.FISHING)
                ), lookupProvider)
        {
            //validates everything except the treasure tables
            @Override
            protected void validate(WritableRegistry<LootTable> registry, ValidationContextSource context, ProblemReporter.Collector collector)
            {
                registry.listElements().filter(o -> !o.key().identifier().getPath().startsWith("gameplay/treasure/")).forEach(o ->
                        o.value().validate(context.context(o.value().getParamSet()).enterElement(new ProblemReporter.RootElementPathElement(o.key()), o.key())));
            }
        });

        //recipes
        event.getGenerator().addProvider(true, new DGSCRecipeProvider.Runner(output, lookupProvider));

        //data maps
        gen.addProvider(true, new DGSCDataMapsProvider(output, lookupProvider));

        //data entries
        DGSCDataEntriesProvider.start(gen, output, true);

    }
}
