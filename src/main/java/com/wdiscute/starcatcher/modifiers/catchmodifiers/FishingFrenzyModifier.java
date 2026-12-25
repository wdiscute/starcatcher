package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AdjustBaseHandleSpeedModifier;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCStats;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FishingFrenzyModifier extends AbstractCatchModifier
{
    final int biteTicks;
    final float speedPerCatch;
    final float goldenChancePerCatch;

    public static final MapCodec<FishingFrenzyModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("bite_ticks").forGetter(o -> o.biteTicks),
                    Codec.FLOAT.fieldOf("speed_per_catch").forGetter(o -> o.speedPerCatch),
                    Codec.FLOAT.fieldOf("golden_chance_per_catch").forGetter(o -> o.goldenChancePerCatch),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FishingFrenzyModifier::new));

    public FishingFrenzyModifier(int biteTicks, float speedPerCatch, float goldenChancePerCatch, String translationOverride)
    {
        super(translationOverride);
        this.biteTicks = biteTicks;
        this.speedPerCatch = speedPerCatch;
        this.goldenChancePerCatch = goldenChancePerCatch;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.bite"),
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.speed.shift", Starcatcher.FORMAT.format(speedPerCatch * 100)),
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.golden.shift", Starcatcher.FORMAT.format(goldenChancePerCatch * 100)));
        else
            return List.of(
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.bite"),
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.speed"),
                    Component.translatable("tooltip.modifier.starcatcher.fishing_frenzy.golden"));
    }

    private static int getStreak(FishingBobEntity fbe)
    {
        return SCDataAttachments.get(fbe.player, SCDataAttachments.PERFECT_STREAK);
    }

    @Override
    public int adjustMinTicksToFish(FishingBobEntity fbe, int minTicksToFish)
    {
        if (getStreak(fbe) == 0) return minTicksToFish;
        return Math.min(minTicksToFish, biteTicks);
    }

    @Override
    public int adjustMaxTicksToFish(FishingBobEntity fbe, int maxTicksToFish)
    {
        if (getStreak(fbe) == 0) return maxTicksToFish;
        return Math.min(maxTicksToFish, biteTicks);
    }

    @Override
    public List<AbstractMinigameModifier> addToMinigame(FishingBobEntity fbe)
    {
        int streak = getStreak(fbe);
        if (streak == 0) return List.of();

        return List.of(new AdjustBaseHandleSpeedModifier(1 + streak * speedPerCatch, "hide"));
    }

    @Override
    public boolean shouldBeGolden(FishingBobEntity fbe, int time, boolean treasure, boolean perfect, int hits)
    {
        return fbe.level().getRandom().nextFloat() < getStreak(fbe) * goldenChancePerCatch;
    }

    @Override
    public void onFishCaught(FishingBobEntity fbe, ServerPlayer player, FishProperties fp, @Nullable ResourceLocation rl,
                             int time, float percentile, boolean perfectCatch, boolean golden, int hits)
    {
        super.onFishCaught(fbe, player, fp, rl, time, percentile, perfectCatch, golden, hits);

        //new best frenzy
        int streak = getStreak(fbe);
        int best = player.getStats().getValue(Stats.CUSTOM.get(SCStats.BEST_FISHING_FRENZY.get()));
        if (streak > best)
            player.awardStat(SCStats.BEST_FISHING_FRENZY.get(), streak - best);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("fishing_frenzy");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FishingFrenzyModifier@" + Integer.toHexString(hashCode()) + "] (biteTicks: " + biteTicks + " / speedPerCatch: " + speedPerCatch + " / goldenChancePerCatch: " + goldenChancePerCatch + ")";
    }
}
