package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class LastStandModifier extends AbstractMinigameModifier
{
    final float threshold;
    final float multiplier;

    public static final MapCodec<LastStandModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("threshold").forGetter(o -> o.threshold),
                    Codec.FLOAT.fieldOf("multiplier").forGetter(o -> o.multiplier),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, LastStandModifier::new));

    public LastStandModifier(float threshold, float multiplier, String translationOverride)
    {
        super(translationOverride);
        this.threshold = threshold;
        this.multiplier = multiplier;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.last_stand.shift",
                    Starcatcher.FORMAT.format(threshold * 100),
                    Starcatcher.FORMAT.format(multiplier)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.last_stand"));
    }

    @Override
    public float modifyReward(FishingMinigameScreen instance, ActiveSweetSpot ass, float reward)
    {
        if (instance.progress >= instance.hp * threshold) return reward;

        instance.addParticles(ass.pos, 30, 0xffff3030);
        return reward * multiplier;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("last_stand");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[LastStandModifier@" + Integer.toHexString(hashCode()) + "] (threshold: " + threshold + " / multiplier: " + multiplier + ")";
    }
}
