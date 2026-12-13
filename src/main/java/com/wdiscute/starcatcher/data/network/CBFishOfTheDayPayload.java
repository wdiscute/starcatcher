package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.nikdo53.neobackports.io.networking.IPayloadContext;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

//fish is MISSINGNO when there's no fish of the day
public record CBFishOfTheDayPayload(ResourceLocation fish) implements CustomPacketPayload
{
    public static final Type<CBFishOfTheDayPayload> TYPE = new Type<>(Starcatcher.rl("cb_fish_of_the_day"), CBFishOfTheDayPayload.class);

    public static final StreamCodec<CBFishOfTheDayPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.RESOURCE_LOCATION,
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
