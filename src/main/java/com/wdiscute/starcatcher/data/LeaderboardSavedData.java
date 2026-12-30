package com.wdiscute.starcatcher.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.data.network.CBLeaderboardPayload;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCStats;
import com.wdiscute.utils.StringRepresentableAutoForEnums;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.*;

public class LeaderboardSavedData extends SavedData
{
    public static final Codec<Map<UUID, Entry>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Entry.CODEC);
    public static final Codec<Map<UUID, String>> REMOVED_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.STRING);
    public static final String NAME = "starcatcher_leaderboard";

    //catch rate only ranks players with at least this many catches and misses
    public static final int CATCH_RATE_MIN_ATTEMPTS = 50;

    private Map<UUID, Entry> scores = new HashMap<>();

    //names of players removed by command, they aren't added again until restored
    private Map<UUID, String> removed = new HashMap<>();

    public enum Type implements StringRepresentableAutoForEnums
    {
        UNIQUE_CAUGHT,
        TOTAL_CAUGHT,
        ANGLER_SCORE,
        GOLDEN_CAUGHT,
        PERFECT_CAUGHT,
        CATCH_RATE,
        TIME_FISHING,
        MORA_JAI_BOXES_SOLVED;

        public static final StreamCodec<FriendlyByteBuf, Type> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Type.class);

        public Type next()
        {
            return values()[(ordinal() + 1) % values().length];
        }

        public Type previous()
        {
            return values()[(ordinal() + values().length - 1) % values().length];
        }

        public String getTranslationKey()
        {
            return "gui.guide.leaderboard.type." + getSerializedName();
        }
    }

    //every score of one player
    public record Entry(String name, int uniqueCaught, int totalCaught, int anglerScore, int goldenCaught, int perfectCaught, int catches, int misses, int ticksFishing, int moraJaiBoxesSolved)
    {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.STRING.fieldOf("name").forGetter(Entry::name),
                        Codec.INT.optionalFieldOf("unique_caught", 0).forGetter(Entry::uniqueCaught),
                        Codec.INT.optionalFieldOf("total_caught", 0).forGetter(Entry::totalCaught),
                        Codec.INT.optionalFieldOf("angler_score", 0).forGetter(Entry::anglerScore),
                        Codec.INT.optionalFieldOf("golden_caught", 0).forGetter(Entry::goldenCaught),
                        Codec.INT.optionalFieldOf("perfect_caught", 0).forGetter(Entry::perfectCaught),
                        Codec.INT.optionalFieldOf("catches", 0).forGetter(Entry::catches),
                        Codec.INT.optionalFieldOf("misses", 0).forGetter(Entry::misses),
                        Codec.INT.optionalFieldOf("ticks_fishing", 0).forGetter(Entry::ticksFishing),
                        Codec.INT.optionalFieldOf("mora_jai_boxes_solved", 0).forGetter(Entry::moraJaiBoxesSolved)
                ).apply(instance, Entry::new));

        public int get(Type type)
        {
            return switch (type)
            {
                case UNIQUE_CAUGHT -> uniqueCaught;
                case TOTAL_CAUGHT -> totalCaught;
                case ANGLER_SCORE -> anglerScore;
                case GOLDEN_CAUGHT -> goldenCaught;
                case PERFECT_CAUGHT -> perfectCaught;
                case CATCH_RATE -> getCatchRate();
                case TIME_FISHING -> ticksFishing;
                case MORA_JAI_BOXES_SOLVED -> moraJaiBoxesSolved;
            };
        }

        public int getAttempts()
        {
            return catches + misses;
        }

        //tenths of a percent, 873 is 87.3%
        public int getCatchRate()
        {
            if (getAttempts() == 0) return 0;
            return catches * 1000 / getAttempts();
        }
    }

    //one line of a leaderboard
    public record Row(String name, int score)
    {
        public static final StreamCodec<ByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Row::name,
                ByteBufCodecs.VAR_INT, Row::score,
                Row::new
        );
    }

    //top 12 of one type and the player's own rank and score, rank 0 when not on the leaderboard
    public record Board(List<Row> top, int rank, int score)
    {
        public static final StreamCodec<ByteBuf, Board> STREAM_CODEC = StreamCodec.composite(
                Row.STREAM_CODEC.apply(ByteBufCodecs.list()), Board::top,
                ByteBufCodecs.VAR_INT, Board::rank,
                ByteBufCodecs.VAR_INT, Board::score,
                Board::new
        );
    }

    public LeaderboardSavedData(Map<UUID, Entry> scores, Map<UUID, String> removed)
    {
        this.scores = new HashMap<>(scores);
        this.removed = new HashMap<>(removed);
    }

    public LeaderboardSavedData()
    {

    }

    //saved on the overworld
    public static LeaderboardSavedData get(MinecraftServer server)
    {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), NAME);
    }

    //saves the current name and scores of the player, counts every guide fish
    public static void update(ServerPlayer player)
    {
        LeaderboardSavedData data = get(player.server);
        if (data.removed.containsKey(player.getUUID())) return;

        int unique = 0;
        int total = 0;
        int golden = 0;
        int perfect = 0;

        for (Map.Entry<ResourceLocation, FishCaughtCounter> entry : FishingGuideAttachment.getFishesCaught(player).entrySet())
        {
            FishProperties fp = FishApi.getFP(player.level(), entry.getKey());
            if (fp == null) continue;
            if (!FishApi.isFish(fp)) continue;
            if (!fp.hasGuideEntry()) continue;

            FishCaughtCounter counter = entry.getValue();

            //count of 0 was only unlocked by a teammate
            if (counter.count() > 0)
                unique++;

            total += counter.count();
            golden += counter.goldenCatches();
            perfect += counter.perfectCatches();
        }

        //minigame catches and misses, time spent fishing
        int catches = player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH.get()));
        int misses = player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH_MISSED.get()));
        int ticksFishing = player.getStats().getValue(Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get()));
        int moraJaiBoxesSolved = player.getStats().getValue(Stats.CUSTOM.get(SCStats.MORA_JAI_BOXES_SOLVED.get()));

        data.scores.put(player.getUUID(), new Entry(player.getGameProfile().getName(), unique, total, FishCaughtCounter.getAnglerScore(player), golden, perfect, catches, misses, ticksFishing, moraJaiBoxesSolved));
        data.setDirty();
    }

    public List<String> getNames()
    {
        return scores.values().stream().map(Entry::name).toList();
    }

    public List<String> getRemovedNames()
    {
        return List.copyOf(removed.values());
    }

    //false if nobody on the leaderboard has that name
    public boolean remove(String name)
    {
        boolean found = false;

        for (Map.Entry<UUID, Entry> entry : Map.copyOf(scores).entrySet())
        {
            if (!entry.getValue().name().equalsIgnoreCase(name)) continue;

            scores.remove(entry.getKey());
            removed.put(entry.getKey(), entry.getValue().name());
            found = true;
        }

        setDirty();
        return found;
    }

    //false if nobody with that name was removed
    public boolean restore(String name)
    {
        boolean found = removed.values().removeIf(o -> o.equalsIgnoreCase(name));
        setDirty();
        return found;
    }

    //one board per type
    public static void sendToPlayer(ServerPlayer player)
    {
        //latest scores of everyone online
        for (ServerPlayer sp : player.server.getPlayerList().getPlayers())
            update(sp);

        Map<Type, Board> boards = new HashMap<>();

        for (Type type : Type.values())
        {
            List<Map.Entry<UUID, Entry>> sorted = new ArrayList<>(get(player.server).scores.entrySet());

            //catch rate skips players without enough attempts, the others skip players without a score
            if (type == Type.CATCH_RATE)
                sorted.removeIf(o -> o.getValue().getAttempts() < CATCH_RATE_MIN_ATTEMPTS);
            else
                sorted.removeIf(o -> o.getValue().get(type) <= 0);

            //highest first, ties go to whoever has more attempts
            sorted.sort(Comparator.comparingInt((Map.Entry<UUID, Entry> o) -> o.getValue().get(type))
                    .thenComparingInt(o -> o.getValue().getAttempts())
                    .reversed());

            List<Row> top = new ArrayList<>();
            int rank = 0;
            int score = 0;

            for (int i = 0; i < sorted.size(); i++)
            {
                Entry entry = sorted.get(i).getValue();

                if (i < 12)
                    top.add(new Row(entry.name(), entry.get(type)));

                if (sorted.get(i).getKey().equals(player.getUUID()))
                {
                    rank = i + 1;
                    score = entry.get(type);
                }
            }

            boards.put(type, new Board(top, rank, score));
        }

        PacketDistributor.sendToPlayer(player, new CBLeaderboardPayload(boards));
    }

    public static Factory<LeaderboardSavedData> factory()
    {
        return new Factory<>(LeaderboardSavedData::new, LeaderboardSavedData::load);
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider registries)
    {
        CODEC.encodeStart(NbtOps.INSTANCE, scores)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put(NAME, tag));

        REMOVED_CODEC.encodeStart(NbtOps.INSTANCE, removed)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(tag -> compoundTag.put("removed", tag));

        return compoundTag;
    }

    public static LeaderboardSavedData load(CompoundTag compoundTag, HolderLookup.Provider registries)
    {
        Tag tag = compoundTag.get(NAME);

        Map<UUID, Entry> scoresNew = CODEC.decode(NbtOps.INSTANCE, tag)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .map(Pair::getFirst)
                .orElseGet(HashMap::new);

        Map<UUID, String> removedNew = REMOVED_CODEC.parse(NbtOps.INSTANCE, compoundTag.getCompound("removed"))
                .resultOrPartial(Starcatcher.LOGGER::error)
                .orElseGet(HashMap::new);

        return new LeaderboardSavedData(scoresNew, removedNew);
    }
}
