package com.wdiscute.starcatcher.fish;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.locale.Language;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

public record SizeAndWeight(float sizeAverage, float sizeDeviation, float weightAverage, float weightDeviation)
{
    //old constructor with the unused golden chance, kept for addons
    public SizeAndWeight(float sizeAverage, float sizeDeviation, float weightAverage, float weightDeviation, float goldenChance)
    {
        this(sizeAverage, sizeDeviation, weightAverage, weightDeviation);
    }

    public float getSizeForPercentile(float percentile)
    {
        return (int) Math.round(sizeAverage + sizeDeviation * (1.0 - (percentile / 50.0)));
    }

    public float getWeightForPercentile(float percentile)
    {
        return (int) Math.round(weightAverage + weightDeviation * (1.0 - (percentile / 50.0)));
    }

    //the number replaces the %s, or goes before the text when there isn't one
    private static String addUnit(String translationKey, float value)
    {
        String number = String.valueOf(((float) (int) (value * 100)) / 100);
        String text = Language.getInstance().getOrDefault(translationKey);

        if (text.contains("%s")) return text.replace("%s", number);
        return number + " " + text;
    }

    public enum SizeUnit
    {
        METRIC("gui.guide.units.metric", 1f),
        IMPERIAL("gui.guide.units.imperial", 0.3937f),
        BANANA("gui.guide.units.banana.size", 0.05f),
        DEVELOPER("gui.guide.units.developer.size", 0.00592f),
        FISHERMAN("gui.guide.units.fisherman.size", 3f),
        WORM("gui.guide.units.worm.size", 0.1f),
        BAGUETTE("gui.guide.units.baguette.size", 0.0154f),
        BATTERY("gui.guide.units.battery.size", 0.198f),
        SCIENTIFIC("gui.guide.units.scientific", 1f),
        ;

        private final String translationKey;
        private final float multiplier;

        SizeUnit(String translationKey, float multiplier)
        {
            this.translationKey = translationKey;
            this.multiplier = multiplier;
        }

        public String getSizeAsString(float sizeInCm)
        {
            if (this.equals(SCIENTIFIC)) return "0 AU";

            float size = sizeInCm * multiplier;
            String sizeString = addUnit(translationKey, size);

            if (this.equals(METRIC))
            {
                sizeString = ((int) size) + "cm";
                if (size > 100) sizeString = (float) ((int) (size / 100 * 100)) / 100 + "m";
            }

            if (this.equals(IMPERIAL))
            {
                sizeString = ((int) size) + "''";
                if (size > 12) sizeString = ((int) (size / 12)) + "'" + ((int) (size % 12)) + "''";
            }

            return sizeString;
        }
    }

    public enum WeightUnit
    {
        METRIC("gui.guide.units.metric", 1f),
        IMPERIAL("gui.guide.units.imperial", 0.0352739619495804f),
        CHEESEBURGER("gui.guide.units.cheeseburger.weight", 0.0087f),
        DUCK("gui.guide.units.duck.weight", 0.0006667f),
        EINSTEIN("gui.guide.units.einstein.weight", 0.02148f),
        HAMSTER("gui.guide.units.hamster.weight", 0.0077f),
        CHICKEN_NUGGET("gui.guide.units.chicken_nugget.weight", 0.0588f),
        FLOPPY_DISK("gui.guide.units.floppy_disk.weight", 0.0556f),
        SPACE_WHALE("gui.guide.units.space_whale", 1f),
        ;

        private final String translationKey;
        private final float multiplier;

        WeightUnit(String translationKey, float multiplier)
        {
            this.translationKey = translationKey;
            this.multiplier = multiplier;
        }

        public String getWeightAsString(float weightInGrams)
        {
            //space whale is always infinite
            if (this.equals(SPACE_WHALE)) return "∞ space whales";

            float weight = weightInGrams * multiplier;
            String weightString = addUnit(translationKey, weight);

            if (this.equals(METRIC))
            {
                if (weight <= 1000) weightString = ((int) weight) + "g";
                if (weight > 1000) weightString = (float) ((int) (weight / 1000 * 100)) / 100 + "kg";
            }

            if (this.equals(IMPERIAL))
            {
                weightString = ((int) weight) + "oz";
                if (weight >= 16) weightString = ((int) (weight / 16)) + " lb " + ((int) (weight % 16)) + " oz";
            }

            return weightString;
        }
    }

    public static final SizeAndWeight DEFAULT = new SizeAndWeight(41f, 21f, 2001f, 701f);

    public static final Codec<SizeAndWeight> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("average_size_cm").forGetter(SizeAndWeight::sizeAverage),
                    Codec.FLOAT.fieldOf("deviation_size_cm").forGetter(SizeAndWeight::sizeDeviation),
                    Codec.FLOAT.fieldOf("average_weight_grams").forGetter(SizeAndWeight::weightAverage),
                    Codec.FLOAT.fieldOf("deviation_weight_grams").forGetter(SizeAndWeight::weightDeviation),
                    //unused, still read from old jsons
                    Codec.FLOAT.optionalFieldOf("golden_chance", 0f).forGetter(o -> 0f)
            ).apply(instance, SizeAndWeight::new));

    public static final StreamCodec<ByteBuf, SizeAndWeight> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SizeAndWeight::sizeAverage,
            ByteBufCodecs.FLOAT, SizeAndWeight::sizeDeviation,
            ByteBufCodecs.FLOAT, SizeAndWeight::weightAverage,
            ByteBufCodecs.FLOAT, SizeAndWeight::weightDeviation,
            SizeAndWeight::new
    );
}
