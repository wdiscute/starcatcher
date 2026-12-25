package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ComboModifier extends AbstractMinigameModifier
{
    final float speedPerHit;
    final float rewardPerHit;
    final int maxHits;

    public static final MapCodec<ComboModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("speed_per_hit").forGetter(o -> o.speedPerHit),
                    Codec.FLOAT.fieldOf("reward_per_hit").forGetter(o -> o.rewardPerHit),
                    Codec.INT.fieldOf("max_hits").forGetter(o -> o.maxHits),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ComboModifier::new));

    public ComboModifier(float speedPerHit, float rewardPerHit, int maxHits, String translationOverride)
    {
        super(translationOverride);
        this.speedPerHit = speedPerHit;
        this.rewardPerHit = rewardPerHit;
        this.maxHits = maxHits;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.combo.shift",
                    Starcatcher.FORMAT.format(speedPerHit * 100),
                    Starcatcher.FORMAT.format(rewardPerHit * 100),
                    maxHits));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.combo"));
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        changeSpeed(instance, 0, getCombo(instance.consecutiveHits));
    }

    private int getCombo(int hits)
    {
        return Math.min(hits, maxHits);
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        changeSpeed(instance, getCombo(instance.consecutiveHits), getCombo(instance.consecutiveHits + 1));
        return super.onHit(instance, ass);
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        super.onMiss(instance);
        changeSpeed(instance, getCombo(instance.consecutiveHits), 0);
    }

    private void changeSpeed(FishingMinigameScreen instance, int oldCombo, int newCombo)
    {
        //swap the old speed bonus for the new one
        float speed = instance.handleBaseSpeed / (1 + oldCombo * speedPerHit) * (1 + newCombo * speedPerHit);

        //frozen or burning handles go back to the base speed when they end
        if (instance.handleSpeed == instance.handleBaseSpeed) instance.handleSpeed = speed;
        instance.handleBaseSpeed = speed;
    }

    @Override
    public float modifyReward(FishingMinigameScreen instance, ActiveSweetSpot ass, float reward)
    {
        return reward * (1 + getCombo(instance.consecutiveHits) * rewardPerHit);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("combo");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ComboModifier@" + Integer.toHexString(hashCode()) + "] (speedPerHit: " + speedPerHit + " / rewardPerHit: " + rewardPerHit + " / maxHits: " + maxHits + ")";
    }
}
