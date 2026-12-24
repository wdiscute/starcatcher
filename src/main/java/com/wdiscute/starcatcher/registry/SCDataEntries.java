package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.data.FishRestrictionModifier;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.utils.DataEntry;
import com.wdiscute.utils.Utils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

public interface SCDataEntries
{
    static void register(IEventBus eventBus){}

    DataEntry.MultiEntry<Utils.Duo<ResourceLocation, String>> DIMENSION_TAGS = DataEntry.MultiEntry.register(Starcatcher.rl("dimension_entries"),
            Utils.Duo.codec(ResourceLocation.CODEC, "dimension", Codec.STRING, "looks_like"))
            .sync(Utils.Duo.streamCodec(ResourceLocation.STREAM_CODEC, ByteBufCodecs.STRING_UTF8));

    //one entry is one line between two fish stars
    DataEntry.MultiEntry<Utils.Duo<ResourceLocation, ResourceLocation>> CONSTELLATION_LINES = DataEntry.MultiEntry.register(Starcatcher.rl("constellation_lines"),
            Utils.Duo.codec(ResourceLocation.CODEC, "from", ResourceLocation.CODEC, "to"))
            .sync(Utils.Duo.streamCodec(ResourceLocation.STREAM_CODEC, ResourceLocation.STREAM_CODEC));

    //this should be empty as defaults come from datapack!
    DataEntry.MultiEntry<Modifier> DEFAULT_CATCH_MODIFIERS = DataEntry.MultiEntry
            .register(Starcatcher.rl("default_catch_modifiers"), Modifier.CODEC)
            .sync(ByteBufCodecs.fromCodecWithRegistries(Modifier.CODEC));

    //this should be empty as defaults come from datapack!
    DataEntry.MultiEntry<Modifier> DEFAULT_MINIGAME_MODIFIERS = DataEntry.MultiEntry
            .register(Starcatcher.rl("default_minigame_modifiers"), Modifier.CODEC)
            .sync(ByteBufCodecs.fromCodecWithRegistries(Modifier.CODEC));

    DataEntry.MultiEntry<BonemealInteractionEntry> BONEMEAL_INTERACTION_ENTRY = DataEntry.MultiEntry
            .register(Starcatcher.rl("bonemeal_interaction_drops"), BonemealInteractionEntry.CODEC)
            .sync(BonemealInteractionEntry.STREAM_CODEC);

    //adds and removes restrictions from fishes without overriding their json
    DataEntry.MultiEntry<FishRestrictionModifier> FISH_RESTRICTION_MODIFIERS = DataEntry.MultiEntry
            .register(Starcatcher.rl("fish_restriction_modifiers"), FishRestrictionModifier.CODEC)
            .sync(ByteBufCodecs.fromCodecWithRegistries(FishRestrictionModifier.CODEC));

    //mora jai box puzzles
    DataEntry.MultiEntry<MoraJai> MORA_JAI_EASY = DataEntry.MultiEntry
            .register(Starcatcher.rl("mora_jai/easy"), MoraJai.PUZZLE_CODEC);

    DataEntry.MultiEntry<MoraJai> MORA_JAI_MEDIUM = DataEntry.MultiEntry
            .register(Starcatcher.rl("mora_jai/medium"), MoraJai.PUZZLE_CODEC);

    DataEntry.MultiEntry<MoraJai> MORA_JAI_HARD = DataEntry.MultiEntry
            .register(Starcatcher.rl("mora_jai/hard"), MoraJai.PUZZLE_CODEC);

    //tackle skin used by rods without one
    DataEntry<ResourceLocation> DEFAULT_TACKLE_SKIN = DataEntry
            .register(Starcatcher.rl("default_tackle_skin"), ResourceLocation.CODEC, Starcatcher.BASE)
            .sync(ResourceLocation.STREAM_CODEC.cast());
}
