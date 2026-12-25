package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.data.TournamentSavedData;
import com.wdiscute.starcatcher.data.network.tournament.CBClearTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBTournamentAnnouncementPayload;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.data.network.tournament.CBActiveTournamentUpdatePayload;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.registry.SCCriterionTriggers;
import net.minecraft.util.Prediction;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

    //refunds and prizes for players that were offline, given when they log in
    private static final Map<UUID, List<ItemStack>> pendingItems = new HashMap<>();

    //takes the entry cost from the player's inventory, only the item type matters, false if they can't afford it
    public static boolean tryPayEntry(ServerPlayer player, Tournament t, Tournament.PlayerScore playerScore)
    {
        ItemStack cost = t.entryCost;

        //free tournament
        if (cost.isEmpty()) return true;

        Inventory inventory = player.getInventory();

        //main inventory first, then hotbar, offhand and armor
        List<Integer> slots = new ArrayList<>();
        for (int i = 9; i < 36; i++) slots.add(i);
        for (int i = 0; i < 9; i++) slots.add(i);
        slots.add(40);
        for (int i = 36; i < 40; i++) slots.add(i);

        int has = 0;
        for (int i : slots)
            if (ItemStack.isSameItem(inventory.getItem(i), cost)) has += inventory.getItem(i).getCount();

        if (has < cost.getCount())
        {
            player.sendOverlayMessage(Component.translatable("gui.starcatcher.tournament.cannot_afford", cost.getCount(), cost.getHoverName()));
            return false;
        }

        //keeps the exact stacks taken so refunds and prizes keep their components (fish size, enchantments, names)
        List<ItemStack> taken = new ArrayList<>();
        int left = cost.getCount();
        for (int i : slots)
        {
            ItemStack stack = inventory.getItem(i);
            if (left <= 0) continue;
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

    //gives count of the item split into full stacks, extras get dropped, offline and dead players get them when they log in or respawn
    public static void giveItems(MinecraftServer server, UUID uuid, ItemStack item, int count)
    {
        if (item.isEmpty() || count <= 0) return;

        ServerPlayer player = server.getPlayerList().getPlayer(uuid);

        while (count > 0)
        {
            int amount = Math.min(count, item.getMaxStackSize());
            count -= amount;
            ItemStack stack = item.copyWithCount(amount);

            if (player != null && player.isAlive())
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            else
                pendingItems.computeIfAbsent(uuid, o -> new ArrayList<>()).add(stack);
        }

        save(server);
    }

    public static void givePendingItems(ServerPlayer player)
    {
        if (!player.isAlive()) return;

        List<ItemStack> items = pendingItems.remove(player.getUUID());
        if (items == null) return;

        for (ItemStack stack : items)
            player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);

        save(player.level().getServer());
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

    //written to the world on the next autosave
    public static void save(MinecraftServer server)
    {
        TournamentSavedData data = TournamentSavedData.get(server.overworld());
        data.setTournaments(getAll());
        data.setUnseenResults(unseenResults);
        data.setPendingItems(pendingItems);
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
        PacketDistributor.sendToPlayer(sp, new CBActiveTournamentUpdatePayload(tournament, System.currentTimeMillis()));
    }

    public static void clearTournamentToClient(ServerPlayer sp)
    {
        if (sp == null) return;
        PacketDistributor.sendToPlayer(sp, CBClearTournamentPayload.INSTANCE);
    }

    public static void sendUpdateToPlayers(MinecraftServer server, Tournament t)
    {
        for (Tournament.PlayerScore playerScore : t.playerScores)
            sendActiveTournamentUpdateToClient(server.getPlayerList().getPlayer(playerScore.uuid), t);
    }

    public static void syncOpenedStands(MinecraftServer server)
    {
        for (ServerPlayer sp : server.getPlayerList().getPlayers())
            if (sp.containerMenu instanceof StandMenu sm && sm.sbe != null) sm.sbe.sync();
    }

    //tells the player which key toggles the overlay
    public static void sendToggleOverlayMessage(ServerPlayer player)
    {
        player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.press_tab",
                Component.keybind("key.starcatcher.expand_tournament")).withColor(CommonColors.LIGHT_GRAY));
    }

    //removed by the owner before it started
    public static void removeSignedPlayer(MinecraftServer server, Tournament t, Tournament.PlayerScore playerScore)
    {
        refundEntry(server, t, playerScore);
        t.removePlayer(playerScore.uuid);

        ServerPlayer player = server.getPlayerList().getPlayer(playerScore.uuid);
        if (player != null)
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.removed_by_owner", t.name).withColor(CommonColors.LIGHT_GRAY));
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
                removed.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.removed_already_playing", tournament.name).withColor(CommonColors.LIGHT_GRAY));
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
                PacketDistributor.sendToPlayer(player, CBTournamentAnnouncementPayload.started(tournament.name));
                sendToggleOverlayMessage(player);
            }
        }

        save(level.getServer());
    }

    //player signed up after the tournament started
    public static void playerJoinedActiveTournament(Player player, Tournament tournament)
    {
        if (!(player instanceof ServerPlayer joined)) return;

        PacketDistributor.sendToPlayer(joined, CBTournamentAnnouncementPayload.started(tournament.name));
        sendToggleOverlayMessage(joined);

        //update every player in the tournament so the new player shows up in their list
        sendUpdateToPlayers(joined.level().getServer(), tournament);
        save(joined.level().getServer());
    }

    public static void cancelTournament(Level level, Tournament tournament)
    {
        if (tournament == null) return;
        if (tournament.status.isDone()) return;

        MinecraftServer server = level.getServer();
        boolean wasActive = tournament.status == Tournament.Status.ACTIVE;
        tournament.status = Tournament.Status.CANCELED;

        for (Tournament.PlayerScore playerScore : tournament.playerScores)
        {
            //canceled, everyone gets their entry back
            refundEntry(server, tournament, playerScore);

            ServerPlayer player = server.getPlayerList().getPlayer(playerScore.uuid);

            //offline, store it to send when they log in
            if (player == null)
            {
                if (wasActive)
                    unseenResults.computeIfAbsent(playerScore.uuid, o -> new ArrayList<>()).add(tournament.tournamentUUID);
                continue;
            }

            if (wasActive)
                clearTournamentToClient(player);

            //everyone gets a message, except the owner if it never started
            if (wasActive || !playerScore.uuid.equals(tournament.owner))
                sendEndedMessage(player, tournament);
        }

        //only tournaments that started go to the previous tournaments
        if (wasActive)
        {
            tournament.clearRecords();
            activeTournaments.remove(tournament);
            finishedTournaments.add(0, tournament);
        }

        save(server);
    }

    //uuid instead of player so the debug command can score players that aren't logged in
    public static void addScore(MinecraftServer server, UUID uuid, FishProperties fp, @Nullable Identifier rl, boolean perfectCatch, float percentile, int time)
    {
        //only score fishes
        if (!FishApi.isFish(fp)) return;

        List<Tournament> reachedTarget = new ArrayList<>();

        for (Tournament t : activeTournaments)
        {
            List<Tournament.PlayerScore> list = t.playerScores.stream().filter(o -> o.uuid.equals(uuid)).toList();

            if (list.isEmpty()) continue;

            Tournament.PlayerScore first = list.getFirst();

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
        List<Tournament.PlayerScore> mutableList = new ArrayList<>(t.playerScores);
        mutableList.sort((o, o2) -> Float.compare(o2.score, o.score));

        t.playerScores = mutableList;

        syncOpenedStands(server);

        //update to logged in players, from any dimension
        sendUpdateToPlayers(server, t);

        save(server);

        //first to x score, checked after syncing so the winning catch still shows its +x before the end announcement
        return t.endCondition == Tournament.EndCondition.SCORE && t.playerScores.getFirst().score >= t.targetScore;
    }

    public static List<Tournament> getActiveTournaments()
    {
        return activeTournaments;
    }

    public static void tick(ServerTickEvent.Post event)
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

            t.clearRecords();
        }

        finishedTournaments.addAll(0, finished);
        activeTournaments.removeAll(finished);

        syncOpenedStands(server);
        save(server);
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

        PacketDistributor.sendToPlayer(player, new CBTournamentAnnouncementPayload(t.name, true, Optional.ofNullable(winner).map(o -> o.name), score, timeMS, firstTo));
    }

    //offline results and canceled tournaments go to chat, there can be more than one
    public static void sendEndedMessage(ServerPlayer player, Tournament t)
    {
        if (t.status == Tournament.Status.CANCELED)
        {
            player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.canceled", t.name));
            return;
        }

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
                    player.sendSystemMessage(Component.translatable("gui.starcatcher.tournament.ended_while_offline").withColor(CommonColors.LIGHT_GRAY));
                    sentHeader = true;
                }

                sendEndedMessage(player, t);
                if (t.status == Tournament.Status.FINISHED)
                    triggerPlacementCriterion(player, t);
            }
        }

        save(player.level().getServer());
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
        finishedTournaments.addAll(tournaments.stream().filter(t -> t.status.isDone()).toList());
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
