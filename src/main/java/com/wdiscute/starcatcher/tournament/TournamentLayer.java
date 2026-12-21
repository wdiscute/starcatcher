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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

import java.text.DecimalFormat;
import java.util.*;

public class TournamentLayer implements LayeredDraw.Layer
{
    public static Tournament tournament;

    public static Tournament.PlayerScore firstPlace = null;
    public static Tournament.PlayerScore secondPlace = null;
    public static Tournament.PlayerScore thirdPlace = null;

    public static Tournament.PlayerScore playerScore = null;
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
    public void render(GuiGraphics g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().options.hideGui) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) return;

        if (tournament == null) return;
        if (Minecraft.getInstance().level == null) return;
        if (Minecraft.getInstance().player == null) return;

        font = Minecraft.getInstance().font;

        g.pose().pushPose();
        g.pose().translate(SCConfig.TOURNAMENT_X_OFFSET.get(), SCConfig.TOURNAMENT_Y_OFFSET.get(), 0);
        g.pose().scale(((float) SCConfig.TOURNAMENT_SCALE.getAsDouble()), ((float) SCConfig.TOURNAMENT_SCALE.getAsDouble()), 1);

        //get fish for player position
        ScreenUtils.Image fish = null;
        if (firstPlace != null && firstPlace.uuid.equals(playerScore.uuid)) fish = FIRST_PLACE_FISH;
        if (secondPlace != null && secondPlace.uuid.equals(playerScore.uuid)) fish = SECOND_PLACE_FISH;
        if (thirdPlace != null && thirdPlace.uuid.equals(playerScore.uuid)) fish = THIRD_PLACE_FISH;

        //if small
        if (expandedType.equals(ExpandedType.SMALL))
        {
            BACKGROUND_TINY.render(g);

            //bounds for the settings screen outline
            SettingsScreen.TOURNAMENT.setBounds(g, 0, 28, 181, 61);

            //progress fills the clock box from the left, behind the time
            ScreenUtils.fill(g, 21, 35, (int) (26 * getProgress()), 8, SCColors.CLOCK_PROGRESS);

            ScreenUtils.text(g, this.font, tournament.name, 58, 35, SCColors.GUIDE_TEXT_DARK, false);

            if (playerScore != null)
            {
                ScreenUtils.text(g, this.font, font.plainSubstrByWidth(playerScore.name, 85), 48, 70, SCColors.WHITE, false);
                ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(playerScore.score)),
                        165, 70, SCColors.WHITE, false);

                //score and place changes
                renderChanges(g, playerScore, 70, 66);
            }

            renderTimeLeft(g, 21, 35);

            //render fish icon for first/second/third place
            if (fish != null)
                fish.render(g, 30, 72);
        }
        //if big
        else if (expandedType.equals(ExpandedType.BIG))
        {
            //gauge goes under the overlay so the ring hides everything outside the dome
            renderClockGauge(g);

            BACKGROUND_EXPANDED.render(g);

            //bounds for the settings screen outline
            SettingsScreen.TOURNAMENT.setBounds(g, 0, 1, 181, 152);

            ScreenUtils.text(g, this.font, tournament.name, 58, 16, SCColors.GUIDE_TEXT_DARK, false);

            //render first place
            if (firstPlace != null)
                ScreenUtils.text(g, this.font, font.plainSubstrByWidth(firstPlace.name, 85), 48, 71, SCColors.WHITE, false);
            if (firstPlace != null)
                ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(firstPlace.score)),
                        165, 71, SCColors.WHITE, false);
            if (firstPlace != null)
                renderChanges(g, firstPlace, 71, 66);

            //render second place
            if (secondPlace != null)
                ScreenUtils.text(g, this.font, font.plainSubstrByWidth(secondPlace.name, 85), 48, 92, SCColors.WHITE, false);
            if (secondPlace != null)
                ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(secondPlace.score)),
                        165, 92, SCColors.WHITE, false);
            if (secondPlace != null)
                renderChanges(g, secondPlace, 92, 87);

            //render third place
            if (thirdPlace != null)
                ScreenUtils.text(g, this.font, font.plainSubstrByWidth(thirdPlace.name, 85), 48, 113, SCColors.WHITE, false);
            if (thirdPlace != null)
                ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(thirdPlace.score)),
                        165, 113, SCColors.WHITE, false);
            if (thirdPlace != null)
                renderChanges(g, thirdPlace, 113, 108);

            //render player score
            if (playerScore != null)
                ScreenUtils.text(g, this.font, font.plainSubstrByWidth(playerScore.name, 85), 48, 141, SCColors.WHITE, false);
            if (playerScore != null)
                ScreenUtils.centeredText(g, this.font, Component.literal(FORMAT.format(playerScore.score)),
                        165, 141, SCColors.WHITE, false);
            if (playerScore != null)
                renderChanges(g, playerScore, 141, 136);

            renderTimeLeft(g, 12, 31);

            //render fish icon for first/second/third place
            if (fish != null)
                fish.render(g, 30, 142);
        }

        g.pose().popPose();
    }

    //first to x is centered on where the time would be, it isn't always the same width
    private void renderTimeLeft(GuiGraphics g, int x, int y)
    {
        if (tournament.endCondition == Tournament.EndCondition.SCORE)
            ScreenUtils.centeredText(g, this.font, Component.literal(getDisplayTimeLeft()), x + font.width("00:00") / 2, y, -1, false);
        else
            ScreenUtils.text(g, this.font, getDisplayTimeLeft(), x, y, -1, false);
    }

    //full size arrow over the gap between the name and score planks, +X right after the score plank
    private void renderChanges(GuiGraphics g, Tournament.PlayerScore ps, int y, int plankY)
    {
        TournamentScoreChanges.renderPlaceChange(g, tournament, ps.uuid, 138, plankY, false);
        TournamentScoreChanges.renderScoreChange(g, font, tournament, ps.uuid, 183, y, false, SCColors.SCORE_UP, SCColors.SCORE_DOWN, true);
    }

    //semicircle gauge in the clock dome, red behind the pointer and green ahead of it
    private void renderClockGauge(GuiGraphics g)
    {
        //pointer starts on the left and sweeps to the right
        double pointerAngle = Math.PI * (1 - getProgress());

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
    public static float getProgress()
    {
        float progress;

        if (tournament.endCondition == Tournament.EndCondition.SCORE)
        {
            float bestScore = 0;
            for (Tournament.PlayerScore ps : tournament.playerScores)
                bestScore = Math.max(bestScore, ps.score);

            progress = bestScore / tournament.targetScore;
        }
        else
        {
            long elapsed = System.currentTimeMillis() - tournament.startTimeEpoch;
            progress = (float) elapsed / (tournament.durationInTicks * 50);
        }

        return Math.clamp(progress, 0, 1);
    }

    public static String getDisplayTimeLeft()
    {
        //first to x score has no time limit, show the target instead
        if (tournament.endCondition == Tournament.EndCondition.SCORE)
            return Component.translatable("gui.starcatcher.tournament.first_to", tournament.targetScore).getString();

        long endTime = tournament.startTimeEpoch + tournament.durationInTicks * 50;
        long currentTime = System.currentTimeMillis();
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

    public static void onTournamentReceived(Tournament t)
    {
        //show the points gained next to the fish that was just caught
        float delta = TournamentScoreChanges.onTournamentReceived(t, Minecraft.getInstance().player.getUUID());
        if (delta > 0)
            NotificationLayer.showTournamentScore("+" + FORMAT.format(delta));

        //assign with nulls so we can compare the score
        firstPlace = new Tournament.PlayerScore(null, null, 0);
        secondPlace = new Tournament.PlayerScore(null, null, 0);
        thirdPlace = new Tournament.PlayerScore(null, null, 0);

        //if tournament is active
        //get first
        for (Tournament.PlayerScore tps : t.playerScores)
        {
            if (tps.score > thirdPlace.score || thirdPlace.name == null)
            {
                thirdPlace = tps;
            }

            if (tps.score > secondPlace.score || secondPlace.name == null)
            {
                thirdPlace = secondPlace;
                secondPlace = tps;
            }

            if (tps.score > firstPlace.score || firstPlace.name == null)
            {
                secondPlace = firstPlace;
                firstPlace = tps;
            }
        }

        //reset back to null
        if (firstPlace.name == null) firstPlace = null;
        if (secondPlace.name == null) secondPlace = null;
        if (thirdPlace.name == null) thirdPlace = null;

        //set player place name & score
        Optional<Tournament.PlayerScore> optional = t.playerScores.stream().filter(p -> p.uuid.equals(Minecraft.getInstance().player.getUUID())).findFirst();
        optional.ifPresentOrElse(playerScore -> TournamentLayer.playerScore = playerScore, () -> playerScore = new Tournament.PlayerScore(UUID.randomUUID(), "???", 0));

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
