package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class DGSCBiomeTagsProvider extends BiomeTagsProvider
{
    public DGSCBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(output, lookupProvider, Starcatcher.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        this.tag(create(SCTags.Biomes.IS_BEACH))
                .addOptionalTag(BiomeTags.IS_BEACH)
                .addOptionalTag(Tags.Biomes.IS_BEACH)
        ;

        this.tag(create(SCTags.Biomes.IS_WARPED_FOREST))
                .addOptional(Biomes.WARPED_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_SOUL_SAND_VALLEY))
                .addOptional(Biomes.SOUL_SAND_VALLEY)
        ;

        this.tag(create(SCTags.Biomes.IS_BASALT_DELTAS))
                .addOptional(Biomes.BASALT_DELTAS)
        ;

        this.tag(create(SCTags.Biomes.IS_CRIMSON_FOREST))
                .addOptional(Biomes.CRIMSON_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_BIRCH_FOREST))
                .addOptionalTag(Tags.Biomes.IS_BIRCH_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_CHERRY_GROVE))
                .addOptional(Biomes.CHERRY_GROVE);

        this.tag(create(SCTags.Biomes.IS_COLD_LAKE))
                .addOptional(Biomes.SNOWY_TAIGA)
                .addOptional(Biomes.SNOWY_BEACH)
                .addOptional(Biomes.SNOWY_PLAINS)
                .addOptional(Biomes.SNOWY_SLOPES)
                .addOptional(Biomes.ICE_SPIKES)
                .addOptional(Biomes.FROZEN_PEAKS)
                .addOptional(Biomes.JAGGED_PEAKS)
        ;

        this.tag(create(SCTags.Biomes.IS_FROZEN_OCEAN))
                .addOptional(Biomes.FROZEN_OCEAN)
                .addOptional(Biomes.DEEP_FROZEN_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_COLD_RIVER))
                .addOptional(Biomes.FROZEN_RIVER)
                .addOptional(Biomes.SNOWY_BEACH)
        ;

        this.tag(create(SCTags.Biomes.IS_DARK_FOREST))
                .addOptional(Biomes.DARK_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_DEEP_OCEAN))
                .addOptionalTag(BiomeTags.IS_DEEP_OCEAN)
                .addOptionalTag(Tags.Biomes.IS_DEEP_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_LUKEWARM_OCEAN))
                .addOptional(Biomes.LUKEWARM_OCEAN)
                .addOptional(Biomes.DEEP_LUKEWARM_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_MUSHROOM_FIELDS))
                .addOptionalTag(Tags.Biomes.IS_MUSHROOM)
        ;

        this.tag(create(SCTags.Biomes.IS_NORMAL_OCEAN))
                .addOptional(Biomes.LUKEWARM_OCEAN)
                .addOptional(Biomes.DEEP_LUKEWARM_OCEAN)
                .addOptional(Biomes.COLD_OCEAN)
                .addOptional(Biomes.DEEP_COLD_OCEAN)
                .addOptional(Biomes.OCEAN)
                .addOptional(Biomes.DEEP_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_OCEAN))
                .addOptionalTag(BiomeTags.IS_OCEAN)
                .addOptional(ResourceKey.create(Registries.BIOME, Utils.rl("tfc", "deep_ocean")))
                .addOptional(ResourceKey.create(Registries.BIOME, Utils.rl("tfc", "deep_ocean_trench")))
                .addOptional(ResourceKey.create(Registries.BIOME, Utils.rl("tfc", "ocean")))
                .addOptional(ResourceKey.create(Registries.BIOME, Utils.rl("tfc", "ocean_reef")))
        ;

        this.tag(create(SCTags.Biomes.IS_RIVER))
                .addOptionalTag(BiomeTags.IS_RIVER)
                .addOptionalTag(create(Utils.rl("tfc", "river")))
        ;

        this.tag(create(SCTags.Biomes.IS_SWAMP))
                .addOptionalTag(Tags.Biomes.IS_SWAMP)
        ;

        this.tag(create(SCTags.Biomes.IS_WARM_LAKE))
                .addOptionalTag(Tags.Biomes.IS_DESERT)
                .addOptionalTag(Tags.Biomes.IS_BADLANDS)
        ;

        this.tag(create(SCTags.Biomes.IS_WARM_OCEAN))
                .addOptional(Biomes.WARM_OCEAN)
                .addOptional(Biomes.LUKEWARM_OCEAN)
                .addOptional(Biomes.DEEP_LUKEWARM_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_WARM_RIVER))
                .addOptional(Biomes.RIVER)
        ;

        this.tag(create(SCTags.Biomes.IS_COLD_OCEAN))
                .addOptional(Biomes.COLD_OCEAN)
                .addOptional(Biomes.DEEP_COLD_OCEAN)
        ;

        this.tag(create(SCTags.Biomes.IS_ICE_SPIKES))
                .addOptional(Biomes.ICE_SPIKES)
        ;

        this.tag(create(SCTags.Biomes.IS_NORMAL_SWAMP))
                .addOptional(Biomes.SWAMP)
        ;

        this.tag(create(SCTags.Biomes.IS_MANGROVE_SWAMP))
                .addOptional(Biomes.MANGROVE_SWAMP)
        ;

        this.tag(create(SCTags.Biomes.IS_SUNFLOWER_PLAINS))
                .addOptional(Biomes.SUNFLOWER_PLAINS)
        ;

        this.tag(create(SCTags.Biomes.IS_SAVANNA))
                .addOptionalTag(BiomeTags.IS_SAVANNA)
        ;

        this.tag(create(SCTags.Biomes.IS_TAIGA))
                .addOptionalTag(BiomeTags.IS_TAIGA)
        ;

        this.tag(create(SCTags.Biomes.IS_FOREST))
                .addOptionalTag(BiomeTags.IS_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_FLOWER_FOREST))
                .addOptionalTag(Tags.Biomes.IS_FLOWER_FOREST)
        ;

        this.tag(create(SCTags.Biomes.IS_PALE_GARDEN))
                .addOptional(Biomes.PALE_GARDEN)
        ;

        this.tag(create(SCTags.Biomes.IS_JUNGLE))
                .addOptionalTag(BiomeTags.IS_JUNGLE)
        ;

        this.tag(create(SCTags.Biomes.IS_BAMBOO_JUNGLE))
                .addOptional(Biomes.BAMBOO_JUNGLE)
        ;

        this.tag(create(SCTags.Biomes.IS_LUSH_CAVES))
                .addOptional(Biomes.LUSH_CAVES)
        ;

        this.tag(create(SCTags.Biomes.IS_DRIPSTONE_CAVES))
                .addOptional(Biomes.DRIPSTONE_CAVES)
        ;

        this.tag(create(SCTags.Biomes.IS_DEEP_DARK))
                .addOptional(Biomes.DEEP_DARK)
        ;

        this.tag(create(SCTags.Biomes.IS_END))
                .addOptionalTag(BiomeTags.IS_END)
        ;

        this.tag(create(SCTags.Biomes.IS_END_MAIN_ISLAND))
                .addOptional(Biomes.THE_END)
        ;

    }

    private static TagKey<Biome> create(Identifier rl)
    {
        return TagKey.create(Registries.BIOME, rl);
    }
}
