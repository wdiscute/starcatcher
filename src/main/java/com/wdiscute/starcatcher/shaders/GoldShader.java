package com.wdiscute.starcatcher.shaders;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public class GoldShader
{
    //dark to bright, RGB
    public static final int[] GOLD_GRADIENT = new int[]{0x2D1206, 0x753A0A, 0xBC7412, 0xECB226, 0xFDE05C, 0xFFF9CD};

    //0 to 1, how bright the color looks
    public static float getBrightness(int abgr)
    {
        float r = FastColor.ABGR32.red(abgr) * 0.299f;
        float g = FastColor.ABGR32.green(abgr) * 0.587f;
        float b = FastColor.ABGR32.blue(abgr) * 0.114f;
        return (r + g + b) / 255f;
    }

    //darkest and brightest are the brightness range of the whole texture
    public static int recolorGold(int abgr, float darkest, float brightest)
    {
        float brightness = getBrightness(abgr);

        //stretch towards the full gradient
        if (brightest > darkest)
            brightness = Mth.lerp(0.7f, brightness, (brightness - darkest) / (brightest - darkest));
        brightness = Mth.clamp(brightness, 0, 1);

        //the two gradient colors around the brightness
        float position = brightness * (GOLD_GRADIENT.length - 1);
        int index = Math.min((int) position, GOLD_GRADIENT.length - 2);
        float delta = position - index;
        int from = GOLD_GRADIENT[index];
        int to = GOLD_GRADIENT[index + 1];

        int r = Math.round(Mth.lerp(delta, FastColor.ARGB32.red(from), FastColor.ARGB32.red(to)));
        int g = Math.round(Mth.lerp(delta, FastColor.ARGB32.green(from), FastColor.ARGB32.green(to)));
        int b = Math.round(Mth.lerp(delta, FastColor.ARGB32.blue(from), FastColor.ARGB32.blue(to)));

        return FastColor.ABGR32.color(FastColor.ABGR32.alpha(abgr), b, g, r);
    }
}
