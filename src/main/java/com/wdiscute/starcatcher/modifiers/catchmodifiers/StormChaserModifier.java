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

public class StormChaserModifier extends AbstractCatchModifier
{
    final float rainLureMultiplier;
    final float thunderTreasureChance;

    public static final MapCodec<StormChaserModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("rain_lure_multiplier").forGetter(o -> o.rainLureMultiplier),
                    Codec.FLOAT.fieldOf("thunder_treasure_chance").forGetter(o -> o.thunderTreasureChance),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, StormChaserModifier::new));

    public StormChaserModifier(float rainLureMultiplier, float thunderTreasureChance, String translationOverride)
    {
        super(translationOverride);
        this.rainLureMultiplier = rainLureMultiplier;
        this.thunderTreasureChance = thunderTreasureChance;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(
                    Component.translatable("tooltip.modifier.starcatcher.storm_chaser.rain.shift", Starcatcher.FORMAT.format(rainLureMultiplier * 100)),
                    Component.translatable("tooltip.modifier.starcatcher.storm_chaser.thunder.shift", Starcatcher.FORMAT.format(thunderTreasureChance * 100)));
        else
            return List.of(
                    Component.translatable("tooltip.modifier.starcatcher.storm_chaser.rain"),
                    Component.translatable("tooltip.modifier.starcatcher.storm_chaser.thunder"));
    }

    @Override
    public int adjustMinTicksToFish(FishingBobEntity fbe, int minTicksToFish)
    {
        if (!fbe.level().isRaining()) return minTicksToFish;
        return (int) (minTicksToFish * rainLureMultiplier);
    }

    @Override
    public int adjustMaxTicksToFish(FishingBobEntity fbe, int maxTicksToFish)
    {
        if (!fbe.level().isRaining()) return maxTicksToFish;
        return (int) (maxTicksToFish * rainLureMultiplier);
    }

    @Override
    public float adjustChanceToFishEachTick(FishingBobEntity fbe, float chanceToFishEachTick)
    {
        if (!fbe.level().isRaining()) return chanceToFishEachTick;
        return chanceToFishEachTick / rainLureMultiplier;
    }

    @Override
    public boolean forceAwardTreasure(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        if (!perfectCatch) return false;
        if (!fbe.level().isThundering()) return false;
        return fbe.level().getRandom().nextFloat() < thunderTreasureChance;
    }

    @Override
    public float skippedMinigameTreasureChance(FishingBobEntity fbe)
    {
        if (!fbe.level().isThundering()) return 0;
        return thunderTreasureChance / 4;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("storm_chaser");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[StormChaserModifier@" + Integer.toHexString(hashCode()) + "] (rainLureMultiplier: " + rainLureMultiplier + " / thunderTreasureChance: " + thunderTreasureChance + ")";
    }
}
