package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CBFishCrateChangePayload(ItemStack fish, int change) implements CustomPacketPayload
{
    public static final Type<CBFishCrateChangePayload> TYPE = new Type<>(Starcatcher.rl("fish_crate_change"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBFishCrateChangePayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, CBFishCrateChangePayload::fish,
            ByteBufCodecs.INT, CBFishCrateChangePayload::change,
            CBFishCrateChangePayload::new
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
            if (context.player().containerMenu instanceof FishCrateMenu fcm)
            {
                if (change > 0)
                    fcm.storage.add(fish, change);
                else
                    fcm.storage.take(fish, -change);

                fcm.changed = true;
            }
        });
    }
}
