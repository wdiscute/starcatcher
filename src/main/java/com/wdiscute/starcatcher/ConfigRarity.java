package com.wdiscute.starcatcher;

import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.utils.ConfigOptIn;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.HashMap;
import java.util.Map;

public class ConfigRarity
{
    public final Map<Rarity, ForgeConfigSpec.DoubleValue> values = new HashMap<>();

    //collapsed section with a 0 to 100% slider for each rarity
    public static ConfigRarity define(ForgeConfigSpec.Builder builder, String path, double defaultChance, Rarity... rarities)
    {
        ConfigRarity config = new ConfigRarity();

        builder.push(path);
        for (Rarity rarity : rarities)
        {
            config.values.put(rarity, ConfigOptIn.collapsed(ConfigOptIn.unit(builder
                    .translation("starcatcher.configuration.rarity." + rarity.getSerializedName())
                    .defineInRange(rarity.getSerializedName(), defaultChance, 0, 100), "%")));
        }
        builder.pop();

        return config;
    }

    //0 for rarities without a slider
    public double get(Rarity rarity)
    {
        if (!values.containsKey(rarity)) return 0;
        return values.get(rarity).get();
    }
}
