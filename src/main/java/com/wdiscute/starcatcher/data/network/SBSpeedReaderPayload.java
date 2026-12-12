package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import io.netty.buffer.ByteBuf;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

//sent when the guide was scrolled from the cover to the last page fast enough, awards the hidden speed_reader advancement
public record SBSpeedReaderPayload() implements CustomPacketPayload
{
    public static final SBSpeedReaderPayload INSTANCE = new SBSpeedReaderPayload();

    public static final Type<SBSpeedReaderPayload> TYPE = new Type<>(Starcatcher.rl("speed_reader"));

    public static final StreamCodec<ByteBuf, SBSpeedReaderPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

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

            //impossible criterion, only awarded from here
            AdvancementHolder advancement = player.level().getServer().getAdvancements().get(Starcatcher.rl("speed_reader"));
            if (advancement != null)
                player.getAdvancements().award(advancement, "speed_reader");
        });
    }
}
