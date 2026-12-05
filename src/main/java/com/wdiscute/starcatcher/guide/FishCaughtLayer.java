package com.wdiscute.starcatcher.guide;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;

public class FishCaughtLayer implements LayeredDraw.Layer
{
    public static ItemStack fish = ItemStack.EMPTY;
    public static Component name = Component.empty();
    public static Component sizeAndWeight = Component.empty();
    public static long caughtMS = 0;

    Font font;

    public static void show(ItemStack stack, Rarity rarity, String size, String weight, float percentile)
    {
        fish = stack.copy();

        //golden fish show 0%, same as the tooltip
        if (rarity.equals(Rarity.GOLDEN))
        {
            SCDataComponents.set(fish, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
            percentile = 0;
        }

        name = Tooltips.resolveTagsToComponent(rarity.wrapWithRarityMarkdownAsString(fish.getHoverName().getString()));
        sizeAndWeight = Component.literal(size + " / " + weight + " (" + (int) percentile + "%)");
        caughtMS = System.currentTimeMillis();
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker)
    {
        if (!SCConfig.SHOW_CAUGHT_FISH_OVERLAY.get()) return;
        if (fish.isEmpty()) return;
        if (Minecraft.getInstance().player == null) return;
        if (Minecraft.getInstance().options.hideGui) return;

        //hide after 9 seconds
        if (System.currentTimeMillis() > caughtMS + 9000) return;

        font = Minecraft.getInstance().font;

        //fade out on the last second
        long msLeft = caughtMS + 9000 - System.currentTimeMillis();
        int alpha = 255;
        if (msLeft < 1000)
            alpha = (int) (msLeft * 255 / 1000);

        //text with very low alpha renders fully visible instead
        if (alpha < 10) return;

        //same anchor as the action bar text, moves up when the health/armor/air bars are taller
        Gui gui = Minecraft.getInstance().gui;
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() - Math.max(Math.max(gui.leftHeight, gui.rightHeight) + 9, 68);

        //move up when vanilla is showing an action bar message
        if (gui.overlayMessageTime > 0)
            y -= 12;

        //fish
        float scale = alpha / 255f;
        g.pose().pushPose();
        g.pose().translate(x, y - 26, 0);
        g.pose().scale(scale, scale, 1);
        ScreenUtils.item(g, fish, -8, -8);
        g.pose().popPose();

        //name
        ScreenUtils.centeredText(g, font, name, x, y - 15, FastColor.ARGB32.color(alpha, SCColors.WHITE), true);

        //size and weight
        ScreenUtils.centeredText(g, font, sizeAndWeight, x, y - 4, FastColor.ARGB32.color(alpha, SCColors.TOOLTIP_GRAY), true);
    }
}
