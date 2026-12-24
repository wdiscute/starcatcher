package com.wdiscute.starcatcher.configdisplay;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class CaughtFishDisplay extends ConfigDisplay
{
    public CaughtFishDisplay()
    {
        super(SCConfig.SPEC_SERVER, "caught_fish", 68);
    }

    @Override
    public void render(GuiGraphics guiGraphics, ConfigScreen screen, int x, int y, int w)
    {
        float maxScale = screen.getPending(SCConfig.FISH_MAX_SCALE).floatValue();
        float minScale = screen.getPending(SCConfig.FISH_MIN_SCALE).floatValue();

        //shrinks all the fish when the biggest doesn't fit
        float zoom = Math.min(1.5f, 3 / Math.max(0.01f, Math.max(maxScale, minScale)));

        //0%, 50% and 100% percentile
        for (int i = 0; i < 3; i++)
        {
            int percentile = i * 50;
            int centerX = x + w * (i * 2 + 1) / 6;
            float scale = maxScale - (percentile / 100f) * (maxScale - minScale);

            //fish
            int half = (int) (8 * scale * zoom);
            if (half > 0)
                ScreenUtils.item(guiGraphics, SCItems.AURORA.toStack(), centerX - half + 8, y + 28 - half + 8, guiGraphics.pose(), scale * zoom);

            //scale and percentile
            ScreenUtils.centeredText(guiGraphics, Minecraft.getInstance().font, Starcatcher.FORMAT.format(scale) + "x (" + percentile + "%)", centerX, y + 56, SCColors.SETTINGS_TEXT_DIM, false);
        }
    }
}
