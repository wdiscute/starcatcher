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

public class NoneOfRestriction extends AbstractFishRestriction
{
    private final List<AbstractFishRestriction> restrictions;

    public static final MapCodec<NoneOfRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ABSTRACT_PROCESSOR_CODEC.listOf().fieldOf("restrictions").forGetter(o -> o.restrictions),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, NoneOfRestriction::new));

    public NoneOfRestriction(List<AbstractFishRestriction> restrictions, String translationOverride)
    {
        super(translationOverride);
        this.restrictions = restrictions;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.NONE_OF;
    }

    @Override
    public boolean isEnabled()
    {
        return restrictions.stream().anyMatch(AbstractFishRestriction::isEnabled);
    }

    @Override
    public boolean isSkipped(Level level, @NotNull Entity entity, Context context)
    {
        return restrictions.stream().anyMatch(o -> o.isSkipped(level, entity, context));
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        for (AbstractFishRestriction restriction : restrictions)
        {
            if (isTrue(restriction, level, fp, entity, rod, context)) return -9999;
        }

        return 0;
    }

    private static boolean isTrue(AbstractFishRestriction restriction, Level level, FishProperties fp, Entity entity, ItemStack rod, Context context)
    {
        //only add extra chance
        if (restriction instanceof BiomeBias) return false;
        if (restriction instanceof DaytimeBias) return false;
        if (restriction instanceof BaitRestriction) return false;

        if (restriction.isSkipped(level, entity, context)) return false;

        return restriction.isCorrect(level, fp, entity, rod, context);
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
        return Component.translatable("gui.guide.none_of");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        //restriction description / [hover]
        if (restrictions.size() == 1)
        {
            String override = restrictions.get(0).translationOverride;
            if (!override.isEmpty() && !override.equals("hide"))
                return Component.translatable(override);

            return restrictions.get(0).getNonOverriddenDescription(level, fp, player, context);
        }

        return Component.translatable("gui.guide.hover");
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> hover = new ArrayList<>();

        //red if true
        for (AbstractFishRestriction restriction : restrictions)
        {
            int color = SCColors.GUIDE_GREEN;
            if (isTrue(restriction, level, fp, player, ItemStack.EMPTY, context))
                color = SCColors.GUIDE_RED;

            hover.addAll(AnyOfRestriction.getLines(restriction, color, level, fp, player, context));
        }

        return hover;
    }
}
