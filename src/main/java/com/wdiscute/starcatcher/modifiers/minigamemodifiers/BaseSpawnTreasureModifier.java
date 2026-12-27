package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.Utils;
import net.minecraft.resources.ResourceLocation;

public class BaseSpawnTreasureModifier extends AbstractMinigameModifier
{
    public static final MapCodec<BaseSpawnTreasureModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BaseSpawnTreasureModifier::new));

    public BaseSpawnTreasureModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        //config chance of the rarity
        double chance = SCConfig.MINIGAME_TREASURE_CHANCES.get(instance.rarity) / 100;

        //add treasure
        if (chance > Utils.r.nextFloat() && !instance.treasureActive && instance.treasureProgress == 0)
            instance.addSweetSpot(new ActiveSweetSpot(instance, Difficulty.SweetSpot.TREASURE));
        return super.onHit(instance, ass);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("base_spawn_treasure");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[BaseSpawnTreasureModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
