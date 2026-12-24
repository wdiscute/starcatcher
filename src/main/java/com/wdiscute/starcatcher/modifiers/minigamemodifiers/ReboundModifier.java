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

public class ReboundModifier extends AbstractMinigameModifier
{
    public static final MapCodec<ReboundModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ReboundModifier::new));

    private boolean missed = false;

    public ReboundModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        missed = false;
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        missed = true;
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        //give back the penalty of the last miss
        if (missed && instance.penalty > 0)
        {
            instance.progress += instance.penalty;
            instance.addParticles(ass.pos, 20, 0xff7ebf6e);
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_BOUNCE_BACK.get(), 0.6f, 1.3f);
        }

        missed = false;
        return super.onHit(instance, ass);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("rebound");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ReboundModifier@" + Integer.toHexString(hashCode()) + "] (missed: " + missed + ")";
    }
}
