package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record CBLeaderboardPayload(Map<LeaderboardSavedData.Type, LeaderboardSavedData.Board> boards) implements CustomPacketPayload
{
    public static final Type<CBLeaderboardPayload> TYPE = new Type<>(Starcatcher.rl("leaderboard"), CBLeaderboardPayload.class);

    public static final StreamCodec<CBLeaderboardPayload> STREAM_CODEC = StreamCodec.composite(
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
