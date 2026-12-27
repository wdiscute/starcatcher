package com.wdiscute.starcatcher.compat;

import net.mehvahdjukaar.jeed.Jeed;
import net.neoforged.fml.ModList;

public class JeedCompat
{
    public static boolean isLoaded()
    {
        return ModList.get().isLoaded("jeed");
    }

    //only call if isLoaded()
    public static boolean rendersTooltips()
    {
        if (Jeed.PLUGIN == null) return false;
        return Jeed.PLUGIN.rendersTooltips();
    }
}
