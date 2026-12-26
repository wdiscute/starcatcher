package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class NewGoldenIncreaseModifier extends AbstractCatchModifier
{
    int increase;

    public static final MapCodec<NewGoldenIncreaseModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("increase").forGetter(o -> o.increase),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, NewGoldenIncreaseModifier::new));

    public NewGoldenIncreaseModifier(int increase, String translationOverride)
    {
        super(translationOverride);
        this.increase = increase;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.new_golden_increase.shift", increase));

        return List.of(Component.translatable("tooltip.modifier.starcatcher.new_golden_increase"));
    }

    @Override
    public List<FishProperties> modifyAvailablePool(FishingBobEntity fbe, List<FishProperties> available)
    {
        List<FishProperties> list = new ArrayList<>(available);

        //each fish once
        for (FishProperties fp : new LinkedHashSet<>(available))
        {
            //can't be golden
            if (fp.catchInfo().alwaysSpawnEntity()) continue;
            if (!fp.hasGuideEntry()) continue;

            //already caught golden
            FishCaughtCounter fcc = FishApi.getCaughtCounter(fbe.player, fp);
            if (fcc != null && fcc.goldenCatches() > 0) continue;

            for (int i = 0; i < increase; i++)
                list.add(fp);
        }

        return list;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("new_golden_increase");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[NewGoldenIncreaseModifier@" + Integer.toHexString(hashCode()) + "] (increase: " + increase + ")";
    }
}
