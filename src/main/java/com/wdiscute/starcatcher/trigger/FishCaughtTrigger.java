package com.wdiscute.starcatcher.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCCriterionTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.PlayerInteractTrigger;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class FishCaughtTrigger extends SimpleCriterionTrigger<FishCaughtTrigger.FishCaughtTriggerInstance>
{
    public void trigger(ServerPlayer player, Identifier rl, Rarity rarity, int time, boolean perfectCatch,
                        float percentile, boolean golden, boolean entity, int perfectStreak)
    {
        this.trigger(player, instance -> instance.matches(rl, rarity, time, perfectCatch, percentile, golden, entity, perfectStreak));
    }

    @Override
    public Codec<FishCaughtTriggerInstance> codec()
    {
        return FishCaughtTriggerInstance.CODEC;
    }

    public record FishCaughtTriggerInstance(
            Optional<Holder<LootItemCondition>> player,
            Identifier rl,
            Rarity rarity,
            int time,
            boolean perfectCatch,
            float maxPercentile,
            boolean requireGolden,
            boolean excludeGolden,
            boolean requireEntity,
            int minPerfectStreak
    )
            implements SimpleCriterionTrigger.SimpleInstance
    {

        public boolean matches(Identifier rl, Rarity rarity, int time, boolean perfectCatch,
                               float percentile, boolean golden, boolean entity, int perfectStreak)
        {
            //if advancement requires perfect catch, and it wasn't, return false
            if(this.perfectCatch && !perfectCatch) return false;

            //if time took is more than the max_time from advancement, return false
            if(time >= this.time) return false;

            //skipped minigames have a time of 0, so they don't count for timed advancements
            if(this.time != 999999 && time <= 0) return false;

            //if adv requires a specific fp rl, and adv rl doesn't match fished rl, return false
            if(!this.rl.equals(Starcatcher.MISSINGNO) && !this.rl.equals(rl)) return false;

            //if adv requires a rarity, and adv rarity doesn't match fished rarity
            if(!this.rarity.equals(Rarity.NONE) && !this.rarity.equals(rarity)) return false;

            //lower percentile is a bigger fish, so top 5% is a max_percentile of 5
            if(percentile > this.maxPercentile) return false;

            //golden
            if(this.requireGolden && !golden) return false;
            if(this.excludeGolden && golden) return false;

            //if adv requires the fish to be caught as an entity
            if(this.requireEntity && !entity) return false;

            //perfect catches in a row
            if(perfectStreak < this.minPerfectStreak) return false;

            return true;
        }

        public static final Codec<FishCaughtTriggerInstance> CODEC =
                RecordCodecBuilder.create(instance -> instance.group(
                        LootItemCondition.CODEC.optionalFieldOf("player").forGetter(FishCaughtTriggerInstance::player),
                        Identifier.CODEC.optionalFieldOf("fish", Starcatcher.MISSINGNO).forGetter(FishCaughtTriggerInstance::rl),
                        Rarity.CODEC.optionalFieldOf("rarity", Rarity.NONE).forGetter(FishCaughtTriggerInstance::rarity),
                        Codec.INT.optionalFieldOf("max_time", 999999).forGetter(FishCaughtTriggerInstance::time),
                        Codec.BOOL.optionalFieldOf("require_perfect_catch", false).forGetter(FishCaughtTriggerInstance::perfectCatch),
                        Codec.FLOAT.optionalFieldOf("max_percentile", 100f).forGetter(FishCaughtTriggerInstance::maxPercentile),
                        Codec.BOOL.optionalFieldOf("require_golden", false).forGetter(FishCaughtTriggerInstance::requireGolden),
                        Codec.BOOL.optionalFieldOf("exclude_golden", false).forGetter(FishCaughtTriggerInstance::excludeGolden),
                        Codec.BOOL.optionalFieldOf("require_entity", false).forGetter(FishCaughtTriggerInstance::requireEntity),
                        Codec.INT.optionalFieldOf("min_perfect_streak", 0).forGetter(FishCaughtTriggerInstance::minPerfectStreak)
                ).apply(instance, FishCaughtTriggerInstance::new));
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static class Builder
    {
        Identifier fish = Starcatcher.MISSINGNO;
        Rarity rarity = Rarity.NONE;
        int maxTime = 999999;
        boolean perfectCatch = false;
        float maxPercentile = 100f;
        boolean requireGolden = false;
        boolean excludeGolden = false;
        boolean requireEntity = false;
        int minPerfectStreak = 0;

        public Builder fish(Identifier fish)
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

        public Criterion<FishCaughtTriggerInstance> build()
        {
            return SCCriterionTriggers.FISH.get().createCriterion(new FishCaughtTriggerInstance(
                    Optional.empty(), fish, rarity, maxTime, perfectCatch, maxPercentile,
                    requireGolden, excludeGolden, requireEntity, minPerfectStreak));
        }
    }
}
