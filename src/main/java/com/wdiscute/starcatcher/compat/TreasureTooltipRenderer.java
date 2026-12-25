package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TreasureTooltipRenderer implements ClientTooltipComponent
{
    public record Entry(ItemStack stack, ItemStack box, Component name, @Nullable ResourceLocation lootTable, float chance)
    {
    }

    public record TreasureTooltip(List<Entry> entries, List<List<ItemStack>> blacklist) implements TooltipComponent
    {
    }

    final List<Entry> entries;
    final List<List<ItemStack>> blacklist;

    public TreasureTooltipRenderer(TreasureTooltip tooltip)
    {
        entries = tooltip.entries();
        blacklist = tooltip.blacklist();
    }

    @Override
    public int getHeight()
    {
        Font font = Minecraft.getInstance().font;
        int height = 2;

        for (Entry entry : entries)
            height += getEntryHeight(entry);

        if (!blacklist.isEmpty())
            height += 4 + getBlacklistRows(font) * 18;

        return height;
    }

    @Override
    public int getWidth(Font font)
    {
        int width = 120;

        for (Entry entry : entries)
        {
            width = Math.max(width, 24 + font.width(entry.name()) + 10 + font.width(getChance(entry)));

            Component info = getInfo(entry);
            if (info != null)
                width = Math.max(width, 24 + font.width(info));
        }

        return width;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g)
    {
        int width = getWidth(font);
        int yOffset = y + 2;

        for (Entry entry : entries)
        {
            //slot
            ScreenUtils.fill(g, x, yOffset, 18, 18, SCColors.SETTINGS_FIELD);
            ScreenUtils.outline(g, x, yOffset, 18, 18, SCColors.SETTINGS_FIELD_HOVER);

            //item
            ScreenUtils.item(g, entry.stack(), x + 1, yOffset + 1);
            g.renderItemDecorations(font, entry.stack(), x + 1, yOffset + 1);

            //small box on the corner
            if (!entry.box().isEmpty())
            {
                g.pose().pushPose();
                g.pose().translate(0, 0, 50);
                ScreenUtils.item(g, entry.box(), x + 18, yOffset + 18, g.pose(), 0.5f);
                g.pose().popPose();
            }

            //name and chance
            String chance = getChance(entry);
            ScreenUtils.text(g, font, entry.name(), x + 24, yOffset + 2, SCColors.WHITE, true);
            ScreenUtils.text(g, font, chance, x + width - font.width(chance), yOffset + 2, SCColors.PERFECT_CATCH, true);

            //chance bar
            int barWidth = width - 24;
            ScreenUtils.fill(g, x + 24, yOffset + 13, barWidth, 3, SCColors.SETTINGS_FIELD);
            ScreenUtils.fill(g, x + 24, yOffset + 13, Math.max(1, Math.round(barWidth * entry.chance())), 3, SCColors.PERFECT_CATCH);

            //box text or loot table id
            Component info = getInfo(entry);
            if (info != null)
                ScreenUtils.text(g, font, info, x + 24, yOffset + 19, SCColors.TOOLTIP_GRAY, true);

            yOffset += getEntryHeight(entry);
        }

        if (blacklist.isEmpty()) return;

        //line
        ScreenUtils.fill(g, x, yOffset, width, 1, SCColors.SETTINGS_FIELD_HOVER);
        yOffset += 4;

        //items it never gives
        ScreenUtils.text(g, font, getBlacklistText(), x, yOffset + 4, SCColors.SCORE_DOWN, true);
        int xIcons = x + font.width(getBlacklistText()) + 5;
        int perRow = getBlacklistPerRow(font);

        for (int i = 0; i < blacklist.size(); i++)
        {
            //cycle every second
            List<ItemStack> stacks = blacklist.get(i);
            ItemStack stack = stacks.get((int) (System.currentTimeMillis() / 1000 % stacks.size()));
            ScreenUtils.item(g, stack, xIcons + i % perRow * 18, yOffset + i / perRow * 18);
        }
    }

    private static int getEntryHeight(Entry entry)
    {
        return getInfo(entry) == null ? 21 : 31;
    }

    private static String getChance(Entry entry)
    {
        return Starcatcher.FORMAT.format(entry.chance() * 100) + "%";
    }

    @Nullable
    private static Component getInfo(Entry entry)
    {
        if (!entry.box().isEmpty())
            return Component.translatable("emi.starcatcher.inside_mora_jai_box");

        //loot table id with F3 + H
        if (entry.lootTable() != null && Minecraft.getInstance().options.advancedItemTooltips)
            return Component.literal(entry.lootTable().toString());

        return null;
    }

    private static Component getBlacklistText()
    {
        return Component.translatable("emi.starcatcher.fp.never_contains");
    }

    private int getBlacklistPerRow(Font font)
    {
        return Math.max(1, (getWidth(font) - font.width(getBlacklistText()) - 5) / 18);
    }

    private int getBlacklistRows(Font font)
    {
        int perRow = getBlacklistPerRow(font);
        return (blacklist.size() + perRow - 1) / perRow;
    }
}
