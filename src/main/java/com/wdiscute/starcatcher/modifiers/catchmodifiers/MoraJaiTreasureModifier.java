package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class MoraJaiTreasureModifier extends AbstractCatchModifier
{
    float chance;

    public static final MapCodec<MoraJaiTreasureModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance").forGetter(o -> o.chance),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, MoraJaiTreasureModifier::new));

    public MoraJaiTreasureModifier(float chance, String translationOverride)
    {
        super(translationOverride);
        this.chance = chance;
    }

    @Override
    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        if(shift)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.mora_jai_treasure.shift", Starcatcher.FORMAT.format(chance * 100)));

        if(chance >= 1)
            return List.of(Component.translatable("tooltip.modifier.starcatcher.mora_jai_treasure"));
        else
            return List.of(Component.translatable("tooltip.modifier.starcatcher.mora_jai_treasure.maybe"));
    }

    @Override
    public ItemStack modifyTreasure(FishingBobEntity fbe, ItemStack originalTreasure, FishProperties fp)
    {
        if (originalTreasure.is(SCItems.MORA_JAI_BOX)) return originalTreasure;
        if (fbe.level().getRandom().nextFloat() >= chance) return originalTreasure;

        return SCItems.MORA_JAI_BOX.toStack();
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("mora_jai_treasure");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[MoraJaiTreasureModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chance + ")";
    }
}
