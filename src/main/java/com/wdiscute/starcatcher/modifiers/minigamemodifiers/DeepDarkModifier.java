package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.GlowingSweetSpotBehaviour;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.SculkSweetSpotBehaviour;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.awt.*;

public class DeepDarkModifier extends AbstractMinigameModifier
{
    public static final ScreenUtils.Image SCULK_VINES = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/sculk_vines.png"), 256, 96);

    final int sculkDarkness;
    final int otherDarkness;

    //0 is no darkness, 1 is fully dark
    public float shownDarkness = 0;
    public float shownDarknessOld = 0;

    public static final MapCodec<DeepDarkModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("sculk_darkness", 40).forGetter(o -> o.sculkDarkness),
                    Codec.INT.optionalFieldOf("other_darkness", 0).forGetter(o -> o.otherDarkness),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, DeepDarkModifier::new));

    public DeepDarkModifier(int sculkDarkness, int otherDarkness, String translationOverride)
    {
        super(translationOverride);
        this.sculkDarkness = sculkDarkness;
        this.otherDarkness = otherDarkness;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        shownDarkness = 0;
        shownDarknessOld = 0;
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        shownDarknessOld = shownDarkness;

        Object data = instance.modifierData.computeIfAbsent(getIdentifier(), o -> 0);

        //ease towards the current darkness
        if (data instanceof Integer i)
            shownDarkness += (Math.clamp(i / 255f, 0, 1) - shownDarkness) * 0.1f;
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if(ass.behaviour instanceof GlowingSweetSpotBehaviour) return false;

        int darkness = otherDarkness;

        if(ass.behaviour instanceof SculkSweetSpotBehaviour)
        {
            darkness = sculkDarkness;
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_DARKNESS.get(), 1f, 1f);
        }

        Object data = instance.modifierData.computeIfAbsent(getIdentifier(), o -> 0);

        if (data instanceof Integer i)
            instance.modifierData.put(getIdentifier(), i + darkness);

        return super.onHit(instance, ass);
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        Object data = instance.modifierData.computeIfAbsent(getIdentifier(), o -> 0);

        if (data instanceof Integer i)
            instance.modifierData.put(getIdentifier(), Math.clamp(i - 10, 0, 255));
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);

        Object data = instance.modifierData.computeIfAbsent(getIdentifier(), o -> 0);

        if (data instanceof Integer i)
        {
            Color c = new Color(0x00000000, true);

            int newAlpha = Math.clamp(c.getAlpha() + i, 0, 255);

            Color newColor = new Color(
                    c.getRed(),
                    c.getGreen(),
                    c.getBlue(),
                    newAlpha
            );

            ScreenUtils.fill(guiGraphics, 0, 0, instance.width, instance.height, newColor.getRGB());
        }
    }

    @Override
    public void renderScreenOverlay(FishingMinigameScreen instance, GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        super.renderScreenOverlay(instance, guiGraphics, partialTick, width, height);

        float darkness = Mth.lerp(partialTick, shownDarknessOld, shownDarkness);

        //back layer
        renderLayer(guiGraphics, width, height, darkness, 0, 0.5f, 0.65f);
        //middle layer
        renderLayer(guiGraphics, width, height, darkness, 32, 0.6f, 0.8f);
        //front layer
        renderLayer(guiGraphics, width, height, darkness, 64, 0.7f, 1);
    }

    private void renderLayer(GuiGraphics guiGraphics, int width, int height, float darkness, int textureY, float startDarkness, float layerBrightness)
    {
        if (darkness <= startDarkness) return;
        float hidden = 1 - (darkness - startDarkness) / (1 - startDarkness);

        //vines get half as dark as the screen
        float brightness = layerBrightness * (1 - darkness * 0.5f);

        //grows faster at the start
        float yOffset = -32 * hidden * hidden;

        //top
        renderVines(guiGraphics, 0, 0, 0, width, textureY, yOffset, brightness);
        //right
        renderVines(guiGraphics, width, 0, 90, height, textureY, yOffset, brightness);
        //bottom
        renderVines(guiGraphics, width, height, 180, width, textureY, yOffset, brightness);
        //left
        renderVines(guiGraphics, 0, height, 270, height, textureY, yOffset, brightness);
    }

    private void renderVines(GuiGraphics guiGraphics, int x, int y, int degrees, int length, int textureY, float yOffset, float brightness)
    {
        float scale = (float) SCConfig.MINIGAME_RENDER_SCALE.getAsDouble();

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(x, y, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(degrees));
        poseStack.scale(scale, scale, 1);
        poseStack.translate(0, yOffset, 0);

        for (int i = 0; i < length / scale; i += 256)
        {
            ScreenUtils.setColorF(1, brightness, brightness, brightness);
            SCULK_VINES.render(guiGraphics, i, 0, 0, textureY, 256, 32);
        }

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("deep_dark");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[DeepDarkModifier@" + Integer.toHexString(hashCode()) + "] (sculkDarkness: " + sculkDarkness + " / otherDarkness: " + otherDarkness + ")";
    }
}
