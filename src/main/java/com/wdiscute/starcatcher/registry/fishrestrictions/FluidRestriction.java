package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.NoGravityModifier;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

public class FluidRestriction extends AbstractFishRestriction
{
    private final List<Identifier> fluids;

    public static final MapCodec<FluidRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Identifier.CODEC.listOf().fieldOf("fluids").forGetter(o -> o.fluids),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FluidRestriction::new));

    public FluidRestriction()
    {
        super("");
        this.fluids = List.of();
    }

    public FluidRestriction(List<Identifier> fluids, String translationOverride)
    {
        super(translationOverride);
        this.fluids = fluids;
    }

    public FluidRestriction(Identifier fluids, String translationOverride)
    {
        super(translationOverride);
        this.fluids = List.of(fluids);
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.FLUID;
    }

    //fluid at the last position the tracker checked
    private static Identifier trackerFluid;
    private static BlockPos trackerPos;
    private static long trackerTime;

    private static Identifier getTrackerFluid(Level level, Entity entity)
    {
        //same position on the same tick
        if (trackerFluid != null && trackerTime == level.getGameTime() && entity.blockPosition().equals(trackerPos))
            return trackerFluid;

        trackerPos = entity.blockPosition();
        trackerTime = level.getGameTime();
        trackerFluid = Identifier.withDefaultNamespace("water");

        Optional<BlockPos> closest = StreamSupport.stream(BlockPos.withinBoxByManhattanDistance(trackerPos, 5, 5, 5).spliterator(), false)
                .filter(o -> !level.getFluidState(o).isEmpty()).findFirst();

        //closest fluid within 5 blocks
        if (closest.isPresent())
            trackerFluid = BuiltInRegistries.FLUID.getKey(getSource(level.getFluidState(closest.get()).getType()));
        //bobber floats in the air
        else if (entity instanceof Player player && Modifier.getModifiers(player).stream().anyMatch(o -> o instanceof NoGravityModifier))
            trackerFluid = Identifier.withDefaultNamespace("empty");

        return trackerFluid;
    }

    @Override
    public boolean isSkipped(Level level, @NotNull Entity entity, Context context)
    {
        return context.isGuide() || context.equals(Context.RADAR) || context.equals(Context.JEMI);
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        if (isSkipped(level, entity, context))
        {
            return 0;
        }
        else if (context.equals(Context.TRACKER))
        {
            return fluids.contains(getTrackerFluid(level, entity)) ? 0 : -9999;
        }
        else
        {
            BlockPos bp = entity.blockPosition();
            boolean fluid = fluids.contains(BuiltInRegistries.FLUID.getKey(getSource(level.getFluidState(bp).getType())));
            boolean fluidAbove = fluids.contains(BuiltInRegistries.FLUID.getKey(getSource(level.getFluidState(bp.above()).getType())));
            boolean fluidBelow = fluids.contains(BuiltInRegistries.FLUID.getKey(getSource(level.getFluidState(bp.below()).getType())));

            if (!fluid && !fluidAbove && !fluidBelow) return -9999;
            else return 0;
        }
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if(fluids.size() == 1 && !fluids.getFirst().getPath().equals("water"))
        {
            if(!translationOverride.isEmpty())
                return List.of(Component.translatable(translationOverride).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_TEXT_DARK)));
            else
                return List.of(Component.translatable("block." + fluids.getFirst().toLanguageKey()).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_TEXT_DARK)));
        }
        return super.getIndexHover(level, fp, player, context);
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.fluid");
    }

    @Override
    public int getSortPriority()
    {
        return 99;
    }

    @Override
    public Component getDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if(fluids.size() == 1 && fluids.getFirst().equals(Identifier.withDefaultNamespace("water"))) return Component.empty();
        return super.getDescription(level, fp, player, context);
    }

    @Override
    public int getColor(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return SCColors.GUIDE_TEXT_DARK;
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        //Fluid name / [hover]
        if (fluids.size() == 1)
            return Component.translatable("block." + fluids.getFirst().toLanguageKey());
        else
            return Component.translatable("gui.guide.hover");
    }

    @Override
    public boolean hasBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return fluids.size() > 1;
    }

    @Override
    public List<Component> getBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if(fluids.size() == 1) return List.of();
        List<Component> hover = new ArrayList<>();

        fluids.forEach((rl) -> hover.add(Component.translatable("block." + rl.toLanguageKey())));

        return hover;
    }

    public boolean hasWaterOrLava()
    {
        return fluids.contains(Identifier.withDefaultNamespace("water")) || fluids.contains(Identifier.withDefaultNamespace("lava"));
    }

    private static Fluid getSource(Fluid fluid)
    {
        if (fluid instanceof FlowingFluid flowingFluid)
        {
            return flowingFluid.getSource().getType();
        }

        return fluid;
    }

    public static final FluidRestriction LAVA = new FluidRestriction(Identifier.withDefaultNamespace("lava"), "fluid.starcatcher.lava");
    public static final FluidRestriction WATER = new FluidRestriction(Identifier.withDefaultNamespace("water"), "fluid.starcatcher.water");
    public static final FluidRestriction VOID = new FluidRestriction(Identifier.withDefaultNamespace("empty"), "fluid.starcatcher.void");
    public static final FluidRestriction AIR = new FluidRestriction(Identifier.withDefaultNamespace("empty"), "fluid.starcatcher.air");
    public static final FluidRestriction ACID = new FluidRestriction(Utils.rl("alexscaves", "acid"), "fluid.starcatcher.acid");
    public static final FluidRestriction PURPLE_SODA = new FluidRestriction(Utils.rl("alexscaves", "purple_soda"), "fluid.starcatcher.purple_soda");
}
