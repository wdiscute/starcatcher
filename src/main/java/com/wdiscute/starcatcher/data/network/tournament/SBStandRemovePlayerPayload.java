package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.StandMenu;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.util.UUID;

public record SBStandRemovePlayerPayload(UUID uuid) implements CustomPacketPayload
{
    public static final Type<SBStandRemovePlayerPayload> TYPE = new Type<>(Starcatcher.rl("sb_stand_remove_player"), SBStandRemovePlayerPayload.class);

    public static final StreamCodec<SBStandRemovePlayerPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.UUID, SBStandRemovePlayerPayload::uuid,
            SBStandRemovePlayerPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        if (!(context.player().containerMenu instanceof StandMenu sm)) return;

        Tournament tournament = sm.sbe.tournament;
        if (tournament == null) return;

        //only the owner can remove players, only before it starts, and not themselves
        if (!tournament.owner.equals(context.player().getUUID())) return;
        if (tournament.status != Tournament.Status.PREPARING) return;
        if (tournament.owner.equals(uuid)) return;

        for (Tournament.PlayerScore playerScore : tournament.playerScores)
            if (playerScore.uuid.equals(uuid))
                TournamentHandler.removeSignedPlayer(context.player().getServer(), tournament, playerScore);

        sm.sbe.sync();
    }
}
