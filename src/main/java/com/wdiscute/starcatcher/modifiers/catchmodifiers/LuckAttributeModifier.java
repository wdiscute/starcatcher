package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.resources.ResourceLocation;


public class LuckAttributeModifier extends AbstractCatchModifier
{
    final float maxChance;
    final float maxLuck;

    public static final MapCodec<LuckAttributeModifier> CODEC = RecordCodecBuilder.mapCodec((instance) ->
            instance.group(
                    Codec.FLOAT.optionalFieldOf("max_golden_chance", 0.1f).forGetter(o -> o.maxChance),
                    Codec.FLOAT.optionalFieldOf("luck_for_max_chance", 50f).forGetter(o -> o.maxLuck),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, LuckAttributeModifier::new));

    public LuckAttributeModifier(float maxChance, float maxLuck, String translationOverride)
    {
        super(translationOverride);
        this.maxChance = maxChance;
        this.maxLuck = maxLuck;
    }

    @Override
    public boolean shouldBeGolden(FishingBobEntity fbe, int time, boolean treasure, boolean perfect, int hits)
    {
        float luck = fbe.player.getLuck();
        if (luck <= 0) return false;

        //each point of luck adds less than the last, up to maxChance at maxLuck
        float missing = 1 - Math.min(luck / maxLuck, 1);
        float chance = maxChance * (1 - missing * missing);

        return fbe.level().getRandom().nextFloat() < chance;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("luck_attribute");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[LuckAttributeModifier@" + Integer.toHexString(hashCode()) + "] (maxChance: " + maxChance + " / maxLuck: " + maxLuck + ")";
    }
}
