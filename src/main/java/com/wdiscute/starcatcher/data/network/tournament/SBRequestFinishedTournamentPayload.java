package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

import java.util.List;
import java.util.Optional;

public record SBRequestFinishedTournamentPayload(int index) implements CustomPacketPayload
{
    public static final Type<SBRequestFinishedTournamentPayload> TYPE = new Type<>(Starcatcher.rl("sb_request_finished_tournament"), SBRequestFinishedTournamentPayload.class);

    public static final StreamCodec<SBRequestFinishedTournamentPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SBRequestFinishedTournamentPayload::index,
            SBRequestFinishedTournamentPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        List<Tournament> finished = TournamentHandler.getFinishedTournaments();

        //answers with only the requested one, 0 is the most recent
        Optional<Tournament> tournament = Optional.empty();
        if (index >= 0 && index < finished.size())
            tournament = Optional.of(finished.get(index));

        if (context.player() instanceof ServerPlayer sp)
            PacketDistributorNeo.sendToPlayer(sp, new CBFinishedTournamentPayload(index, finished.size(), tournament));
    }
}
