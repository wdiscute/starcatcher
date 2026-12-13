package com.wdiscute.starcatcher.fish;

/**
 * Result of a minigame started with {@link FishApi#startMinigame(net.minecraft.server.level.ServerPlayer, FishProperties, java.util.List, java.util.function.Consumer)}.
 *
 * @param completed         if the minigame was won
 * @param time              how long the minigame took in ticks, 0 if it was skipped
 * @param completedTreasure if the treasure bar was completed
 * @param perfectCatch      if the minigame was won without missing
 * @param hits              how many sweet spots were hit in a row at the end
 * @param canceled          if the minigame never finished, because another one replaced it or the player logged out
 */
public record MinigameResult(boolean completed, int time, boolean completedTreasure, boolean perfectCatch, int hits, boolean canceled)
{
    /**
     * Given when the minigame was replaced by another one or the player logged out.
     */
    public static final MinigameResult CANCELED = new MinigameResult(false, 0, false, false, 0, true);

    /**
     * Used when the minigame is skipped and the catch counts as won right away.
     */
    public static final MinigameResult SKIPPED = new MinigameResult(true, 0, false, false, 0, false);
}
