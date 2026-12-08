package com.wdiscute.starcatcher.sky;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class StarSkyEntity extends Entity
{
    public static final int FADE_TICKS = 6;

    public int fade;
    public int fadeO;

    public StarSkyEntity(EntityType<?> entityType, Level level)
    {
        super(entityType, level);
        noPhysics = true;
    }

    public float getFade(float partialTick)
    {
        return (fadeO + (fade - fadeO) * partialTick) / FADE_TICKS;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound)
    {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound)
    {
    }

    @Override
    public boolean shouldBeSaved()
    {
        return false;
    }
}
