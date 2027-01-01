package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ExtraCatchOnPerfectStreakModifier extends AbstractCatchModifier
{
    final int maxExtra;

    public static final MapCodec<ExtraCatchOnPerfectStreakModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("max_extra").forGetter(o -> o.maxExtra),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ExtraCatchOnPerfectStreakModifier::new));

    public ExtraCatchOnPerfectStreakModifier(int maxExtra, String translationOverride)
    {
        super(translationOverride);
        this.maxExtra = maxExtra;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if (shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.extra_catch_on_perfect_streak.shift", maxExtra));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.extra_catch_on_perfect_streak"));
    }

    @Override
    public List<ItemStack> addToFishedItems(FishingBobEntity fbe, FishProperties fp, int time, boolean perfectCatch, int hits, boolean completedTreasure)
    {
        //return if non-fish aka trophy/secret/extra
        if (!FishApi.isFish(fp)) return List.of();

        //no extras of fished entities
        if (fp.catchInfo().alwaysSpawnEntity()) return List.of();

        if (!perfectCatch) return List.of();

        //previous perfect catches plus this one
        int streak = SCDataAttachments.get(fbe.player, SCDataAttachments.PERFECT_STREAK) + 1;
        int count = Math.min(streak, maxExtra);

        List<ItemStack> list = new ArrayList<>();

        for (int i = 0; i < count; i++)
        {
            float percentile = fbe.level().random.nextFloat() * 100;

            ItemStack itemStack = FishApi.makeItemStackNonBucket(fbe, fp, percentile, false, fbe.player, perfectCatch);

            list.add(itemStack);
        }

        return list;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("extra_catch_on_perfect_streak");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[ExtraCatchOnPerfectStreakModifier@" + Integer.toHexString(hashCode()) + "] (maxExtra: " + maxExtra + ")";
    }
}
