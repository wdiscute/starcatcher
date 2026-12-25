package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class TackleBoxScreen extends AbstractContainerScreen<TackleBoxMenu>
{
    private static final ScreenUtils.Image ICONS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tackle_box/tackle_box_icons.png"), 256, 256);
    private static final ScreenUtils.Image ROD = new ScreenUtils.Image(Starcatcher.rl("textures/item/background/rod.png"), 16, 16);
    private static final ScreenUtils.Image FISH = new ScreenUtils.Image(Starcatcher.rl("textures/item/background/fish.png"), 16, 16);
    private final ScreenUtils.Image texture;

    public TackleBoxScreen(TackleBoxMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);

        //texture matching the tackle box color
        Identifier rl = Starcatcher.rl("textures/gui/tackle_box/tackle_box.png");
        if (TackleBoxBlock.hasTackleBox(menu.color))
            rl = Starcatcher.rl("textures/gui/tackle_box/tackle_box_" + menu.color.getSerializedName() + ".png");
        texture = new ScreenUtils.Image(rl, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym)
    {
        if (menu.full.get() == 0) return;

        //fish storage full
        ScreenUtils.outline(graphics, 133, 54, 18, 18, SCColors.SCORE_DOWN);
        ScreenUtils.centeredText(graphics, font, Component.translatable("container.starcatcher.tackle_box.full"), 77, -12, SCColors.SCORE_DOWN, true);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a)
    {
        super.extractBackground(g, mouseX, mouseY, a);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        texture.render(g, x, y);

        //empty rod slot icon
        if (menu.getRod().isEmpty())
        {
            ScreenUtils.setColorF(0.4f, 0, 0, 0);
            ROD.render(g, x + 134, y + 37);
        }

        //empty fish slot icon
        if (!menu.getSlot(TackleBoxContainer.FISH_SLOT).hasItem())
        {
            ScreenUtils.setColorF(0.4f, 0, 0, 0);
            FISH.render(g, x + 134, y + 55);
        }

        if (!menu.getRod().isEmpty())
            ICONS.render(g, x, y);
    }
}
