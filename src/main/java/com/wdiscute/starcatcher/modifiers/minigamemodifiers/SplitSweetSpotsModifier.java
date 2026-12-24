package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.SplitSweetSpotBehaviour;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class SplitSweetSpotsModifier extends AbstractMinigameModifier
{
    final float rewardMultiplier;

    public static final MapCodec<SplitSweetSpotsModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("reward_multiplier").forGetter(o -> o.rewardMultiplier),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, SplitSweetSpotsModifier::new));

    public SplitSweetSpotsModifier(float rewardMultiplier, String translationOverride)
    {
        super(translationOverride);
        this.rewardMultiplier = rewardMultiplier;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.split_sweetspots.shift",
                    Starcatcher.FORMAT.format(rewardMultiplier * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.split_sweetspots"));
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if (isGreen(ass))
        {
            addSplit(instance, ass, 1);
            addSplit(instance, ass, -1);
        }

        return super.onHit(instance, ass);
    }

    private static boolean isGreen(ActiveSweetSpot ass)
    {
        //already split
        if (ass.behaviour instanceof SplitSweetSpotBehaviour) return false;

        ScreenUtils.Image texture = ass.baseSS.texturePath();
        if (texture.equals(Difficulty.SweetSpot.NORMAL.texturePath())) return true;
        return texture.equals(Difficulty.SweetSpot.THIN.texturePath());
    }

    private void addSplit(FishingMinigameScreen instance, ActiveSweetSpot ass, int rotation)
    {
        ActiveSweetSpot split = new ActiveSweetSpot(instance, Difficulty.SweetSpot.SPLIT);
        split.pos = ass.pos;
        split.currentRotation = rotation;
        split.reward = (int) (ass.reward * rewardMultiplier);
        instance.addSweetSpot(split);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("split_sweetspots");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[SplitSweetSpotsModifier@" + Integer.toHexString(hashCode()) + "] (rewardMultiplier: " + rewardMultiplier + ")";
    }
}
