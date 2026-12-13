package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;

public class CloudSweetSpotBehaviour extends NormalSweetSpotBehaviour
{

    @Override
    public void onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        float pos = ass.pos;
        super.onHit(instance, ass);
        ass.pos = pos;
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_CLOUD_HIT.get(), 0.8f, 0.6f);
    }

    @Override
    public void onMiss(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onMiss(instance, ass);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_CLOUD_MISS.get(), 0.4f, 1f);
    }
}
