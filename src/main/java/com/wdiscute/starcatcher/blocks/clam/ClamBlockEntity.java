package com.wdiscute.starcatcher.blocks.clam;

import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ClamBlockEntity extends BlockEntity
{
    public CaughtFishInfo info = null;

    public ClamBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.CLAM.get(), pos, blockState);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput)
    {
        super.applyImplicitComponents(componentInput);
        info = componentInput.get(SCDataComponents.CAUGHT_FISH_INFO);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        if (info != null)
            components.set(SCDataComponents.CAUGHT_FISH_INFO, info);

        //naturally golden ones have no stored info
        if (info == null && getBlockState().getValue(ClamBlock.GOLDEN))
            components.set(SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        info = ValueHelper.read("caught_fish_info", CaughtFishInfo.CODEC, tag, registries).orElse(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        if (info != null)
            ValueHelper.store("caught_fish_info", CaughtFishInfo.CODEC, info, tag, registries);
    }
}
