package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.nikdo53.neobackports.utils.FastColorNeo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

//client side, compares every tournament update with the last one to show +X and place changes on the scoreboards
public class TournamentScoreChanges
{
    //green up and red down arrows are on the overlay texture
    private static final ScreenUtils.Image OVERLAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/overlay.png"), 420, 260);

    //how long the +X and arrows show, they stay fully visible for the hold and fade out on the rest
    private static final int SHOW_MS = 5000;
    private static final int HOLD_MS = 2000;

    //last score and place of every player, per tournament
    private static final Map<UUID, Map<UUID, Float>> lastScores = new HashMap<>();
    private static final Map<UUID, Map<UUID, Integer>> lastPlaces = new HashMap<>();

    //current changes of every player, per tournament
    private static final Map<UUID, Map<UUID, Change>> changes = new HashMap<>();

    public static class Change
    {
        public float scoreDelta;
        public long scoreChangedMS;
        public int placeDelta;
        public long placeChangedMS;
    }

    //returns how much the score of the given player changed, 0 if it didn't or it's the first time this tournament is seen
    public static float onTournamentReceived(Tournament t, UUID player)
    {
        float playerDelta = 0;
        long now = System.currentTimeMillis();

        Map<UUID, Float> oldScores = lastScores.get(t.tournamentUUID);
        Map<UUID, Integer> oldPlaces = lastPlaces.get(t.tournamentUUID);
        Map<UUID, Change> tournamentChanges = changes.computeIfAbsent(t.tournamentUUID, o -> new HashMap<>());

        Map<UUID, Float> newScores = new HashMap<>();
        Map<UUID, Integer> newPlaces = new HashMap<>();

        List<Tournament.PlayerScore> scores = t.playerScores;
        for (int i = 0; i < scores.size(); i++)
        {
            Tournament.PlayerScore playerScore = scores.get(i);
            newScores.put(playerScore.uuid, playerScore.score);
            newPlaces.put(playerScore.uuid, i);

            //first time seeing this tournament, nothing to compare with
            if (oldScores == null) continue;
            if (!oldScores.containsKey(playerScore.uuid)) continue;

            Change change = tournamentChanges.computeIfAbsent(playerScore.uuid, o -> new Change());

            //score, adds up with the previous change if it's still showing
            float delta = playerScore.score - oldScores.get(playerScore.uuid);
            if (delta != 0)
            {
                if (now > change.scoreChangedMS + SHOW_MS)
                    change.scoreDelta = 0;
                change.scoreDelta += delta;
                change.scoreChangedMS = now;
            }

            if (playerScore.uuid.equals(player))
                playerDelta = delta;

            //place, lower index is a better place
            int placeDelta = oldPlaces.get(playerScore.uuid) - i;
            if (placeDelta != 0)
            {
                change.placeDelta = placeDelta;
                change.placeChangedMS = now;
            }
        }

        lastScores.put(t.tournamentUUID, newScores);
        lastPlaces.put(t.tournamentUUID, newPlaces);

        return playerDelta;
    }

    //fading +X / -X, floats up while it fades
    public static void renderScoreChange(GuiGraphics g, Font font, Tournament t, UUID player, int x, int y, boolean alignRight, int upColor, int downColor, boolean shadow)
    {
        Map<UUID, Change> tournamentChanges = changes.get(t.tournamentUUID);
        if (tournamentChanges == null) return;

        Change change = tournamentChanges.get(player);
        if (change == null) return;
        if (change.scoreDelta == 0) return;

        long msSince = System.currentTimeMillis() - change.scoreChangedMS;
        if (msSince > SHOW_MS) return;

        int alpha = getAlpha(msSince);

        //text with very low alpha renders fully visible instead
        if (alpha < 10) return;

        String text = "-" + TournamentLayer.FORMAT.format(Math.abs(change.scoreDelta));
        int color = downColor;
        if (change.scoreDelta > 0)
        {
            text = "+" + TournamentLayer.FORMAT.format(change.scoreDelta);
            color = upColor;
        }

        if (alignRight)
            x -= font.width(text);

        ScreenUtils.text(g, font, text, x, y, FastColorNeo.ARGB32.color(alpha, color), shadow);
    }

    //fully visible for the hold, then eases out with smoothstep so the end is gentle
    private static int getAlpha(long msSince)
    {
        if (msSince <= HOLD_MS) return 255;

        float progress = (float) (msSince - HOLD_MS) / (SHOW_MS - HOLD_MS);
        float fade = 1 - progress * progress * (3 - 2 * progress);
        return (int) (fade * 255);
    }

    //fading green up / red down arrow, 16x16 or 8x8 at half size
    public static void renderPlaceChange(GuiGraphics g, Tournament t, UUID player, int x, int y, boolean halfSize)
    {
        Map<UUID, Change> tournamentChanges = changes.get(t.tournamentUUID);
        if (tournamentChanges == null) return;

        Change change = tournamentChanges.get(player);
        if (change == null) return;
        if (change.placeDelta == 0) return;

        long msSince = System.currentTimeMillis() - change.placeChangedMS;
        if (msSince > SHOW_MS) return;

        int alpha = getAlpha(msSince);

        int u = 208;
        if (change.placeDelta > 0)
            u = 192;

        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        if (halfSize)
            g.pose().scale(0.5f, 0.5f, 1);

        ScreenUtils.setColor(FastColorNeo.ARGB32.color(alpha, 0xffffff));
        OVERLAY.render(g, 0, 0, u, 48, 16, 16);
        ScreenUtils.resetColor();

        g.pose().popPose();
    }
}
