package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class FasterLureOnPerfectStreakModifier extends AbstractCatchModifier
{
    final float decreasePerCatch;
    final float maxDecrease;

    public static final MapCodec<FasterLureOnPerfectStreakModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("decrease_per_catch").forGetter(o -> o.decreasePerCatch),
                    Codec.FLOAT.fieldOf("max_decrease").forGetter(o -> o.maxDecrease),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FasterLureOnPerfectStreakModifier::new));

    public FasterLureOnPerfectStreakModifier(float decreasePerCatch, float maxDecrease, String translationOverride)
    {
        super(translationOverride);
        this.decreasePerCatch = decreasePerCatch;
        this.maxDecrease = maxDecrease;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.faster_lure_on_perfect_streak.shift",
                    Starcatcher.FORMAT.format(decreasePerCatch * 100), Starcatcher.FORMAT.format(maxDecrease * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.faster_lure_on_perfect_streak"));
    }

    private float getMultiplier(FishingBobEntity fbe)
    {
        int streak = SCDataAttachments.get(fbe.player, SCDataAttachments.PERFECT_STREAK);
        return 1 - Math.min(streak * decreasePerCatch, maxDecrease);
    }

    @Override
    public int adjustMinTicksToFish(FishingBobEntity fbe, int minTicksToFish)
    {
        return (int) (minTicksToFish * getMultiplier(fbe));
    }

    @Override
    public int adjustMaxTicksToFish(FishingBobEntity fbe, int maxTicksToFish)
    {
        return (int) (maxTicksToFish * getMultiplier(fbe));
    }

    @Override
    public float adjustChanceToFishEachTick(FishingBobEntity fbe, float chanceToFishEachTick)
    {
        return chanceToFishEachTick / getMultiplier(fbe);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("faster_lure_on_perfect_streak");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FasterLureOnPerfectStreakModifier@" + Integer.toHexString(hashCode()) + "] (decreasePerCatch: " + decreasePerCatch + " / maxDecrease: " + maxDecrease + ")";
    }
}
