package com.wdiscute.starcatcher.data.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.util.HashMap;
import java.util.Map;

public class FishingGuideAttachment
{
    public Map<ResourceLocation, FishCaughtCounter> fishesCaught;
    public boolean receivedGuide;
    public boolean fishedRod;
    public boolean cheated;

    public FishingGuideAttachment(Map<ResourceLocation, FishCaughtCounter> fishesCaught, boolean receivedGuide, boolean fishedRod, boolean cheated)
    {
        this.fishesCaught = new HashMap<>(fishesCaught); //guarantees the map is mutable
        this.receivedGuide = receivedGuide;
        this.fishedRod = fishedRod;
        this.cheated = cheated;
    }

    public static FishingGuideAttachment createDefault()
    {
        return new FishingGuideAttachment(
                new HashMap<>(),
                false, false, false);
    }

    public static final Codec<FishingGuideAttachment> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(ResourceLocation.CODEC, FishCaughtCounter.CODEC).fieldOf("fishes_caught").forGetter(data -> data.fishesCaught),
                    Codec.BOOL.optionalFieldOf("received_guide", false).forGetter(data -> data.receivedGuide),
                    Codec.BOOL.optionalFieldOf("fished_rod", false).forGetter(data -> data.fishedRod),
                    Codec.BOOL.optionalFieldOf("cheated", false).forGetter(data -> data.cheated)
            ).apply(instance, FishingGuideAttachment::new)
    );

    public static final StreamCodec<FishingGuideAttachment> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.RESOURCE_LOCATION, FishCaughtCounter.STREAM_CODEC), data -> data.fishesCaught,
            ByteBufCodecs.BOOL, data -> data.receivedGuide,
            ByteBufCodecs.BOOL, data -> data.fishedRod,
            ByteBufCodecs.BOOL, data -> data.cheated,
            FishingGuideAttachment::new
    );

    public static Map<ResourceLocation, FishCaughtCounter> getFishesCaught(Player player)
    {
        return get(player).fishesCaught;
    }

    public static void setFishesCaught(Player player, Map<ResourceLocation, FishCaughtCounter> fishesCaught)
    {
        FishingGuideAttachment fishingGuideAttachment = get(player);
        fishingGuideAttachment.fishesCaught = fishesCaught;
        sync(player);
        SCDataAttachments.set(player, SCDataAttachments.FISHING_GUIDE, fishingGuideAttachment);
    }

    public static boolean getFishedRod(Player player)
    {
        return get(player).fishedRod;
    }

    public static void setFishedRod(Player player, boolean fishedRod)
    {
        FishingGuideAttachment fishingGuideAttachment = get(player);
        fishingGuideAttachment.fishedRod = fishedRod;
        sync(player);
        SCDataAttachments.set(player, SCDataAttachments.FISHING_GUIDE, fishingGuideAttachment);
    }

    public static boolean getReceivedGuide(Player player)
    {
        return get(player).receivedGuide;
    }

    public static void setReceivedGuide(Player player, boolean receivedGuide)
    {
        FishingGuideAttachment fishingGuideAttachment = get(player);
        fishingGuideAttachment.receivedGuide = receivedGuide;
        sync(player);
        SCDataAttachments.set(player, SCDataAttachments.FISHING_GUIDE, fishingGuideAttachment);
    }

    public static boolean getCheated(Player player)
    {
        return get(player).cheated;
    }

    //used a command that gives catches or makes fishing easier
    public static void setCheated(Player player, boolean cheated)
    {
        get(player).cheated = cheated;
        sync(player);
    }

    public static FishingGuideAttachment get(Entity holder)
    {
        return holder.getData(SCDataAttachments.FISHING_GUIDE);
    }

    public static void sync(Player player)
    {
        player.syncData(SCDataAttachments.FISHING_GUIDE);
    }

}
