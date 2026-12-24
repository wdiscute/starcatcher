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

public class HotSpotModifier extends AbstractMinigameModifier
{
    final float multiplier;

    public static final MapCodec<HotSpotModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("multiplier").forGetter(o -> o.multiplier),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, HotSpotModifier::new));

    private BurningSpotModifier fire = null;

    public HotSpotModifier(float multiplier, String translationOverride)
    {
        super(translationOverride);
        this.multiplier = multiplier;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.hot_spot.shift",
                    Starcatcher.FORMAT.format(multiplier)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.hot_spot"));
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        fire = null;
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);

        //stays until it's hit or the spot is gone
        if (fire != null && !fire.isOut()) return;

        ActiveSweetSpot lastSpot = null;
        if (fire != null)
            lastSpot = fire.burningSpot;

        //jump to another spot
        fire = BurningSpotModifier.light(instance, lastSpot, multiplier);

        //same spot if there's no other
        if (fire == null)
            fire = BurningSpotModifier.light(instance, null, multiplier);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("hot_spot");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[HotSpotModifier@" + Integer.toHexString(hashCode()) + "] (multiplier: " + multiplier + ")";
    }
}
