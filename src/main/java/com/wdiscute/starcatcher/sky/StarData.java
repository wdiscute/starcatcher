package com.wdiscute.starcatcher.sky;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;

//angle = degrees around the sky from the sun (0) to the moon (180)
//height = degrees away from the sun's path, -90 and 90 are the north and south horizon
//moon_phases empty = shows every night
public record StarData
        (
                float angle,
                float height,
                float size,
                int color,
                Optional<ResourceLocation> constellation,
                List<Integer> moonPhases
        )
{
    public static final Codec<Integer> HEX_COLOR_CODEC = Codec.STRING.comapFlatMap(
            o ->
            {
                try
                {
                    return DataResult.success(Integer.parseInt(o.replace("#", ""), 16));
                }
                catch (NumberFormatException e)
                {
                    return DataResult.error(() -> "Invalid hex color " + o);
                }
            },
            o -> String.format("#%06X", o & 0xFFFFFF));

    public static final Codec<StarData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("angle").forGetter(StarData::angle),
            Codec.FLOAT.fieldOf("height").forGetter(StarData::height),
            Codec.FLOAT.optionalFieldOf("size", 1f).forGetter(StarData::size),
            HEX_COLOR_CODEC.optionalFieldOf("color", 0xFFFFFF).forGetter(StarData::color),
            ResourceLocation.CODEC.optionalFieldOf("constellation").forGetter(StarData::constellation),
            Codec.INT.listOf().optionalFieldOf("moon_phases", List.of()).forGetter(StarData::moonPhases)
    ).apply(instance, StarData::new));

    public boolean showsOnMoonPhase(int moonPhase)
    {
        return moonPhases.isEmpty() || moonPhases.contains(moonPhase);
    }
}
