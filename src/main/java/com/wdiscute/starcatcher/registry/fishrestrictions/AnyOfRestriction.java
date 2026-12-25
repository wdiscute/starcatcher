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

import java.util.ArrayList;
import java.util.List;

public class AnyOfRestriction extends AbstractFishRestriction
{
    private final List<List<AbstractFishRestriction>> groups;

    public static final MapCodec<AnyOfRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ABSTRACT_PROCESSOR_CODEC.listOf().listOf().fieldOf("groups").forGetter(o -> o.groups),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, AnyOfRestriction::new));

    public AnyOfRestriction(List<List<AbstractFishRestriction>> groups, String translationOverride)
    {
        super(translationOverride);
        this.groups = groups;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.ANY_OF;
    }

    @Override
    public boolean isEnabled()
    {
        return groups.stream().flatMap(List::stream).anyMatch(AbstractFishRestriction::isEnabled);
    }

    @Override
    public boolean isSkipped(Level level, @NotNull Entity entity, Context context)
    {
        return groups.stream().flatMap(List::stream).anyMatch(o -> o.isSkipped(level, entity, context));
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        int best = -9999;

        //highest chance of the groups that pass
        for (List<AbstractFishRestriction> group : groups)
            best = Math.max(best, getGroupChance(group, Math.max(1, currentChance), level, fp, entity, rod, context));

        return best;
    }

    //chance added by the whole group, -9999 if any of its restrictions don't pass
    private static int getGroupChance(List<AbstractFishRestriction> group, int startingChance, Level level, FishProperties fp, Entity entity, ItemStack rod, Context context)
    {
        int chance = startingChance;

        for (AbstractFishRestriction restriction : group)
        {
            int chanceToAdd = restriction.adjustChance(chance, level, fp, entity, rod, context);
            if (chanceToAdd == -9999) return -9999;
            chance += chanceToAdd;
        }

        return chance - startingChance;
    }

    @Override
    public int getColor(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return adjustChance(0, level, fp, player, ItemStack.EMPTY, context) != -9999 ? SCColors.GUIDE_GREEN : SCColors.GUIDE_RED;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        boolean correct = adjustChance(0, level, fp, player, ItemStack.EMPTY, context) != -9999;

        MutableComponent name = Component.translatable("gui.guide.hover.conditions");
        if (!translationOverride.isEmpty() && !translationOverride.equals("hide"))
            name = Component.translatable(translationOverride);

        //✅ Conditions
        //❌ Conditions
        if (correct)
            return List.of(Component.literal("✅ ").append(name).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.literal("❌ ").append(name).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        if (!translationOverride.isEmpty() && !translationOverride.equals("hide")) return Component.empty();
        return Component.translatable("gui.guide.any_of");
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

        for (List<AbstractFishRestriction> group : groups)
        {
            List<Component> lines = new ArrayList<>();
            for (AbstractFishRestriction restriction : group)
                lines.addAll(getLines(restriction, restriction.getColor(level, fp, player, context), level, fp, player, context));

            if (lines.isEmpty()) continue;

            //Biome: Snowy Plains
            //Weather: Rain
            //- or -
            //Biome: Plains
            if (!hover.isEmpty())
                hover.add(Component.translatable("gui.guide.any_of.or").withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)));

            hover.addAll(lines);
        }

        return hover;
    }

    //description of a restriction inside a group, or its full list if it only says [hover]
    static List<Component> getLines(AbstractFishRestriction restriction, int color, Level level, FishProperties fp, Player player, Context context)
    {
        if (!restriction.isEnabled()) return List.of();

        String override = restriction.translationOverride;
        if (!override.isEmpty() && !override.equals("hide"))
            return List.of(restriction.getDescriptionPrefix().append(Component.translatable(override).withStyle(Style.EMPTY.withColor(color))));

        MutableComponent description = restriction.getNonOverriddenDescription(level, fp, player, context);

        if (!description.getString().equals(Component.translatable("gui.guide.hover").getString()))
            return List.of(restriction.getDescriptionPrefix().append(description.withStyle(Style.EMPTY.withColor(color))));

        List<Component> lines = new ArrayList<>();
        for (Component component : restriction.getHover(level, fp, player, context))
            if (!component.getString().isEmpty())
                lines.add(Component.empty().append(component).withStyle(Style.EMPTY.withColor(color)));

        return lines;
    }

    @Override
    public List<Component> getBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> list = new ArrayList<>();
        groups.stream().flatMap(List::stream).forEach(o -> list.addAll(o.getBlacklist(level, fp, player, context)));
        return list;
    }

    @Override
    public boolean hasBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return groups.stream().flatMap(List::stream).anyMatch(o -> o.hasBlacklist(level, fp, player, context));
    }
}
