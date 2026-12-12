package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class FishOfTheDaySavedData extends SavedData
{
    public static final String NAME = "fish_of_the_day";

    //26+ saves through a codec instead of save/load with a CompoundTag
    public static final SavedDataType<FishOfTheDaySavedData> ID = new SavedDataType<>(
            Starcatcher.rl(NAME),
            () -> new FishOfTheDaySavedData(),
            RecordCodecBuilder.<FishOfTheDaySavedData>create(instance -> instance.group(
                    Codec.LONG.optionalFieldOf("day", Long.MIN_VALUE).forGetter(o -> o.day),
                    Identifier.CODEC.optionalFieldOf("fish", Starcatcher.MISSINGNO).forGetter(o -> o.fish)
            ).apply(instance, FishOfTheDaySavedData::new))
    );

    //night the fish was rolled on (see FishOfTheDay#getNight), MIN_VALUE means never rolled (-1 is the first day of a world)
    private long day = Long.MIN_VALUE;
    private Identifier fish = Starcatcher.MISSINGNO;

    public FishOfTheDaySavedData(long day, Identifier fish)
    {
        this.day = day;
        this.fish = fish;
    }

    public FishOfTheDaySavedData()
    {

    }

    public static FishOfTheDaySavedData get(ServerLevel level)
    {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(ID);
    }

    public long getDay()
    {
        return day;
    }

    public Identifier getFish()
    {
        return fish;
    }

    public void set(long day, Identifier fish)
    {
        this.day = day;
        this.fish = fish;
        setDirty();
    }
}
