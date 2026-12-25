package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.ExtraStartingProgressModifier;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class OneThatGotAwayModifier extends AbstractCatchModifier
{
    final float extraProgress;

    public static final MapCodec<OneThatGotAwayModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("extra_progress").forGetter(o -> o.extraProgress),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, OneThatGotAwayModifier::new));

    public OneThatGotAwayModifier(float extraProgress, String translationOverride)
    {
        super(translationOverride);
        this.extraProgress = extraProgress;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.one_that_got_away.shift",
                    Starcatcher.FORMAT.format(extraProgress * 100)));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.one_that_got_away"));
    }

    @Override
    public Pair<FishProperties, ResourceLocation> forceSelectFishIfNoNonFishAvailable(FishingBobEntity fbe)
    {
        ResourceLocation escaped = SCDataAttachments.get(fbe.player, SCDataAttachments.ESCAPED_FISH);
        FishProperties fp = FishApi.getFP(fbe.level(), escaped);
        if (fp == null) return null;

        //waits until it can be caught again
        List<FishProperties> pool = FishApi.getFishPool(fbe, fbe, fbe.rod, fbe.modifiers, AbstractFishRestriction.Context.FISHING);
        if (pool.stream().noneMatch(o -> o == fp)) return null;

        return Pair.of(fp, escaped);
    }

    @Override
    public List<AbstractMinigameModifier> addToMinigame(FishingBobEntity fbe)
    {
        if (!isEscapedFish(fbe)) return List.of();
        return List.of(new ExtraStartingProgressModifier(extraProgress, "hide"));
    }

    @Override
    public void onFailedMinigame(FishingBobEntity fbe)
    {
        super.onFailedMinigame(fbe);

        //only comes back once
        if (isEscapedFish(fbe))
        {
            SCDataAttachments.remove(fbe.player, SCDataAttachments.ESCAPED_FISH);
            return;
        }

        if (!FishApi.isFish(fbe.fpToFish)) return;
        if (fbe.fpToFish.rarity().equals(Rarity.TRASH)) return;

        SCDataAttachments.set(fbe.player, SCDataAttachments.ESCAPED_FISH, fbe.rlToAwardUponFishingComplete);
    }

    @Override
    public void onFishCaught(FishingBobEntity fbe, ServerPlayer player, FishProperties fp, @Nullable ResourceLocation rl,
                             int time, float percentile, boolean perfectCatch, boolean golden, int hits)
    {
        super.onFishCaught(fbe, player, fp, rl, time, percentile, perfectCatch, golden, hits);
        if (isEscapedFish(fbe))
            SCDataAttachments.remove(player, SCDataAttachments.ESCAPED_FISH);
    }

    private static boolean isEscapedFish(FishingBobEntity fbe)
    {
        ResourceLocation escaped = SCDataAttachments.get(fbe.player, SCDataAttachments.ESCAPED_FISH);

        //nothing escaped
        if (escaped.equals(Starcatcher.MISSINGNO)) return false;

        return escaped.equals(fbe.rlToAwardUponFishingComplete);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("one_that_got_away");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[OneThatGotAwayModifier@" + Integer.toHexString(hashCode()) + "] (extraProgress: " + extraProgress + ")";
    }
}
