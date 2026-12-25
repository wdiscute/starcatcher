package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.GlowingSweetSpotBehaviour;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.SculkSweetSpotBehaviour;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DeepDarkModifier extends AbstractMinigameModifier
{
    final int sculkDarkness;
    final int otherDarkness;

    public static final MapCodec<DeepDarkModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("sculk_darkness", 40).forGetter(o -> o.sculkDarkness),
                    Codec.INT.optionalFieldOf("other_darkness", 0).forGetter(o -> o.otherDarkness),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, DeepDarkModifier::new));

    public DeepDarkModifier(int sculkDarkness, int otherDarkness, String translationOverride)
    {
        super(translationOverride);
        this.sculkDarkness = sculkDarkness;
        this.otherDarkness = otherDarkness;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        //draws the darkness, shared by every deep dark modifier
        instance.addModifier(new DarknessOverlayModifier());
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if(ass.behaviour instanceof GlowingSweetSpotBehaviour) return false;

        int darkness = otherDarkness;

        if(ass.behaviour instanceof SculkSweetSpotBehaviour)
            darkness = sculkDarkness;

        Object data = instance.modifierData.computeIfAbsent(getIdentifier(), o -> 0);

        if (data instanceof Integer i)
            instance.modifierData.put(getIdentifier(), Mth.clamp(i + darkness, 0, 255));

        return super.onHit(instance, ass);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("deep_dark");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[DeepDarkModifier@" + Integer.toHexString(hashCode()) + "] (sculkDarkness: " + sculkDarkness + " / otherDarkness: " + otherDarkness + ")";
    }
}
