package com.wdiscute.starcatcher.compat;

import dev.emi.emi.config.EffectLocation;
import dev.emi.emi.config.EmiConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EmiCompat
{
    public static boolean isLoaded()
    {
        return ModList.get().isLoaded("emi");
    }

    //only call if isLoaded()
    public static boolean effectsOnTop()
    {
        return EmiConfig.effectLocation == EffectLocation.TOP;
    }

    //only call if isLoaded()
    public static boolean effectsWideOnRight()
    {
        return EmiConfig.effectLocation == EffectLocation.RIGHT;
    }

    //only call if isLoaded(), same layout emi uses for effects above the inventory
    @Nullable
    public static MobEffectInstance getHoveredTopEffect(AbstractContainerScreen<?> screen, List<MobEffectInstance> effects, int mouseX, int mouseY)
    {
        int size = effects.size();
        if (size == 0) return null;

        boolean wide = size == 1;

        int y = screen.getGuiTop() - 34;
        if (screen instanceof CreativeModeInventoryScreen)
            y -= 50;
        else if (ModList.get().isLoaded("inventorytabs"))
            y -= 28;

        int xOff = 34;
        if (wide)
            xOff = 122;
        else if (size > 5)
            xOff = (screen.getXSize() - 32) / (size - 1);

        int effectWidth = 32;
        if (wide)
            effectWidth = 120;

        int x = screen.getGuiLeft() + (screen.getXSize() - ((size - 1) * xOff + effectWidth)) / 2;

        MobEffectInstance hovered = null;
        for (MobEffectInstance effect : effects)
        {
            if (mouseX >= x && mouseX < x + effectWidth && mouseY >= y && mouseY < y + 32)
                hovered = effect;

            x += xOff;
        }

        return hovered;
    }
}
