package com.wdiscute.starcatcher.configdisplay;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.ConfigColor;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class GuideDisplay extends ConfigDisplay
{
    public GuideDisplay()
    {
        super(SCConfig.SPEC, "guide", 48);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, ConfigScreen screen, int x, int y, int w)
    {
        Font font = Minecraft.getInstance().font;
        ItemStack fish = fish();

        //not caught
        ScreenUtils.fill(guiGraphics, x + 6, y + 6, 36, 36, SCColors.GUIDE_BACKGROUND_DARK);
        ScreenUtils.itemSilhouette(guiGraphics, fish, x + 8, y + 8, 2, ConfigColor.parse(screen.getPending(SCConfig.GUIDE_SILHOUETTE.value)));

        //caught
        ScreenUtils.fill(guiGraphics, x + 46, y + 6, 36, 36, SCColors.GUIDE_BACKGROUND_DARK);
        ScreenUtils.item(guiGraphics, fish, x + 56, y + 16, guiGraphics.pose(), 2);

        //golden caught
        ItemStack golden = fish.copy();
        if (screen.getPending(SCConfig.SHOW_GOLDEN_IN_GUIDE))
            SCDataComponents.set(golden, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
        ScreenUtils.fill(guiGraphics, x + 86, y + 6, 36, 36, SCColors.GUIDE_BACKGROUND_DARK);
        ScreenUtils.item(guiGraphics, golden, x + 96, y + 16, guiGraphics.pose(), 2);

        //size and weight
        ScreenUtils.scrollingText(guiGraphics, font, Component.literal(screen.getPending(SCConfig.SIZE_UNIT).getSizeAsString(42)), x + 130, x + w - 6, y + 14, SCColors.SETTINGS_TEXT, false);
        ScreenUtils.scrollingText(guiGraphics, font, Component.literal(screen.getPending(SCConfig.WEIGHT_UNIT).getWeightAsString(1300)), x + 130, x + w - 6, y + 26, SCColors.SETTINGS_TEXT_DIM, false);
    }

    //aurora with only its model, works on the title screen
    static ItemStack fish()
    {
        DataComponentMap components = DataComponentMap.builder().set(DataComponents.ITEM_MODEL, SCItems.AURORA.getId()).build();
        return new ItemStack(Holder.direct(SCItems.AURORA.get(), components));
    }
}
