package com.wdiscute.starcatcher.sellingbin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.sellingbin.processors.AbstractProcessor;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

public class FishProcessor extends AbstractProcessor
{

    public static final MapCodec<FishProcessor> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("percentile_increase").forGetter(FishProcessor::getPercentileMultiplier),
                    Codec.FLOAT.optionalFieldOf("golden_multiplier", 1f).forGetter(FishProcessor::getGoldenMultiplier),
                    Codec.FLOAT.optionalFieldOf("fish_of_the_day_multiplier", 10f).forGetter(FishProcessor::getFishOfTheDayMultiplier)
            ).apply(instance, FishProcessor::new));

    private final float percentileMultiplier, goldenMultiplier, fishOfTheDayMultiplier;

    //multipliers of 1 change nothing
    public static final FishProcessor DEFAULT = new FishProcessor(1, 1, 1);

    public FishProcessor(float percentileMultiplier, float goldenMultiplier, float fishOfTheDayMultiplier)
    {
        this.percentileMultiplier = percentileMultiplier;
        this.goldenMultiplier = goldenMultiplier;
        this.fishOfTheDayMultiplier = fishOfTheDayMultiplier;
    }

    public float getPercentileMultiplier()
    {
        return percentileMultiplier;
    }

    public float getGoldenMultiplier()
    {
        return goldenMultiplier;
    }

    public float getFishOfTheDayMultiplier()
    {
        return fishOfTheDayMultiplier;
    }

    @Override
    public MapCodec<? extends AbstractProcessor> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractProcessor, AbstractProcessor> getRegistryHolder()
    {
        return SCProcessors.FISHES_PROCESSOR;
    }

    @Override
    public boolean showDescriptionOnEmi()
    {
        return true;
    }

    @Override
    public List<Component> getDescription()
    {
        return List.of(
                Component.translatableEscape("gui.starcatcher.processor.fishes_processor.percentile", Math.round((percentileMultiplier - 1) * 100)),
                Component.translatableEscape("gui.starcatcher.processor.fishes_processor.golden", Starcatcher.FORMAT.format(goldenMultiplier)),
                Component.translatableEscape("gui.starcatcher.processor.fishes_processor.fish_of_the_day", Starcatcher.FORMAT.format(fishOfTheDayMultiplier))
        );
    }

    @Override
    public int addValue(int baseValue, int currentValue, ItemStack itemStack, BlockEntity blockEntity, Player player)
    {
        float multiplier = 1;

        if (SCDataComponents.has(itemStack, SCDataComponents.CAUGHT_FISH_INFO))
        {
            CaughtFishInfo caughtFishInfo = SCDataComponents.get(itemStack, SCDataComponents.CAUGHT_FISH_INFO);

            //golden replaces the size bonus (golden fish are always shown at max size anyway)
            if (caughtFishInfo.golden())
                multiplier = goldenMultiplier;
            else
            {
                //percentile 0 is the biggest catch -> 1, percentile 50 or more -> 0
                float topHalf = Mth.clamp((50 - caughtFishInfo.percentile()) / 50f, 0, 1);
                multiplier = 1 + topHalf * (percentileMultiplier - 1);
            }
        }

        Level level = player != null ? player.level() : blockEntity != null ? blockEntity.getLevel() : null;
        if (FishOfTheDay.is(level, itemStack))
            multiplier *= fishOfTheDayMultiplier;

        //the bin adds what we return to the current value, so return only the extra
        return Math.round(currentValue * multiplier) - currentValue;
    }
}
