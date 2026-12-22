package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.resources.ResourceLocation;


public class SkipMinigameModifier extends AbstractCatchModifier
{
    public static final MapCodec<SkipMinigameModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, SkipMinigameModifier::new));

    public SkipMinigameModifier(String translationOverride)
    {
        super(translationOverride);
    }

    //10% chance of treasure when skipping
    @Override
    public boolean forceAwardTreasure(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        return forceSkipMinigame(fbe) && fbe.level().getRandom().nextFloat() < 0.1f;
    }

    @Override
    public boolean forceSkipMinigame(FishingBobEntity fbe)
    {
        return true;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("skip_minigame");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[SkipMinigameModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
