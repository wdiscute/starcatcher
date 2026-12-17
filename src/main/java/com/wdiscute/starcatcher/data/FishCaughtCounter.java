package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.data.network.CBFishCaughtNotifsPayload;
import com.wdiscute.starcatcher.fish.CatchInfo;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCStats;
import net.minecraft.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;

public record FishCaughtCounter(
        int count,
        int fastestTicks,
        float averageTicks,
        float percentile,
        long firstCatch,
        int goldenCatches,
        int perfectCatches,
        boolean hasGuideNotification
)
{
    public static FishCaughtCounter get(Player player, ResourceLocation loc)
    {
        return FishingGuideAttachment.getFishesCaught(player).get(loc);
    }

    public static boolean canCatchGolden(FishProperties fp, Player player)
    {
        //can't catch golden if it's always entity
        if(fp.catchInfo().alwaysSpawnEntity()) return false;

        //can't catch golden if it has no guide entry
        if(!fp.hasGuideEntry()) return false;

        //golden fish can be caught again if disabled in config
        if (!SCConfig.SINGLE_GOLDEN_CATCH.get()) return true;

        //fish of the day can always be caught golden again
        if (FishOfTheDay.is(player.level(), fp)) return true;

        //returns false if player has already caught the golden fish of that fp
        Map<ResourceLocation, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);
        ResourceLocation loc = player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKeyOrNull(fp);
        if (!fishesCaught.containsKey(loc)) return true;
        return fishesCaught.get(loc).goldenCatches == 0;
    }

    //rarity points per catch, perfect catches count twice, each golden adds 10x
    public int getAnglerScore(Rarity rarity)
    {
        return rarity.getAnglerScore() * (count + perfectCatches + goldenCatches * 10);
    }

    //sum of every guide fish the player caught
    public static int getAnglerScore(Player player)
    {
        int score = 0;

        for (Map.Entry<ResourceLocation, FishCaughtCounter> entry : FishingGuideAttachment.getFishesCaught(player).entrySet())
        {
            FishProperties fp = FishApi.getFP(player.level(), entry.getKey());
            if (fp == null) continue;
            if (!fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH)) continue;
            if (!fp.hasGuideEntry()) continue;

            score += entry.getValue().getAnglerScore(fp.rarity());
        }

        return score;
    }

    public FishCaughtCounter removeNotification()
    {
        return new FishCaughtCounter(this.count, this.fastestTicks, this.averageTicks, this.percentile, this.firstCatch, this.goldenCatches, this.perfectCatches, false);
    }

    @Nonnull
    public static FishCaughtCounter create(int ticks, float percentile, boolean perfectCatch, boolean golden, boolean hasGuideNotification)
    {
        int perfectCatches = 0;
        if (perfectCatch)
            perfectCatches = 1;

        int goldenCatches = 0;
        if (golden)
            goldenCatches = 1;

        return new FishCaughtCounter(1, ticks, (float) ticks, percentile, Util.getEpochMillis() / 1000, goldenCatches, perfectCatches, hasGuideNotification);
    }

    public FishCaughtCounter getUpdated(int ticks, float percentile, boolean perfectCatch, boolean goldenCatch, boolean hasGuideNotification)
    {
        int fastestToSave = Math.min(this.fastestTicks, ticks);
        float averageToSave = (this.averageTicks * this.count + ticks) / (this.count + 1);
        int countToSave = this.count;
        int perfectToSave = this.perfectCatches;
        if (perfectCatch)
            perfectToSave++;

        int goldenToSave = this.goldenCatches;
        if (goldenCatch)
            goldenToSave++;

        //if cheated in, fixes trackers
        if (this.fastestTicks == 0) fastestToSave = ticks;
        if (this.averageTicks == 0) averageToSave = ticks;
        if (this.count == 999999) countToSave = 0;

        float percentileToSave = Math.min(percentile, this.percentile);

        return new FishCaughtCounter(
                countToSave + 1,
                fastestToSave,
                averageToSave,
                percentileToSave,
                this.firstCatch,
                goldenToSave,
                perfectToSave,
                hasGuideNotification);
    }

    public static void awardFishCaughtCounter(FishProperties fpCaught, @Nullable ResourceLocation rl, Player player,
                                              int ticks, float percentile,
                                              boolean perfectCatch, boolean golden, boolean displayToast)
    {
        //award stat
        boolean isFish = fpCaught.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH);
        if(isFish)
        {
            player.awardStat(Stats.FISH_CAUGHT);
            player.awardStat(SCStats.STARCAUGHT_FISH.get());

            switch (fpCaught.rarity())
            {
                case TRASH -> player.awardStat(SCStats.TRASH_CAUGHT.get());
                case COMMON -> player.awardStat(SCStats.COMMON_CAUGHT.get());
                case UNCOMMON -> player.awardStat(SCStats.UNCOMMON_CAUGHT.get());
                case RARE -> player.awardStat(SCStats.RARE_CAUGHT.get());
                case EPIC -> player.awardStat(SCStats.EPIC_CAUGHT.get());
                case LEGENDARY -> player.awardStat(SCStats.LEGENDARY_CAUGHT.get());
            }

            if(golden)
                player.awardStat(SCStats.GOLDEN_CATCHES.get());

            if(perfectCatch)
                player.awardStat(SCStats.PERFECT_CATCHES.get());

            //update stats on client
            if(player instanceof ServerPlayer sp)
                sp.getStats().sendStats(sp);
        }

        Map<ResourceLocation, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        //if rl param is null, get it from fp from registry
        ResourceLocation loc = rl == null ? player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKeyOrNull(fpCaught) : rl;
        //if fp/rl is valid
        if (loc != null)
        {
            FishCaughtCounter fishCaughtCounter = fishesCaught.get(loc);
            //count of 0 means it was only unlocked by a teammate, so this is the first real catch
            boolean newFish = fishCaughtCounter == null || fishCaughtCounter.count() == 0;

            //lower percentile than the best one saved
            boolean newRecord = !newFish && percentile < fishCaughtCounter.percentile();

            if (newFish)
                fishCaughtCounter = FishCaughtCounter.create(ticks, percentile, perfectCatch, golden, isFish && fpCaught.hasGuideEntry());
            else
                fishCaughtCounter = fishCaughtCounter.getUpdated(ticks, percentile, perfectCatch, golden, isFish && fpCaught.hasGuideEntry());

            fishesCaught.put(loc, fishCaughtCounter);

            //send packet to client to display message above exp bar and fish caught toast, unless it alwaysSpawnEntity() (where sw and caught doesn't make sense)
            if (!fpCaught.catchInfo().alwaysSpawnEntity() && fpCaught.hasGuideEntry())
                PacketDistributor.sendToPlayer(((ServerPlayer) player), new CBFishCaughtNotifsPayload(fpCaught, displayToast && newFish, percentile, golden, perfectCatch, newRecord));

            FishingGuideAttachment.setFishesCaught(player, fishesCaught);

            //angler score for the leaderboard
            if (player instanceof ServerPlayer sp)
                LeaderboardSavedData.update(sp);
        }
    }

    //unlocks an entry without counting it as caught (used for sharing catches with a team)
    public static void unlockFishCaughtCounter(FishProperties fp, ResourceLocation loc, Player player)
    {
        Map<ResourceLocation, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        //already unlocked
        if (fishesCaught.containsKey(loc)) return;

        boolean isFish = fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH);

        //count of 0 marks it as unlocked but not caught, the first real catch replaces it
        fishesCaught.put(loc, new FishCaughtCounter(0, 0, 0, 100, Util.getEpochMillis() / 1000, 0, 0, isFish && fp.hasGuideEntry()));
        FishingGuideAttachment.setFishesCaught(player, fishesCaught);
    }

    public static final Codec<FishCaughtCounter> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("count", 0).forGetter(FishCaughtCounter::count),
                    Codec.INT.optionalFieldOf("fastest_ticks", 0).forGetter(FishCaughtCounter::fastestTicks),
                    Codec.FLOAT.optionalFieldOf("average_ticks", 0.0f).forGetter(FishCaughtCounter::averageTicks),
                    Codec.FLOAT.optionalFieldOf("best_percentile", 0f).forGetter(FishCaughtCounter::percentile),
                    Codec.LONG.optionalFieldOf("first_catch", 0L).forGetter(FishCaughtCounter::firstCatch),
                    Codec.INT.optionalFieldOf("golden_catches", 0).forGetter(FishCaughtCounter::goldenCatches),
                    Codec.INT.optionalFieldOf("perfect_catches", 0).forGetter(FishCaughtCounter::perfectCatches),
                    //old saves only stored if it was ever golden or perfect caught, read only
                    Codec.BOOL.optionalFieldOf("caught_golden", false).forGetter(o -> false),
                    Codec.BOOL.optionalFieldOf("perfect_catch", false).forGetter(o -> false),
                    Codec.BOOL.optionalFieldOf("has_guide_notification", false).forGetter(FishCaughtCounter::hasGuideNotification)

            ).apply(instance, FishCaughtCounter::fromCodec)
    );

    private static FishCaughtCounter fromCodec(int count, int fastestTicks, float averageTicks, float percentile, long firstCatch,
                                               int goldenCatches, int perfectCatches, boolean oldCaughtGolden, boolean oldPerfectCatch, boolean hasGuideNotification)
    {
        //old golden catch counts as 1
        if (goldenCatches == 0 && oldCaughtGolden)
            goldenCatches = 1;

        //old perfect catch counts as 1
        if (perfectCatches == 0 && oldPerfectCatch)
            perfectCatches = 1;

        return new FishCaughtCounter(count, fastestTicks, averageTicks, percentile, firstCatch, goldenCatches, perfectCatches, hasGuideNotification);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, FishCaughtCounter> STREAM_CODEC = ExtraComposites.composite(
            ByteBufCodecs.VAR_INT, FishCaughtCounter::count,
            ByteBufCodecs.VAR_INT, FishCaughtCounter::fastestTicks,
            ByteBufCodecs.FLOAT, FishCaughtCounter::averageTicks,
            ByteBufCodecs.FLOAT, FishCaughtCounter::percentile,
            ByteBufCodecs.VAR_LONG, FishCaughtCounter::firstCatch,
            ByteBufCodecs.VAR_INT, FishCaughtCounter::goldenCatches,
            ByteBufCodecs.VAR_INT, FishCaughtCounter::perfectCatches,
            ByteBufCodecs.BOOL, FishCaughtCounter::hasGuideNotification,

            FishCaughtCounter::new
    );
}
