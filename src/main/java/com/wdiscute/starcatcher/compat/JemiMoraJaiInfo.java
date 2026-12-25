package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JemiMoraJaiInfo
{
    public static int getHeight(MoraJaiLoot loot)
    {
        return getPoolY(loot, loot.pools().size());
    }

    //9 items per row, rows are 24 tall with the chance under the items
    public static int getPoolY(MoraJaiLoot loot, int index)
    {
        int y = 24;
        for (int i = 0; i < index; i++)
            y += 12 + (loot.pools().get(i).entries().size() + 8) / 9 * 24;
        return y;
    }

    public static List<Component> getTooltip(MoraJaiLoot.Entry entry)
    {
        List<Component> tooltip = new ArrayList<>();

        //13.33% chance
        tooltip.add(Component.translatable("emi.starcatcher.mora_jai.chance", Starcatcher.FORMAT.format(entry.chance() * 100))
                .withStyle(Style.EMPTY.withColor(SCColors.PERFECT_CATCH)));

        //Amount: 3-6
        if (entry.maxCount() > 1)
            tooltip.add(Component.translatable("emi.starcatcher.mora_jai.amount", getRange(entry.minCount(), entry.maxCount()))
                    .withStyle(ChatFormatting.GRAY));

        if (entry.enchanted())
            tooltip.add(Component.translatable("emi.starcatcher.mora_jai.enchanted").withStyle(ChatFormatting.GRAY));

        return tooltip;
    }

    public static void drawText(GuiGraphics g, MoraJaiLoot loot)
    {
        Font font = Minecraft.getInstance().font;

        //difficulty
        ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai." + getKey(loot)), 24, 1, 0xFF404040, false);
        ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai.solve"), 24, 11, 0xFF808080, false);

        for (int i = 0; i < loot.pools().size(); i++)
        {
            MoraJaiLoot.Pool pool = loot.pools().get(i);
            int y = getPoolY(loot, i);

            //1-2 of these
            ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai.rolls", getRange(pool.minRolls(), pool.maxRolls())),
                    1, y, 0xFF404040, false);

            //small chances under the items
            for (int j = 0; j < pool.entries().size(); j++)
            {
                String chance = getShortChance(pool.entries().get(j).chance());

                g.pose().pushPose();
                g.pose().translate(9 + j % 9 * 18 - font.width(chance) / 4f, y + 29 + j / 9 * 24, 0);
                g.pose().scale(0.5f, 0.5f, 1);
                ScreenUtils.text(g, font, chance, 0, 0, 0xFF404040, false);
                g.pose().popPose();
            }
        }
    }

    public static String getKey(MoraJaiLoot loot)
    {
        return loot.difficulty().name().toLowerCase(Locale.ROOT);
    }

    private static String getShortChance(float chance)
    {
        int percent = Math.round(chance * 100);
        if (percent == 0) return "<1%";
        return percent + "%";
    }

    private static String getRange(int min, int max)
    {
        if (min == max) return String.valueOf(min);
        return min + "-" + max;
    }
}
