package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.utils.StringRepresentableAutoForEnums;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class RarityCountRestriction extends AbstractFishRestriction
{
    private final List<RarityCount> rarityCount;

    public static final MapCodec<RarityCountRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    RarityCount.CODEC.listOf().fieldOf("rarities").forGetter(o -> o.rarityCount),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, RarityCountRestriction::new));


    public record RarityCount(Rarity rarity, int count, CountType countType)
    {

        public static final Codec<RarityCount> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Rarity.CODEC.optionalFieldOf("rarity", Rarity.NONE).forGetter(RarityCount::rarity),
                        Codec.INT.optionalFieldOf("count", 0).forGetter(RarityCount::count),
                        CountType.CODEC.fieldOf("count_type").forGetter(RarityCount::countType)
                ).apply(instance, RarityCount::new));

        public enum CountType implements StringRepresentableAutoForEnums
        {
            ALL,
            UNIQUE,
            TOTAL;

            public static final Codec<CountType> CODEC = StringRepresentable.fromEnum(CountType::values);
        }
    }

    public RarityCountRestriction(RarityCount... rarityCount)
    {
        super("");
        this.rarityCount = List.of(rarityCount);
    }

    public RarityCountRestriction(List<RarityCount> rarityCount, String translationOverride)
    {
        super(translationOverride);
        this.rarityCount = rarityCount;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.RARITY_COUNT_RESTRICTION;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Player player = getPlayer(entity);

        //no player to check progress against, fish entities are not restricted but anything else is
        if (player == null)
            return context.equals(Context.FISH_ENTITY) ? 0 : -9999;

        Map<RarityCount.CountType, Map<Rarity, Pair<Integer, Integer>>> maps = new HashMap<>();

        for (RarityCount rc : rarityCount)
        {
            if (!isRarityCountRequirementMet(rc, getMap(maps, rc.countType, player))) return -9999;
        }

        return 0;
    }

    static @Nullable Player getPlayer(Entity entity)
    {
        if (entity instanceof FishingBobEntity fbe) return fbe.player;
        if (entity instanceof Player player) return player;
        return null;
    }

    //only builds the counts once per count type
    static Map<Rarity, Pair<Integer, Integer>> getMap(Map<RarityCount.CountType, Map<Rarity, Pair<Integer, Integer>>> maps, RarityCount.CountType type, Player player)
    {
        return maps.computeIfAbsent(type, o -> getFishesCaughtCountMap(o, player));
    }

    //first is how many the player has, second is how many exist
    static Map<Rarity, Pair<Integer, Integer>> getFishesCaughtCountMap(RarityCount.CountType type, Player player)
    {
        Level level = player.level();

        Map<ResourceLocation, FishCaughtCounter> fishesCaught = SCDataAttachments.get(player, SCDataAttachments.FISHING_GUIDE).fishesCaught;
        var registry = FishApi.getRegistry(level);
        List<FishProperties> allFishes = FishApi.getFishes(level).stream().filter(FishProperties::hasGuideEntry).filter(o -> !o.catchInfo().alwaysSpawnEntity()).toList();
        Map<Rarity, Pair<Integer, Integer>> map = new HashMap<>();

        //populate default map with all rarities and [0, 0]
        Arrays.stream(Rarity.values()).forEach(o -> map.put(o, new Pair<>(0, 0)));

        for (FishProperties fp : allFishes)
        {
            FishCaughtCounter counter = fishesCaught.get(registry.getKey(fp));
            int playerCount = 0;
            boolean golden = false;

            if (counter != null)
            {
                //total counts every catch, all and unique count each fish once
                playerCount = type == RarityCount.CountType.TOTAL ? counter.count() : 1;
                golden = counter.goldenCatches() > 0;
            }

            addToMap(map, Rarity.NONE, playerCount);

            //only whether a fish was ever caught golden is saved, so golden always counts each fish once
            addToMap(map, Rarity.GOLDEN, golden ? 1 : 0);

            //none and golden were already counted above
            if (fp.rarity() != Rarity.NONE && fp.rarity() != Rarity.GOLDEN)
                addToMap(map, fp.rarity(), playerCount);
        }

        return map;
    }

    private static void addToMap(Map<Rarity, Pair<Integer, Integer>> map, Rarity rarity, int playerCount)
    {
        Pair<Integer, Integer> current = map.get(rarity);
        map.put(rarity, Pair.of(current.getFirst() + playerCount, current.getSecond() + 1));
    }

    public static boolean isRarityCountRequirementMet(RarityCount rarityCount, Map<Rarity, Pair<Integer, Integer>> map)
    {
        Pair<Integer, Integer> counts = map.get(rarityCount.rarity);

        //all needs every fish of that rarity
        if (rarityCount.countType == RarityCount.CountType.ALL)
            return counts.getFirst() >= counts.getSecond();

        //if countRequired is more than count player has
        return rarityCount.count <= counts.getFirst();
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> hover = new ArrayList<>();
        Map<RarityCount.CountType, Map<Rarity, Pair<Integer, Integer>>> maps = new HashMap<>();

        for (RarityCount rc : rarityCount)
        {
            var map = getMap(maps, rc.countType, player);
            hover.add(getSingleEntryShortDescription(rc, map)
                    .withColor(isRarityCountRequirementMet(rc, map) ? SCColors.GUIDE_GREEN : SCColors.GUIDE_RED));
        }

        return hover;
    }

    @Override
    public int getColor(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return adjustChance(0, level, fp, player, ItemStack.EMPTY, context) >= 0 ? SCColors.GUIDE_GREEN : SCColors.GUIDE_RED;
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (rarityCount.size() == 1)
        {
            RarityCount rc = rarityCount.get(0);
            var map = getFishesCaughtCountMap(rc.countType, player);
            return getSingleEntryShortDescription(rc, map)
                    .withStyle(Style.EMPTY.withColor(isRarityCountRequirementMet(rc, map) ? SCColors.GUIDE_GREEN : SCColors.GUIDE_RED));
        }
        else
        {
            return Component.translatable("gui.guide.hover");
        }
    }

    MutableComponent getSingleEntryShortDescription(RarityCount rc, Map<Rarity, Pair<Integer, Integer>> map)
    {
        Pair<Integer, Integer> counts = map.get(rc.rarity);
        String rarity = rc.rarity.equals(Rarity.NONE) ? "" : " " + rc.rarity.getSerializedName();

        if (rc.countType.equals(RarityCount.CountType.ALL))
            return Component.translatable("gui.guide.rarity_count.all", counts.getFirst() + "/" + counts.getSecond() + rarity);

        return Component.translatable("gui.guide.rarity_count.single",
                Component.literal(counts.getFirst() + "/" + rc.count + " ")
                        .append(Component.translatable("gui.guide.rarity_count.type." + rc.countType.getSerializedName()))
                        .append(rarity));
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (rarityCount.size() == 1) return List.of();
        List<Component> hover = new ArrayList<>();
        Map<RarityCount.CountType, Map<Rarity, Pair<Integer, Integer>>> maps = new HashMap<>();

        rarityCount.forEach(o -> hover.add(getSingleEntryShortDescription(o, getMap(maps, o.countType, player))));

        return hover;
    }
}
