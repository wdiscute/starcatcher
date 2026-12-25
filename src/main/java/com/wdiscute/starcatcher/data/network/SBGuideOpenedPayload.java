package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import io.netty.buffer.ByteBuf;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

public record SBGuideOpenedPayload() implements CustomPacketPayload
{
    public static final SBGuideOpenedPayload INSTANCE = new SBGuideOpenedPayload();

    public static final Type<SBGuideOpenedPayload> TYPE = new Type<>(Starcatcher.rl("guide_opened"), SBGuideOpenedPayload.class);

    public static final StreamCodec<SBGuideOpenedPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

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

            //answers with the leaderboard and the structures the player is in
            LeaderboardSavedData.sendToPlayer(player);
            CBPlayerStructuresPayload.send(player, true);
        });
    }
}
