package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class ForgiveFirstMissModifier extends AbstractMinigameModifier
{
    public static final MapCodec<ForgiveFirstMissModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ForgiveFirstMissModifier::new));

    public ForgiveFirstMissModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        //one more miss to forgive
        instance.modifierData.put(getIdentifier(), getMissesLeft(instance) + 1);
    }

    private int getMissesLeft(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(getIdentifier(), 0);
    }

    @Override
    public boolean forgiveMiss(FishingMinigameScreen instance)
    {
        int misses = getMissesLeft(instance);
        if (misses <= 0) return false;
        instance.modifierData.put(getIdentifier(), misses - 1);

        //show vanished sweet spots again
        for (ActiveSweetSpot ass : instance.getActiveSweetSpots())
            if (ass.canHit) ass.alpha = 1;

        instance.addParticles(instance.getHandlePosPrecise(), 20, 0xfff38baa);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_MISS_FORGIVEN.get(), 0.5f, 1.4f);
        return true;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("forgive_first_miss");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ForgiveFirstMissModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
