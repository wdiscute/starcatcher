package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Optional;

public record SBRequestFinishedTournamentPayload(int index) implements CustomPacketPayload
{
    public static final Type<SBRequestFinishedTournamentPayload> TYPE = new Type<>(Starcatcher.rl("sb_request_finished_tournament"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SBRequestFinishedTournamentPayload> STREAM_CODEC = StreamCodec.composite(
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

        context.reply(new CBFinishedTournamentPayload(index, finished.size(), tournament));
    }
}
