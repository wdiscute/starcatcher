package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.fish.CatchInfo;
import com.wdiscute.starcatcher.data.network.tournament.CBClearTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBFinishedTournamentsListPayload;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.data.network.tournament.CBActiveTournamentUpdatePayload;
import com.wdiscute.starcatcher.registry.SCCriterionTriggers;
import net.minecraft.network.chat.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

public class TournamentHandler
{
    private static final List<Tournament> finishedTournaments = new ArrayList<>();
    private static final List<Tournament> activeTournaments = new ArrayList<>();

    private static final Map<UUID, List<UUID>> unseenResults = new HashMap<>();

    public static Tournament getActiveTournamentOrNull(UUID uuid)
    {
        for (Tournament t : activeTournaments)
            if (t.tournamentUUID.equals(uuid)) return t;

        return null;
    }

    public static List<Tournament> getFinishedTournaments()
    {
        return finishedTournaments;
    }

    public static void sendActiveTournamentUpdateToClient(ServerPlayer sp, Tournament tournament)
    {
        if (sp == null || tournament == null) return;
        PacketDistributor.sendToPlayer(sp, new CBActiveTournamentUpdatePayload(tournament));
    }

    public static void clearTournamentToClient(ServerPlayer sp)
    {
        if (sp == null) return;
        PacketDistributor.sendToPlayer(sp, new CBClearTournamentPayload(":)"));
    }

    public static void startTournament(Player playerWhoStartedTheTournament, Tournament tournament)
    {
        activeTournaments.add(tournament);
        tournament.status = Tournament.Status.ACTIVE;
        tournament.startTimeEpoch = System.currentTimeMillis();

        Level level = playerWhoStartedTheTournament.level();
        for (Tournament.PlayerScore playerScore : tournament.playerScores)
        {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerScore.uuid);
            sendActiveTournamentUpdateToClient(player, tournament);

            if (player != null)
            {
                player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.started", tournament.name));
                player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.press_tab").withColor(CommonColors.LIGHT_GRAY));
            }
        }
    }

    //player signed up after the tournament started
    public static void playerJoinedActiveTournament(Player player, Tournament tournament)
    {
        if (!(player instanceof ServerPlayer joined)) return;

        joined.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.started", tournament.name));
        joined.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.press_tab").withColor(CommonColors.LIGHT_GRAY));

        //update every player in the tournament so the new player shows up in their list
        for (Tournament.PlayerScore playerScore : tournament.playerScores)
        {
            ServerPlayer sp = joined.getServer().getPlayerList().getPlayer(playerScore.uuid);
            sendActiveTournamentUpdateToClient(sp, tournament);
        }
    }

    public static void cancelTournament(Level level, Tournament tournament)
    {
        if (tournament == null || tournament.status == Tournament.Status.FINISHED) return;

        for (var entry : tournament.playerScores)
        {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(entry.uuid);
            sendActiveTournamentUpdateToClient(player, tournament);
            clearTournamentToClient(player);
        }

        tournament.status = Tournament.Status.FINISHED;
        activeTournaments.remove(tournament);
        finishedTournaments.add(0, tournament);

        //update finished tournaments to client
        if (level instanceof ServerLevel serverLevel)
        {
            for (ServerPlayer player : serverLevel.getServer().getPlayerList().getPlayers())
            {
                PacketDistributor.sendToPlayer(player, new CBFinishedTournamentsListPayload(TournamentHandler.getFinishedTournaments()));
            }
        }
    }

    public static void addScore(Player player, FishProperties fp, boolean perfectCatch, float percentile)
    {
        //only score fishes
        if (!fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH)) return;


        for (Tournament t : activeTournaments)
        {
            List<Tournament.PlayerScore> list = t.playerScores.stream().filter(o -> o.uuid.equals(player.getUUID())).toList();

            if (list.isEmpty()) continue;

            Tournament.PlayerScore first = list.getFirst();

            float baseScore = switch (fp.rarity())
            {
                case TRASH -> t.scoreSettings.trashScore;
                case COMMON -> t.scoreSettings.commonScore;
                case UNCOMMON -> t.scoreSettings.uncommonScore;
                case RARE -> t.scoreSettings.rareScore;
                case EPIC -> t.scoreSettings.epicScore;
                case LEGENDARY -> t.scoreSettings.legendaryScore;
                default -> 0;
            };

            float extraAwardPercentile = baseScore * ((100 - percentile) / 100) * t.scoreSettings.percentileMultiplier;
            float extraAwardPerfectCatch = 0;
            if (perfectCatch)
                extraAwardPerfectCatch = baseScore * t.scoreSettings.perfectCatchMultiplier;

            first.score += baseScore + extraAwardPercentile + extraAwardPerfectCatch;

            List<Tournament.PlayerScore> mutableList = new ArrayList<>(){{
                this.addAll(t.playerScores);
            }};

            mutableList.sort((o, o2) -> Float.compare(o2.score, o.score));

            t.playerScores = mutableList;

            //send blockstate update to every opened stand
            for (ServerPlayer sp : player.getServer().getPlayerList().getPlayers())
            {
                if (sp.containerMenu instanceof StandMenu sm)
                {
                    if (sm.sbe != null) sm.sbe.sync();
                }
            }

            //update to logged in players
            for (Tournament.PlayerScore playerScore : t.playerScores)
            {
                Player playerByUUID = player.level().getPlayerByUUID(playerScore.uuid);
                if (playerByUUID != null)
                    PacketDistributor.sendToPlayer((ServerPlayer) playerByUUID, new CBActiveTournamentUpdatePayload(t));
            }
        }
    }

    public static void tick(ServerTickEvent.Post event)
    {
        MinecraftServer server = event.getServer();
        long levelTicks = server.getTickCount();
        if (levelTicks % 20 != 0) return;

        List<Tournament> finished = new ArrayList<>();
        for (Tournament t : activeTournaments)
        {
            //if tournament time has past
            if (System.currentTimeMillis() >= t.startTimeEpoch + t.durationInTicks * 50)
            {
                finished.add(t);
                t.status = Tournament.Status.FINISHED;

                //send blockstate update to every opened stand
                for (ServerPlayer player : server.getPlayerList().getPlayers())
                {
                    if (player.containerMenu instanceof StandMenu sm)
                    {
                        if (sm.sbe != null) sm.sbe.sync();
                    }
                }

                //send message and packet to every player playing
                for (var playerScore : t.playerScores)
                {
                    ServerPlayer player = server.getPlayerList().getPlayer(playerScore.uuid);
                    if (player != null)
                    {
                        TournamentHandler.clearTournamentToClient(player);
                        sendEndedMessage(player, t);
                        triggerPlacementCriterion(player, t);
                    }
                    else
                    {
                        //offline, store it to send when they log in
                        unseenResults.computeIfAbsent(playerScore.uuid, o -> new ArrayList<>()).add(t.tournamentUUID);
                    }
                }

            }
        }

        //no tournaments finished
        if (finished.isEmpty()) return;

        finishedTournaments.addAll(0, finished);
        activeTournaments.removeAll(finished);

        //update finished tournaments to client
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PacketDistributor.sendToPlayer(player, new CBFinishedTournamentsListPayload(TournamentHandler.getFinishedTournaments()));
        }
    }

    //highest score player, null if nobody scored (ties go to whoever is first in the list)
    @Nullable
    public static Tournament.PlayerScore getWinner(Tournament t)
    {
        Tournament.PlayerScore winner = null;
        float bestScore = 0;

        for (Tournament.PlayerScore playerscore : t.playerScores)
        {
            if (playerscore.score > bestScore)
            {
                winner = playerscore;
                bestScore = playerscore.score;
            }
        }

        return winner;
    }

    public static void sendEndedMessage(ServerPlayer player, Tournament t)
    {
        Tournament.PlayerScore winner = getWinner(t);

        if (winner == null)
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended.no_winner", t.name));
        else
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended",
                    t.name, winner.name, String.format("%.1f", winner.score)));
    }

    //results of tournaments that ended while the player was offline
    public static void sendUnseenResults(ServerPlayer player)
    {
        List<UUID> tournaments = unseenResults.remove(player.getUUID());
        if (tournaments == null) return;

        boolean sentHeader = false;
        for (UUID uuid : tournaments)
        {
            for (Tournament t : finishedTournaments)
            {
                if (!t.tournamentUUID.equals(uuid)) continue;

                if (!sentHeader)
                {
                    player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended_while_offline").withColor(CommonColors.LIGHT_GRAY));
                    sentHeader = true;
                }

                sendEndedMessage(player, t);
                triggerPlacementCriterion(player, t);
            }
        }
    }

    //placement of a player in a tournament, 0 if they didn't score
    public static int getPlacement(Tournament t, UUID uuid)
    {
        Tournament.PlayerScore own = null;
        for (Tournament.PlayerScore playerScore : t.playerScores)
            if (playerScore.uuid.equals(uuid)) own = playerScore;

        if (own == null || own.score <= 0) return 0;

        //one place down for every player with a higher score
        int placement = 1;
        for (Tournament.PlayerScore playerScore : t.playerScores)
            if (playerScore.score > own.score) placement++;

        return placement;
    }

    public static void triggerPlacementCriterion(ServerPlayer player, Tournament t)
    {
        int placement = getPlacement(t, player.getUUID());
        if (placement > 0) SCCriterionTriggers.TOURNAMENT.get().trigger(player, placement);
    }

    public static Map<UUID, List<UUID>> getUnseenResults()
    {
        return unseenResults;
    }

    public static void setUnseenResults(Map<UUID, List<UUID>> map)
    {
        //copy into mutable collections, the codec gives back immutable ones
        unseenResults.clear();
        map.forEach((player, tournaments) -> unseenResults.put(player, new ArrayList<>(tournaments)));
    }

    public static List<Tournament> getAll()
    {
        List<Tournament> t = new ArrayList<>();
        t.addAll(activeTournaments);
        t.addAll(finishedTournaments);
        return t;
    }

    public static void setAll(List<Tournament> tournaments)
    {
        activeTournaments.clear();
        activeTournaments.addAll(tournaments.stream().filter(t -> t.status.equals(Tournament.Status.ACTIVE)).toList());

        finishedTournaments.clear();
        finishedTournaments.addAll(tournaments.stream().filter(t -> t.status.equals(Tournament.Status.FINISHED)).toList());
    }

    public static Tournament getTournamentForPlayer(Player player)
    {
        AtomicReference<Tournament> tToReturn = new AtomicReference<>();
        activeTournaments.forEach(t ->
        {
            Stream<Tournament.PlayerScore> tournamentPlayerScoreStream = t.playerScores.stream().filter(playerScore -> playerScore.uuid.equals(player.getUUID()));
            if (tournamentPlayerScoreStream.findFirst().isPresent()) tToReturn.set(t);
        });

        return tToReturn.get();
    }
}
