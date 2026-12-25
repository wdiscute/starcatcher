package com.wdiscute.starcatcher.data.network.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.StandMenu;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record SBStandRemovePlayerPayload(UUID uuid) implements CustomPacketPayload
{
    public static final Type<SBStandRemovePlayerPayload> TYPE = new Type<>(Starcatcher.rl("sb_stand_remove_player"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SBStandRemovePlayerPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SBStandRemovePlayerPayload::uuid,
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
                TournamentHandler.removeSignedPlayer(context.player().level().getServer(), tournament, playerScore);

        sm.sbe.sync();
    }
}
