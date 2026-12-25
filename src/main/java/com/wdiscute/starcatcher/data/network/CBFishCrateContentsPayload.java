package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.nikdo53.neobackports.io.networking.IPayloadContext;

import java.util.List;

public record CBFishCrateContentsPayload(boolean clear, List<ItemStack> fishes) implements CustomPacketPayload
{
    public static final Type<CBFishCrateContentsPayload> TYPE = new Type<>(Starcatcher.rl("fish_crate_contents"), CBFishCrateContentsPayload.class);

    public static final StreamCodec<CBFishCrateContentsPayload> STREAM_CODEC = StreamCodec.composite(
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
