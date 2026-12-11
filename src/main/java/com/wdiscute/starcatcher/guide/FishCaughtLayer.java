package com.wdiscute.starcatcher.guide;

import com.wdiscute.libtooltips.MotionEffect;
import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FishCaughtLayer implements LayeredDraw.Layer
{
    public static ItemStack fish = ItemStack.EMPTY;
    public static Component name = Component.empty();
    public static Component sizeAndWeight = Component.empty();
    public static long caughtMS = 0;
    public static String tournamentScore = "";
    public static boolean perfectCatch = false;

    //line above the fish, used by the fish of the day calendar (empty for normal catches)
    public static Component header = Component.empty();
    public static long durationMS = 9000;

    Font font;

    public static void show(ItemStack stack, Rarity rarity, String size, String weight, float percentile, boolean perfect)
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
        tournamentScore = "";
        perfectCatch = perfect;
        header = Component.empty();
        durationMS = 9000;
        caughtMS = System.currentTimeMillis();
    }

    //clicking a fish of the day calendar
    public static void showFishOfTheDay(FishProperties fp)
    {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        FishCaughtCounter fcc = SCDataAttachments.get(player, SCDataAttachments.FISHING_GUIDE).fishesCaught.get(fp.toLoc(player.level()));
        int caught = fcc == null ? 0 : fcc.count();

        fish = fp.catchInfo().fish().toStack();
        name = Tooltips.resolveTagsToComponent(fp.rarity().wrapWithRarityMarkdownAsString(fp.getDisplayName().getString()));
        sizeAndWeight = Component.translatable("gui.starcatcher.fish_of_the_day.caught", caught);
        tournamentScore = "";
        perfectCatch = false;
        header = Component.translatable("gui.starcatcher.fish_of_the_day.header");
        durationMS = 10000;
        caughtMS = System.currentTimeMillis();
    }

    //tournament points from the catch, the update arrives right after the fish
    public static void showTournamentScore(String score)
    {
        //no fish showing, or showing the fish of the day
        if (System.currentTimeMillis() > caughtMS + 3000) return;
        if (!header.getString().isEmpty()) return;

        tournamentScore = score;
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().options.hideGui) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) return;

        //fish of the day is clicked on purpose, so it ignores the config
        boolean fishOfTheDay = !header.getString().isEmpty();

        if (!fishOfTheDay && !SCConfig.SHOW_CAUGHT_FISH_OVERLAY.get()) return;
        if (fish.isEmpty()) return;
        if (Minecraft.getInstance().player == null) return;
        if (Minecraft.getInstance().options.hideGui) return;

        //hide after 9 seconds (10 for the fish of the day)
        if (System.currentTimeMillis() > caughtMS + durationMS) return;

        font = Minecraft.getInstance().font;

        //fade out on the last second
        long msLeft = caughtMS + durationMS - System.currentTimeMillis();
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

        //perfect catch, wavy gold text above the fish
        if (perfectCatch)
            renderMotionText(g, Tooltips.resolveTagsToComponentFromTranslationKey("gui.starcatcher.perfect_catch"), x, y - 47, FastColor.ARGB32.color(alpha, SCColors.PERFECT_CATCH));

        //fish of the day, same spot as the perfect catch text
        if (fishOfTheDay)
            ScreenUtils.centeredText(g, font, header, x, y - 47, FastColor.ARGB32.color(alpha, SCColors.WHITE), true);

        //name
        ScreenUtils.centeredText(g, font, name, x, y - 15, FastColor.ARGB32.color(alpha, SCColors.WHITE), true);

        //size and weight
        if (tournamentScore.isEmpty())
        {
            ScreenUtils.centeredText(g, font, sizeAndWeight, x, y - 4, FastColor.ARGB32.color(alpha, SCColors.TOOLTIP_GRAY), true);
        }
        //size and weight followed by the tournament points
        else
        {
            int sizeWidth = font.width(sizeAndWeight);
            int totalWidth = sizeWidth + 6 + font.width(tournamentScore);
            ScreenUtils.text(g, font, sizeAndWeight, x - totalWidth / 2, y - 4, FastColor.ARGB32.color(alpha, SCColors.TOOLTIP_GRAY), true);
            ScreenUtils.text(g, font, tournamentScore, x - totalWidth / 2 + sizeWidth + 6, y - 4, FastColor.ARGB32.color(alpha, SCColors.SCORE_UP), true);
        }
    }

    //centered text with libtooltips' <ltbob> motion, its mixin only animates tooltips so the letters are drawn here
    private void renderMotionText(GuiGraphics g, Component text, int x, int y, int color)
    {
        double seconds = System.currentTimeMillis() / 1000.0;
        int letterX = x - font.width(text) / 2;

        for (MutableComponent letter : MotionEffect.flattenToChars(text))
        {
            //same formula as libtooltips, every letter has its own offset so it waves along the text
            float offset = 0;
            String insertion = letter.getStyle().getInsertion();
            if (insertion != null)
            {
                MotionEffect.Entry entry = MotionEffect.parse(insertion);
                if (entry != null && entry.type() == MotionEffect.Type.BOB)
                    offset = (float) (entry.amplitude() * Math.sin(Math.PI * 2 * (seconds + entry.offset()) / entry.wave()));
            }

            g.pose().pushPose();
            g.pose().translate(0, offset, 0);
            ScreenUtils.text(g, font, letter, letterX, y, color, true);
            g.pose().popPose();

            letterX += font.width(letter);
        }
    }
}
