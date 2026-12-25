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

public class BurnOnMissModifier extends AbstractMinigameModifier
{
    int length;
    int rampTime;
    int extraSpeed;

    public static final ScreenUtils.Image OVERLAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/burn.png"), 96, 96);

    public static final MapCodec<BurnOnMissModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("length").forGetter(o -> o.length),
                    Codec.INT.fieldOf("ramp_time").forGetter(o -> o.rampTime),
                    Codec.INT.fieldOf("extra_speed").forGetter(o -> o.extraSpeed),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BurnOnMissModifier::new));

    public BurnOnMissModifier(int length, int rampTime, int extraSpeed, String translationOverride)
    {
        super(translationOverride);
        this.length = length;
        this.rampTime = rampTime;
        this.extraSpeed = extraSpeed;
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);

        //only after a miss
        if (instance.modifierData.remove(getIdentifier().withSuffix("_missed")) == null) return;

        BurningSpotModifier fire = (BurningSpotModifier) instance.modifierData.get(getIdentifier());

        //set a sweet-spot on fire, only one at a time
        if (fire == null || fire.isOut())
            instance.modifierData.put(getIdentifier(), BurningSpotModifier.light(instance, null, 1));
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        instance.addModifier(new BurnHandleWhileActiveModifier(length, rampTime, extraSpeed));
        instance.modifierData.put(getIdentifier().withSuffix("_missed"), true);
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
    public String toString()
    {
        return "[BurnOnMissModifier@" + Integer.toHexString(hashCode()) + "] (length: " + length + " / rampTime: " + rampTime + " / extraSpeed: " + extraSpeed + ")";
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("burn_on_miss");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }
}
