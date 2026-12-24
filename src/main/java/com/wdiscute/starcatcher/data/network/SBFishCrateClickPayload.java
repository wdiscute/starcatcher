package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SBFishCrateClickPayload(ItemStack fish, FishCrateMenu.Action action) implements CustomPacketPayload
{
    public static final Type<SBFishCrateClickPayload> TYPE = new Type<>(Starcatcher.rl("fish_crate_click"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SBFishCrateClickPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, SBFishCrateClickPayload::fish,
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
