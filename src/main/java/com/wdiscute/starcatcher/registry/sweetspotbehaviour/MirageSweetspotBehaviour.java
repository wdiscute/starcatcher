package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import net.minecraft.util.Mth;

public class MirageSweetspotBehaviour extends AbstractSweetSpotBehaviour
{

    @Override
    public void onAdd(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onAdd(instance, ass);
        ass.canHit = false;
        ass.alpha = 0;
    }

    @Override
    public void tick(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.tick(instance, ass);

        float distance = Math.abs(instance.handlePos - ass.pos);
        distance = Math.min(distance, 360f - distance);

        //fades as the handle gets closer, invisible at 20 degrees
        if (distance <= 60)
            ass.alpha = Mth.clamp((distance - 20) / 30, 0f, 1f);
        //fade out if spot has been active for too long
        else if (ass.ticksActive > ass.seed % 40 + 80)
        {
            ass.alpha -= 0.16f;
            if (ass.alpha < 0) ass.removed = true;
        }
        //fade in
        else
            ass.alpha = Math.min(ass.alpha + 0.16f, 1f);
    }

    @Override
    public void onMiss(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {

    }
}
