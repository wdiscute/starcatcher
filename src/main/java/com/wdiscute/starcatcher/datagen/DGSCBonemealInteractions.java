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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class DGSCBonemealInteractions
{
    public static List<BonemealInteractionEntry> entries()
    {
        ItemStack goldenWorm = golden(SCItems.WORM.toStack());
        ItemStack goldenAlmightyWorm = golden(SCItems.ALMIGHTY_WORM.toStack());
        ItemStack goldenSeekingWorm = golden(SCItems.SEEKING_WORM.toStack());

        return List.of(
                //base worms
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(SCItems.WORM.asItem()),
                        1485),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(SCItems.ALMIGHTY_WORM.asItem()),
                        396),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(SCItems.SEEKING_WORM.asItem()),
                        99),


                //golden worms
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(goldenWorm),
                        15),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(goldenAlmightyWorm),
                        4),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(ForgeRegistries.Keys.BLOCKS, Blocks.FARMLAND.builtInRegistryHolder().getKey().location())),
                        new MaybeStack(goldenSeekingWorm),
                        1),


                //base worms on rich soil
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.WORM.asItem()),
                        50),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.ALMIGHTY_WORM.asItem()),
                        30),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(SCItems.SEEKING_WORM.asItem()),
                        20),


                //golden worms on rich soil
                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(goldenWorm),
                        5),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(goldenAlmightyWorm),
                        3),

                new BonemealInteractionEntry(
                        new EntryOrTag.Entry<>(ResourceKey.create(Registries.BLOCK, Utils.rl("farmersdelight", "rich_soil_farmland"))),
                        new MaybeStack(goldenSeekingWorm),
                        2)
        );
    }

    private static ItemStack golden(ItemStack stack)
    {
        SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
        SCDataComponents.set(stack, SCDataComponents.MODIFIERS, List.of(new ExtraGoldenChanceModifier(0.1f, false, ""), new NewGoldenIncreaseModifier(5, "")));
        return stack;
    }
}
