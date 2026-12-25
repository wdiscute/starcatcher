package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.guide.NotificationLayer;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

import java.util.Optional;

//shows the tournament started/ended announcement on the notification layer, winner is only sent when it ended and someone scored
//first to x score shows the time the winner took, the others show their score, both formatted on the client
public record CBTournamentAnnouncementPayload(String tournamentName, boolean ended, Optional<String> winner, float score, long timeMS, boolean firstTo) implements CustomPacketPayload
{
    public static CBTournamentAnnouncementPayload started(String tournamentName)
    {
        return new CBTournamentAnnouncementPayload(tournamentName, false, Optional.empty(), 0, 0, false);
    }

    public static final Type<CBTournamentAnnouncementPayload> TYPE = new Type<>(Starcatcher.rl("cb_tournament_announcement"), CBTournamentAnnouncementPayload.class);

    public static final StreamCodec<CBTournamentAnnouncementPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, CBTournamentAnnouncementPayload::tournamentName,
            ByteBufCodecs.BOOL, CBTournamentAnnouncementPayload::ended,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), CBTournamentAnnouncementPayload::winner,
            ByteBufCodecs.FLOAT, CBTournamentAnnouncementPayload::score,
            ByteBufCodecs.VAR_LONG, CBTournamentAnnouncementPayload::timeMS,
            ByteBufCodecs.BOOL, CBTournamentAnnouncementPayload::firstTo,
            CBTournamentAnnouncementPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        //every tournament starts with the overlay expanded
        if (!ended)
            TournamentLayer.expandedType = TournamentLayer.ExpandedType.BIG;

        NotificationLayer.showTournamentAnnouncement(tournamentName, ended, winner.orElse(null), score, timeMS, firstTo);
    }
}
