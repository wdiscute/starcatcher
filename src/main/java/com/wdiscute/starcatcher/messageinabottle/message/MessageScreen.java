package com.wdiscute.starcatcher.messageinabottle.message;

import com.mojang.blaze3d.platform.InputConstants;
import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import javax.swing.plaf.ButtonUI;
import java.util.List;

public class MessageScreen extends Screen
{
    private final Message message;
    private final Screen screenToReturnTo;

    public MessageScreen(Message message)
    {
        super(Component.empty());
        this.message = message;
        this.screenToReturnTo = null;
    }

    public MessageScreen(Message message, Screen screenToReturnTo)
    {
        super(Component.empty());
        this.message = message;
        this.screenToReturnTo = screenToReturnTo;
        Minecraft.getInstance().player.playSound(SCSounds.PAGE_TURN.get());
    }

    public static void openMessageScreen(Message message)
    {
        Minecraft.getInstance().player.playSound(SCSounds.PAGE_TURN.get());
        Minecraft.getInstance().setScreen(new MessageScreen(message));
    }

    //translates translation keys, player written text is only checked for tags
    public static MutableComponent resolveText(String text)
    {
        if (I18n.exists(text)) return Tooltips.resolveTagsToComponentFromTranslationKey(text);
        return Tooltips.resolveTagsToComponent(text);
    }

    int uiX;
    int uiY;

    @Override
    protected void init()
    {
        super.init();
        uiX = (width - 512) / 2;
        uiY = (height - 256) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick)
    {
        super.render(g, mouseX, mouseY, partialTick);

        ScreenUtils.Image image = new ScreenUtils.Image(message.background(), 512, 256);

        image.render(g, uiX, uiY);

        //render main text
        List<String> text = message.text();
        boolean translated = !text.isEmpty() && I18n.exists(text.getFirst());
        for (int i = 0; i < text.size(); i++)
        {
            //translated messages skip lines that don't exist
            if (!translated || I18n.exists(text.get(i)))
                ScreenUtils.text(g, this.font,
                        resolveText(text.get(i)), uiX + 140, uiY + 55 + 9 * i,
                        SCColors.GUIDE_TEXT_DARK, false);
        }

        //render name
        ScreenUtils.text(g, this.font,
                resolveText(message.senderDisplayName()),
                uiX + 255, uiY + 208, SCColors.GUIDE_TEXT_DARK, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        InputConstants.Key key = InputConstants.getKey(keyCode, scanCode);
        if (this.minecraft.options.keyInventory.isActiveAndMatches(key))
        {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose()
    {
        if(screenToReturnTo != null)
        {
            Minecraft.getInstance().setScreen(screenToReturnTo);
            Minecraft.getInstance().player.playSound(SCSounds.PAGE_TURN.get());
        }
        else
            super.onClose();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
