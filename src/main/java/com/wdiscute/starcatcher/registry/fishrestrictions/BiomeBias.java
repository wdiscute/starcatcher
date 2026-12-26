package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.utils.EntryOrTag;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class BiomeBias extends AbstractFishRestriction
{
    private final List<EntryOrTag<Biome>> biomes;
    private final int extraChance;

    public static final MapCodec<BiomeBias> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    EntryOrTag.codec(Registries.BIOME).listOf().fieldOf("biomes").forGetter(o -> o.biomes),
                    Codec.INT.fieldOf("extra_chance").forGetter(o -> o.extraChance),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BiomeBias::new));

    public BiomeBias(List<EntryOrTag<Biome>> biomes, int extraChance, String translationOverride)
    {
        super(translationOverride);
        this.biomes = biomes;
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
        return SCFishRestrictions.BIOME_BIAS;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);

        //check biomes around the bobber
        for (Holder<Biome> biome : BiomeRestriction.getNearbyBiomes(level, entity.blockPosition()))
        {
            if (biomes.stream().anyMatch(o -> o.matches(biome, registry)))
                return extraChance;
        }

        return 0;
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
            return List.of(Component.translatable("gui.guide.hover.biome.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Component.translatable("gui.guide.hover.biome.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_YELLOW)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.biome_bias");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (biomes.isEmpty())
            return Component.translatable("gui.guide.biomes.empty");

        //single biome name / biome tag name / [hover]
        if (biomes.size() == 1)
            return Tooltips.resolveTagsToComponentFromTranslationKey(biomes.get(0).getTranslation("biome"));
        else
            return Component.translatable("gui.guide.hover");
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> list = new ArrayList<>();

        list.add(Component.translatable("gui.guide.extra_chance", extraChance));
        list.add(Component.empty());
        list.addAll(BiomeRestriction.getBiomesHover(level, biomes, List.of()));

        return list;
    }
}
