package com.wdiscute.starcatcher.compat;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraftforge.fml.ModList;

public class IrisCompat
{
    public static boolean isLoaded()
    {
        //oculus is the iris port on 1.20.1 forge
        return ModList.get().isLoaded("oculus");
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
