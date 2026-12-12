package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.DataEntry;
import com.wdiscute.utils.Utils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;

import java.util.Map;

public interface SCDataEntries
{
    static void register(IEventBus eventBus){}

    DataEntry.MultiEntry<Utils.Duo<Identifier, String>> DIMENSION_TAGS = DataEntry.MultiEntry.register(Starcatcher.rl("dimension_entries"),
                    Utils.Duo.codec(Identifier.CODEC, "dimension", Codec.STRING, "looks_like"))
            .sync(Utils.Duo.streamCodec(Identifier.STREAM_CODEC, ByteBufCodecs.STRING_UTF8));

    //todo void fishing with this
    DataEntry<Map<String, Integer>> DIMENSION_VOID_LEVEL = DataEntry.register(Starcatcher.rl("dimension_void_level"),
            Codec.unboundedMap(Codec.STRING, Codec.INT),
            Map.of());


    //one entry is one line between two fish stars
    DataEntry.MultiEntry<Utils.Duo<Identifier, Identifier>> CONSTELLATION_LINES = DataEntry.MultiEntry.register(Starcatcher.rl("constellation_lines"),
            Utils.Duo.codec(Identifier.CODEC, "from", Identifier.CODEC, "to"))
            .sync(Utils.Duo.streamCodec(Identifier.STREAM_CODEC, Identifier.STREAM_CODEC));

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
}
