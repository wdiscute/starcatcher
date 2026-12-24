package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class FreezeFishOnMissModifier extends AbstractMinigameModifier
{
    final int length;

    public static final MapCodec<FreezeFishOnMissModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("length").forGetter(o -> o.length),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FreezeFishOnMissModifier::new));

    public FreezeFishOnMissModifier(int length, String translationOverride)
    {
        super(translationOverride);
        this.length = length;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.freeze_fish_on_miss.shift",
                    Starcatcher.FORMAT.format(length / 20f)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.freeze_fish_on_miss"));
    }

    //stores the tick the ice is gone
    private int getFrozenTicks(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(getIdentifier(), 0) - instance.tickCount;
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        if (getFrozenTicks(instance) >= length) return;

        instance.modifierData.put(getIdentifier(), instance.tickCount + length);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_FREEZE.get(), 0.4f, 1f);
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        //no decay this tick
        if (getFrozenTicks(instance) > 0)
            instance.gracePeriod = Math.max(instance.gracePeriod, 1);
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);
        int frozenTicks = getFrozenTicks(instance);
        if (frozenTicks <= 0) return;

        //height of the fish on the line
        float yOffset = -instance.progressSmooth / instance.hp * 77;
        if (instance.getModifiers().stream().anyMatch(o -> o.flipRodAndProgressDisplay(instance)))
            yOffset = -yOffset - 77;

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(0, yOffset, 200);

        //ice over the fish, fades out
        ScreenUtils.setColorF(Math.min(frozenTicks / 10f, 1), 1, 1, 1);
        FreezeHandleModifier.FROZEN.render(guiGraphics, width / 2 - 116, height / 2 + 19);

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("freeze_fish_on_miss");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FreezeFishOnMissModifier@" + Integer.toHexString(hashCode()) + "] (length: " + length + ")";
    }
}
