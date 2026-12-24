package com.wdiscute.starcatcher.minigame;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class CherryLeafFakeParticle
{
    public ScreenUtils.Image texture;

    //position relative to the center of the wheel
    public float x;
    public float y;
    public float speedX;
    public float speedY;
    public float rotation;
    public float rotationSpeed;
    public float scale;
    public float alpha = 0;

    public CherryLeafFakeParticle()
    {
        texture = new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/particle/cherry_" + Utils.r.nextInt(12) + ".png"), 3, 3);

        x = Utils.r.nextFloat() * 220 - 160;
        y = Utils.r.nextFloat() * 110 - 100;
        speedX = -0.2f - Utils.r.nextFloat() * 0.4f;
        speedY = 0.5f + Utils.r.nextFloat() * 0.5f;
        rotation = Utils.r.nextFloat() * 360;
        rotationSpeed = Utils.r.nextFloat() * 10 - 5;
        scale = 1 + Utils.r.nextFloat();
    }

    public void render(GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(width / 2f + x + speedX * partialTick, height / 2f + y + speedY * partialTick, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(rotation + rotationSpeed * partialTick));
        poseStack.scale(scale, scale, 1);
        poseStack.translate(-1.5f, -1.5f, 0);

        ScreenUtils.setAlphaF(alpha);
        texture.render(guiGraphics);

        poseStack.popPose();
    }

    public boolean tick()
    {
        x += speedX;
        y += speedY;
        rotation += rotationSpeed;

        //fade in around the tank and wheel, fade out outside
        if (x > -165 && x < 65 && y > -105 && y < 65)
            alpha = Math.min(1, alpha + 0.05f);
        else
            alpha -= 0.05f;

        return alpha <= 0;
    }
}
