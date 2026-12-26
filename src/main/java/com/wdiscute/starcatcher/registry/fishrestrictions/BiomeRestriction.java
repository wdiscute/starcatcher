package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.EntryOrTag;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.nikdo53.neobackports.registry.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class BiomeRestriction extends AbstractFishRestriction
{
    private final List<EntryOrTag<Biome>> biomes;
    private final List<EntryOrTag<Biome>> blacklist;
    private final String hover;

    public static final MapCodec<BiomeRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    EntryOrTag.codec(Registries.BIOME).listOf()
                            .fieldOf("biomes")
                            .forGetter(o -> o.biomes),
                    EntryOrTag.codec(Registries.BIOME).listOf()
                            .fieldOf("blacklist")
                            .forGetter(o -> o.blacklist),
                    Codec.STRING.optionalFieldOf("hover_translation", "").forGetter(o -> o.hover),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, BiomeRestriction::new));

    public BiomeRestriction(List<EntryOrTag<Biome>> biomes, List<EntryOrTag<Biome>> blacklist, String hover, String translation)
    {
        super(translation);
        this.biomes = biomes;
        this.blacklist = blacklist;
        this.hover = hover;
    }

    @Override
    public int getSortPriority()
    {
        return -50;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.BIOME;
    }

    private static final BlockPos[] BPS = {
            new BlockPos(5, 0, 0),
            new BlockPos(-5, 0, 0),
            new BlockPos(0, 0, 5),
            new BlockPos(0, 0, -5)
    };

    //biomes around the last checked position
    private record NearbyBiomes(boolean isClientSide, ResourceKey<Level> dimension, long gameTime, BlockPos bp, List<Holder<Biome>> biomes)
    {
    }

    private static NearbyBiomes nearbyBiomes = null;

    static List<Holder<Biome>> getNearbyBiomes(Level level, BlockPos bp)
    {
        NearbyBiomes last = nearbyBiomes;

        //same position on the same tick
        if (last != null && last.isClientSide == level.isClientSide && last.gameTime == level.getGameTime()
            && last.bp.equals(bp) && last.dimension.equals(level.dimension()))
            return last.biomes;

        List<Holder<Biome>> list = new ArrayList<>();
        for (BlockPos offset : BPS)
            list.add(level.getBiome(bp.offset(offset)));

        nearbyBiomes = new NearbyBiomes(level.isClientSide, level.dimension(), level.getGameTime(), bp, list);
        return list;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);

        //check biomes around the bobber
        for (Holder<Biome> biome : getNearbyBiomes(level, entity.blockPosition()))
        {
            //if biomes contains biome and blacklist doesn't contain biome
            if ((biomes.isEmpty() || biomes.stream().anyMatch(o -> o.matches(biome, registry)))
                && blacklist.stream().noneMatch(o -> o.matches(biome, registry)))
                return 0;
        }

        return -9999;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (adjustChance(0, level, fp, player, ItemStack.EMPTY, Context.GUIDE_FISHES_HOVER) >= 0)
            return List.of(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.hover.biome.correct").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        else
            return List.of(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.hover.biome.incorrect").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.biome");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        //Biomes: ------
        if (biomes.isEmpty())
            return Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.biomes.empty");

        //
        if (biomes.size() == 1)
        {
            //single biome name / biome tag name / [hover]
            return Tooltips.resolveTagsToComponentFromTranslationKey(biomes.get(0).getTranslation("biome"));
        }
        else
        {
            return Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.hover");
        }
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (!this.hover.isEmpty()) return List.of(Tooltips.resolveTagsToComponentFromTranslationKey(this.hover));

        return getBiomesHover(level, biomes, blacklist);
    }

    //list of tags and list of biomes, including the ones from the tags, without repeated or blacklisted biomes
    static List<Component> getBiomesHover(Level level, List<EntryOrTag<Biome>> entries, List<EntryOrTag<Biome>> blacklist)
    {
        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);
        List<ResourceKey<Biome>> blacklisted = new ArrayList<>();
        EntryOrTag.getHolders(blacklist, registry).forEach(o -> blacklisted.add(o.getKey()));

        List<ResourceKey<Biome>> keys = new ArrayList<>();
        List<Component> list = new ArrayList<>();

        List<Component> tags = new ArrayList<>();
        List<Component> biomes = new ArrayList<>();

        tags.add(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.biome_tags").withStyle(ChatFormatting.BOLD));
        biomes.add(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.biome").withStyle(ChatFormatting.BOLD));

        for (EntryOrTag<Biome> eot : entries)
        {
            if (eot instanceof EntryOrTag.Tag<Biome> tag)
            {
                tags.add(Tooltips.resolveTagsToComponentFromTranslationKey(tag.getTranslation("biome")));

                //adds all biomes from tag into keys list
                tag.getHolders(registry).forEach(o -> keys.add(o.getKey()));
            }

            if (eot instanceof EntryOrTag.Entry<Biome> entry)
                keys.add(entry.key());
        }

        keys.stream().distinct().filter(o -> !blacklisted.contains(o)).forEach(o ->
                biomes.add(Tooltips.resolveTagsToComponentFromTranslationKey("biome." + o.location().toLanguageKey())));

        if (tags.size() > 1)
            list.addAll(tags);

        if (biomes.size() > 1)
        {
            //add empty line if there are tags
            if (!list.isEmpty())
                list.add(Component.empty());

            list.addAll(biomes);
        }

        return list;
    }

    @Override
    public boolean hasBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return !blacklist.isEmpty();
    }

    @Override
    public List<Component> getBlacklist(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> list = new ArrayList<>();

        List<Component> tags = new ArrayList<>();
        List<Component> biomes = new ArrayList<>();

        tags.add(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.blacklisted_biome_tags").withStyle(ChatFormatting.BOLD));
        biomes.add(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.blacklisted_biomes").withStyle(ChatFormatting.BOLD));

        for (EntryOrTag<Biome> eot : blacklist)
        {
            if (eot instanceof EntryOrTag.Tag<Biome> tag)
                tags.add(Tooltips.resolveTagsToComponentFromTranslationKey(tag.getTranslation("biome")));

            if (eot instanceof EntryOrTag.Entry<Biome> entry)
                biomes.add(Tooltips.resolveTagsToComponentFromTranslationKey(entry.getTranslation("biome")));
        }

        if (tags.size() > 1)
            list.addAll(tags);

        if (biomes.size() > 1)
            list.addAll(biomes);

        return list;
    }

    public BiomeRestriction biome(ResourceLocation biome)
    {
        biomes.add(new EntryOrTag.Entry<>(ResourceKey.create(Registries.BIOME, biome)));
        return this;
    }

    public BiomeRestriction tag(ResourceLocation tag)
    {
        biomes.add(new EntryOrTag.Tag<>(TagKey.create(Registries.BIOME, tag)));
        return this;
    }

    public BiomeRestriction blacklisted(ResourceLocation biome)
    {
        blacklist.add(new EntryOrTag.Entry<>(ResourceKey.create(Registries.BIOME, biome)));
        return this;
    }

    public BiomeRestriction blacklistedTag(ResourceLocation tag)
    {
        blacklist.add(new EntryOrTag.Tag<>(TagKey.create(Registries.BIOME, tag)));
        return this;
    }

    public BiomeRestriction hover(String hover)
    {
        return new BiomeRestriction(biomes, blacklist, hover, translationOverride);
    }

    public BiomeRestriction translation(String translation)
    {
        return new BiomeRestriction(biomes, blacklist, hover, translation);
    }

    public static BiomeRestriction empty()
    {
        return new BiomeRestriction(new ArrayList<>(), new ArrayList<>(), "", "");
    }

    public static final BiomeRestriction LAKES = empty()
            .blacklistedTag(SCTags.Biomes.IS_OCEAN)
            .blacklistedTag(SCTags.Biomes.IS_RIVER)
            .blacklistedTag(SCTags.Biomes.IS_MUSHROOM_FIELDS)
            .blacklistedTag(SCTags.Biomes.IS_COLD_LAKE)
            .blacklistedTag(SCTags.Biomes.IS_WARM_LAKE)
            .blacklistedTag(SCTags.Biomes.IS_CHERRY_GROVE)
            .hover("gui.guide.lakes.hover")
            .translation("gui.guide.lakes");

    public static final BiomeRestriction WARM_LAKES = empty()
            .tag(SCTags.Biomes.IS_WARM_LAKE);

    public static final BiomeRestriction COLD_LAKES = empty()
            .tag(SCTags.Biomes.IS_COLD_LAKE);

    public static final BiomeRestriction ICE_SPIKES = empty()
            .tag(SCTags.Biomes.IS_ICE_SPIKES);

    public static final BiomeRestriction FLOWER_FOREST = empty()
            .tag(SCTags.Biomes.IS_FLOWER_FOREST);

    public static final BiomeRestriction SUNFLOWER_PLAINS = empty()
            .tag(SCTags.Biomes.IS_SUNFLOWER_PLAINS);

    public static final BiomeRestriction SWAMP_ONLY = empty()
            .tag(SCTags.Biomes.IS_NORMAL_SWAMP);

    public static final BiomeRestriction BAMBOO_JUNGLE = empty()
                .tag(SCTags.Biomes.IS_BAMBOO_JUNGLE);

    public static final BiomeRestriction LUSH_CAVES = empty()
                .tag(SCTags.Biomes.IS_LUSH_CAVES);

    public static final BiomeRestriction UNDERGROUND = empty()
                .blacklistedTag(SCTags.Biomes.IS_DRIPSTONE_CAVES)
                .blacklistedTag(SCTags.Biomes.IS_LUSH_CAVES)
                .blacklistedTag(SCTags.Biomes.IS_DEEP_DARK)
                .translation("gui.guide.caves")
                ;

    public static final BiomeRestriction DRIPSTONE_CAVES = empty()
                .tag(SCTags.Biomes.IS_DRIPSTONE_CAVES);

    public static final BiomeRestriction DEEP_DARK = empty()
                .tag(SCTags.Biomes.IS_DEEP_DARK);

    public static final BiomeRestriction FROZEN_OCEAN = empty()
                .tag(SCTags.Biomes.IS_FROZEN_OCEAN);

    public static final BiomeRestriction ALL_OCEANS = empty()
                .tag(SCTags.Biomes.IS_OCEAN);

    public static final BiomeRestriction NORMAL_OCEANS = empty()
                .tag(SCTags.Biomes.IS_NORMAL_OCEAN);

    public static final BiomeRestriction LUKEWARM_OCEAN = empty()
                .tag(SCTags.Biomes.IS_LUKEWARM_OCEAN);

    public static final BiomeRestriction COLD_AND_LUKEWARM_OCEAN = empty()
                .tag(SCTags.Biomes.IS_LUKEWARM_OCEAN)
                .tag(SCTags.Biomes.IS_FROZEN_OCEAN);

    public static final BiomeRestriction WARM_OCEANS = empty()
                .tag(SCTags.Biomes.IS_WARM_OCEAN);

    public static final BiomeRestriction DEEP_OCEANS = empty()
                .tag(SCTags.Biomes.IS_DEEP_OCEAN);

    public static final BiomeRestriction COLD_RIVERS = empty()
                .tag(SCTags.Biomes.IS_COLD_RIVER);

    public static final BiomeRestriction RIVERS = empty()
                .tag(SCTags.Biomes.IS_RIVER)
                .blacklistedTag(SCTags.Biomes.IS_COLD_RIVER);

    public static final BiomeRestriction SAVANNAS = empty()
                .tag(SCTags.Biomes.IS_SAVANNA);

    public static final BiomeRestriction BEACHES = empty()
                .tag(SCTags.Biomes.IS_BEACH);

    public static final BiomeRestriction MUSHROOM_FIELDS = empty()
                .tag(SCTags.Biomes.IS_MUSHROOM_FIELDS);

    public static final BiomeRestriction JUNGLES = empty()
                .tag(SCTags.Biomes.IS_JUNGLE);

    public static final BiomeRestriction TAIGAS = empty()
                .tag(SCTags.Biomes.IS_TAIGA);

    public static final BiomeRestriction CHERRY_GROVES = empty()
                .tag(SCTags.Biomes.IS_CHERRY_GROVE);

    public static final BiomeRestriction JUNGLES_AND_SWAMPS = empty()
                .tag(SCTags.Biomes.IS_JUNGLE)
                .tag(SCTags.Biomes.IS_SWAMP);

    public static final BiomeRestriction SWAMPS = empty()
                .tag(SCTags.Biomes.IS_SWAMP);

    public static final BiomeRestriction MANGROVE_SWAMP = empty()
                .tag(SCTags.Biomes.IS_MANGROVE_SWAMP);

    public static final BiomeRestriction DARK_FOREST = empty()
                .tag(SCTags.Biomes.IS_DARK_FOREST);

    public static final BiomeRestriction FOREST = empty()
                .tag(SCTags.Biomes.IS_FOREST);

    public static final BiomeRestriction LUSH_CAVES_AND_JUNGLES = empty()
                .tag(SCTags.Biomes.IS_LUSH_CAVES)
                .tag(SCTags.Biomes.IS_JUNGLE);

    public static final BiomeRestriction CRIMSON_FOREST = empty()
                .tag(SCTags.Biomes.IS_CRIMSON_FOREST);

    public static final BiomeRestriction WARPED_FOREST = empty()
                .tag(SCTags.Biomes.IS_WARPED_FOREST);

    public static final BiomeRestriction SOUL_SAND_VALLEY = empty()
                .tag(SCTags.Biomes.IS_SOUL_SAND_VALLEY);

    public static final BiomeRestriction BASALT_DELTAS = empty()
                .tag(SCTags.Biomes.IS_BASALT_DELTAS);

    public static final BiomeRestriction OUTER_ISLANDS = empty()
                .tag(SCTags.Biomes.IS_END)
                .blacklistedTag(SCTags.Biomes.IS_END_MAIN_ISLAND)
                .translation("gui.guide.outer_end_islands");

}
