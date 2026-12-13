package com.wdiscute.starcatcher.data;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class FishOfTheDaySavedData extends SavedData
{
    public static final String NAME = "fish_of_the_day";

    //night the fish was rolled on (see FishOfTheDay#getNight), MIN_VALUE means never rolled (-1 is the first day of a world)
    private long day = Long.MIN_VALUE;
    private ResourceLocation fish = Starcatcher.MISSINGNO;

    public FishOfTheDaySavedData(long day, ResourceLocation fish)
    {
        this.day = day;
        this.fish = fish;
    }

    public FishOfTheDaySavedData()
    {

    }

    public static FishOfTheDaySavedData get(ServerLevel level)
    {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FishOfTheDaySavedData::load, FishOfTheDaySavedData::new, NAME);
    }

    public long getDay()
    {
        return day;
    }

    public ResourceLocation getFish()
    {
        return fish;
    }

    public void set(long day, ResourceLocation fish)
    {
        this.day = day;
        this.fish = fish;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag)
    {
        compoundTag.putLong("day", day);
        compoundTag.putString("fish", fish.toString());
        return compoundTag;
    }

    public static FishOfTheDaySavedData load(CompoundTag compoundTag)
    {
        long day = compoundTag.contains("day") ? compoundTag.getLong("day") : Long.MIN_VALUE;
        ResourceLocation fish = ResourceLocation.tryParse(compoundTag.getString("fish"));
        return new FishOfTheDaySavedData(day, fish == null ? Starcatcher.MISSINGNO : fish);
    }
}
