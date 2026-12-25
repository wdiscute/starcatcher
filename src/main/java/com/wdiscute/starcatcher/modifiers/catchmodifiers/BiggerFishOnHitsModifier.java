package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class BiggerFishOnHitsModifier extends AbstractCatchModifier
{
    final int hitsPerRoll;
    final int maxRolls;

    public static final MapCodec<BiggerFishOnHitsModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("hits_per_roll").forGetter(o -> o.hitsPerRoll),
                    Codec.INT.fieldOf("max_rolls").forGetter(o -> o.maxRolls),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BiggerFishOnHitsModifier::new));

    private int rolls = 0;

    public BiggerFishOnHitsModifier(int hitsPerRoll, int maxRolls, String translationOverride)
    {
        super(translationOverride);
        this.hitsPerRoll = hitsPerRoll;
        this.maxRolls = maxRolls;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.bigger_fish_on_hits.shift",
                    hitsPerRoll,
                    maxRolls));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.bigger_fish_on_hits"));
    }

    @Override
    public void onSuccessfulMinigameCompletion(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        super.onSuccessfulMinigameCompletion(fbe, time, completedTreasure, perfectCatch, hits);
        rolls = Math.min(hits / hitsPerRoll, maxRolls);
    }

    @Override
    public float modifyPercentile(FishingBobEntity fbe, float percentile)
    {
        float p = percentile;

        //lower percentile is bigger
        for (int i = 0; i < rolls; i++)
            p = Math.min(fbe.level().getRandom().nextFloat() * 100, p);

        return p;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("bigger_fish_on_hits");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[BiggerFishOnHitsModifier@" + Integer.toHexString(hashCode()) + "] (hitsPerRoll: " + hitsPerRoll + " / maxRolls: " + maxRolls + " / rolls: " + rolls + ")";
    }
}
