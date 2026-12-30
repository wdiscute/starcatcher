package com.wdiscute.starcatcher;

import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.utils.ConfigOptIn;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.EnumMap;
import java.util.Map;

public class ConfigMoraJai
{
    public final Map<MoraJai.Difficulty, ForgeConfigSpec.IntValue> values = new EnumMap<>(MoraJai.Difficulty.class);

    public static ConfigMoraJai define(ForgeConfigSpec.Builder builder, String path, int easy, int medium, int hard, int max, String unit)
    {
        ConfigMoraJai config = new ConfigMoraJai();

        builder.push(path);
        for (MoraJai.Difficulty difficulty : MoraJai.Difficulty.values())
        {
            int value = switch (difficulty)
            {
                case EASY -> easy;
                case MEDIUM -> medium;
                case HARD -> hard;
            };

            String key = difficulty.getSerializedName();
            ForgeConfigSpec.IntValue slider = builder.translation("starcatcher.configuration.mora_jai." + key)
                    .defineInRange(key, value, 0, max);
            if (!unit.isEmpty())
                ConfigOptIn.unit(slider, unit);
            config.values.put(difficulty, ConfigOptIn.collapsed(slider));
        }
        builder.pop();

        return config;
    }

    public int get(MoraJai.Difficulty difficulty)
    {
        return values.get(difficulty).get();
    }
}
