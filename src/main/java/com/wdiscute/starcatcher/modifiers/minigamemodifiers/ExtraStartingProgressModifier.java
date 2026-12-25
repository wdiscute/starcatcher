package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ExtraStartingProgressModifier extends AbstractMinigameModifier
{
    final float extraProgress;

    public static final MapCodec<ExtraStartingProgressModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("extra_progress").forGetter(o -> o.extraProgress),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ExtraStartingProgressModifier::new));

    public ExtraStartingProgressModifier(float extraProgress, String translationOverride)
    {
        super(translationOverride);
        this.extraProgress = extraProgress;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        return List.of(Component.translatable("tooltip.modifier.starcatcher.extra_starting_progress",
                Starcatcher.FORMAT.format(extraProgress * 100)));
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);

        //first tick, after every modifier changed the hp
        if (instance.tickCount == 1)
            instance.progress += instance.hp * extraProgress;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("extra_starting_progress");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ExtraStartingProgressModifier@" + Integer.toHexString(hashCode()) + "] (extraProgress: " + extraProgress + ")";
    }
}
