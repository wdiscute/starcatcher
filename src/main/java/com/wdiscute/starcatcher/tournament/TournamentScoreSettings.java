package com.wdiscute.starcatcher.tournament;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.data.ExtraComposites;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

public class TournamentScoreSettings
{
    Mode mode;
    boolean perfectCatchDoubles;
    float trashScore;
    float commonScore;
    float uncommonScore;
    float rareScore;
    float epicScore;
    float legendaryScore;
    float percentileMultiplier;
    float perfectCatchMultiplier;

    public TournamentScoreSettings(Mode mode, boolean perfectCatchDoubles, float trashScore, float commonScore, float uncommonScore, float rareScore,
                                   float epicScore, float legendaryScore, float percentileMultiplier, float perfectCatchMultiplier)
    {
        this.mode = mode;
        this.perfectCatchDoubles = perfectCatchDoubles;
        this.trashScore = trashScore;
        this.commonScore = commonScore;
        this.uncommonScore = uncommonScore;
        this.rareScore = rareScore;
        this.epicScore = epicScore;
        this.legendaryScore = legendaryScore;
        this.percentileMultiplier = percentileMultiplier;
        this.perfectCatchMultiplier = perfectCatchMultiplier;
    }

    public static final Codec<TournamentScoreSettings> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Mode.CODEC.optionalFieldOf("mode", Mode.COMPLEX).forGetter(t -> t.mode),
                    Codec.BOOL.optionalFieldOf("perfect_catch_doubles", false).forGetter(t -> t.perfectCatchDoubles),
                    Codec.FLOAT.fieldOf("trash_score").forGetter(t -> t.trashScore),
                    Codec.FLOAT.fieldOf("common_score").forGetter(t -> t.commonScore),
                    Codec.FLOAT.fieldOf("uncommon_score").forGetter(t -> t.uncommonScore),
                    Codec.FLOAT.fieldOf("rare_score").forGetter(t -> t.rareScore),
                    Codec.FLOAT.fieldOf("epic_score").forGetter(t -> t.epicScore),
                    Codec.FLOAT.fieldOf("legendary_score").forGetter(t -> t.legendaryScore),
                    Codec.FLOAT.fieldOf("percentile_multiplier").forGetter(t -> t.percentileMultiplier),
                    Codec.FLOAT.fieldOf("perfect_catch_multiplier").forGetter(t -> t.perfectCatchMultiplier)
            ).apply(instance, TournamentScoreSettings::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TournamentScoreSettings> STREAM_CODEC = ExtraComposites.composite(
            Mode.STREAM_CODEC, t -> t.mode,
            ByteBufCodecs.BOOL, t -> t.perfectCatchDoubles,
            ByteBufCodecs.FLOAT, t -> t.trashScore,
            ByteBufCodecs.FLOAT, t -> t.commonScore,
            ByteBufCodecs.FLOAT, t -> t.uncommonScore,
            ByteBufCodecs.FLOAT, t -> t.rareScore,
            ByteBufCodecs.FLOAT, t -> t.epicScore,
            ByteBufCodecs.FLOAT, t -> t.legendaryScore,
            ByteBufCodecs.FLOAT, t -> t.percentileMultiplier,
            ByteBufCodecs.FLOAT, t -> t.perfectCatchMultiplier,
            TournamentScoreSettings::new
    );

    public static TournamentScoreSettings empty()
    {
        return new TournamentScoreSettings(Mode.TOTAL_CATCHES, true, 0, 1, 2, 3, 4, 5, 1, 2);
    }

    //complex can have decimals, the other modes are counters
    public String format(float score)
    {
        if (mode == Mode.COMPLEX) return String.format("%.1f", score);
        return String.valueOf((int) score);
    }

    public enum Mode implements StringRepresentable
    {
        COMPLEX("complex"),
        TOTAL_CATCHES("total_catches"),
        BIGGEST_AND_FASTEST("biggest_and_fastest"),
        UNIQUE_SPECIES("unique_species");

        Mode(String name)
        {
            this.name = name;
        }

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, Mode> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Mode.class);
        private final String name;

        @Override
        public String getSerializedName()
        {
            return this.name;
        }

        public String getTranslationKey()
        {
            return "gui.starcatcher.tournament.scoring.mode." + name;
        }

        public Mode next()
        {
            return values()[(ordinal() + 1) % values().length];
        }

        public Mode previous()
        {
            return values()[(ordinal() - 1 + values().length) % values().length];
        }
    }
}