package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

public class BounceBackModifier extends AbstractMinigameModifier
{
    public static final MapCodec<BounceBackModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BounceBackModifier::new));

    public BounceBackModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        //one more bounce
        instance.modifierData.put(getIdentifier(), getBounces(instance) + 1);
    }

    @Override
    public String toString()
    {
        return "[BounceBackModifier@" + Integer.toHexString(hashCode()) + "]";
    }

    private int getBounces(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(getIdentifier(), 0);
    }

    private int getBounceTicks(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(getIdentifier().withSuffix("_ticks"), 0);
    }

    private void setBounceTicks(FishingMinigameScreen instance, int ticks)
    {
        instance.modifierData.put(getIdentifier().withSuffix("_ticks"), ticks);
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        int ticks = getBounceTicks(instance);
        if (ticks > 0)
        {
            instance.progress += instance.hp / 50f;
            setBounceTicks(instance, ticks - 1);
        }
    }

    @Override
    public boolean preventLosingMinigame(FishingMinigameScreen instance)
    {
        //still bouncing
        if (getBounceTicks(instance) > 0) return true;

        //no bounces left
        int bounces = getBounces(instance);
        if (bounces <= 0) return false;
        instance.modifierData.put(getIdentifier(), bounces - 1);

        //bounce ticks for smooth animation
        setBounceTicks(instance, 10);

        //set progress to 10 to not lose instantly again
        instance.progress = 10;
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_BOUNCE_BACK.get());
        return true;
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("bounce_back");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }
}
