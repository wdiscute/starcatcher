package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.ExtraGoldenChanceModifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.NewGoldenIncreaseModifier;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.EntryOrTag;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.Tags;

import java.util.List;

public class DGSCBonemealInteractions
{
    public static List<BonemealInteractionEntry> entries()
    {
        MaybeStack goldenWorm = golden(SCItems.WORM.getId());
        MaybeStack goldenAlmightyWorm = golden(SCItems.ALMIGHTY_WORM.getId());
        MaybeStack goldenSeekingWorm = golden(SCItems.SEEKING_WORM.getId());

        return List.of(
                //base worms
                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        new MaybeStack(SCItems.WORM),
                        1485),

                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        new MaybeStack(SCItems.ALMIGHTY_WORM),
                        396),

                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        new MaybeStack(SCItems.SEEKING_WORM),
                        99),


                //golden worms
                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        goldenWorm,
                        15),

                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        goldenAlmightyWorm,
                        4),

                new BonemealInteractionEntry(
                        new EntryOrTag.Tag<>(Tags.Blocks.VILLAGER_FARMLANDS),
                        goldenSeekingWorm,
                        1),


                //base worms on rich soil
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.WORM),
                        50),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.ALMIGHTY_WORM),
                        30),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.SEEKING_WORM),
                        20),


                //golden worms on rich soil
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        goldenWorm,
                        5),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        goldenAlmightyWorm,
                        3),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        goldenSeekingWorm,
                        2)
        );
    }

    //itemstacks can't be created during datagen on 26+, so the golden worms are built from a component patch
    private static MaybeStack golden(Identifier item)
    {
        return new MaybeStack(item, 0,
                DataComponentPatch.builder()
                        .set(SCDataComponents.CAUGHT_FISH_INFO.get(), CaughtFishInfo.GOLDEN)
                        .set(SCDataComponents.MODIFIERS.get(), List.of(new ExtraGoldenChanceModifier(0.1f, false, ""), new NewGoldenIncreaseModifier(5, "")))
                        .build()
        );
    }
}
