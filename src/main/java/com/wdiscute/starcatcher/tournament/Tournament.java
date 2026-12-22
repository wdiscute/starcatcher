package com.wdiscute.starcatcher.tournament;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.data.ExtraComposites;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.*;

public class Tournament
{
    public UUID tournamentUUID;
    public String name;
    public Status status;
    public UUID owner;
    public String ownerName;
    public List<PlayerScore> playerScores;
    public TournamentScoreSettings scoreSettings;
    public long startTimeEpoch;
    public long durationInTicks;
    public EndCondition endCondition;
    public int targetScore;
    //biggest & fastest records per species, server side
    public Map<ResourceLocation, CatchRecord> biggestCatches = new HashMap<>();
    public Map<ResourceLocation, CatchRecord> fastestCatches = new HashMap<>();
    //what every player pays to sign up, set by the owner while preparing (empty is free)
    public ItemStack entryCost = ItemStack.EMPTY;

    private static final StreamCodec<RegistryFriendlyByteBuf, Tournament> BASE_STREAM_CODEC = ExtraComposites.composite(
            UUIDUtil.STREAM_CODEC, t -> t.tournamentUUID,
            ByteBufCodecs.STRING_UTF8, t -> t.name,
            Status.STREAM_CODEC, t -> t.status,
            UUIDUtil.STREAM_CODEC, t -> t.owner,
            ByteBufCodecs.STRING_UTF8, t -> t.ownerName,
            PlayerScore.LIST_STREAM_CODEC, t -> t.playerScores,
            TournamentScoreSettings.STREAM_CODEC, t -> t.scoreSettings,
            ByteBufCodecs.VAR_LONG, t -> t.startTimeEpoch,
            ByteBufCodecs.VAR_LONG, t -> t.durationInTicks,
            EndCondition.STREAM_CODEC, t -> t.endCondition,
            ByteBufCodecs.VAR_INT, t -> t.targetScore,
            Tournament::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, Tournament> STREAM_CODEC = StreamCodec.composite(
            BASE_STREAM_CODEC, t -> t,
            ItemStack.OPTIONAL_STREAM_CODEC, t -> t.entryCost,
            (t, entryCost) ->
            {
                t.entryCost = entryCost;
                return t;
            }
    );

    public static final Codec<Tournament> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("tournament_uuid").forGetter(t -> t.tournamentUUID),
                    Codec.STRING.optionalFieldOf("name", "Unnamed Tournament").forGetter(t -> t.name),
                    Status.CODEC.fieldOf("status").forGetter(t -> t.status),
                    UUIDUtil.CODEC.fieldOf("owner").forGetter(t -> t.owner),
                    Codec.STRING.optionalFieldOf("owner_name", "Unknown Player").forGetter(t -> t.ownerName),
                    PlayerScore.CODEC.listOf().fieldOf("scores").forGetter(t -> t.playerScores),
                    TournamentScoreSettings.CODEC.fieldOf("score_settings").forGetter(t -> t.scoreSettings),
                    Codec.LONG.fieldOf("start_time").forGetter(t -> t.startTimeEpoch),
                    Codec.LONG.fieldOf("duration").forGetter(t -> t.durationInTicks),
                    EndCondition.CODEC.optionalFieldOf("end_condition", EndCondition.TIME).forGetter(t -> t.endCondition),
                    Codec.INT.optionalFieldOf("target_score", 50).forGetter(t -> t.targetScore),
                    CatchRecord.MAP_CODEC.optionalFieldOf("biggest_catches", Map.of()).forGetter(t -> t.biggestCatches),
                    CatchRecord.MAP_CODEC.optionalFieldOf("fastest_catches", Map.of()).forGetter(t -> t.fastestCatches),
                    ItemStack.OPTIONAL_CODEC.optionalFieldOf("entry_cost", ItemStack.EMPTY).forGetter(t -> t.entryCost)
            ).apply(instance, (uuid, name, status, owner, ownerName, scores, settings, start, duration, endCondition, target, biggest, fastest, entryCost) ->
            {
                Tournament t = new Tournament(uuid, name, status, owner, ownerName, scores, settings, start, duration, endCondition, target);
                t.biggestCatches.putAll(biggest);
                t.fastestCatches.putAll(fastest);
                t.entryCost = entryCost;
                return t;
            })
    );


    public Tournament(UUID tournamentUUID,
                      String name,
                      Status status,
                      UUID owner,
                      String ownerName,
                      List<PlayerScore> playerScore,
                      TournamentScoreSettings scoreSettings,
                      long startTime,
                      long duration,
                      EndCondition endCondition,
                      int targetScore
    )
    {
        this.tournamentUUID = tournamentUUID;
        this.name = name;
        this.status = status;
        this.owner = owner;
        this.ownerName = ownerName;
        this.playerScores = playerScore;
        this.scoreSettings = scoreSettings;
        this.startTimeEpoch = startTime;
        this.durationInTicks = duration;
        this.endCondition = endCondition;
        this.targetScore = targetScore;
    }

    public static Tournament empty(UUID tournamentUUID, Player owner)
    {
        Tournament t = new Tournament(
                tournamentUUID,
                "Unnamed Tournament",
                Status.PREPARING,
                owner.getUUID(),
                owner.getName().getString(),
                new ArrayList<>(){{add(new PlayerScore(owner.getUUID(), owner.getName().getString(), 0));}},
                TournamentScoreSettings.empty(),
                0L,
                36000L,
                EndCondition.TIME,
                50
        );
        return t;
    }

    public static Tournament empty(UUID tournamentUUID, UUID owner, String ownerName)
    {
        return new Tournament(
                tournamentUUID,
                "Unnamed Tournament",
                Status.PREPARING,
                owner,
                ownerName,
                new ArrayList<>(),
                TournamentScoreSettings.empty(),
                0L,
                36000L,
                EndCondition.TIME,
                50
        );
    }

    //nobody owns it after the organizer gives up the stand
    public boolean hasOwner()
    {
        return !owner.equals(Util.NIL_UUID);
    }

    //organizer is always signed up, pays when starting it
    public void setOwner(Player player)
    {
        owner = player.getUUID();
        ownerName = player.getName().getString();
        if (!isPlayerSignedUp(player))
            addPlayer(new PlayerScore(owner, ownerName, 0));
    }

    public void clearOwner()
    {
        removePlayer(owner);
        owner = Util.NIL_UUID;
        ownerName = "";
    }

    //the cost can't change once someone besides the owner is signed up
    public boolean isEntryCostLocked()
    {
        return playerScores.stream().anyMatch(o -> !o.uuid.equals(owner));
    }

    public void addPlayer(PlayerScore playerScore)
    {
        List<PlayerScore> list = new ArrayList<>(playerScores);
        list.add(playerScore);
        playerScores = list;
    }

    public void removePlayer(UUID uuid)
    {
        List<PlayerScore> list = new ArrayList<>(playerScores);
        list.removeIf(o -> o.uuid.equals(uuid));
        playerScores = list;
    }

    //only needed while it's running
    public void clearRecords()
    {
        biggestCatches.clear();
        fastestCatches.clear();
        for (PlayerScore playerScore : playerScores)
            playerScore.caughtSpecies.clear();
    }

    public boolean isPlayerSignedUp(Player player)
    {
        return playerScores.stream().anyMatch(o -> o.uuid.equals(player.getUUID()));
    }

    public enum Status implements StringRepresentable
    {
        PREPARING("gui.starcatcher.tournament.status.preparing"),
        ACTIVE("gui.starcatcher.tournament.status.active"),
        FINISHED("gui.starcatcher.tournament.status.finished"),
        CANCELED("gui.starcatcher.tournament.status.canceled");

        Status(String name)
        {
            this.key = name;
        }

        public String toString()
        {
            return this.key;
        }

        public static final Codec<Status> CODEC = StringRepresentable.fromEnum(Status::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Status.class);
        private final String key;

        @Override
        public String getSerializedName()
        {
            return this.key;
        }

        public boolean isDone()
        {
            if (this == CANCELED) return true;
            return this == FINISHED;
        }
    }

    public enum EndCondition implements StringRepresentable
    {
        TIME("time"),
        SCORE("score");

        EndCondition(String name)
        {
            this.name = name;
        }

        public static final Codec<EndCondition> CODEC = StringRepresentable.fromEnum(EndCondition::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, EndCondition> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(EndCondition.class);
        private final String name;

        @Override
        public String getSerializedName()
        {
            return this.name;
        }

        public String getTranslationKey()
        {
            return "gui.starcatcher.tournament.end_condition." + name;
        }

        public EndCondition next()
        {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    //who holds the record for a species and the value (percentile or minigame time, lower is better)
    public static class CatchRecord
    {
        public UUID uuid;
        public float value;

        public CatchRecord(UUID uuid, float value)
        {
            this.uuid = uuid;
            this.value = value;
        }

        public static final Codec<CatchRecord> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        UUIDUtil.CODEC.fieldOf("uuid").forGetter(o -> o.uuid),
                        Codec.FLOAT.fieldOf("value").forGetter(o -> o.value)
                ).apply(instance, CatchRecord::new));

        public static final Codec<Map<ResourceLocation, CatchRecord>> MAP_CODEC = Codec.unboundedMap(ResourceLocation.CODEC, CODEC);
    }

    public static class PlayerScore
    {
        public UUID uuid;
        public String name;
        public float score;
        //only used by the unique species mode, server side
        public List<ResourceLocation> caughtSpecies;
        //what the player paid to sign up, kept per player so refunds match even if the owner changed the cost, server side
        public List<ItemStack> paidEntry = new ArrayList<>();

        public PlayerScore(UUID uuid, String name, float score)
        {
            this.uuid = uuid;
            this.name = name;
            this.score = score;
            this.caughtSpecies = new ArrayList<>();
        }

        public static final Codec<PlayerScore> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        UUIDUtil.CODEC.fieldOf("uuid").forGetter(ps -> ps.uuid),
                        Codec.STRING.fieldOf("name").forGetter(ps -> ps.name),
                        Codec.FLOAT.fieldOf("score").forGetter(ps -> ps.score),
                        ResourceLocation.CODEC.listOf().optionalFieldOf("caught_species", List.of()).forGetter(ps -> ps.caughtSpecies),
                        ItemStack.CODEC.listOf().optionalFieldOf("paid_entry", List.of()).forGetter(ps -> ps.paidEntry)
                ).apply(instance, (uuid, name, score, species, paidEntry) ->
                {
                    PlayerScore ps = new PlayerScore(uuid, name, score);
                    ps.caughtSpecies.addAll(species);
                    ps.paidEntry.addAll(paidEntry);
                    return ps;
                }));

        public static final StreamCodec<RegistryFriendlyByteBuf, PlayerScore> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, ps -> ps.uuid,
                ByteBufCodecs.STRING_UTF8, ps -> ps.name,
                ByteBufCodecs.FLOAT, ps -> ps.score,
                PlayerScore::new
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, List<PlayerScore>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());
    }
}