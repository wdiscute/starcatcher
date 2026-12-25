package com.wdiscute.starcatcher.data;

import com.google.common.collect.MapMaker;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.utils.EntryOrTag;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public record FishRestrictionModifier(List<EntryOrTag<FishProperties>> fish,
                                      List<AbstractFishRestriction> add,
                                      List<EntryOrTag<AbstractFishRestriction>> remove)
{
    public static final Codec<FishRestrictionModifier> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    EntryOrTag.listCodec(Starcatcher.FISH_REGISTRY_KEY).fieldOf("fish").forGetter(FishRestrictionModifier::fish),
                    AbstractFishRestriction.ABSTRACT_PROCESSOR_CODEC.listOf().optionalFieldOf("add_restrictions", List.of()).forGetter(FishRestrictionModifier::add),
                    EntryOrTag.listCodec(Starcatcher.FISH_RESTRICTIONS).optionalFieldOf("remove_restrictions", List.of()).forGetter(FishRestrictionModifier::remove)
            ).apply(instance, FishRestrictionModifier::new));

    //the registry each loaded fish is in, client and server
    public static final Map<FishProperties, Registry<FishProperties>> REGISTRIES = new MapMaker().weakKeys().weakValues().makeMap();

    public static List<AbstractFishRestriction> apply(FishProperties fp, List<AbstractFishRestriction> original)
    {
        Registry<FishProperties> registry = REGISTRIES.get(fp);
        if (registry == null) return original;

        Holder<FishProperties> holder = registry.wrapAsHolder(fp);

        //modifiers for this fish
        List<FishRestrictionModifier> modifiers = SCDataEntries.FISH_RESTRICTION_MODIFIERS.get().stream()
                .filter(o -> EntryOrTag.matchesAny(o.fish, holder, registry)).toList();

        if (modifiers.isEmpty()) return original;

        List<AbstractFishRestriction> restrictions = new ArrayList<>(original);

        Registry<AbstractFishRestriction> restrictionRegistry = (Registry<AbstractFishRestriction>) BuiltInRegistries.REGISTRY.get(Starcatcher.FISH_RESTRICTIONS.location());

        //remove
        for (FishRestrictionModifier modifier : modifiers)
            restrictions.removeIf(o -> EntryOrTag.matchesAny(modifier.remove, o.getRegistryHolderOrThrow(), restrictionRegistry));

        //add
        for (FishRestrictionModifier modifier : modifiers)
            restrictions.addAll(modifier.add);

        Collections.sort(restrictions);
        return restrictions;
    }
}
