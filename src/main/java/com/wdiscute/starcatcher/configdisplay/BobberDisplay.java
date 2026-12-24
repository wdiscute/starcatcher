package com.wdiscute.starcatcher.configdisplay;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class BobberDisplay extends ConfigDisplay
{
    public BobberDisplay()
    {
        super(SCConfig.SPEC_SERVER, "bobber", 72);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, ConfigScreen screen, int x, int y, int w)
    {
        Font font = Minecraft.getInstance().font;
        int maxTicks = Math.max(1, screen.getPending(SCConfig.BASE_MAX_TICKS_TO_FISH));
        int minTicks = Math.min(maxTicks, Math.max(1, screen.getPending(SCConfig.BASE_MIN_TICKS_TO_FISH)));
        //% per second to chance per tick
        double chance = 1 - Math.pow(1 - screen.getPending(SCConfig.BASE_CHANCE_TO_FISH) / 100, 0.05);

        //average wait, a bite is forced after the max ticks
        double average = maxTicks + 1;
        if (chance > 0)
            average = minTicks + (1 - Math.pow(1 - chance, maxTicks - minTicks + 1)) / chance;

        ScreenUtils.scrollingText(guiGraphics, font, Component.translatable("starcatcher.configuration.bobber.display", seconds(minTicks), seconds(maxTicks), seconds(average)), x + 8, x + w - 8, y + 6, SCColors.SETTINGS_TEXT, false);

        //graph background
        int graphX = x + 8;
        int graphY = y + 20;
        int graphW = w - 16;
        ScreenUtils.fill(guiGraphics, graphX, graphY, graphW, 36, SCColors.SETTINGS_FIELD);

        //chance of having had a bite by each point in time
        for (int i = 0; i < graphW; i++)
        {
            double ticks = (double) maxTicks * i / graphW;
            if (ticks > minTicks)
            {
                int h = (int) Math.round(36 * (1 - Math.pow(1 - chance, ticks - minTicks)));
                ScreenUtils.fill(guiGraphics, graphX + i, graphY + 36 - h, 1, h, screen.accent);
            }
        }

        //forced bite
        ScreenUtils.fill(guiGraphics, graphX + graphW - 1, graphY, 1, 36, screen.accent);

        //average line
        int averageX = graphX + (int) Math.min(graphW - 1, graphW * average / maxTicks);
        ScreenUtils.fill(guiGraphics, averageX, graphY, 1, 36, SCColors.SETTINGS_TEXT);

        //start and end time
        ScreenUtils.text(guiGraphics, font, "0s", graphX, graphY + 40, SCColors.SETTINGS_TEXT_DIM, false);
        ScreenUtils.text(guiGraphics, font, seconds(maxTicks), graphX + graphW - font.width(seconds(maxTicks)), graphY + 40, SCColors.SETTINGS_TEXT_DIM, false);
    }

    static String seconds(double ticks)
    {
        return Starcatcher.FORMAT.format(ticks / 20) + "s";
    }
}
