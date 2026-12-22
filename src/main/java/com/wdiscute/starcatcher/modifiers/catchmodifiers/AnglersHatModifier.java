package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.compat.ReliquifiedArtifactsCompat;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.List;

public class AnglersHatModifier extends AbstractCatchModifier
{
    public static final MapCodec<AnglersHatModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, AnglersHatModifier::new));

    public AnglersHatModifier(String translationOverrider)
    {
        super(translationOverrider);
    }

    @Override
    public boolean isEnabled()
    {
        return ModList.get().isLoaded("reliquified_artifacts");
    }

    @Override
    public boolean forceAwardTreasure(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        if (completedTreasure) return false;
        return ReliquifiedArtifactsCompat.shouldAwardBonusTreasure(fbe.player);
    }

    @Override
    public List<ItemStack> addToFishedItems(FishingBobEntity fbe, FishProperties fp, int time, boolean perfectCatch, int hits, boolean completedTreasure)
    {
        //return if non-fish aka trophy/secret/extra
        if (!FishApi.isFish(fp)) return List.of();
        if (!fp.hasGuideEntry()) return List.of();

        //return if an entity is fished instead of the item
        if (fp.catchInfo().alwaysSpawnEntity()) return List.of();
        if (fbe.modifiers.stream().anyMatch(o -> o.forceSpawnEntity(fbe))) return List.of();

        return ReliquifiedArtifactsCompat.getBonusCatchItems(fbe, fp, perfectCatch);
    }

    @Override
    public void onSuccessfulMinigameCompletion(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits)
    {
        ReliquifiedArtifactsCompat.awardRelicXP(fbe.player, completedTreasure);
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("anglers_hat");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[AnglersHatModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
