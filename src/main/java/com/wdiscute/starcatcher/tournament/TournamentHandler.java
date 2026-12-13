package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.fish.CatchInfo;
import com.wdiscute.starcatcher.data.network.tournament.CBClearTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBFinishedTournamentsListPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBTournamentAnnouncementPayload;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.data.network.tournament.CBActiveTournamentUpdatePayload;
import com.wdiscute.starcatcher.registry.SCCriterionTriggers;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.PacketDistributor;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.nikdo53.neobackports.utils.CommonColorsNeo;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

public class TournamentHandler
{
    private static final List<Tournament> finishedTournaments = new ArrayList<>();
    private static final List<Tournament> activeTournaments = new ArrayList<>();

    private static final Map<UUID, List<UUID>> unseenResults = new HashMap<>();

    //refunds and prizes for players that were offline, given when they log in
    private static final Map<UUID, List<ItemStack>> pendingItems = new HashMap<>();

    //takes the entry cost from the player's inventory, only the item type matters, false if they can't afford it
    public static boolean tryPayEntry(ServerPlayer player, Tournament t, Tournament.PlayerScore playerScore)
    {
        ItemStack cost = t.entryCost;

        //free tournament
        if (cost.isEmpty()) return true;

        Inventory inventory = player.getInventory();

        int has = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (ItemStack.isSameItem(inventory.getItem(i), cost)) has += inventory.getItem(i).getCount();

        if (has < cost.getCount())
        {
            player.displayClientMessage(Component.translatable("gui.starcatcher.tournament.cannot_afford", cost.getCount(), cost.getHoverName()), true);
            return false;
        }

        //keeps the exact stacks taken so refunds and prizes keep their components (fish size, enchantments, names)
        List<ItemStack> taken = new ArrayList<>();
        int left = cost.getCount();
        for (int i = 0; i < inventory.getContainerSize() && left > 0; i++)
        {
            ItemStack stack = inventory.getItem(i);
            if (!ItemStack.isSameItem(stack, cost)) continue;

            int amount = Math.min(left, stack.getCount());
            taken.add(stack.split(amount));
            left -= amount;
        }

        inventory.setChanged();
        playerScore.paidEntry = taken;
        return true;
    }

    //gives back what the player paid to sign up
    public static void refundEntry(MinecraftServer server, Tournament t, Tournament.PlayerScore playerScore)
    {
        List<ItemStack> paid = playerScore.paidEntry;
        playerScore.paidEntry = new ArrayList<>();

        for (ItemStack stack : paid)
            giveItems(server, playerScore.uuid, stack, stack.getCount());
    }

    //everything paid goes to the winner, everyone gets theirs back if nobody won
    public static void awardEntryCosts(MinecraftServer server, Tournament t)
    {
        Tournament.PlayerScore winner = getWinner(t);

        for (Tournament.PlayerScore playerScore : t.playerScores)
        {
            if (winner == null)
            {
                refundEntry(server, t, playerScore);
                continue;
            }

            List<ItemStack> paid = playerScore.paidEntry;
            playerScore.paidEntry = new ArrayList<>();

            for (ItemStack stack : paid)
                giveItems(server, winner.uuid, stack, stack.getCount());
        }
    }

    //gives count of the item split into full stacks, extras get dropped, offline players get them when they log in
    public static void giveItems(MinecraftServer server, UUID uuid, ItemStack item, int count)
    {
        if (item.isEmpty() || count <= 0) return;

        ServerPlayer player = server.getPlayerList().getPlayer(uuid);

        while (count > 0)
        {
            int amount = Math.min(count, item.getMaxStackSize());
            count -= amount;
            ItemStack stack = item.copyWithCount(amount);

            if (player != null)
                player.getInventory().placeItemBackInInventory(stack);
            else
                pendingItems.computeIfAbsent(uuid, o -> new ArrayList<>()).add(stack);
        }
    }

    public static void givePendingItems(ServerPlayer player)
    {
        List<ItemStack> items = pendingItems.remove(player.getUUID());
        if (items == null) return;

        for (ItemStack stack : items)
            player.getInventory().placeItemBackInInventory(stack);
    }

    public static Map<UUID, List<ItemStack>> getPendingItems()
    {
        return pendingItems;
    }

    public static void setPendingItems(Map<UUID, List<ItemStack>> map)
    {
        //copy into mutable collections, the codec gives back immutable ones
        pendingItems.clear();
        map.forEach((player, items) -> pendingItems.put(player, new ArrayList<>(items)));
    }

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
        PacketDistributorNeo.sendToPlayer(sp, new CBActiveTournamentUpdatePayload(tournament));
    }

    public static void clearTournamentToClient(ServerPlayer sp)
    {
        if (sp == null) return;
        PacketDistributorNeo.sendToPlayer(sp, new CBClearTournamentPayload(":)"));
    }

    public static void startTournament(Player playerWhoStartedTheTournament, Tournament tournament)
    {
        Level level = playerWhoStartedTheTournament.level();

        //players can sign up to more than one preparing tournament, remove the ones already playing in an active one
        List<Tournament.PlayerScore> kept = new ArrayList<>();
        for (Tournament.PlayerScore playerScore : tournament.playerScores)
        {
            if (getTournamentForPlayer(playerScore.uuid) == null)
            {
                kept.add(playerScore);
                continue;
            }

            refundEntry(level.getServer(), tournament, playerScore);

            ServerPlayer removed = level.getServer().getPlayerList().getPlayer(playerScore.uuid);
            if (removed != null)
                removed.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.removed_already_playing", tournament.name).withColor(CommonColorsNeo.LIGHT_GRAY));
        }
        tournament.playerScores = kept;

        activeTournaments.add(tournament);
        tournament.status = Tournament.Status.ACTIVE;
        tournament.startTimeEpoch = System.currentTimeMillis();

        for (Tournament.PlayerScore playerScore : tournament.playerScores)
        {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerScore.uuid);
            sendActiveTournamentUpdateToClient(player, tournament);

            if (player != null)
            {
                PacketDistributorNeo.sendToPlayer(player, CBTournamentAnnouncementPayload.started(tournament.name));
                player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.press_tab").withColor(CommonColorsNeo.LIGHT_GRAY));
            }
        }
    }

    //player signed up after the tournament started
    public static void playerJoinedActiveTournament(Player player, Tournament tournament)
    {
        if (!(player instanceof ServerPlayer joined)) return;

        PacketDistributorNeo.sendToPlayer(joined, CBTournamentAnnouncementPayload.started(tournament.name));
        joined.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.press_tab").withColor(CommonColorsNeo.LIGHT_GRAY));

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
            //canceled, everyone gets their entry back
            refundEntry(level.getServer(), tournament, entry);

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
                PacketDistributorNeo.sendToPlayer(player, new CBFinishedTournamentsListPayload(TournamentHandler.getFinishedTournaments()));
            }
        }
    }

    //uuid instead of player so the debug command can score players that aren't logged in
    public static void addScore(MinecraftServer server, UUID uuid, FishProperties fp, @Nullable ResourceLocation rl, boolean perfectCatch, float percentile, int time)
    {
        //only score fishes
        if (!fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH)) return;

        List<Tournament> reachedTarget = new ArrayList<>();

        for (Tournament t : activeTournaments)
        {
            List<Tournament.PlayerScore> list = t.playerScores.stream().filter(o -> o.uuid.equals(uuid)).toList();

            if (list.isEmpty()) continue;

            Tournament.PlayerScore first = list.get(0);

            boolean changed = false;

            //complex, rarity score plus percentile and perfect catch bonuses
            if (t.scoreSettings.mode == TournamentScoreSettings.Mode.COMPLEX)
            {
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

                //lower percentile is a bigger fish, percentile 0 adds the base score once per multiplier
                float extraAwardPercentile = baseScore * ((100 - percentile) / 100) * t.scoreSettings.percentileMultiplier;

                float award = baseScore + extraAwardPercentile;

                //perfect catches multiply the whole catch, 2 doubles it
                if (perfectCatch)
                    award *= t.scoreSettings.perfectCatchMultiplier;
                if (award > 0)
                {
                    first.score += award;
                    changed = true;
                }
            }

            //total catches, every fish is worth 1, perfect catches can be worth 2
            if (t.scoreSettings.mode == TournamentScoreSettings.Mode.TOTAL_CATCHES)
            {
                first.score += 1;
                if (perfectCatch && t.scoreSettings.perfectCatchDoubles)
                    first.score += 1;
                changed = true;
            }

            //biggest & fastest, each species has a point for the lowest percentile and one for the fastest catch
            if (t.scoreSettings.mode == TournamentScoreSettings.Mode.BIGGEST_AND_FASTEST && rl != null)
            {
                Tournament.CatchRecord biggest = t.biggestCatches.get(rl);
                if (biggest == null || percentile < biggest.value)
                {
                    t.biggestCatches.put(rl, new Tournament.CatchRecord(uuid, percentile));
                    changed = true;
                }

                //skipped minigames have no time
                Tournament.CatchRecord fastest = t.fastestCatches.get(rl);
                if (time > 0 && (fastest == null || time < fastest.value))
                {
                    t.fastestCatches.put(rl, new Tournament.CatchRecord(uuid, time));
                    changed = true;
                }

                //recount everyone, a new record steals the point from whoever held it
                if (changed)
                {
                    for (Tournament.PlayerScore playerScore : t.playerScores)
                    {
                        playerScore.score = 0;
                        for (Tournament.CatchRecord record : t.biggestCatches.values())
                            if (record.uuid.equals(playerScore.uuid)) playerScore.score++;
                        for (Tournament.CatchRecord record : t.fastestCatches.values())
                            if (record.uuid.equals(playerScore.uuid)) playerScore.score++;
                    }
                }
            }

            //unique species, only the first catch of each fish is worth 1
            if (t.scoreSettings.mode == TournamentScoreSettings.Mode.UNIQUE_SPECIES)
            {
                if (rl != null && !first.caughtSpecies.contains(rl))
                {
                    first.caughtSpecies.add(rl);
                    first.score += 1;
                    changed = true;
                }
            }

            //nothing changed, no need to sort or sync
            if (!changed) continue;

            if (scoresChanged(server, t))
                reachedTarget.add(t);
        }

        finishTournaments(server, reachedTarget);
    }

    //sorts, syncs stands and clients, returns true if a first to x score tournament reached its target and should be finished
    public static boolean scoresChanged(MinecraftServer server, Tournament t)
    {
        List<Tournament.PlayerScore> mutableList = new ArrayList<>(){{
            this.addAll(t.playerScores);
        }};

        mutableList.sort((o, o2) -> Float.compare(o2.score, o.score));

        t.playerScores = mutableList;

        //send blockstate update to every opened stand
        for (ServerPlayer sp : server.getPlayerList().getPlayers())
        {
            if (sp.containerMenu instanceof StandMenu sm)
            {
                if (sm.sbe != null) sm.sbe.sync();
            }
        }

        //update to logged in players, from any dimension
        for (Tournament.PlayerScore playerScore : t.playerScores)
        {
            ServerPlayer sp = server.getPlayerList().getPlayer(playerScore.uuid);
            sendActiveTournamentUpdateToClient(sp, t);
        }

        //first to x score, checked after syncing so the winning catch still shows its +x before the end announcement
        return t.endCondition == Tournament.EndCondition.SCORE && t.playerScores.get(0).score >= t.targetScore;
    }

    public static List<Tournament> getActiveTournaments()
    {
        return activeTournaments;
    }

    public static void tick(TickEvent.ServerTickEvent event)
    {
        MinecraftServer server = event.getServer();
        long levelTicks = server.getTickCount();
        if (levelTicks % 20 != 0) return;

        List<Tournament> finished = new ArrayList<>();
        for (Tournament t : activeTournaments)
        {
            //first to x score tournaments have no time limit
            if (t.endCondition != Tournament.EndCondition.TIME) continue;

            //if tournament time has past
            if (System.currentTimeMillis() >= t.startTimeEpoch + t.durationInTicks * 50)
                finished.add(t);
        }

        finishTournaments(server, finished);
    }

    public static void finishTournaments(MinecraftServer server, List<Tournament> finished)
    {
        //no tournaments finished
        if (finished.isEmpty()) return;

        for (Tournament t : finished)
        {
            t.status = Tournament.Status.FINISHED;

            //prize
            awardEntryCosts(server, t);

            //send message and packet to every player playing
            for (var playerScore : t.playerScores)
            {
                ServerPlayer player = server.getPlayerList().getPlayer(playerScore.uuid);
                if (player != null)
                {
                    TournamentHandler.clearTournamentToClient(player);
                    sendEndedAnnouncement(player, t);
                    triggerPlacementCriterion(player, t);
                }
                else
                {
                    //offline, store it to send when they log in
                    unseenResults.computeIfAbsent(playerScore.uuid, o -> new ArrayList<>()).add(t.tournamentUUID);
                }
            }
        }

        //send blockstate update to every opened stand
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (player.containerMenu instanceof StandMenu sm)
            {
                if (sm.sbe != null) sm.sbe.sync();
            }
        }

        finishedTournaments.addAll(0, finished);
        activeTournaments.removeAll(finished);

        //update finished tournaments to client
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PacketDistributorNeo.sendToPlayer(player, new CBFinishedTournamentsListPayload(TournamentHandler.getFinishedTournaments()));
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

    //online players get the announcement on screen
    public static void sendEndedAnnouncement(ServerPlayer player, Tournament t)
    {
        Tournament.PlayerScore winner = getWinner(t);

        //first to x shows how long the winner took, the others show the score
        boolean firstTo = t.endCondition == Tournament.EndCondition.SCORE;
        float score = winner == null ? 0 : winner.score;
        long timeMS = System.currentTimeMillis() - t.startTimeEpoch;

        PacketDistributorNeo.sendToPlayer(player, new CBTournamentAnnouncementPayload(t.name, true, Optional.ofNullable(winner).map(o -> o.name), score, timeMS, firstTo));
    }

    //offline results go to chat, there can be more than one
    public static void sendEndedMessage(ServerPlayer player, Tournament t)
    {
        Tournament.PlayerScore winner = getWinner(t);

        if (winner == null)
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended.no_winner", t.name));
        else
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended",
                    t.name, winner.name, t.scoreSettings.format(winner.score)));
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
                    player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended_while_offline").withColor(CommonColorsNeo.LIGHT_GRAY));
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
        if (placement > 0) SCCriterionTriggers.TOURNAMENT.trigger(player, placement);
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
        return getTournamentForPlayer(player.getUUID());
    }

    public static Tournament getTournamentForPlayer(UUID uuid)
    {
        AtomicReference<Tournament> tToReturn = new AtomicReference<>();
        activeTournaments.forEach(t ->
        {
            Stream<Tournament.PlayerScore> tournamentPlayerScoreStream = t.playerScores.stream().filter(playerScore -> playerScore.uuid.equals(uuid));
            if (tournamentPlayerScoreStream.findFirst().isPresent()) tToReturn.set(t);
        });

        return tToReturn.get();
    }
}
