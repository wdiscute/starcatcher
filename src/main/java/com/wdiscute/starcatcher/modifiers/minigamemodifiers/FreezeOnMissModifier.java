package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class FreezeOnMissModifier extends AbstractMinigameModifier
{
    public static final ScreenUtils.Image OVERLAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/freeze.png"), 96, 96);

    private final int length;
    private final int rampTime;

    public static final MapCodec<FreezeOnMissModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("length").forGetter(o -> o.length),
                    Codec.INT.optionalFieldOf("rampTime", -1).forGetter(o -> o.rampTime),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FreezeOnMissModifier::new));

    public FreezeOnMissModifier(int length, int rampTime, String translationOverride)
    {
        super(translationOverride);
        this.rampTime = rampTime;
        this.length = length;
    }

    @Override
    public String toString()
    {
        return "[FreezeOnMissModifier@" + Integer.toHexString(hashCode()) + "] (length: " + length + " / rampTime: " + rampTime + ")";
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        for (AbstractMinigameModifier modifier : instance.getModifiers())
        {
            if(modifier instanceof FreezeHandleModifier fpwam)
            {
                fpwam.tickCount = 0;
                fpwam.length = length;
                return;
            }
        }

        //default ramp time
        int ramp = rampTime;
        if (ramp < 1) ramp = 10;

        instance.addModifier(new FreezeHandleModifier(length, ramp));
    }

    @Override
    public void renderBackground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
        super.renderBackground(instance, guiGraphics, partialTick, width, height);

        int layers = (int) instance.modifierData.getOrDefault(Starcatcher.rl("multi_layer"), 0);

        float increase = layers * 0.22f + 1;

        int posX = (int) ((float) width / 2 - 48 * increase);
        int posY = (int) ((float) height / 2 - 48 * increase);

        ScreenUtils.Image image = new ScreenUtils.Image(OVERLAY.id(), (int) (OVERLAY.textureWidth() * increase), (int) (OVERLAY.textureHeight() * increase));

        image.render(guiGraphics, posX, posY);
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("freeze_on_miss");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }
}
