package com.wdiscute.starcatcher.guide;

import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class TapAnimation
{
    public int x;
    public int y;
    public int ticksLeft;

    public void start(double mouseX, double mouseY)
    {
        x = (int) mouseX;
        y = (int) mouseY;
        ticksLeft = 8;
    }

    public void tick()
    {
        if (ticksLeft > 0) ticksLeft--;
    }

    public void render(GuiGraphicsExtractor guiGraphics, int color)
    {
        //first frame
        if (ticksLeft > 6)
            ScreenUtils.fill(guiGraphics, x - 1, y - 1, 2, 2, color);

        //second frame
        else if (ticksLeft > 4)
        {
            ScreenUtils.fill(guiGraphics, x - 3, y - 1, 6, 2, color);
            ScreenUtils.fill(guiGraphics, x - 1, y - 3, 2, 6, color);
        }

        //third frame
        else if (ticksLeft > 2)
        {
            ScreenUtils.fill(guiGraphics, x - 1, y - 3, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x - 3, y - 1, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x + 1, y - 1, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x - 1, y + 1, 2, 2, color);
        }

        //fourth frame
        else if (ticksLeft > 0)
        {
            ScreenUtils.fill(guiGraphics, x - 1, y - 5, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x - 5, y - 1, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x + 3, y - 1, 2, 2, color);
            ScreenUtils.fill(guiGraphics, x - 1, y + 3, 2, 2, color);
        }
    }
}
