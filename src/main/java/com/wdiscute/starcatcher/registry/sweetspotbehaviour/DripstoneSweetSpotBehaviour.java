package com.wdiscute.starcatcher.registry.sweetspotbehaviour;

import com.wdiscute.starcatcher.registry.SCSounds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;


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
    public void render(GuiGraphicsExtractor guiGraphics, Matrix3x2fStack poseStack, float partialTick, FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if (ass.removed) return;

        poseStack.pushMatrix();

        if (falling)
            poseStack.translate(0, fallTicks + partialTick);

        ass.texture.render(guiGraphics, -48, -48);

        poseStack.popMatrix();
    }
}
