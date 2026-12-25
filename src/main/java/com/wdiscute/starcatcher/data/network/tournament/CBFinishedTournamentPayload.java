package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.StandScreen;
import com.wdiscute.starcatcher.tournament.Tournament;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

public record CBFinishedTournamentPayload(int index, int total, Optional<Tournament> tournament) implements CustomPacketPayload
{
    public static final Type<CBFinishedTournamentPayload> TYPE = new Type<>(Starcatcher.rl("cb_finished_tournament"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBFinishedTournamentPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CBFinishedTournamentPayload::index,
            ByteBufCodecs.VAR_INT, CBFinishedTournamentPayload::total,
            ByteBufCodecs.optional(Tournament.STREAM_CODEC), CBFinishedTournamentPayload::tournament,
            CBFinishedTournamentPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        StandScreen.onFinishedTournamentReceived(index, total, tournament.orElse(null));
    }
}
