package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.sky.StarSky;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.datagen.DataEntryProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import java.util.List;

public class DGSCDataEntriesProvider
{
    public static void start(DataGenerator gen, PackOutput output, boolean includeServer)
    {
        gen.addProvider(includeServer,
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

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.CONSTELLATION_LINES, DGSCConstellations.lines()));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.DEFAULT_CATCH_MODIFIERS, DGSCModifiers.defaultCatchModifiers()));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.DEFAULT_MINIGAME_MODIFIERS, DGSCModifiers.defaultMinigameModifiers()));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.BONEMEAL_INTERACTION_ENTRY, DGSCBonemealInteractions.entries()));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.MORA_JAI_EASY, DGSCMoraJaiPuzzles.EASY));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.MORA_JAI_MEDIUM, DGSCMoraJaiPuzzles.MEDIUM));

        gen.addProvider(includeServer,
                new DataEntryProvider.MultiEntry<>(output, SCDataEntries.MORA_JAI_HARD, DGSCMoraJaiPuzzles.HARD));

        gen.addProvider(includeServer,
                new DataEntryProvider<>(output, SCDataEntries.DEFAULT_TACKLE_SKIN, Starcatcher.BASE));
    }
}
