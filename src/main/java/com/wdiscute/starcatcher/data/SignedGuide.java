package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.SCStats;
import com.wdiscute.utils.Utils;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.time.Instant;
import java.util.*;

public record SignedGuide(UUID owner, Map<ResourceLocation, FishCaughtCounter> fishesCaught, String signature,
                          long date, StatsData stats, List<Utils.Duo<UUID, String>> visitors)
{
    public static final Codec<SignedGuide> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("uuid").forGetter(SignedGuide::owner),
                    Codec.unboundedMap(ResourceLocation.CODEC, FishCaughtCounter.CODEC)
                            .fieldOf("fishes_caught").forGetter(SignedGuide::fishesCaught),
                    Codec.STRING.fieldOf("signature").forGetter(SignedGuide::signature),
                    Codec.LONG.fieldOf("date_signed").forGetter(SignedGuide::date),
                    StatsData.CODEC.fieldOf("stats").forGetter(SignedGuide::stats),
                    Utils.Duo.codec(UUIDUtil.CODEC, Codec.STRING).listOf().optionalFieldOf("visitors", List.of()).forGetter(SignedGuide::visitors)
            ).apply(instance, SignedGuide::new)
    );

    public static void signGuide(String signature, Player player)
    {
        ItemStack book = getUnsignedGuideInHand(player);
        if (book.isEmpty()) return;

        if (player instanceof ServerPlayer sp)
            sign(book, sp, signature, List.of());
    }

    //main hand first, empty if there is none
    public static ItemStack getUnsignedGuideInHand(Player player)
    {
        for (InteractionHand hand : InteractionHand.values())
        {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(SCItems.GUIDE) && !SCDataComponents.has(stack, SCDataComponents.SIGNED_GUIDE)) return stack;
        }

        return ItemStack.EMPTY;
    }

    //stores the player's current catches and stats in the guide
    public static void sign(ItemStack guide, ServerPlayer sp, String signature, List<Utils.Duo<UUID, String>> visitors)
    {
        Map<ResourceLocation, FishCaughtCounter> mapToSave = new HashMap<>();
        FishingGuideAttachment.getFishesCaught(sp).forEach((rl, fcc) -> mapToSave.put(rl, fcc.removeNotification()));

        StatsData statsData = new StatsData(
                sp.getStats().getValue(Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get())),
                sp.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_TREASURES.get())),
                sp.getStats().getValue(Stats.CUSTOM.get(SCStats.MORA_JAI_BOXES_SOLVED.get())),
                sp.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH_MISSED.get())),
                sp.getStats().getValue(Stats.CUSTOM.get(SCStats.BEST_FISHING_FRENZY.get()))
        );

        SCDataComponents.set(guide, SCDataComponents.SIGNED_GUIDE,
                new SignedGuide(
                        sp.getUUID(),
                        mapToSave,
                        signature,
                        Date.from(Instant.now()).getTime(),
                        statsData,
                        visitors
                ));
    }

    //updates an already signed guide when a player opens it
    public static void onOpened(ItemStack guide, ServerPlayer sp)
    {
        SignedGuide signedGuide = SCDataComponents.get(guide, SCDataComponents.SIGNED_GUIDE);

        //if owner opening guide
        if (signedGuide.owner().equals(sp.getUUID()))
            sign(guide, sp, signedGuide.signature(), signedGuide.visitors());
        //visitor opening guide
        else
        {
            HashSet<Utils.Duo<UUID, String>> visitors = new HashSet<>(signedGuide.visitors());
            visitors.add(new Utils.Duo<>(sp.getUUID(), sp.getScoreboardName()));
            SCDataComponents.set(guide, SCDataComponents.SIGNED_GUIDE, signedGuide.withVisitors(List.copyOf(visitors)));
        }
    }

    public SignedGuide withVisitors(List<Utils.Duo<UUID, String>> visitors)
    {
        return new SignedGuide(owner, fishesCaught, signature, date, stats, visitors);
    }
}
