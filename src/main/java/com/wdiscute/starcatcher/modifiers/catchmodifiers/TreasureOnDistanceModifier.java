package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TreasureOnDistanceModifier extends AbstractCatchModifier
{
    final float chancePerBlock;
    final float maxChance;

    public static final MapCodec<TreasureOnDistanceModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_block").forGetter(o -> o.chancePerBlock),
                    Codec.FLOAT.fieldOf("max_chance").forGetter(o -> o.maxChance),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, TreasureOnDistanceModifier::new));

    public TreasureOnDistanceModifier(float chancePerBlock, float maxChance, String translationOverride)
    {
        super(translationOverride);
        this.chancePerBlock = chancePerBlock;
        this.maxChance = maxChance;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.treasure_on_distance.shift",
                    Starcatcher.FORMAT.format(chancePerBlock * 100),
                    Starcatcher.FORMAT.format(maxChance * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.treasure_on_distance"));
    }

    @Override
    public boolean forceAwardTreasure(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        float chance = Math.min(fbe.distanceTo(fbe.player) * chancePerBlock, maxChance);
        return fbe.level().getRandom().nextFloat() < chance;
    }

    @Override
    public float skippedMinigameTreasureChance(FishingBobEntity fbe)
    {
        return Math.min(fbe.distanceTo(fbe.player) * chancePerBlock, maxChance) / 4;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("treasure_on_distance");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[TreasureOnDistanceModifier@" + Integer.toHexString(hashCode()) + "] (chancePerBlock: " + chancePerBlock + " / maxChance: " + maxChance + ")";
    }
}
