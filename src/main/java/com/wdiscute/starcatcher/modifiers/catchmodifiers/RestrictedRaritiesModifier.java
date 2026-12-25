package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class RestrictedRaritiesModifier extends AbstractCatchModifier
{
    final List<Rarity> rarities;

    public static final MapCodec<RestrictedRaritiesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Rarity.CODEC.listOf().fieldOf("rarities").forGetter(o -> o.rarities),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, RestrictedRaritiesModifier::new));

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("restricted_rarities");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    public RestrictedRaritiesModifier(List<Rarity> rarities, String translationOverride)
    {
        super(translationOverride);
        this.rarities = rarities;
    }

    @Override
    public List<FishProperties> modifyAvailablePool(FishingBobEntity fbe, List<FishProperties> available)
    {
        return available.stream().filter(o -> !rarities.contains(o.rarity())).toList();
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        return List.of(Component.translatable("tooltip.modifier.starcatcher.restricted_rarities", Rarity.getNames(rarities)));
    }

    @Override
    public String toString()
    {
        return "[RestrictedRaritiesModifier@" + Integer.toHexString(hashCode()) + "] (rarities: " + rarities + ")";
    }
}
