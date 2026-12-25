package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;


public class DripstoneSweetSpotBehaviour extends NormalSweetSpotBehaviour
{
    //falls towards the center after a miss
    public boolean falling = false;
    public int fallTicks = 0;

    @Override
    public void tick(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.tick(instance, ass);

        if (falling)
        {
            if (fallTicks == 10)
                Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_DRIPSTONE_FALL.get(), 0.4f, 1.6f);

            if (fallTicks > 20)
                ass.removed = true;
            else
                fallTicks++;
        }
    }

    @Override
    public void onMiss(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        super.onMiss(instance, ass);

        ass.canHit = false;

        falling = true;

        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_DRIPSTONE_MISS.get(), 1f, 1f);
    }

    @Override
    public void render(GuiGraphics guiGraphics, PoseStack poseStack, float partialTick, FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if (ass.removed) return;

        poseStack.pushPose();

        if (falling)
            poseStack.translate(0, fallTicks + partialTick, 0);

        ass.texture.render(guiGraphics, -48, -48);

        poseStack.popPose();
    }
}
