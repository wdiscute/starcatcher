package com.wdiscute.starcatcher.morajai;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record MoraJaiTintSource(int index) implements ItemTintSource
{
    public static final MapCodec<MoraJaiTintSource> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("index").forGetter(MoraJaiTintSource::index)
            ).apply(instance, MoraJaiTintSource::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner)
    {
        return SCDataComponents.getOrDefault(stack, SCDataComponents.MORA_JAI, MoraJai.EXAMPLE).getTint(index);
    }

    @Override
    public MapCodec<MoraJaiTintSource> type()
    {
        return CODEC;
    }
}
