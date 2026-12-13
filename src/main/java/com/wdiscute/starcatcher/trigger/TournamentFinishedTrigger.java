package com.wdiscute.starcatcher.trigger;

import com.google.gson.JsonObject;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;

public class TournamentFinishedTrigger extends SimpleCriterionTrigger<TournamentFinishedTrigger.Instance>
{
    public static final ResourceLocation ID = Starcatcher.rl("tournament_finished");

    @Override
    public @NotNull ResourceLocation getId()
    {
        return ID;
    }

    @Override
    protected @NotNull Instance createInstance(JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext)
    {
        return new Instance(predicate, GsonHelper.getAsInt(json, "min_placement", 1), GsonHelper.getAsInt(json, "max_placement", 1));
    }

    public void trigger(ServerPlayer player, int placement)
    {
        this.trigger(player, instance -> instance.matches(placement));
    }

    //placement 1 is first place, both ends included
    public static Instance placedBetween(int minPlacement, int maxPlacement)
    {
        return new Instance(ContextAwarePredicate.ANY, minPlacement, maxPlacement);
    }

    public static class Instance extends AbstractCriterionTriggerInstance
    {
        final int minPlacement;
        final int maxPlacement;

        public Instance(ContextAwarePredicate player, int minPlacement, int maxPlacement)
        {
            super(ID, player);
            this.minPlacement = minPlacement;
            this.maxPlacement = maxPlacement;
        }

        @Override
        public @NotNull JsonObject serializeToJson(SerializationContext conditions)
        {
            JsonObject json = super.serializeToJson(conditions);
            json.addProperty("min_placement", minPlacement);
            json.addProperty("max_placement", maxPlacement);
            return json;
        }

        public boolean matches(int placement)
        {
            //placement 1 is first place
            if (placement < this.minPlacement) return false;
            return placement <= this.maxPlacement;
        }
    }
}
