package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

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

        Map<ResourceLocation, FishCaughtCounter> fishesCaught = SCDataAttachments.get(player, SCDataAttachments.FISHING_GUIDE).fishesCaught;

        //every entry needs at least one real catch
        for (ResourceLocation rl : fishes)
        {
            FishCaughtCounter counter = fishesCaught.get(rl);
            if (counter == null) return -9999;
            if (counter.count() < 1) return -9999;
        }

        return 0;
    }
}
