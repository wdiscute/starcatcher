package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StatsData(int timeSpent, int treasuresCaught, int moraJaiBoxesSolved, int fishMissed, int bestFrenzy)
{
    public static final Codec<StatsData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("time_spent").forGetter(StatsData::timeSpent),
                    Codec.INT.fieldOf("treasures_caught").forGetter(StatsData::treasuresCaught),
                    Codec.INT.optionalFieldOf("mora_jai_boxes_solved", 0).forGetter(StatsData::moraJaiBoxesSolved),
                    Codec.INT.fieldOf("fish_missed").forGetter(StatsData::fishMissed),
                    Codec.INT.optionalFieldOf("best_frenzy", 0).forGetter(StatsData::bestFrenzy)
            ).apply(instance, StatsData::new)
    );
}
