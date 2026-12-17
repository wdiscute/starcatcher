package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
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

public class ScoreRestriction extends AbstractFishRestriction
{
    private final int minScore;
    private final int maxScore;

    public static final MapCodec<ScoreRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("min_score", Integer.MIN_VALUE).forGetter(o -> o.minScore),
                    Codec.INT.optionalFieldOf("max_score", Integer.MAX_VALUE).forGetter(o -> o.maxScore),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, ScoreRestriction::new));

    public ScoreRestriction()
    {
        super("");
        this.minScore = Integer.MIN_VALUE;
        this.maxScore = Integer.MAX_VALUE;
    }

    public ScoreRestriction(int minScore, int maxScore, String translationOverride)
    {
        super(translationOverride);
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.SCORE_RESTRICTION;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Player player = RarityCountRestriction.getPlayer(entity);

        //no player to check the score of, fish entities are not restricted but anything else is
        if (player == null)
            return context.equals(Context.FISH_ENTITY) ? 0 : -9999;

        //min and max are inclusive
        int score = FishCaughtCounter.getAnglerScore(player);
        if (score >= minScore && score <= maxScore)
            return 0;
        else
            return -9999;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (adjustChance(0, level, fp, player, ItemStack.EMPTY, Context.GUIDE_FISHES_HOVER) >= 0)
            return List.of(Component.translatable("gui.guide.hover.score.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.translatable("gui.guide.hover.score.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
    }

    @Override
    public int getColor(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return adjustChance(0, level, fp, player, ItemStack.EMPTY, context) >= 0 ? SCColors.GUIDE_GREEN : SCColors.GUIDE_RED;
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return List.of(Component.translatable("gui.guide.score.current", FishCaughtCounter.getAnglerScore(player)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.score");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (minScore != Integer.MIN_VALUE && maxScore != Integer.MAX_VALUE)
            return Component.translatable("gui.guide.between", minScore, maxScore);

        if (minScore != Integer.MIN_VALUE)
            return Component.translatable("gui.guide.score.min", minScore);

        if (maxScore != Integer.MAX_VALUE)
            return Component.translatable("gui.guide.score.max", maxScore);

        return Component.empty();
    }
}
