package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;

public class LeafSweetSpotBehaviour extends NormalSweetSpotBehaviour
{
    @Override
    public void onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onHit(instance, ass);
        ass.removed = true;
        if (instance.shouldPlayHitSound())
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_LEAF_HIT.get(), 1f, 1.6f);
    }
}
