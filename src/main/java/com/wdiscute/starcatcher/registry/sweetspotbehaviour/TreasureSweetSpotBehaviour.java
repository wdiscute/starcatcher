package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;

public class TreasureSweetSpotBehaviour extends AbstractSweetSpotBehaviour
{

    @Override
    public void onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onHit(instance, ass);
        //spawn particles before repositioning
        instance.addParticles(ass.pos, 30, 0xff00ff00);
        //flip if ass is flip
        if (ass.isFlip) instance.currentRotation *= -1;
        //award treasure progress based on ass
        instance.treasureProgress += ass.reward;
        //reposition
        if (instance.treasureProgress < 100)
            ass.pos = instance.getRandomFreePosition(ass.thickness);
        //play sound
        if (SCConfig.ENABLE_HIT_SOUNDS.get())
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_TREASURE_HIT.get(), 0.4f, 1f);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onAdd(instance, ass);
        //if no treasure item is set, doesnt add it
        if (instance.treasureIS.isEmpty())
        {
            ass.removed = true;
            return;
        }
        if (!instance.treasureActive) instance.treasureActive = true;
        if (instance.treasureProgress >= 100) ass.removed = true;
    }

    @Override
    public void tick(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.tick(instance, ass);
        if (instance.treasureProgress >= 100) ass.removed = true;
    }
}
