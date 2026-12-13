package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

//sent when the guide was scrolled from the cover to the last page fast enough, awards the hidden speed_reader advancement
public record SBSpeedReaderPayload() implements CustomPacketPayload
{
    public static final SBSpeedReaderPayload INSTANCE = new SBSpeedReaderPayload();

    public static final Type<SBSpeedReaderPayload> TYPE = new Type<>(Starcatcher.rl("speed_reader"), SBSpeedReaderPayload.class);

    public static final StreamCodec<SBSpeedReaderPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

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
            Advancement advancement = player.server.getAdvancements().getAdvancement(Starcatcher.rl("speed_reader"));
            if (advancement != null)
                player.getAdvancements().award(advancement, "speed_reader");
        });
    }
}
