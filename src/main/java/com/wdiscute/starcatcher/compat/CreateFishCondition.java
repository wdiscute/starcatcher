package com.wdiscute.starcatcher.compat;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.SCConfig;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.conditions.ICondition;

public record CreateFishCondition() implements ICondition
{
    public static final MapCodec<CreateFishCondition> CODEC = MapCodec.unit(CreateFishCondition::new);

    @Override
    public boolean test(IContext context)
    {
        if (ModList.get().isLoaded("create")) return true;
        return SCConfig.CREATE_FISH_WITHOUT_CREATE.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec()
    {
        return CODEC;
    }
}
