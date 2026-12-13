package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.DataEntry;
import com.wdiscute.utils.Utils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

public interface SCDataEntries
{
    static void register(IEventBus eventBus){}

    DataEntry.MultiEntry<Utils.Duo<ResourceLocation, String>> DIMENSION_TAGS = DataEntry.MultiEntry.register(Starcatcher.rl("dimension_entries"),
                    Utils.Duo.codec(ResourceLocation.CODEC, "dimension", Codec.STRING, "looks_like"))
            .sync(Utils.Duo.streamCodec(ByteBufCodecs.RESOURCE_LOCATION, ByteBufCodecs.STRING_UTF8));

    //one entry is one line between two fish stars
    DataEntry.MultiEntry<Utils.Duo<ResourceLocation, ResourceLocation>> CONSTELLATION_LINES = DataEntry.MultiEntry.register(Starcatcher.rl("constellation_lines"),
            Utils.Duo.codec(ResourceLocation.CODEC, "from", ResourceLocation.CODEC, "to"))
            .sync(Utils.Duo.streamCodec(ByteBufCodecs.RESOURCE_LOCATION, ByteBufCodecs.RESOURCE_LOCATION));

    //this should be empty as defaults come from datapack!
    DataEntry.MultiEntry<Modifier> DEFAULT_CATCH_MODIFIERS =
            DataEntry.MultiEntry.register(Starcatcher.rl("default_catch_modifiers"), Modifier.CODEC)
                    .sync(ByteBufCodecs.fromCodec(Modifier.CODEC));

    //this should be empty as defaults come from datapack!
    DataEntry.MultiEntry<Modifier> DEFAULT_MINIGAME_MODIFIERS =
            DataEntry.MultiEntry.register(Starcatcher.rl("default_minigame_modifiers"), Modifier.CODEC)
                    .sync(ByteBufCodecs.fromCodec(Modifier.CODEC));

    DataEntry.MultiEntry<BonemealInteractionEntry> BONEMEAL_INTERACTION_ENTRY = DataEntry.MultiEntry.register(Starcatcher.rl("bonemeal_interaction_drops"), BonemealInteractionEntry.CODEC)
            .sync(BonemealInteractionEntry.STREAM_CODEC);
}
