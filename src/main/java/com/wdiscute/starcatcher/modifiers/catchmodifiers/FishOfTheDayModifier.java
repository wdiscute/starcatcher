package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FishOfTheDayModifier extends AbstractCatchModifier
{
    final float goldenChance;
    final int weightMultiplier;

    public static final MapCodec<FishOfTheDayModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.optionalFieldOf("golden_chance", 0.1f).forGetter(o -> o.goldenChance),
                    Codec.INT.optionalFieldOf("weight_multiplier", 5).forGetter(o -> o.weightMultiplier),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FishOfTheDayModifier::new));

    public FishOfTheDayModifier(float goldenChance, int weightMultiplier, String translationOverride)
    {
        super(translationOverride);
        this.goldenChance = goldenChance;
        this.weightMultiplier = weightMultiplier;
    }

    @Override
    public List<FishProperties> modifyAvailablePool(FishingBobEntity fbe, List<FishProperties> available)
    {
        FishProperties fotd = FishOfTheDay.getFP(fbe.level());
        if (fotd == null || weightMultiplier <= 1) return available;

        //the pool has one entry per weight, so multiplying the entries multiplies the weight
        int weight = Collections.frequency(available, fotd);
        if (weight == 0) return available;

        List<FishProperties> newList = new ArrayList<>(available);
        for (int i = 0; i < weight * (weightMultiplier - 1); i++)
            newList.add(fotd);

        return newList;
    }

    @Override
    public boolean shouldBeGolden(FishingBobEntity fbe, int time, boolean treasure, boolean perfect, int hits)
    {
        if (!FishOfTheDay.is(fbe.level(), fbe.fpToFish)) return false;
        return fbe.level().getRandom().nextFloat() < goldenChance;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatableEscape("tooltip.modifier.starcatcher.fish_of_the_day.shift",
                    weightMultiplier, Starcatcher.FORMAT.format(goldenChance * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.fish_of_the_day"));
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("fish_of_the_day");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FishOfTheDayModifier@" + Integer.toHexString(hashCode()) + "] (goldenChance: " + goldenChance + " / weightMultiplier: " + weightMultiplier + ")";
    }
}
