package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.data.network.CBFishCaughtNotifsPayload;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.data.network.CBFishCaughtNotifsPayload;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCStats;
import com.wdiscute.starcatcher.registry.fishrestrictions.MoraJaiCountRestriction;
import com.wdiscute.utils.ExtraComposites;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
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
    public static FishCaughtCounter get(Player player, Identifier loc)
    {
        return FishingGuideAttachment.getFishesCaught(player).get(loc);
    }

    //silhouette and ??? until found, unlocked by a teammate counts as found
    public static boolean isHidden(@Nullable FishCaughtCounter fcc)
    {
        return fcc == null && SCConfig.HIDE_ENTRIES_UNTIL_FOUND.get();
    }

    public static boolean canCatchGolden(FishProperties fp, Player player)
    {
        //can't catch golden if it's always entity, has no guide entry or is excluded by tag
        if (!FishApi.countsForTrophies(player.level(), fp)) return false;

        //golden fish can be caught again if disabled in config
        if (!SCConfig.SINGLE_GOLDEN_CATCH.get()) return true;

        //fish of the day can always be caught golden again
        if (FishOfTheDay.is(player.level(), fp)) return true;

        //returns false if player has already caught the golden fish of that fp
        FishCaughtCounter fcc = FishApi.getCaughtCounter(player, fp);
        if (fcc == null) return true;
        return fcc.goldenCatches == 0;
    }

    //rarity points per catch, perfect catches count twice, each golden adds 10x
    public int getAnglerScore(Rarity rarity)
    {
        return rarity.getAnglerScore() * (count + perfectCatches + goldenCatches * 10);
    }

    //sum of every guide fish the player caught
    public static int getAnglerScore(Player player)
    {
        int score = MoraJaiCountRestriction.getBoxesSolved(player);

        for (Map.Entry<Identifier, FishCaughtCounter> entry : FishingGuideAttachment.getFishesCaught(player).entrySet())
        {
            FishProperties fp = FishApi.getFP(player.level(), entry.getKey());
            if (fp == null) continue;
            if (!FishApi.isFish(fp)) continue;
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

    public FishCaughtCounter getUpdated(int ticks, float percentile, boolean perfectCatch, boolean goldenCatch)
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

        //skipped minigames have no time
        if (ticks == 0)
        {
            fastestToSave = this.fastestTicks;
            averageToSave = this.averageTicks;
        }

        float percentileToSave = Math.min(percentile, this.percentile);

        return new FishCaughtCounter(
                countToSave + 1,
                fastestToSave,
                averageToSave,
                percentileToSave,
                this.firstCatch,
                goldenToSave,
                perfectToSave,
                this.hasGuideNotification);
    }

    public static void awardFishCaughtCounter(FishProperties fpCaught, @Nullable Identifier rl, ServerPlayer player,
                                              int ticks, float percentile,
                                              boolean perfectCatch, boolean golden, boolean displayToast)
    {
        awardCatchStats(fpCaught, player, perfectCatch, golden);

        //update stats on client
        player.getStats().sendStats(player);

        Map<Identifier, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        //if rl param is null, get it from fp from registry
        Identifier loc = rl == null ? FishApi.getKey(player.level(), fpCaught) : rl;
        //if fp/rl is valid
        if (loc != null)
        {
            FishCaughtCounter fishCaughtCounter = fishesCaught.get(loc);
            //count of 0 means it was only unlocked by a teammate, so this is the first real catch
            boolean newFish = fishCaughtCounter == null || fishCaughtCounter.count() == 0;

            //lower percentile than the best one saved
            boolean newRecord = !newFish && percentile < fishCaughtCounter.percentile();

            if (newFish)
                fishCaughtCounter = FishCaughtCounter.create(ticks, percentile, perfectCatch, golden, FishApi.isFish(fpCaught) && fpCaught.hasGuideEntry());
            else
                fishCaughtCounter = fishCaughtCounter.getUpdated(ticks, percentile, perfectCatch, golden);

            fishesCaught.put(loc, fishCaughtCounter);

            //send packet to client to display message above exp bar and fish caught toast, unless it alwaysSpawnEntity() (where sw and caught doesn't make sense)
            if (!fpCaught.catchInfo().alwaysSpawnEntity() && fpCaught.hasGuideEntry())
                PacketDistributor.sendToPlayer(player, new CBFishCaughtNotifsPayload(fpCaught, displayToast && newFish, percentile, golden, perfectCatch, newRecord));

            FishingGuideAttachment.setFishesCaught(player, fishesCaught);
        }
    }

    //awards a catch of every fish in the list with no notifications, synced once at the end
    public static void awardFishesCaughtCounter(List<FishProperties> fishes, ServerPlayer player,
                                                int ticks, float percentile, boolean perfectCatch, boolean golden)
    {
        Map<Identifier, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        for (FishProperties fp : fishes)
        {
            Identifier loc = FishApi.getKey(player.level(), fp);
            if (loc == null) continue;

            awardCatchStats(fp, player, perfectCatch, golden);

            FishCaughtCounter fcc = fishesCaught.get(loc);
            if (fcc == null || fcc.count() == 0)
                fcc = FishCaughtCounter.create(ticks, percentile, perfectCatch, golden, FishApi.isFish(fp) && fp.hasGuideEntry());
            else
                fcc = fcc.getUpdated(ticks, percentile, perfectCatch, golden);

            fishesCaught.put(loc, fcc);
        }

        player.getStats().sendStats(player);
        FishingGuideAttachment.setFishesCaught(player, fishesCaught);
    }

    //only fish count for the stats
    private static void awardCatchStats(FishProperties fp, ServerPlayer player, boolean perfectCatch, boolean golden)
    {
        if (!FishApi.isFish(fp)) return;

        player.awardStat(Stats.FISH_CAUGHT);
        player.awardStat(SCStats.STARCAUGHT_FISH.get());

        switch (fp.rarity())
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
    }

    //unlocks an entry without counting it as caught (used for sharing catches with a team)
    public static void unlockFishCaughtCounter(FishProperties fp, Identifier loc, Player player)
    {
        Map<Identifier, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        //already unlocked
        if (fishesCaught.containsKey(loc)) return;

        boolean isFish = FishApi.isFish(fp);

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
