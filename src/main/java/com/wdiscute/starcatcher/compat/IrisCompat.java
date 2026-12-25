package com.wdiscute.starcatcher.compat;

import net.irisshaders.iris.api.v0.IrisApi;
import net.neoforged.fml.ModList;

public class IrisCompat
{
    public static boolean isLoaded()
    {
        return ModList.get().isLoaded("iris");
    }

    //only call if isLoaded()
    public static boolean isShaderPackInUse()
    {
        return IrisApi.getInstance().isShaderPackInUse();
    }

    //only call if isLoaded()
    public static boolean isRenderingShadowPass()
    {
        return IrisApi.getInstance().isRenderingShadowPass();
    }
}
