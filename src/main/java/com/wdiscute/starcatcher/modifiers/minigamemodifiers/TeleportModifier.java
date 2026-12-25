package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;

public class TeleportModifier extends AbstractMinigameModifier
{
    public static final ScreenUtils.Image OVERLAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/teleport.png"), 96, 96);

    public static final MapCodec<TeleportModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, TeleportModifier::new));

    public TeleportModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        instance.modifierData.put(getIdentifier(), (float) Utils.r.nextInt(359));
    }

    //only one at a time
    @Override
    public boolean onModifierAdded(FishingMinigameScreen instance, AbstractMinigameModifier mod)
    {
        return mod instanceof TeleportModifier;
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        instance.getModifiers().forEach(o ->
        {
            if (o instanceof KimbeMarkerModifier)
                instance.removeModifier(o);
        });
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_TELEPORT.get(), 0.6f, 1f);
        instance.addParticles(instance.handlePos, 20, 0xff7935de);
        instance.handlePos = (float) instance.modifierData.get(getIdentifier());
        instance.modifierData.put(getIdentifier(), ass.pos);
        return super.onHit(instance, ass);
    }

    @Override
    public boolean skipHitParticles(FishingMinigameScreen instance)
    {
        return true;
    }

    @Override
    public boolean skipHitSound(FishingMinigameScreen instance)
    {
        return true;
    }

    @Override
    public boolean skipMissSound(FishingMinigameScreen instance)
    {
        return true;
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_TELEPORT_MISS.get(), 0.6f, 1f);
        instance.addParticles(instance.handlePos, 20, 0xff7935de);
        instance.handlePos = Utils.r.nextFloat(360);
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
    public void renderForeground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);
        renderKimbeMarker(guiGraphics, (float) instance.modifierData.get(getIdentifier()), width, height);
    }

    public void renderKimbeMarker(GuiGraphicsExtractor g, float kimbePosition, int width, int height)
    {
        Matrix3x2fStack poseStack = g.pose();
        poseStack.pushMatrix();

        float centerX = width / 2f;
        float centerY = height / 2f;

        poseStack.translate(centerX, centerY);
        poseStack.rotate((float) Math.toRadians(kimbePosition + 180));
        poseStack.translate(-centerX, -centerY);

        ScreenUtils.outline(g, width / 2, height / 2 + 8, 2, 28, 0x99653bea);

        poseStack.popMatrix();
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("teleport");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[TeleportModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
