package com.wdiscute.starcatcher.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.Tournament;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TournamentSavedData extends SavedData
{
    public static final Codec<List<Tournament>> CODEC = Tournament.CODEC.listOf();
    public static final String NAME = "tournaments";

    //player uuid -> tournaments that ended while they were offline
    public static final Codec<Map<UUID, List<UUID>>> UNSEEN_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.CODEC.listOf());
    public static final String UNSEEN_NAME = "unseen_results";

    //player uuid -> refunds and prizes waiting for them to log in
    public static final Codec<Map<UUID, List<ItemStack>>> PENDING_ITEMS_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf());
    public static final String PENDING_ITEMS_NAME = "pending_items";

    private List<Tournament> tournaments = new ArrayList<>();
    private Map<UUID, List<UUID>> unseenResults = new HashMap<>();
    private Map<UUID, List<ItemStack>> pendingItems = new HashMap<>();

    public TournamentSavedData(List<Tournament> tournaments, Map<UUID, List<UUID>> unseenResults, Map<UUID, List<ItemStack>> pendingItems)
    {
        this.tournaments = tournaments;
        this.unseenResults = new HashMap<>(unseenResults);
        this.pendingItems = new HashMap<>(pendingItems);
    }

    public TournamentSavedData()
    {

    }

    public static TournamentSavedData get(ServerLevel level)
    {
        return level.getDataStorage().computeIfAbsent(factory(), NAME);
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

    public static SavedData.Factory<TournamentSavedData> factory()
    {
        return new SavedData.Factory<>(TournamentSavedData::new, TournamentSavedData::load);
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider registries)
    {
        //registry ops, item stacks with enchantments can't be saved without them
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);

        CODEC.encodeStart(ops, tournaments)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(NAME, tag));

        UNSEEN_CODEC.encodeStart(ops, unseenResults)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(UNSEEN_NAME, tag));

        PENDING_ITEMS_CODEC.encodeStart(ops, pendingItems)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(PENDING_ITEMS_NAME, tag));

        return compoundTag;
    }

    public static TournamentSavedData load(CompoundTag compoundTag, HolderLookup.Provider registries)
    {
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);

        List<Tournament> tournamentsNew = CODEC.decode(ops, compoundTag.get(NAME))
                .resultOrPartial(Starcatcher.LOGGER::error)
                .map(Pair::getFirst)
                .orElseGet(ArrayList::new);

        Map<UUID, List<UUID>> unseenNew = UNSEEN_CODEC.decode(ops, compoundTag.get(UNSEEN_NAME))
                .resultOrPartial(Starcatcher.LOGGER::error)
                .map(Pair::getFirst)
                .orElseGet(HashMap::new);

        //older saves don't have it
        Map<UUID, List<ItemStack>> pendingNew = new HashMap<>();
        if (compoundTag.contains(PENDING_ITEMS_NAME))
            pendingNew = PENDING_ITEMS_CODEC.decode(ops, compoundTag.get(PENDING_ITEMS_NAME))
                    .resultOrPartial(Starcatcher.LOGGER::error)
                    .map(Pair::getFirst)
                    .orElseGet(HashMap::new);

        return new TournamentSavedData(tournamentsNew, unseenNew, pendingNew);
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
