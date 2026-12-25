package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.nikdo53.neobackports.extensions.ItemStackBackportExtension;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

public record SBFishCrateClickPayload(ItemStack fish, FishCrateMenu.Action action) implements CustomPacketPayload
{
    public static final Type<SBFishCrateClickPayload> TYPE = new Type<>(Starcatcher.rl("fish_crate_click"), SBFishCrateClickPayload.class);

    public static final StreamCodec<SBFishCrateClickPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStackBackportExtension.STREAM_CODEC, SBFishCrateClickPayload::fish,
            FishCrateMenu.Action.STREAM_CODEC, SBFishCrateClickPayload::action,
            SBFishCrateClickPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            if (context.player().isSpectator()) return;

            if (context.player().containerMenu instanceof FishCrateMenu fcm && fcm.stillValid(context.player()))
                fcm.clickFish(fish, action);
        });
    }
}
