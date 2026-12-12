package com.wdiscute.starcatcher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.Tournament;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TournamentSavedData extends SavedData
{
    //player uuid -> tournaments that ended while they were offline
    public static final Codec<Map<UUID, List<UUID>>> UNSEEN_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.CODEC.listOf());
    public static final String UNSEEN_NAME = "unseen_results";

    //player uuid -> refunds and prizes waiting for them to log in
    public static final Codec<Map<UUID, List<ItemStack>>> PENDING_ITEMS_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf());

    public static final SavedDataType<TournamentSavedData> ID = new SavedDataType<>(
            Starcatcher.rl("tournaments"),
            TournamentSavedData::new,
            _ ->
                    RecordCodecBuilder.create(instance -> instance.group(
                            Tournament.CODEC.listOf().fieldOf("tournaments").forGetter(o -> o.tournaments),
                            UNSEEN_CODEC.optionalFieldOf("unseen_results", Map.of()).forGetter(o -> o.unseenResults),
                            PENDING_ITEMS_CODEC.optionalFieldOf("pending_items", Map.of()).forGetter(o -> o.pendingItems)
                    ).apply(instance, TournamentSavedData::new))
    );

    public static final Codec<List<Tournament>> CODEC = Tournament.CODEC.listOf();
    public static final String NAME = "tournaments";

    private List<Tournament> tournaments = new ArrayList<>();
    private Map<UUID, List<UUID>> unseenResults = new HashMap<>();
    private Map<UUID, List<ItemStack>> pendingItems = new HashMap<>();

    public TournamentSavedData(List<Tournament> tournaments, Map<UUID, List<UUID>> unseenResults, Map<UUID, List<ItemStack>> pendingItems)
    {
        this.tournaments = tournaments;
        this.unseenResults = new HashMap<>(unseenResults);
        this.pendingItems = new HashMap<>(pendingItems);
    }

    public TournamentSavedData(ServerLevel serverLevel)
    {

    }

    public static TournamentSavedData get(ServerLevel level)
    {
        return level.getDataStorage().computeIfAbsent(ID);
    }

    public List<Tournament> getTournaments()
    {
        return tournaments;
    }

    public void setTournaments(List<Tournament> tournaments)
    {
        this.tournaments = tournaments;
        setDirty();
    }

    public Map<UUID, List<UUID>> getUnseenResults()
    {
        return unseenResults;
    }

    public void setUnseenResults(Map<UUID, List<UUID>> unseenResults)
    {
        //copy so later changes in TournamentHandler dont change what gets saved
        this.unseenResults = new HashMap<>(unseenResults);
        setDirty();
    }

    public Map<UUID, List<ItemStack>> getPendingItems()
    {
        return pendingItems;
    }

    public void setPendingItems(Map<UUID, List<ItemStack>> pendingItems)
    {
        //copy so later changes in TournamentHandler dont change what gets saved
        this.pendingItems = new HashMap<>(pendingItems);
        setDirty();
    }
}
