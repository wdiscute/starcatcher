package com.wdiscute.starcatcher.compat;

import com.google.gson.JsonObject;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.fml.ModList;

public record CreateFishCondition() implements ICondition
{
    @Override
    public ResourceLocation getID()
    {
        return Starcatcher.rl("create_fish");
    }

    @Override
    public boolean test(IContext context)
    {
        if (ModList.get().isLoaded("create")) return true;
        return SCConfig.CREATE_FISH_WITHOUT_CREATE.get();
    }

    public static class Serializer implements IConditionSerializer<CreateFishCondition>
    {
        @Override
        public void write(JsonObject json, CreateFishCondition condition)
        {

        }

        @Override
        public CreateFishCondition read(JsonObject json)
        {
            return new CreateFishCondition();
        }

        @Override
        public ResourceLocation getID()
        {
            return Starcatcher.rl("create_fish");
        }
    }
}
