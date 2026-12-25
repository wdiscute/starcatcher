package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record CBFishCrateContentsPayload(boolean clear, List<ItemStack> fishes) implements CustomPacketPayload
{
    public static final Type<CBFishCrateContentsPayload> TYPE = new Type<>(Starcatcher.rl("fish_crate_contents"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBFishCrateContentsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, CBFishCrateContentsPayload::clear,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), CBFishCrateContentsPayload::fishes,
            CBFishCrateContentsPayload::new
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
                if (clear)
                    fcm.storage.fishes.clear();

                fcm.storage.fishes.addAll(fishes);
                fcm.changed = true;
            }
        });
    }
}
