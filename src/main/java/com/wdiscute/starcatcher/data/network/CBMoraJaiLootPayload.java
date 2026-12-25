package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.util.List;

public record CBMoraJaiLootPayload(List<MoraJaiLoot> loot) implements CustomPacketPayload
{
    public static final Type<CBMoraJaiLootPayload> TYPE = new Type<>(Starcatcher.rl("mora_jai_loot"), CBMoraJaiLootPayload.class);

    public static final StreamCodec<CBMoraJaiLootPayload> STREAM_CODEC = StreamCodec.composite(
            MoraJaiLoot.STREAM_CODEC.apply(ByteBufCodecs.list()), CBMoraJaiLootPayload::loot,
            CBMoraJaiLootPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            MoraJaiLoot.clientLoot = loot;
        });
    }
}
