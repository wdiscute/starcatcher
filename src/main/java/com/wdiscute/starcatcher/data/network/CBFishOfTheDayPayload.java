package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

//fish is MISSINGNO when there's no fish of the day
public record CBFishOfTheDayPayload(ResourceLocation fish) implements CustomPacketPayload
{
    public static final Type<CBFishOfTheDayPayload> TYPE = new Type<>(Starcatcher.rl("cb_fish_of_the_day"));

    public static final StreamCodec<ByteBuf, CBFishOfTheDayPayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            CBFishOfTheDayPayload::fish,
            CBFishOfTheDayPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() -> FishOfTheDay.setClientFish(fish));
    }
}
