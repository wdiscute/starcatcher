package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.SignedGuide;
import com.wdiscute.starcatcher.data.StatsData;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.SCStats;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record SignGuidePayload(String signature, BlockPos bp) implements CustomPacketPayload
{
    public static final Type<SignGuidePayload> TYPE = new Type<>(Starcatcher.rl("sign_guide"), SignGuidePayload.class);

    public static final StreamCodec<SignGuidePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            SignGuidePayload::signature,
            ByteBufCodecs.fromCodec(BlockPos.CODEC),
            SignGuidePayload::bp,
            SignGuidePayload::new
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
            Player player = context.player();
            if (bp.equals(BlockPos.ZERO))
                SignedGuide.signGuide(signature, player);
            else
            {
                //dont trust a display position the player cant reach
                if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(bp)) > 64) return;

                Level level = player.level();
                if(level.getBlockEntity(bp) instanceof DisplayBlockEntity dbe)
                {
                    ItemStack guide = dbe.getImmutableItem();
                    if(guide.is(SCItems.GUIDE))
                    {
                        if (SCDataComponents.has(guide, SCDataComponents.SIGNED_GUIDE)) return;

                        Map<ResourceLocation, FishCaughtCounter> map = SCDataAttachments.get(player, SCDataAttachments.FISHING_GUIDE).fishesCaught;

                        Map<ResourceLocation, FishCaughtCounter> mapToSave = new HashMap<>();
                        map.forEach((rl, fcc) -> mapToSave.put(rl, fcc.removeNotification()));

                        if (player instanceof ServerPlayer sp)
                        {
                            StatsData statsData = new StatsData(
                                    sp.getStats().getValue(Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get())),
                                    sp.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_TREASURES.get())),
                                    sp.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH_MISSED.get())),
                                    sp.getStats().getValue(Stats.CUSTOM.get(SCStats.BAIT_USED.get()))
                            );

                            SCDataComponents.set(guide, SCDataComponents.SIGNED_GUIDE,
                                    new SignedGuide(
                                            player.getUUID(),
                                            mapToSave,
                                            signature,
                                            Date.from(Instant.now()).getTime(),
                                            statsData,
                                            List.of()
                                    ));

                            //the item is a copy, put the signed guide back in the display
                            dbe.setItem(guide);
                        }
                    }
                }
            }
        });
    }
}
