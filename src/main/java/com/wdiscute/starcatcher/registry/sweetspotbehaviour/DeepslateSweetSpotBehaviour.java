package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCAttributes;
import net.minecraft.client.Minecraft;

public class DeepslateSweetSpotBehaviour extends NormalSweetSpotBehaviour
{
    @Override
    public void onAdd(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onAdd(instance, ass);
        ass.shouldSudokuOnVanish = true;
        //default rate
        if (ass.baseSS.vanishingRate() == 0)
            ass.vanishingRate = (float) (0.018f * Minecraft.getInstance().player.getAttributeValue(SCAttributes.VANISHING_RATE_MULTIPLIER) * SCConfig.VANISHING_RATE_MULTIPLIER.get());
    }

    @Override
    public void tick(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.tick(instance, ass);

        //doesn't vanish before the first input
        if (!instance.started)
            ass.alpha = 1;

        if(ass.shouldSudokuOnVanish && ass.alpha <= 0)
            instance.addParticles(ass.pos, 10, ass.particleColor);
    }
}
