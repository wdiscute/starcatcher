package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AdjustDecayRateModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AdjustPenaltyModifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class FamiliarFishModifier extends AbstractCatchModifier
{
    final float decreasePerCatch;
    final float maxDecrease;

    public static final MapCodec<FamiliarFishModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("decrease_per_catch").forGetter(o -> o.decreasePerCatch),
                    Codec.FLOAT.fieldOf("max_decrease").forGetter(o -> o.maxDecrease),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FamiliarFishModifier::new));

    public FamiliarFishModifier(float decreasePerCatch, float maxDecrease, String translationOverride)
    {
        super(translationOverride);
        this.decreasePerCatch = decreasePerCatch;
        this.maxDecrease = maxDecrease;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.familiar_fish.shift",
                    Starcatcher.FORMAT.format(decreasePerCatch * 100),
                    Starcatcher.FORMAT.format(maxDecrease * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.familiar_fish"));
    }

    @Override
    public List<AbstractMinigameModifier> addToMinigame(FishingBobEntity fbe)
    {
        FishCaughtCounter fcc = FishApi.getCaughtCounter(fbe.player, fbe.fpToFish);
        if (fcc == null) return List.of();

        float multiplier = 1 - Math.min(fcc.count() * decreasePerCatch, maxDecrease);
        return List.of(
                new AdjustDecayRateModifier(multiplier, "hide"),
                new AdjustPenaltyModifier(multiplier, "hide")
        );
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("familiar_fish");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FamiliarFishModifier@" + Integer.toHexString(hashCode()) + "] (decreasePerCatch: " + decreasePerCatch + " / maxDecrease: " + maxDecrease + ")";
    }
}
