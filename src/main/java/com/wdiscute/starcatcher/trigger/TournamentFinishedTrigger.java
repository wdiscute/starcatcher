package com.wdiscute.starcatcher.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.registry.SCCriterionTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class TournamentFinishedTrigger extends SimpleCriterionTrigger<TournamentFinishedTrigger.TournamentFinishedTriggerInstance>
{
    public void trigger(ServerPlayer player, int placement)
    {
        this.trigger(player, instance -> instance.matches(placement));
    }

    @Override
    public Codec<TournamentFinishedTriggerInstance> codec()
    {
        return TournamentFinishedTriggerInstance.CODEC;
    }

    public static Criterion<TournamentFinishedTriggerInstance> placedInTop(int placement)
    {
        return SCCriterionTriggers.TOURNAMENT.get().createCriterion(new TournamentFinishedTriggerInstance(Optional.empty(), placement));
    }

    public record TournamentFinishedTriggerInstance(
            Optional<ContextAwarePredicate> player,
            int maxPlacement
    )
            implements SimpleCriterionTrigger.SimpleInstance
    {

        public boolean matches(int placement)
        {
            //placement 1 is first place
            return placement <= this.maxPlacement;
        }

        public static final Codec<TournamentFinishedTriggerInstance> CODEC =
                RecordCodecBuilder.create(instance -> instance.group(
                        EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TournamentFinishedTriggerInstance::player),
                        Codec.INT.optionalFieldOf("max_placement", 1).forGetter(TournamentFinishedTriggerInstance::maxPlacement)
                ).apply(instance, TournamentFinishedTriggerInstance::new));
    }
}
