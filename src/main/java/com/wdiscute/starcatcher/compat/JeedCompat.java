package com.wdiscute.starcatcher.compat;

import net.minecraftforge.fml.ModList;

public class JeedCompat
{
    public static boolean isLoaded()
    {
        return ModList.get().isLoaded("jeed");
    }
}
