package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import net.minecraft.util.Mth;

public abstract class AbstractTimedModifier extends AbstractInstancedMinigameModifier
{
    public int length;
    public int tickCount;
    public float alpha;
    public float alphaOld;

    public AbstractTimedModifier(int length)
    {
        this.length = length;
    }

    public int getLength()
    {
        return length;
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        tickCount++;
        if (length > 0 && tickCount >= length)
        {
            removed = true;
        }
        super.tick(instance);
    }

    //fades in at the start and fades out at the end of the duration
    public void tickAlpha(int fadeTime)
    {
        alphaOld = alpha;

        if (tickCount >= length - fadeTime)
            alpha -= 1f / fadeTime;
        else
            alpha += 1f / fadeTime;

        alpha = Math.clamp(alpha, 0, 1);
    }

    public float getAlpha(float partialTick)
    {
        return Mth.lerp(partialTick, alphaOld, alpha);
    }
}
