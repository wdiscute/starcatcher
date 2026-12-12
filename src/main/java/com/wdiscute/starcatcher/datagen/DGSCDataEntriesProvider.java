package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.sky.StarSky;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.datagen.DataEntryProvider;
import net.neoforged.neoforge.data.event.PackGatherer;

import java.util.List;

public class DGSCDataEntriesProvider
{
    public static void start(PackGatherer event)
    {
        event.addProvider(output ->
                new DataEntryProvider.MultiEntry<>(output,
                        SCDataEntries.DIMENSION_TAGS,
                        List.of(
                                new Utils.Duo<>(Utils.rl("overworld"), "overworld"),
                                new Utils.Duo<>(Utils.rl("the_nether"), "the_nether"),
                                new Utils.Duo<>(Utils.rl("the_end"), "the_end"),
                                new Utils.Duo<>(Utils.rl("overworld"), "constellations")
                        )
                )
        );

        event.addProvider(output ->
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.CONSTELLATION_LINES, DGSCConstellations.lines()));

        event.addProvider(output ->
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.DEFAULT_CATCH_MODIFIERS, DGSCModifiers.defaultCatchModifiers()));

        event.addProvider(output ->
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.DEFAULT_MINIGAME_MODIFIERS, DGSCModifiers.defaultMinigameModifiers()));

        event.addProvider(output ->
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.BONEMEAL_INTERACTION_ENTRY, DGSCBonemealInteractions.entries()));
    }
}
