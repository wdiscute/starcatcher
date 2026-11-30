package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class MyceliumModifier extends AbstractMinigameModifier
{
    public static final ScreenUtils.Image MYCELIUM = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/mycelium_handle.png"), 32, 64);

    private final int maxMycelium;
    private final int removedPerLeg;

    public int mycelium = 0;
    public float targetSpeed;
    public float shownMycelium = 0;

    public static final MapCodec<MyceliumModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("max_mycelium").forGetter(o -> o.maxMycelium),
                    Codec.INT.fieldOf("removed_per_leg").forGetter(o -> o.removedPerLeg),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, MyceliumModifier::new));

    public MyceliumModifier(int maxMycelium, int removedPerLeg, String translationOverride)
    {
        super(translationOverride);
        this.maxMycelium = maxMycelium;
        this.removedPerLeg = removedPerLeg;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        mycelium = 0;
        shownMycelium = 0;
        targetSpeed = instance.handleBaseSpeed;
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        //legs remove mycelium, anything else grows it
        if (ass.baseSS.equals(Difficulty.SweetSpot.PURE_STRAIN_LEG))
            mycelium = Math.max(0, mycelium - removedPerLeg);
        else
            mycelium = Math.min(maxMycelium, mycelium + 1);

        updateSpeed(instance);
        return super.onHit(instance, ass);
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        mycelium = Math.min(maxMycelium, mycelium + 1);
        updateSpeed(instance);
    }

    private void updateSpeed(FishingMinigameScreen instance)
    {
        //fully grown leaves the handle at 10% speed
        float slowdown = 0.9f * mycelium / maxMycelium;
        targetSpeed = instance.handleBaseSpeed * (1 - slowdown);
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);

        //ease the handle towards the target speed instead of snapping
        instance.handleSpeed += (targetSpeed - instance.handleSpeed) * 0.08f;

        //ease the texture towards the current mycelium too
        shownMycelium += (mycelium - shownMycelium) * 0.08f;
    }

    @Override
    public void renderOnHandle(FishingMinigameScreen instance, GuiGraphics guiGraphics, PoseStack poseStack, float partialTick)
    {
        int visible = (int) (64 * shownMycelium / maxMycelium);
        if (visible <= 0) return;

        //rotate 180 around the handle center to match the handle texture
        poseStack.pushPose();
        poseStack.translate(0, -16, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        poseStack.translate(0, 16, 0);
        //grow from the top of the texture down
        MYCELIUM.render(guiGraphics, -16, -48, 0, 0, 32, visible);
        poseStack.popPose();
    }

    @Override
    public void onRemove(FishingMinigameScreen instance)
    {
        super.onRemove(instance);
        instance.handleSpeed = instance.handleBaseSpeed;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("mycelium");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[MyceliumModifier@" + Integer.toHexString(hashCode()) + "] (maxMycelium: " + maxMycelium + " / removedPerLeg: " + removedPerLeg + " / mycelium: " + mycelium + " / targetSpeed: " + targetSpeed + ")";
    }
}
