package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SBRequestLeaderboardPayload() implements CustomPacketPayload
{
    public static final SBRequestLeaderboardPayload INSTANCE = new SBRequestLeaderboardPayload();

    public static final Type<SBRequestLeaderboardPayload> TYPE = new Type<>(Starcatcher.rl("request_leaderboard"));

    public static final StreamCodec<ByteBuf, SBRequestLeaderboardPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            if (!(context.player() instanceof ServerPlayer player)) return;

            //answers with the leaderboard
            LeaderboardSavedData.sendToPlayer(player);
        });
    }
}
