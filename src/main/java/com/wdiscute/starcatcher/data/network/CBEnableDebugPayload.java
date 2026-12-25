package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import io.netty.buffer.ByteBuf;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

public record CBEnableDebugPayload() implements CustomPacketPayload
{
    public static final CBEnableDebugPayload INSTANCE = new CBEnableDebugPayload();

    public static final Type<CBEnableDebugPayload> TYPE = new Type<>(Starcatcher.rl("enable_debug"), CBEnableDebugPayload.class);

    public static final StreamCodec<CBEnableDebugPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            SCConfig.DEBUG_MINIGAME.set(true);
            SCConfig.DEBUG_MINIGAME.save();
        });
    }
}
