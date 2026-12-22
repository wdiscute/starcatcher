package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CaughtFishRestriction extends AbstractFishRestriction
{
    private final List<ResourceLocation> fishes;

    public static final MapCodec<CaughtFishRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceLocation.CODEC.listOf().fieldOf("fishes").forGetter(o -> o.fishes),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, CaughtFishRestriction::new));

    public CaughtFishRestriction(ResourceLocation... fishes)
    {
        super("");
        this.fishes = List.of(fishes);
    }

    public CaughtFishRestriction(List<ResourceLocation> fishes, String translationOverride)
    {
        super(translationOverride);
        this.fishes = fishes;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.CAUGHT_FISH;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Player player = RarityCountRestriction.getPlayer(entity);
        if (player == null) return -9999;

        //every entry needs at least one real catch
        for (ResourceLocation rl : fishes)
        {
            if (!isCaught(rl, player)) return -9999;
        }

        return 0;
    }

    private static boolean isCaught(ResourceLocation rl, Player player)
    {
        Map<ResourceLocation, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);

        FishCaughtCounter counter = fishesCaught.get(rl);
        if (counter == null) return false;
        return counter.count() > 0;
    }

    //fish name, or ??? if not caught yet
    private static Component getFishName(ResourceLocation rl, Level level, Player player)
    {
        FishProperties fp = FishApi.getFP(level, rl);
        if (fp == null) return Component.translatable("gui.guide.not_caught_fish_name");

        if (!isCaught(rl, player) && SCConfig.HIDE_ENTRIES_UNTIL_FOUND.get())
            return Component.translatable("gui.guide.not_caught_fish_name");

        return fp.getDisplayName();
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        List<Component> list = new ArrayList<>();

        for (ResourceLocation rl : fishes)
        {
            //✅ Aurora
            //❌ ???
            if (isCaught(rl, player))
                list.add(Component.literal("✅ ").append(getFishName(rl, level, player)).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
            else
                list.add(Component.literal("❌ ").append(getFishName(rl, level, player)).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
        }

        return list;
    }

    @Override
    public MutableComponent getDescriptionPrefix()
    {
        return Component.translatable("gui.guide.caught_fish");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        //fish name / [hover]
        if (fishes.size() == 1)
            return getFishName(fishes.get(0), level, player).copy();
        else
            return Component.translatable("gui.guide.hover");
    }

    @Override
    public List<Component> getHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        if (fishes.size() == 1) return List.of();
        return getIndexHover(level, fp, player, context);
    }
}
