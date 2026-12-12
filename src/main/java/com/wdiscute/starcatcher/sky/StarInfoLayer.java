package com.wdiscute.starcatcher.sky;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.SizeAndWeight;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCKeymappings;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class StarInfoLayer implements GuiLayer
{
    public static FishProperties fp;
    public static Identifier fishId;
    public static Optional<Identifier> constellation = Optional.empty();
    public static long firstSeenMS = 0;
    public static long lastSeenMS = 0;

    Font font;

    public static void show(FishProperties fishProperties, Identifier id, Optional<Identifier> constellationId)
    {
        //start fading in when a new star is looked at or the old one already faded out
        if (!id.equals(fishId) || System.currentTimeMillis() - lastSeenMS > 250)
            firstSeenMS = System.currentTimeMillis();

        fp = fishProperties;
        fishId = id;
        constellation = constellationId;
        lastSeenMS = System.currentTimeMillis();
    }

    public static boolean isShowing()
    {
        return fp != null && System.currentTimeMillis() - lastSeenMS < 250;
    }

    @Override
    public void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().gui.hud.isHidden()) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().debugEntries.isOverlayVisible()) return;

        if (fp == null) return;
        if (fishId == null) return;
        if (Minecraft.getInstance().player == null) return;
        if (Minecraft.getInstance().gui.hud.isHidden()) return;

        //hide 250ms after the star is no longer looked at
        if (System.currentTimeMillis() > lastSeenMS + 250) return;

        font = Minecraft.getInstance().font;

        //fade out on the last 200ms
        long msLeft = lastSeenMS + 250 - System.currentTimeMillis();
        int alpha = 255;
        if (msLeft < 200)
            alpha = (int) (msLeft * 255 / 200);

        //fade in on the first 200ms
        long msShown = System.currentTimeMillis() - firstSeenMS;
        if (msShown < 200)
            alpha = Math.min(alpha, (int) (msShown * 255 / 200));

        //text with very low alpha renders fully visible instead
        if (alpha < 10) return;

        FishCaughtCounter counter = FishCaughtCounter.get(Minecraft.getInstance().player, fishId);

        //golden fish show the golden item and name
        Rarity rarity = fp.rarity();
        if (counter != null && counter.caughtGolden())
            rarity = Rarity.GOLDEN;

        //same anchor as NotificationLayer, moves up when the health/armor/air bars are taller
        Hud hud = Minecraft.getInstance().gui.hud;
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() - Math.max(Math.max(hud.leftHeight, hud.rightHeight) + 9, 68);

        //move up when vanilla is showing an action bar message
        if (hud.overlayMessageTime > 0)
            y -= 12;

        //open in guide hint
        if (FishingGuideScreen.canOpenOnEntry(fp))
        {
            Component hint = Component.translatable("gui.starcatcher.star_info.open_in_guide", SCKeymappings.OPEN_STAR_IN_GUIDE.getTranslatedKeyMessage());
            ScreenUtils.centeredText(g, font, hint, x, y - 4, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
        }

        //not caught yet
        if (counter == null)
        {
            ScreenUtils.centeredText(g, font, Component.literal("???"), x, y - 15, ARGB.color(alpha, SCColors.WHITE), true);
            return;
        }

        ItemStack fish = fp.catchInfo().fish().toStack();
        if (rarity.equals(Rarity.GOLDEN))
            SCDataComponents.set(fish, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);

        //constellation, only once every fish in it is caught
        if (constellation.isPresent())
        {
            Component constellationName = Component.translatable(constellation.get().toLanguageKey("constellation"));
            ScreenUtils.centeredText(g, font, constellationName, x, y - 59, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
        }

        //fish
        float scale = alpha / 255f;
        g.pose().pushMatrix();
        g.pose().translate(x, y - 37);
        g.pose().scale(scale, scale);
        ScreenUtils.item(g, fish, -8, -8);
        g.pose().popMatrix();

        //name
        Component name = Tooltips.resolveTagsToComponent(rarity.wrapWithRarityMarkdownAsString(fish.getHoverName().getString()));
        ScreenUtils.centeredText(g, font, name, x, y - 26, ARGB.color(alpha, SCColors.WHITE), true);

        //best size and weight
        SizeAndWeight.Units units = SCConfig.UNIT.get();
        float percentile = counter.percentile();
        String size = units.getSizeAsString(fp.sizeWeight().getSizeForPercentile(percentile));
        String weight = units.getWeightAsString(fp.sizeWeight().getWeightForPercentile(percentile));
        Component sizeAndWeight = Component.literal(size + " / " + weight + " (" + (int) percentile + "%)");
        ScreenUtils.centeredText(g, font, sizeAndWeight, x, y - 15, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
    }
}
