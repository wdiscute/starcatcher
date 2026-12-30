package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredHolder;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public interface SCFishRestrictions
{
    DeferredRegisterTyped<AbstractFishRestriction> REGISTRY =
            DeferredRegisterTyped.create(Starcatcher.FISH_RESTRICTIONS, Starcatcher.MOD_ID);


    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> EMPTY =
            registerFishRestriction("empty", () -> new EmptyRestriction(""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> DIMENSION =
            registerFishRestriction("dimension", () -> new DimensionRestriction("", ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> BIOME =
            registerFishRestriction("biome", () -> new BiomeRestriction(List.of(), List.of(), "", ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> BIOME_BIAS =
            registerFishRestriction("biome_bias", () -> new BiomeBias(List.of(), 0, ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> BAIT =
            registerFishRestriction("bait", () -> new BaitRestriction(Map.of(), false,""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> FLUID =
            registerFishRestriction("fluid", FluidRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> ELEVATION_RESTRICTION =
            registerFishRestriction("elevation_restriction", ElevationRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> LIGHT_LEVEL_RESTRICTION =
            registerFishRestriction("light_level_restriction", LightLevelRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> ELEVATION_BIAS =
            registerFishRestriction("elevation_bias", ElevationBias::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> WEATHER =
            registerFishRestriction("weather_restriction", () -> new WeatherRestriction(WeatherRestriction.Weather.RAIN, ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> DAYTIME_RESTRICTION =
            registerFishRestriction("daytime_restriction", () -> new DaytimeRestriction(List.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> DAYTIME_BIAS =
            registerFishRestriction("daytime_bias", DaytimeBias::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> MOON_PHASE =
            registerFishRestriction("moon_phase", () -> new MoonPhaseRestriction(List.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> LUCK_RESTRICTION =
            registerFishRestriction("luck_restriction", () -> new LuckRestriction(0, ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> SEASON =
            registerFishRestriction("season", () -> new SeasonRestriction(Map.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> MAX_CATCH_LIMIT =
            registerFishRestriction("caught_limit", CaughtLimitRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> RARITY_COUNT_RESTRICTION =
            registerFishRestriction("rarity_count", RarityCountRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> CHANCE_RESTRICTION =
            registerFishRestriction("percentage_chance", ChancePercentageRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> STRUCTURE_RESTRICTION =
            registerFishRestriction("structure_restriction", () -> new StructureRestriction(List.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> SCORE_RESTRICTION =
            registerFishRestriction("score_restriction", ScoreRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> CAUGHT_FISH =
            registerFishRestriction("caught_fish", () -> new CaughtFishRestriction(List.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> ADVANCEMENT =
            registerFishRestriction("advancement", () -> new AdvancementRestriction(Starcatcher.rl("root"), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> MORA_JAI_COUNT =
            registerFishRestriction("mora_jai_count", () -> new MoraJaiCountRestriction(0, ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> POSITION_RESTRICTION =
            registerFishRestriction("position_restriction", PositionRestriction::new);

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> ANY_OF =
            registerFishRestriction("any_of", () -> new AnyOfRestriction(List.of(), ""));

    DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> NONE_OF =
            registerFishRestriction("none_of", () -> new NoneOfRestriction(List.of(), ""));

    static DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> registerFishRestriction(String name, Supplier<AbstractFishRestriction> sup)
    {
        return REGISTRY.register(name, sup);
    }

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
