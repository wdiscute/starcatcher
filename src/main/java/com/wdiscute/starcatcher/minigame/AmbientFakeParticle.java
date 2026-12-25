package com.wdiscute.starcatcher.minigame;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class AmbientFakeParticle
{
    public ScreenUtils.Image texture;
    public int color = 0xffffffff;

    //part of the texture to draw
    public int textureX = 0;
    public int textureY = 0;
    public int size;

    //position relative to the center of the wheel
    public float x = Utils.r.nextFloat() * 220 - 160;
    public float y = Utils.r.nextFloat() * 110 - 100;
    public float speedX = 0;
    public float speedY = 0;
    public float gravity = 0;
    public float rotation = 0;
    public float rotationSpeed = 0;
    public float scale = 1;
    public float alpha = 0;
    public int lifetime = 1000;

    //values from the last tick
    public float xOld = x;
    public float yOld = y;
    public float rotationOld = 0;
    public float alphaOld = 0;

    public AmbientFakeParticle(ScreenUtils.Image texture)
    {
        this.texture = texture;
        this.size = texture.textureWidth();
    }

    public void render(GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(width / 2f + Mth.lerp(partialTick, xOld, x), height / 2f + Mth.lerp(partialTick, yOld, y), 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, rotationOld, rotation)));
        poseStack.scale(scale, scale, 1);
        poseStack.translate(-size / 2f, -size / 2f, 0);

        ScreenUtils.setColor(color);
        ScreenUtils.setAlphaF(Mth.lerp(partialTick, alphaOld, alpha));
        texture.render(guiGraphics, 0, 0, textureX, textureY, size, size);

        poseStack.popPose();
    }

    public boolean tick()
    {
        xOld = x;
        yOld = y;
        rotationOld = rotation;
        alphaOld = alpha;

        speedY += gravity;
        x += speedX;
        y += speedY;
        rotation += rotationSpeed;
        lifetime--;

        //fade in around the tank and wheel, fade out outside or at the end of its lifetime
        if (lifetime > 0 && x > -165 && x < 65 && y > -105 && y < 65)
            alpha = Math.min(1, alpha + 0.05f);
        else
            alpha -= 0.05f;

        return alpha <= 0;
    }
}
