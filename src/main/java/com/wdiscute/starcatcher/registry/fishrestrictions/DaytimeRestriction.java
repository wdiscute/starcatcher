package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class DaytimeRestriction extends AbstractFishRestriction
{
    private final List<Utils.Duo<Integer, Integer>> ranges;

    public static final MapCodec<DaytimeRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Utils.Duo.codec(Codec.INT, "min", Codec.INT, "max").listOf().fieldOf("ranges").forGetter(o -> o.ranges),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, DaytimeRestriction::new));

    public DaytimeRestriction(List<Utils.Duo<Integer, Integer>> ranges, String translationOverride)
    {
        super(translationOverride);
        this.ranges = ranges;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.DAYTIME_RESTRICTION;
    }

    @Override
    public boolean isSkipped(Level level, @NotNull Entity entity, Context context)
    {
        if (context.equals(Context.RADAR)) return true;
        if (context.equals(Context.GUIDE_FISHES_IN_AREA)) return true;

        //tracker counts the fish if any modifier can skip this
        if (context.equals(Context.TRACKER) && entity instanceof Player player)
            if (Modifier.getModifiers(player).stream().anyMatch(o -> o instanceof SkipsDaytimeRestriction))
                return true;

        //skip if any modifiers have SkipsDaytimeRestriction interface
        if (context.equals(Context.FISHING))
        {
            if (entity instanceof FishingBobEntity bob)
            {
                if (bob.modifiers.stream().anyMatch(
                        o -> o instanceof SkipsDaytimeRestriction sp && sp.shouldSkipDaytime(level)))
                    return true;
            }
        }

        return false;
    }

    @Override
    public boolean isCorrect(Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        long daytime = level.getOverworldClockTime() % 24000;

        return ranges.stream().anyMatch(range -> daytime > range.first() && daytime < range.second());
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        if (isSkipped(level, entity, context)) return 0;

        return isCorrect(level, fp, entity, rod, context) ? 0 : -9999;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (adjustChance(0, level, fp, player, ItemStack.EMPTY, context) >= 0)
            return List.of(Component.translatable("gui.guide.hover.daytime.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.translatable("gui.guide.hover.daytime.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.daytime");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return Component.translatable("gui.guide.hover");
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> hover = new ArrayList<>();

        for (Utils.Duo<Integer, Integer> range : ranges)
            hover.add(Component.translatable("gui.guide.between", range.first(), range.second()));

        return hover;
    }

    public static final DaytimeRestriction DAY = new DaytimeRestriction(List.of(new Utils.Duo<>(0, 12700)), "gui.guide.day");
    public static final DaytimeRestriction DAWN_AND_DUSK = new DaytimeRestriction(List.of(new Utils.Duo<>(12400, 13700), new Utils.Duo<>(22500, 23700)), "gui.guide.dawn_and_dusk");
    public static final DaytimeRestriction NOON = new DaytimeRestriction(List.of(new Utils.Duo<>(4500, 7500)), "gui.guide.noon");
    public static final DaytimeRestriction MIDNIGHT = new DaytimeRestriction(List.of(new Utils.Duo<>(16500, 19500)), "gui.guide.midnight");
    public static final DaytimeRestriction NIGHT = new DaytimeRestriction(List.of(new Utils.Duo<>(12700, 24000)), "gui.guide.night");

    public interface SkipsDaytimeRestriction
    {
        boolean shouldSkipDaytime(Level level);
    }
}
