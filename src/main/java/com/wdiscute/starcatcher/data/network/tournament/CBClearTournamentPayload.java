package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record CBClearTournamentPayload() implements CustomPacketPayload
{
    public static final CBClearTournamentPayload INSTANCE = new CBClearTournamentPayload();

    public static final CustomPacketPayload.Type<CBClearTournamentPayload> TYPE = new CustomPacketPayload.Type<>(Starcatcher.rl("cb_clear_tournament"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBClearTournamentPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        TournamentLayer.clear();
    }
}
