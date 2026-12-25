package com.wdiscute.starcatcher.compat.emi;

import com.mojang.blaze3d.platform.InputConstants;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.guide.IsolatedFPScreen;
import com.wdiscute.utils.ScreenUtils;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class StarcatcherShowInGuideEmiWidget extends Widget
{
    private final FishProperties fp;
    private final int x;
    private final int y;

    public StarcatcherShowInGuideEmiWidget(int x, int y, FishProperties fp)
    {
        this.fp = fp;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button)
    {
        //left click only
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);

        if(mouseX > x && mouseX < x + 19 && mouseY > y && mouseY < y + 19)
        {
            //open in the guide if possible, otherwise the isolated page
            if (!FishingGuideScreen.tryOpenOnEntry(fp))
                Minecraft.getInstance().setScreen(new IsolatedFPScreen(fp, Minecraft.getInstance().screen, false));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public Bounds getBounds()
    {
        return new Bounds(0, 0, 200, 20);
    }

    @Override
    public void render(GuiGraphics draw, int mouseX, int mouseY, float delta)
    {
        //render tooltip
        if(mouseX > x && mouseX < x + 19 && mouseY > y && mouseY < y + 19)
            ScreenUtils.Tooltip.set(Component.translatable("emi.starcatcher.open_as_guide_entry"));
        ScreenUtils.Tooltip.render(draw, Minecraft.getInstance().font, mouseX, mouseY);
    }
}
