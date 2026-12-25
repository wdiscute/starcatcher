package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.client.Minecraft;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

import java.util.List;

//sent by FishApi.startMinigame, rod is only used for its tackle skin
public record CBFishingStartedPayload(FishProperties fp, MaybeStack treasure,
                                      MaybeStack rod, List<Modifier> modifiers) implements CustomPacketPayload
{

    public static final Type<CBFishingStartedPayload> TYPE = new Type<>(Starcatcher.rl("fishing_started"), CBFishingStartedPayload.class);

    public static final StreamCodec<CBFishingStartedPayload> STREAM_CODEC = StreamCodec.composite(
            FishProperties.STREAM_CODEC, CBFishingStartedPayload::fp,
            MaybeStack.STREAM_CODEC, CBFishingStartedPayload::treasure,
            MaybeStack.STREAM_CODEC, CBFishingStartedPayload::rod,
            ByteBufCodecs.fromCodec(Modifier.CODEC).apply(ByteBufCodecs.list()), CBFishingStartedPayload::modifiers,
            CBFishingStartedPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }


    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() -> client(this, context));
    }

    @OnlyIn(Dist.CLIENT)
    public static void client(CBFishingStartedPayload data, IPayloadContext context)
    {
        //get tackle skin from the rod the minigame was started with, backup of default from registry
        AbstractTackleSkin tackleSkin = Starcatcher.TACKLE_SKIN_REGISTRY.getValue(SCDataComponents.getOrDefault(data.rod().toStack(), SCDataComponents.TACKLE_SKIN, SCDataEntries.DEFAULT_TACKLE_SKIN.get()));

        //only minigame modifiers do anything in the minigame screen
        List<AbstractMinigameModifier> extraModifiers = data.modifiers().stream()
                .filter(o -> o instanceof AbstractMinigameModifier)
                .map(o -> (AbstractMinigameModifier) o)
                .toList();

        //the old minigame was already canceled by the server
        if (Minecraft.getInstance().screen instanceof FishingMinigameScreen fms)
            fms.resultSent = true;

        //start minigame
        Minecraft.getInstance().setScreen(new FishingMinigameScreen(data.fp(), data.treasure.toStack(), extraModifiers, tackleSkin));
    }
}
