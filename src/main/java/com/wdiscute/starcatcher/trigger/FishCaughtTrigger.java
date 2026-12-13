package com.wdiscute.starcatcher.trigger;

import com.google.gson.JsonObject;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Rarity;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;

public class FishCaughtTrigger extends SimpleCriterionTrigger<FishCaughtTrigger.Instance>
{
    public static final ResourceLocation ID = Starcatcher.rl("fish_caught");

    @Override
    public @NotNull ResourceLocation getId()
    {
        return ID;
    }

    @Override
    protected @NotNull Instance createInstance(JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext)
    {
        String rarityString = GsonHelper.getAsString(json, "rarity", Rarity.NONE.getSerializedName());
        Rarity rarity = Rarity.NONE;
        for (Rarity value : Rarity.values())
        {
            if (rarityString.equals(value.getSerializedName()))
                rarity = value;
        }

        return new Instance(predicate,
                ResourceLocation.parse(GsonHelper.getAsString(json, "fish", Starcatcher.MISSINGNO.toString())),
                rarity,
                GsonHelper.getAsInt(json, "max_time", 999999),
                GsonHelper.getAsBoolean(json, "require_perfect_catch", false),
                GsonHelper.getAsFloat(json, "max_percentile", 100f),
                GsonHelper.getAsBoolean(json, "require_golden", false),
                GsonHelper.getAsBoolean(json, "exclude_golden", false),
                GsonHelper.getAsBoolean(json, "require_entity", false),
                GsonHelper.getAsInt(json, "min_perfect_streak", 0));
    }

    public void trigger(ServerPlayer player, ResourceLocation rl, Rarity rarity, int time, boolean perfectCatch,
                        float percentile, boolean golden, boolean entity, int perfectStreak)
    {
        this.trigger(player, instance -> instance.matches(rl, rarity, time, perfectCatch, percentile, golden, entity, perfectStreak));
    }

    public static class Instance extends AbstractCriterionTriggerInstance
    {
        final ResourceLocation rl;
        final Rarity rarity;
        final int time;
        final boolean perfectCatch;
        final float maxPercentile;
        final boolean requireGolden;
        final boolean excludeGolden;
        final boolean requireEntity;
        final int minPerfectStreak;

        public Instance(ContextAwarePredicate player, ResourceLocation rl, Rarity rarity, int time, boolean perfectCatch,
                        float maxPercentile, boolean requireGolden, boolean excludeGolden, boolean requireEntity, int minPerfectStreak)
        {
            super(ID, player);
            this.rl = rl;
            this.rarity = rarity;
            this.time = time;
            this.perfectCatch = perfectCatch;
            this.maxPercentile = maxPercentile;
            this.requireGolden = requireGolden;
            this.excludeGolden = excludeGolden;
            this.requireEntity = requireEntity;
            this.minPerfectStreak = minPerfectStreak;
        }

        //only writes non-default values, same as the optional fields of the 1.21 codec
        @Override
        public @NotNull JsonObject serializeToJson(SerializationContext conditions)
        {
            JsonObject json = super.serializeToJson(conditions);

            if (!rl.equals(Starcatcher.MISSINGNO)) json.addProperty("fish", rl.toString());
            if (rarity != Rarity.NONE) json.addProperty("rarity", rarity.getSerializedName());
            if (time != 999999) json.addProperty("max_time", time);
            if (perfectCatch) json.addProperty("require_perfect_catch", true);
            if (maxPercentile != 100f) json.addProperty("max_percentile", maxPercentile);
            if (requireGolden) json.addProperty("require_golden", true);
            if (excludeGolden) json.addProperty("exclude_golden", true);
            if (requireEntity) json.addProperty("require_entity", true);
            if (minPerfectStreak != 0) json.addProperty("min_perfect_streak", minPerfectStreak);

            return json;
        }

        public boolean matches(ResourceLocation rl, Rarity rarity, int time, boolean perfectCatch,
                               float percentile, boolean golden, boolean entity, int perfectStreak)
        {
            //if advancement requires perfect catch, and it wasn't, return false
            if (this.perfectCatch && !perfectCatch) return false;

            //if time took is more than the max_time from advancement, return false
            if (time >= this.time) return false;

            //skipped minigames have a time of 0, so they don't count for timed advancements
            if (this.time != 999999 && time <= 0) return false;

            //if adv requires a specific fp rl, and adv rl doesn't match fished rl, return false
            if (!this.rl.equals(Starcatcher.MISSINGNO) && !this.rl.equals(rl)) return false;

            //if adv requires a rarity, and adv rarity doesn't match fished rarity
            if (!this.rarity.equals(Rarity.NONE) && !this.rarity.equals(rarity)) return false;

            //lower percentile is a bigger fish, so top 5% is a max_percentile of 5
            if (percentile > this.maxPercentile) return false;

            //golden
            if (this.requireGolden && !golden) return false;
            if (this.excludeGolden && golden) return false;

            //if adv requires the fish to be caught as an entity
            if (this.requireEntity && !entity) return false;

            //perfect catches in a row
            if (perfectStreak < this.minPerfectStreak) return false;

            return true;
        }
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static class Builder
    {
        ResourceLocation fish = Starcatcher.MISSINGNO;
        Rarity rarity = Rarity.NONE;
        int maxTime = 999999;
        boolean perfectCatch = false;
        float maxPercentile = 100f;
        boolean requireGolden = false;
        boolean excludeGolden = false;
        boolean requireEntity = false;
        int minPerfectStreak = 0;

        public Builder fish(ResourceLocation fish)
        {
            this.fish = fish;
            return this;
        }

        public Builder rarity(Rarity rarity)
        {
            this.rarity = rarity;
            return this;
        }

        public Builder maxTime(int ticks)
        {
            this.maxTime = ticks;
            return this;
        }

        public Builder perfect()
        {
            this.perfectCatch = true;
            return this;
        }

        public Builder maxPercentile(float percentile)
        {
            this.maxPercentile = percentile;
            return this;
        }

        public Builder golden()
        {
            this.requireGolden = true;
            return this;
        }

        public Builder notGolden()
        {
            this.excludeGolden = true;
            return this;
        }

        public Builder entity()
        {
            this.requireEntity = true;
            return this;
        }

        public Builder perfectStreak(int streak)
        {
            this.minPerfectStreak = streak;
            return this;
        }

        public Instance build()
        {
            return new Instance(ContextAwarePredicate.ANY, fish, rarity, maxTime, perfectCatch, maxPercentile,
                    requireGolden, excludeGolden, requireEntity, minPerfectStreak);
        }
    }
}
