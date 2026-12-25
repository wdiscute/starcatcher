package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;


public record CBClearTournamentPayload() implements CustomPacketPayload
{
    public static final CBClearTournamentPayload INSTANCE = new CBClearTournamentPayload();

    public static final CustomPacketPayload.Type<CBClearTournamentPayload> TYPE = new CustomPacketPayload.Type<>(Starcatcher.rl("cb_clear_tournament"), CBClearTournamentPayload.class);

    public static final StreamCodec<CBClearTournamentPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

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
