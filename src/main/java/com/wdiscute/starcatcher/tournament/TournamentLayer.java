package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.guide.NotificationLayer;
import com.wdiscute.starcatcher.guide.SettingsScreen;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.GuiLayer;

import java.text.DecimalFormat;
import java.util.*;

public class TournamentLayer implements GuiLayer
{
    public static Tournament tournament;

    //shown instead of the real one while the settings screen is open
    public static Tournament example;

    //server clock minus this pc's clock
    private static long serverTimeOffset = 0;

    public static ExpandedType expandedType = ExpandedType.BIG;


    private static final ScreenUtils.Image BACKGROUND_TINY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/overlay_tiny.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_EXPANDED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/overlay_expanded.png"), 420, 260);
    private static final ScreenUtils.Image FIRST_PLACE_FISH = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/first_place_fish.png"), 11, 6);
    private static final ScreenUtils.Image SECOND_PLACE_FISH = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/second_place_fish.png"), 11, 6);
    private static final ScreenUtils.Image THIRD_PLACE_FISH = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/third_place_fish.png"), 11, 6);

    public static final DecimalFormat FORMAT = new DecimalFormat("#.#");

    Font font;
    int imageWidth = 420;
    int imageHeight = 260;

    public static void clear()
    {
        tournament = null;
    }

    @Override
    public void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().gui.hud.isHidden()) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().debugEntries.isOverlayVisible()) return;

        Tournament t = tournament;
        ExpandedType type = expandedType;

        //the example always shows, even when hidden
        if (example != null)
        {
            t = example;
            if (type == ExpandedType.HIDDEN)
                type = ExpandedType.BIG;
        }

        if (t == null) return;
        if (Minecraft.getInstance().level == null) return;
        if (Minecraft.getInstance().player == null) return;

        font = Minecraft.getInstance().font;

        g.pose().pushMatrix();
        g.pose().translate(((float)SCConfig.TOURNAMENT_X_OFFSET.get()), ((float)SCConfig.TOURNAMENT_Y_OFFSET.get()));
        g.pose().scale(((float) SCConfig.TOURNAMENT_SCALE.getAsDouble()), ((float) SCConfig.TOURNAMENT_SCALE.getAsDouble()));

        //scores are already sorted by the server
        List<Tournament.PlayerScore> scores = t.playerScores;

        //own score and fish for the first/second/third place
        Tournament.PlayerScore playerScore = null;
        ScreenUtils.Image fish = null;
        for (int i = 0; i < scores.size(); i++)
        {
            if (!scores.get(i).uuid.equals(Minecraft.getInstance().player.getUUID())) continue;

            playerScore = scores.get(i);
            if (i == 0)
                fish = FIRST_PLACE_FISH;
            if (i == 1)
                fish = SECOND_PLACE_FISH;
            if (i == 2)
                fish = THIRD_PLACE_FISH;
        }

        //if small
        if (type.equals(ExpandedType.SMALL))
        {
            BACKGROUND_TINY.render(g);

            //bounds for the settings screen outline
            SettingsScreen.TOURNAMENT.setBounds(g, 0, 28, 181, 61);

            //progress fills the clock box from the left, behind the time
            ScreenUtils.fill(g, 21, 35, (int) (26 * getProgress(t)), 8, SCColors.CLOCK_PROGRESS);

            ScreenUtils.text(g, this.font, t.name, 58, 35, SCColors.GUIDE_TEXT_DARK, false);

            if (playerScore != null)
                renderRow(g, t, playerScore, 70, 66);

            renderTimeLeft(g, t, 21, 35);

            //render fish icon for first/second/third place
            if (fish != null)
                fish.render(g, 30, 72);
        }
        //if big
        else if (type.equals(ExpandedType.BIG))
        {
            //gauge goes under the overlay so the ring hides everything outside the dome
            renderClockGauge(g, t);

            BACKGROUND_EXPANDED.render(g);

            //bounds for the settings screen outline
            SettingsScreen.TOURNAMENT.setBounds(g, 0, 1, 181, 152);

            ScreenUtils.text(g, this.font, t.name, 58, 16, SCColors.GUIDE_TEXT_DARK, false);

            //top 3
            if (scores.size() > 0)
                renderRow(g, t, scores.get(0), 71, 66);
            if (scores.size() > 1)
                renderRow(g, t, scores.get(1), 92, 87);
            if (scores.size() > 2)
                renderRow(g, t, scores.get(2), 113, 108);

            //render player score
            if (playerScore != null)
                renderRow(g, t, playerScore, 141, 136);

            renderTimeLeft(g, t, 12, 31);

            //render fish icon for first/second/third place
            if (fish != null)
                fish.render(g, 30, 142);
        }

        g.pose().popMatrix();
    }

    //first to x is centered on where the time would be, it isn't always the same width
    private void renderTimeLeft(GuiGraphicsExtractor g, Tournament t, int x, int y)
    {
        if (t.endCondition == Tournament.EndCondition.SCORE)
            ScreenUtils.centeredText(g, this.font, Component.literal(getDisplayTimeLeft(t)), x + font.width("00:00") / 2, y, -1, false);
        else
            ScreenUtils.text(g, this.font, getDisplayTimeLeft(t), x, y, -1, false);
    }

    //name, score, full size arrow over the gap between the planks and +X right after the score plank
    private void renderRow(GuiGraphicsExtractor g, Tournament t, Tournament.PlayerScore ps, int y, int plankY)
    {
        ScreenUtils.text(g, this.font, font.plainSubstrByWidth(ps.name, 85), 48, y, SCColors.WHITE, false);
        ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(ps.score)), 165, y, SCColors.WHITE, false);

        TournamentScoreChanges.renderPlaceChange(g, t, ps.uuid, 138, plankY, false);
        TournamentScoreChanges.renderScoreChange(g, font, t, ps.uuid, 183, y, false, SCColors.SCORE_UP, SCColors.SCORE_DOWN, true);
    }

    //semicircle gauge in the clock dome, red behind the pointer and green ahead of it
    private void renderClockGauge(GuiGraphicsExtractor g, Tournament t)
    {
        //pointer starts on the left and sweeps to the right
        double pointerAngle = Math.PI * (1 - getProgress(t));

        //pivot at the bottom middle of the dome
        double pivotX = 24.5;
        double pivotY = 27;

        //color every pixel of the dome by which side of the pointer it is on
        for (int x = 12; x <= 36; x++)
        {
            for (int y = 12; y <= 26; y++)
            {
                double angle = Math.atan2(pivotY - (y + 0.5), (x + 0.5) - pivotX);

                int color = SCColors.GUIDE_GREEN;
                if (angle > pointerAngle)
                    color = SCColors.GUIDE_RED;

                ScreenUtils.fill(g, x, y, 1, 1, color);
            }
        }

        //pointer, half a pixel higher so it stays visible when flat at the start and end
        for (double length = 0; length < 13; length += 0.5)
        {
            int x = (int) Math.floor(pivotX + Math.cos(pointerAngle) * length);
            int y = (int) Math.floor(pivotY - 0.5 - Math.sin(pointerAngle) * length);
            ScreenUtils.fill(g, x, y, 1, 1, SCColors.CLOCK_POINTER);
        }

        //hub the pointer turns around
        ScreenUtils.fill(g, 23, 25, 3, 2, SCColors.CLOCK_HUB);
    }

    //0 to 1, time passed since it started or how close the leader is to the target score
    private static float getProgress(Tournament t)
    {
        float progress;

        if (t.endCondition == Tournament.EndCondition.SCORE)
        {
            float bestScore = 0;
            for (Tournament.PlayerScore ps : t.playerScores)
                bestScore = Math.max(bestScore, ps.score);

            progress = bestScore / t.targetScore;
        }
        else
        {
            long elapsed = getServerTime() - t.startTimeEpoch;
            progress = (float) elapsed / (t.durationInTicks * 50);
        }

        return Math.clamp(progress, 0, 1);
    }

    private static String getDisplayTimeLeft(Tournament t)
    {
        //first to x score has no time limit, show the target instead
        if (t.endCondition == Tournament.EndCondition.SCORE)
            return Component.translatable("gui.starcatcher.tournament.first_to", t.targetScore).getString();

        long endTime = t.startTimeEpoch + t.durationInTicks * 50;
        long currentTime = getServerTime();
        long remaining = endTime - currentTime;

        long ticksRemainingToCalculate = remaining / 1000;
        if (ticksRemainingToCalculate < 0) return "????";
        String finalString = "";

        //days
        if (ticksRemainingToCalculate > 86400)
        {
            finalString += ticksRemainingToCalculate / 86400 + "d";
            return finalString;
        }

        //hours
        if (ticksRemainingToCalculate > 3600)
        {
            finalString += String.format("%02d", ticksRemainingToCalculate / 3600) + ":";
            ticksRemainingToCalculate = ticksRemainingToCalculate % 3600;

            finalString += String.format("%02d", ticksRemainingToCalculate / 60);

            return finalString;
        }

        //minutes
        finalString += String.format("%02d", ticksRemainingToCalculate / 60) + ":";
        ticksRemainingToCalculate = ticksRemainingToCalculate % 60;

        //seconds
        finalString += String.format("%02d", ticksRemainingToCalculate);
        return finalString;
    }

    public static long getServerTime()
    {
        return System.currentTimeMillis() + serverTimeOffset;
    }

    public static void onTournamentReceived(Tournament t, long serverTimeMS)
    {
        serverTimeOffset = serverTimeMS - System.currentTimeMillis();

        //show the points gained next to the fish that was just caught
        float delta = TournamentScoreChanges.onTournamentReceived(t, Minecraft.getInstance().player.getUUID());
        if (delta > 0)
            NotificationLayer.showTournamentScore("+" + FORMAT.format(delta));

        tournament = t;
    }

    public enum ExpandedType
    {
        SMALL,
        BIG,
        HIDDEN;

        private static final ExpandedType[] vals = values();

        public ExpandedType previous()
        {
            if (this.ordinal() == 0) return vals[vals.length - 1];
            return vals[(this.ordinal() - 1) % vals.length];
        }

        public ExpandedType next()
        {
            return vals[(this.ordinal() + 1) % vals.length];
        }

    }
}
