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
import net.nikdo53.neobackports.registry.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PositionRestriction extends AbstractFishRestriction
{
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;

    public static final MapCodec<PositionRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("min_x", Integer.MIN_VALUE).forGetter(o -> o.minX),
                    Codec.INT.optionalFieldOf("max_x", Integer.MAX_VALUE).forGetter(o -> o.maxX),
                    Codec.INT.optionalFieldOf("min_z", Integer.MIN_VALUE).forGetter(o -> o.minZ),
                    Codec.INT.optionalFieldOf("max_z", Integer.MAX_VALUE).forGetter(o -> o.maxZ),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, PositionRestriction::new));

    public PositionRestriction()
    {
        this(Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, "");
    }

    public PositionRestriction(int minX, int maxX, int minZ, int maxZ, String translationOverride)
    {
        super(translationOverride);
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.POSITION_RESTRICTION;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        //min and max are inclusive
        if (entity.getBlockX() < minX) return -9999;
        if (entity.getBlockX() > maxX) return -9999;
        if (entity.getBlockZ() < minZ) return -9999;
        if (entity.getBlockZ() > maxZ) return -9999;

        return 0;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (adjustChance(0, level, fp, player, ItemStack.EMPTY, context) >= 0)
            return List.of(Component.translatable("gui.guide.hover.position.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.translatable("gui.guide.hover.position.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.position");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> ranges = getRanges();

        //X: 100 - 200 / [hover]
        if (ranges.size() == 1)
            return ranges.get(0).copy();
        else
            return Component.translatable("gui.guide.hover");
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return getRanges();
    }

    //one line for each axis with a limit
    private List<Component> getRanges()
    {
        List<Component> list = new ArrayList<>();

        if (minX != Integer.MIN_VALUE || maxX != Integer.MAX_VALUE)
            list.add(Component.literal("X: ").append(getRange(minX, maxX)));

        if (minZ != Integer.MIN_VALUE || maxZ != Integer.MAX_VALUE)
            list.add(Component.literal("Z: ").append(getRange(minZ, maxZ)));

        return list;
    }

    private static Component getRange(int min, int max)
    {
        if (max == Integer.MAX_VALUE)
            return Component.translatable("gui.guide.above", min);

        if (min == Integer.MIN_VALUE)
            return Component.translatable("gui.guide.below", max);

        return Component.translatable("gui.guide.between", min, max);
    }
}
