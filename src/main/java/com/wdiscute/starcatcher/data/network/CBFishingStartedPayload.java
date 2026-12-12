package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.List;

//sent by FishApi.startMinigame, rod is only used for its tackle skin
public record CBFishingStartedPayload(FishProperties fp, MaybeStack treasure,
                                      MaybeStack rod, List<Modifier> modifiers) implements CustomPacketPayload
{

    public static final Type<CBFishingStartedPayload> TYPE = new Type<>(Starcatcher.rl("fishing_started"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBFishingStartedPayload> STREAM_CODEC = StreamCodec.composite(
            FishProperties.STREAM_CODEC, CBFishingStartedPayload::fp,
            MaybeStack.STREAM_CODEC, CBFishingStartedPayload::treasure,
            MaybeStack.STREAM_CODEC, CBFishingStartedPayload::rod,
            ByteBufCodecs.fromCodec(Modifier.CODEC, NbtAccounter::defaultQuota).apply(ByteBufCodecs.list()), CBFishingStartedPayload::modifiers,
            CBFishingStartedPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }


    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() -> FishingMinigameScreen.fromPayload(this, context));
    }
}
