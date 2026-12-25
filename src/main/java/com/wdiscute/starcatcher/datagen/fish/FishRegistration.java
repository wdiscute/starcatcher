package com.wdiscute.starcatcher.datagen.fish;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.CreateCompat;
import com.wdiscute.starcatcher.compat.CreateFishCondition;
import com.wdiscute.starcatcher.fish.CatchInfo;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.BurnOnMissModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingCherryLeavesModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingSnowModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FallingSporesModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.FirefliesModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.MyceliumParticlesModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.TeleportModifier;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.fishrestrictions.*;
import com.wdiscute.starcatcher.registry.items.StarcaughtBucket;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.NeoForgeConditions;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FishRegistration
{
    public static Map<ResourceKey<FishProperties>, FishProperties> ALL_FISHABLE = new LinkedHashMap<>();
    public static Map<FishProperties, Identifier> ALL_FISHABLE_MAP = new HashMap<>();
    public static Map<ResourceKey<FishProperties>, FishProperties> STARCATCHER_FISHABLE = new LinkedHashMap<>();

    //apply fp specific stuff and register
    public static void register(BootstrapContext<FishProperties> context, FishProperties fp)
    {
        register(context, fp, "");
    }

    public static void register(BootstrapContext<FishProperties> context, FishProperties input, String requiredModId)
    {
        FishProperties fp = prepare(input);
        registerInternal(context, key(fp), fp, requiredModId);
    }

    //register without applying fp specific stuff
    public static void registerRaw(BootstrapContext<FishProperties> context, ResourceKey<FishProperties> key, FishProperties properties, String requiredModId)
    {
        registerInternal(context, key, properties, requiredModId);
    }

    public static void registerRaw(BootstrapContext<FishProperties> context, ResourceKey<FishProperties> key, FishProperties properties)
    {
        registerInternal(context, key, properties, "");
    }

    private static void registerInternal(BootstrapContext<FishProperties> context,
                                         ResourceKey<FishProperties> key,
                                         FishProperties fp,
                                         String requiredModId)
    {
        if (fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH) && fp.restrictions().stream().noneMatch(o -> o instanceof FluidRestriction))
            throw new IllegalStateException("No Fluid Restriction found for " + fp);

        //add to lists and maps
        ALL_FISHABLE.put(key, fp);
        ALL_FISHABLE_MAP.put(fp, key.identifier());
        //add every starcatcher fish that is not trash to STARCATCHER_FISHABLE tag
        if (fp.catchInfo().fish().identifier().getNamespace().equals("starcatcher") && fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH) && !fp.rarity().equals(Rarity.TRASH))
            STARCATCHER_FISHABLE.put(key, fp);

        if (DGSCFishProperties.MODS_TO_ACTUALLY_DATAGEN.contains(requiredModId))
        {
            if (requiredModId.isEmpty())
                context.register(key, fp);
            else if (requiredModId.equals("create"))
                context.register(key, fp, new CreateFishCondition());
            else
                context.register(key, fp, NeoForgeConditions.modLoaded(requiredModId));
        }
    }

    private static FishProperties prepare(FishProperties fp)
    {
        fp = sortRestrictions(fp);
        fp = applyModifiers(fp);
        fp = applyStarcaughtLogic(fp);
        fp = applyChanceModifiers(fp);
        fp = applyLegendaryBait(fp);
        return fp;
    }

    private static FishProperties applyModifiers(FishProperties fp)
    {
        if (fp.restrictions().stream().anyMatch(o -> o.equals(FluidRestriction.LAVA)))
            return fp.withDifficulty(fp.dif().addModifier(new BurnOnMissModifier(40, 10, 20, "")));

        if (fp.restrictions().stream().anyMatch(o -> o.equals(DimensionRestriction.END)))
            return fp.withDifficulty(fp.dif().addModifier(new TeleportModifier("")));

        if (fp.restrictions().stream().anyMatch(o -> o.equals(BiomeRestriction.CHERRY_GROVES)))
            return fp.withDifficulty(fp.dif().addModifier(new FallingCherryLeavesModifier(0.1f, "")));

        if (fp.restrictions().stream().anyMatch(o -> o.equals(BiomeRestriction.LUSH_CAVES)))
            return fp.withDifficulty(fp.dif().addModifier(new FallingSporesModifier(0.03f, "")));

        List<BiomeRestriction> coldBiomes = List.of(BiomeRestriction.COLD_LAKES, BiomeRestriction.COLD_RIVERS, BiomeRestriction.ICE_SPIKES, BiomeRestriction.FROZEN_OCEAN);
        if (fp.restrictions().stream().anyMatch(coldBiomes::contains))
            return fp.withDifficulty(fp.dif().addModifier(new FallingSnowModifier(0.2f, "")));

        if (fp.restrictions().stream().anyMatch(o -> o.equals(BiomeRestriction.SWAMPS)))
            return fp.withDifficulty(fp.dif().addModifier(new FirefliesModifier(0.06f, "")));

        if (fp.restrictions().stream().anyMatch(o -> o.equals(BiomeRestriction.MUSHROOM_FIELDS)))
            return fp.withDifficulty(fp.dif().addModifier(new MyceliumParticlesModifier(0.02f, "")));

        return fp;
    }

    private static FishProperties applyLegendaryBait(FishProperties fp)
    {
        if (fp.rarity().equals(Rarity.LEGENDARY) && fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH) && fp.restrictions().stream().noneMatch(o -> o.equals(BaitRestriction.LEGENDARY_BAIT)))
        {
            fp = fp.withRestrictions(fp.restrictions().stream().filter(o -> !(o instanceof BaitRestriction)).toList());
            fp = fp.addRestriction(BaitRestriction.LEGENDARY_BAIT);
        }
        return fp;
    }

    private static FishProperties applyChanceModifiers(FishProperties fp)
    {
        int chance = fp.baseChance();

        if (fp.restrictions().stream().anyMatch(o -> o.equals(WeatherRestriction.CLEAR)))
            chance += 1;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(WeatherRestriction.RAIN)))
            chance += 5;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(WeatherRestriction.THUNDER)))
            chance += 20;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(DaytimeRestriction.DAY)))
            chance += 1;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(DaytimeRestriction.NOON)))
            chance += 15;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(DaytimeRestriction.NIGHT)))
            chance += 5;

        if (fp.restrictions().stream().anyMatch(o -> o.equals(DaytimeRestriction.MIDNIGHT)))
            chance += 15;

        if (fp.restrictions().stream().anyMatch(o -> o instanceof MoonPhaseRestriction))
            chance += 20;

        if (fp.rarity().equals(Rarity.TRASH))
            chance = (int) (chance * 0.5f);

        return fp.withBaseChance(chance);
    }

    private static FishProperties sortRestrictions(FishProperties fp)
    {
        return fp.withRestrictions(fp.restrictions().stream().sorted().toList());
    }

    private static FishProperties applyStarcaughtLogic(FishProperties fp)
    {
        Item fish = fp.catchInfo().fish().toItem();

        boolean isBucketable = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().map(e -> e.getDelegate().value()).anyMatch(e -> e.equals(fish));

        if (isBucketable && fp.catchInfo().fishEntryType() == CatchInfo.FishEntryType.FISH)
        {
            fp = fp.withCatchInfo(fp.catchInfo().withBucket(new MaybeStack(StarcaughtBucket.getBucketForStack(fish))));

            fp = fp.withCatchInfo(fp.catchInfo().withEntityToSpawn(SCEntities.FISH));
        }

        return fp;
    }

    public static ResourceKey<FishProperties> key(Identifier id)
    {
        return ResourceKey.create(Starcatcher.FISH_REGISTRY_KEY, id);
    }

    public static ResourceKey<FishProperties> key(FishProperties fp)
    {
        //if starcatcher create compat fish, make key have create instead
        if (CreateCompat.CREATE_COMPAT_FISH.stream().anyMatch(o -> fp.catchInfo().fish().identifier().equals(o.getId())))
            return ResourceKey.create(Starcatcher.FISH_REGISTRY_KEY, Utils.rl("create", fp.catchInfo().fish().identifier().getPath()));

        //mora jai boxes use the id of the item inside
        if (fp.catchInfo().fish().patch().isPatched(SCDataComponents.MORA_JAI_TREASURE.get()))
            return key(fp.catchInfo().fish().patch().getPatch(SCDataComponents.MORA_JAI_TREASURE.get()).getFirst().identifier());

        return ResourceKey.create(Starcatcher.FISH_REGISTRY_KEY, fp.catchInfo().fish().identifier());
    }

    public static ResourceKey<FishProperties> key(String string)
    {
        return ResourceKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl(string));
    }
}
