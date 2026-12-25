package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DaytimeBias extends AbstractFishRestriction
{
    private final int bestDaytime;
    private final int range;
    private final int extraChance;

    public static final MapCodec<DaytimeBias> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("best_daytime").forGetter(o -> o.bestDaytime),
                    Codec.INT.fieldOf("range").forGetter(o -> o.range),
                    Codec.INT.fieldOf("extra_chance_at_best").forGetter(o -> o.extraChance),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, DaytimeBias::new));

    public DaytimeBias()
    {
        super("");
        this.bestDaytime = 6000;
        this.range = 1000;
        this.extraChance = 0;
    }

    public DaytimeBias(int bestDaytime, int range, int extraChance, String translationOverride)
    {
        super(translationOverride);
        this.bestDaytime = bestDaytime;
        this.range = range;
        this.extraChance = extraChance;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.DAYTIME_BIAS;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        //radar and fishes in area ignore the time
        if (context.equals(Context.RADAR)) return extraChance;
        if (context.equals(Context.GUIDE_FISHES_IN_AREA)) return extraChance;

        //shortest distance to the best time, going around midnight if needed
        int distance = Math.abs((int) (level.getOverworldClockTime() % 24000) - bestDaytime);
        distance = Math.min(distance, 24000 - distance);

        if (distance >= range) return 0;

        //extra weight scaled linearly, from 0 at the edge of the range to extraChance at the best time
        return Math.round(extraChance * (1 - (float) distance / range));
    }

    @Override
    public int getColor(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return adjustChance(0, level, fp, player, ItemStack.EMPTY, context) > 0 ? SCColors.GUIDE_GREEN : SCColors.GUIDE_YELLOW;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (adjustChance(0, level, fp, player, ItemStack.EMPTY, context) > 0)
            return List.of(Component.translatable("gui.guide.hover.daytime.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.translatable("gui.guide.hover.daytime.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_YELLOW)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.daytime");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return Component.translatable("gui.guide.daytime_bias", bestDaytime);
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return List.of(
                Component.translatable("gui.guide.daytime_bias.hover", Math.floorMod(bestDaytime - range, 24000), Math.floorMod(bestDaytime + range, 24000), bestDaytime),
                Component.translatable("gui.guide.extra_chance", extraChance)
        );
    }
}
