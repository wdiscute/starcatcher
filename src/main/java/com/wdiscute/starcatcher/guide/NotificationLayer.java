package com.wdiscute.starcatcher.guide;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.gui.GuiLayer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public class NotificationLayer implements GuiLayer
{
    public static ItemStack fish = ItemStack.EMPTY;
    public static Component name = Component.empty();
    public static Component sizeAndWeight = Component.empty();
    public static long caughtMS = 0;
    public static String tournamentScore = "";
    public static boolean perfectCatch = false;
    public static boolean newRecord = false;
    public static boolean silhouette = false;

    //line above the fish, used by the fish of the day calendar (empty for normal catches)
    public static Component header = Component.empty();
    public static long durationMS = 9000;

    //tournament started/ended announcement, winner is null when it started or nobody scored
    public static String announcementName = "";
    public static boolean announcementEnded = false;
    public static String announcementWinner = null;
    public static float announcementScore = 0;
    public static long announcementTimeMS = 0;
    public static boolean announcementFirstTo = false;
    public static long announcementMS = 0;
    private static final long ANNOUNCEMENT_MS = 10000;
    private static final long ANNOUNCEMENT_FADE_IN_MS = 500;
    private static final long ANNOUNCEMENT_FADE_OUT_MS = 1000;

    Font font;

    public static void show(ItemStack stack, Rarity rarity, String size, String weight, float percentile, boolean perfect, boolean record)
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
        newRecord = record;
        silhouette = false;
        header = Component.empty();
        durationMS = 9000;
        caughtMS = System.currentTimeMillis();
    }

    //clicking a fish of the day calendar, fp is null when there's none
    public static void showFishOfTheDay(@Nullable FishProperties fp)
    {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        if (fp == null)
        {
            //unlit star
            fish = new ItemStack(Items.NETHER_STAR);
            silhouette = true;
            name = Component.translatable("gui.guide.fish_of_the_day.none");
            sizeAndWeight = Component.empty();
        }
        else
        {
            FishCaughtCounter fcc = FishApi.getCaughtCounter(player, fp);
            int caught = fcc == null ? 0 : fcc.count();

            fish = fp.catchInfo().fish().toStack();
            name = Tooltips.resolveTagsToComponent(fp.rarity().wrapWithRarityMarkdownAsString(fp.getDisplayName().getString()));

            //silhouette and ??? until found, same as the guide entries
            silhouette = FishCaughtCounter.isHidden(fcc);
            if (silhouette)
                name = Component.translatable("gui.guide.not_caught_fish_name");

            sizeAndWeight = Component.translatable("gui.starcatcher.fish_of_the_day.caught", caught);
        }

        tournamentScore = "";
        perfectCatch = false;
        newRecord = false;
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

    //tournament started or ended
    public static void showTournamentAnnouncement(String tournamentName, boolean ended, String winner, float score, long timeMS, boolean firstTo)
    {
        announcementName = tournamentName;
        announcementEnded = ended;
        announcementWinner = winner;
        announcementScore = score;
        announcementTimeMS = timeMS;
        announcementFirstTo = firstTo;
        announcementMS = System.currentTimeMillis();
    }

    @Override
    public void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().gui.hud.isHidden()) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().debugEntries.isOverlayVisible()) return;

        if (Minecraft.getInstance().player == null) return;

        font = Minecraft.getInstance().font;

        renderTournamentAnnouncement(g);
        renderFish(g);
    }

    //tournament name big, has started/ended under it and the golden winner with their score or time when it ended
    private void renderTournamentAnnouncement(GuiGraphicsExtractor g)
    {
        long msSince = System.currentTimeMillis() - announcementMS;
        if (msSince > ANNOUNCEMENT_MS) return;

        //fade in, hold, fade out
        int alpha = 255;
        if (msSince < ANNOUNCEMENT_FADE_IN_MS)
            alpha = (int) (msSince * 255 / ANNOUNCEMENT_FADE_IN_MS);
        if (msSince > ANNOUNCEMENT_MS - ANNOUNCEMENT_FADE_OUT_MS)
            alpha = (int) ((ANNOUNCEMENT_MS - msSince) * 255 / ANNOUNCEMENT_FADE_OUT_MS);

        //text with very low alpha renders fully visible instead
        if (alpha < 10) return;

        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 4;

        //offset and scale from the config
        float scale = SCConfig.ANNOUNCEMENT_SCALE.get().floatValue();
        g.pose().pushMatrix();
        g.pose().translate(x + SCConfig.ANNOUNCEMENT_X_OFFSET.get(), y + SCConfig.ANNOUNCEMENT_Y_OFFSET.get());
        g.pose().scale(scale, scale);
        g.pose().translate(-x, -y);

        //tournament name, triple size
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(3, 3);
        ScreenUtils.centeredText(g, font, Component.literal(announcementName), 0, 0, ARGB.color(alpha, SCColors.WHITE), true);
        g.pose().popMatrix();

        //has started / has ended, double size
        String status = announcementEnded ? "gui.starcatcher.tournament.announcement.ended" : "gui.starcatcher.tournament.announcement.started";
        g.pose().pushMatrix();
        g.pose().translate(x, y + 29);
        g.pose().scale(2, 2);
        ScreenUtils.centeredText(g, font, Component.translatable(status), 0, 0, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
        g.pose().popMatrix();

        //bounds for the settings screen outline
        int w = Math.max(font.width(announcementName) * 3, font.width(Component.translatable(status)) * 2);
        int h = 47;
        if (announcementEnded)
            h = 60;
        SettingsScreen.ANNOUNCEMENT.setBounds(g, x - w / 2f - 2, y - 2, w + 4, h + 2);

        //winner in golden, only when it ended
        if (!announcementEnded)
        {
            g.pose().popMatrix();
            return;
        }

        if (announcementWinner == null)
        {
            ScreenUtils.centeredText(g, font, Component.translatable("gui.starcatcher.tournament.announcement.no_winner"), x, y + 51, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
        }
        else
        {
            Component winner = Tooltips.resolveTagsToComponent(Rarity.GOLDEN.wrapWithRarityMarkdownAsString(announcementWinner));
            //same score format as the tournament overlay
            Component line = Component.translatable("gui.starcatcher.tournament.announcement.winner.score", winner, TournamentLayer.FORMAT.format(announcementScore));
            if (announcementFirstTo)
                line = Component.translatable("gui.starcatcher.tournament.announcement.winner.time", winner, formatDuration(announcementTimeMS));

            ScreenUtils.centeredText(g, font, line, x, y + 51, ARGB.color(alpha, SCColors.WHITE), true);
        }

        g.pose().popMatrix();
    }

    //1h 2m 3s, leaves out the hours and minutes when they're 0
    private static String formatDuration(long ms)
    {
        long seconds = Math.max(ms, 0) / 1000;
        long hours = seconds / 3600;
        long minutes = seconds % 3600 / 60;
        seconds = seconds % 60;

        if (hours > 0) return hours + "h " + minutes + "m " + seconds + "s";
        if (minutes > 0) return minutes + "m " + seconds + "s";
        return seconds + "s";
    }

    private void renderFish(GuiGraphicsExtractor g)
    {
        //fish of the day is clicked on purpose, so it ignores the config
        boolean fishOfTheDay = !header.getString().isEmpty();

        if (!fishOfTheDay && !SCConfig.SHOW_CAUGHT_FISH_OVERLAY.get()) return;
        if (fish.isEmpty()) return;

        //hide after 9 seconds (10 for the fish of the day)
        if (System.currentTimeMillis() > caughtMS + durationMS) return;

        //fade out on the last second
        long msLeft = caughtMS + durationMS - System.currentTimeMillis();
        int alpha = 255;
        if (msLeft < 1000)
            alpha = (int) (msLeft * 255 / 1000);

        //text with very low alpha renders fully visible instead
        if (alpha < 10) return;

        //same anchor as the action bar text, moves up when the health/armor/air bars are taller
        Hud hud = Minecraft.getInstance().gui.hud;
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() - Math.max(Math.max(hud.leftHeight, hud.rightHeight) + 9, 68);

        //move up when vanilla is showing an action bar message
        if (hud.overlayMessageTime > 0)
            y -= 12;

        //offset and scale from the config
        float configScale = SCConfig.NOTIFICATION_SCALE.get().floatValue();
        g.pose().pushMatrix();
        g.pose().translate(x + SCConfig.NOTIFICATION_X_OFFSET.get(), y + SCConfig.NOTIFICATION_Y_OFFSET.get());
        g.pose().scale(configScale, configScale);
        g.pose().translate(-x, -y);

        //fish
        float scale = alpha / 255f;
        g.pose().pushMatrix();
        g.pose().translate(x, y - 26);
        g.pose().scale(scale, scale);
        if (silhouette)
            ScreenUtils.itemSilhouette(g, fish, -8, -8, 1, SCConfig.GUIDE_SILHOUETTE.get());
        else
            ScreenUtils.item(g, fish, -8, -8);
        g.pose().popMatrix();

        //new record, wavy gray text above the fish
        if (newRecord)
            renderMotionText(g, Component.translatable("gui.starcatcher.new_record").getString(), x, y - 47, ARGB.color(alpha, SCColors.TOOLTIP_GRAY));

        //perfect catch, wavy gold text above the fish (or above the new record)
        int perfectY = y - 47;
        if (newRecord)
            perfectY = y - 58;

        if (perfectCatch)
            renderMotionText(g, Component.translatable("gui.starcatcher.perfect_catch").getString(), x, perfectY, ARGB.color(alpha, SCColors.PERFECT_CATCH));

        //bounds for the settings screen outline
        int top = y - 34;
        if (newRecord)
            top = y - 47;
        if (fishOfTheDay)
            top = y - 47;
        if (perfectCatch)
            top = perfectY;
        int w = Math.max(font.width(name), font.width(sizeAndWeight) + 6 + font.width(tournamentScore));
        SettingsScreen.NOTIFICATION.setBounds(g, x - w / 2f - 2, top - 2, w + 4, y + 7 - top);

        //fish of the day, same spot as the perfect catch text
        if (fishOfTheDay)
            ScreenUtils.centeredText(g, font, header, x, y - 47, ARGB.color(alpha, SCColors.WHITE), true);

        //name
        ScreenUtils.centeredText(g, font, name, x, y - 15, ARGB.color(alpha, SCColors.WHITE), true);

        //size and weight
        if (tournamentScore.isEmpty())
        {
            ScreenUtils.centeredText(g, font, sizeAndWeight, x, y - 4, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
        }
        //size and weight followed by the tournament points
        else
        {
            int sizeWidth = font.width(sizeAndWeight);
            int totalWidth = sizeWidth + 6 + font.width(tournamentScore);
            ScreenUtils.text(g, font, sizeAndWeight, x - totalWidth / 2, y - 4, ARGB.color(alpha, SCColors.TOOLTIP_GRAY), true);
            ScreenUtils.text(g, font, tournamentScore, x - totalWidth / 2 + sizeWidth + 6, y - 4, ARGB.color(alpha, SCColors.SCORE_UP), true);
        }

        g.pose().popMatrix();
    }

    //<ltbob>a=2;w=1.5;text</ltbob>, same format as libtooltips 3.0's bob motion
    private static final Pattern BOB = Pattern.compile("<ltbob>((?:[a-z]=[0-9.]+;)*)(.*?)</ltbob>");
    private static final Pattern BOB_PARAM = Pattern.compile("([a-z])=([0-9.]+);");

    //centered wavy text, drawn letter by letter here since libtooltips 3.0 (which has the bob motion) isn't out for 26+
    private void renderMotionText(GuiGraphicsExtractor g, String raw, int x, int y, int color)
    {
        float amplitude = 0;
        float wave = 1;
        String text = raw;

        Matcher matcher = BOB.matcher(raw);
        if (matcher.matches())
        {
            text = matcher.group(2);
            Matcher params = BOB_PARAM.matcher(matcher.group(1));
            while (params.find())
            {
                float value = Float.parseFloat(params.group(2));
                if (params.group(1).equals("a")) amplitude = value;
                if (params.group(1).equals("w") && value > 0) wave = value;
            }
        }

        double seconds = System.currentTimeMillis() / 1000.0;
        int letterX = x - font.width(text) / 2;

        for (int i = 0; i < text.length(); i++)
        {
            String letter = String.valueOf(text.charAt(i));

            //every letter has its own offset so it waves along the text
            float offset = (float) (amplitude * Math.sin(Math.PI * 2 * (seconds + i * 0.1) / wave));

            g.pose().pushMatrix();
            g.pose().translate(0, offset);
            ScreenUtils.text(g, font, Component.literal(letter), letterX, y, color, true);
            g.pose().popMatrix();

            letterX += font.width(letter);
        }
    }
}
