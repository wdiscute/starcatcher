package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record CBLeaderboardPayload(Map<LeaderboardSavedData.Type, LeaderboardSavedData.Board> boards) implements CustomPacketPayload
{
    public static final Type<CBLeaderboardPayload> TYPE = new Type<>(Starcatcher.rl("leaderboard"));

    public static final StreamCodec<FriendlyByteBuf, CBLeaderboardPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, LeaderboardSavedData.Type.STREAM_CODEC, LeaderboardSavedData.Board.STREAM_CODEC),
            CBLeaderboardPayload::boards,
            CBLeaderboardPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() -> FishingGuideScreen.leaderboards = boards);
    }
}
