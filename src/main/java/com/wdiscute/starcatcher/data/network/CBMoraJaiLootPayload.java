package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record CBMoraJaiLootPayload(List<MoraJaiLoot> loot) implements CustomPacketPayload
{
    public static final Type<CBMoraJaiLootPayload> TYPE = new Type<>(Starcatcher.rl("mora_jai_loot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBMoraJaiLootPayload> STREAM_CODEC = StreamCodec.composite(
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
