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
import net.minecraft.server.level.ServerLevel;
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

    private List<Tournament> tournaments = new ArrayList<>();
    private Map<UUID, List<UUID>> unseenResults = new HashMap<>();

    public TournamentSavedData(List<Tournament> tournaments, Map<UUID, List<UUID>> unseenResults)
    {
        this.tournaments = tournaments;
        this.unseenResults = unseenResults;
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
        CODEC.encodeStart(NbtOps.INSTANCE, tournaments)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(NAME, tag));

        UNSEEN_CODEC.encodeStart(NbtOps.INSTANCE, unseenResults)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(UNSEEN_NAME, tag));

        return compoundTag;
    }

    public static TournamentSavedData load(CompoundTag compoundTag, HolderLookup.Provider registries)
    {
        Tag tag = compoundTag.get(NAME);

        List<Tournament> tournamentsNew = CODEC.decode(NbtOps.INSTANCE, tag)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .map(Pair::getFirst)
                .orElseGet(ArrayList::new);

        Map<UUID, List<UUID>> unseenNew = UNSEEN_CODEC.decode(NbtOps.INSTANCE, compoundTag.get(UNSEEN_NAME))
                .resultOrPartial(Starcatcher.LOGGER::error)
                .map(Pair::getFirst)
                .orElseGet(HashMap::new);

        return new TournamentSavedData(tournamentsNew, unseenNew);
    }
}
