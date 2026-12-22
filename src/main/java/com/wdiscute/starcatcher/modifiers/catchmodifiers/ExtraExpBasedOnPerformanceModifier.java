package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class ExtraExpBasedOnPerformanceModifier extends AbstractCatchModifier
{
    public static final MapCodec<ExtraExpBasedOnPerformanceModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ExtraExpBasedOnPerformanceModifier::new));

    public ExtraExpBasedOnPerformanceModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public void onFishCaught(FishingBobEntity fbe, ServerPlayer player, FishProperties fp, @Nullable ResourceLocation rl,
                             int time, float percentile, boolean perfectCatch, boolean golden, int hits)
    {
        int hitsNonCheated = Math.min(hits, 20);
        player.giveExperiencePoints(fp.rarity().getXp() * (hitsNonCheated / 3) + 1);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("extra_exp_based_on_performance");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ExtraExpBasedOnPerformanceModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}

