package com.wdiscute.starcatcher.datagen.fish;

import com.mojang.datafixers.util.Pair;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.CreateFishCondition;
import com.wdiscute.starcatcher.datagen.DGSCDataGenerators;
import com.wdiscute.starcatcher.datagen.fish.compat.*;
import com.wdiscute.starcatcher.fish.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public class DGSCFishProperties extends DatapackBuiltinEntriesProvider
{
    public DGSCFishProperties(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries)
    {
        super(
                output,
                registries,
                DGSCDataGenerators.BUILDER,
                Set.of(
                        "minecraft",

                        Starcatcher.MOD_ID,

                        "create",

                        "tide",
                        "netherdepthsupgrade",
                        "aquaculture",
                        "unusualfishmod",
                        "fishofthieves",
                        "upgrade_aquatic",
                        "spawn",
                        "crittersandcompanions",
                        "environmental"
                )
        );
    }

    @Override
    public void registerConditions(BiConsumer<ResourceKey<?>, ICondition> consumer)
    {
        //null context = only collect conditions, can run at the same time as the real bootstrap
        bootstrap(null);
        conditionsFps.forEach(pair -> consumer.accept(pair.getFirst(), pair.getSecond().equals("create") ? new CreateFishCondition() : new ModLoadedCondition(pair.getSecond())));

        super.registerConditions(consumer);
    }

    static List<Pair<ResourceKey<FishProperties>, String>> conditionsFps = new ArrayList<>();

    public static final List<String> MODS_TO_ACTUALLY_DATAGEN =
            List.of(
                    "minecraft",
                    "starcatcher",

                    //replace line under with the mod
                    ""


                    , ""
            );

    public static void bootstrap(@Nullable BootstapContext<FishProperties> context)
    {
        //vanilla
        DGTrophies.bootstrap(context);
        DGMinecraftFishes.bootstrap(context);

        //starcatcher
        DGStarcatcherFishes.bootstrap(context);

        //starcatcher compat
        DGCreateFishes.bootstrap(context);

        //compat
        DGTideFishes.bootstrap(context);
        DGNetherDepthsUpgradeFishes.bootstrap(context);
        DGAquacultureFishes.bootstrap(context);
        DGUnusualFishFishes.bootstrap(context);
        DGFishOfThievesFishes.bootstrap(context);
        DGUpgradeAquaticFishes.bootstrap(context);
        DGSpawnFishes.bootstrap(context);
        DGCrittersAndCompanionsFishes.bootstrap(context);
        DGEnvironmentalFishes.bootstrap(context);

        //conditions pass doesnt add anything, dont touch the lists the real bootstrap is filling
        if (context == null)
            return;

        FishRegistration.ALL_FISHABLE.sort(Comparator.comparing(o -> o.catchInfo().fish().identifier().toLanguageKey()));
        FishRegistration.STARCATCHER_FISHABLE.sort(Comparator.comparing(o -> o.catchInfo().fish().identifier().toLanguageKey()));
        FishRegistration.ALL_FISHABLE_MAP = FishRegistration.ALL_FISHABLE_MAP.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(
                        Comparator.comparing(o -> o.catchInfo().fish().identifier().toLanguageKey())
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    @Override
    public String getName()
    {
        return "FishingProperties";
    }
}
