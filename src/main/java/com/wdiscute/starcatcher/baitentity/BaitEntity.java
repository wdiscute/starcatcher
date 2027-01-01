package com.wdiscute.starcatcher.baitentity;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.SCParticles;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class BaitEntity extends Entity
{
    public ResourceLocation fish = Starcatcher.MISSINGNO;
    public int fishLeft = 0;
    public int lifetime = 3000;

    public BaitEntity(EntityType<?> entityType, Level level)
    {
        super(entityType, level);
        noPhysics = true;
    }

    public void setFish(FishProperties fp)
    {
        fish = FishApi.getKey(level(), fp);

        //average fish from the 16 baits of one craft
        float fishPerCraft = 10;
        if (fp.rarity() == Rarity.UNCOMMON)
            fishPerCraft = 8;
        else if (fp.rarity() == Rarity.RARE)
            fishPerCraft = 6;
        else if (fp.rarity() == Rarity.EPIC)
            fishPerCraft = 4;
        else if (fp.rarity() == Rarity.LEGENDARY)
            fishPerCraft = 3;

        if (random.nextFloat() < fishPerCraft / 16)
            fishLeft = 1;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (level().isClientSide())
        {
            //particles on the fluid
            if (random.nextInt(16) == 0)
            {
                double x = getX() + random.nextFloat() * 0.8f - 0.4f;
                double z = getZ() + random.nextFloat() * 0.8f - 0.4f;

                if (level().getFluidState(blockPosition()).is(FluidTags.LAVA))
                    level().addParticle(SCParticles.FISHING_BITING_LAVA.get(), x, getY(), z, 0, 0, 0);
                else
                    level().addParticle(SCParticles.FISHING_BITING.get(), x, getY(), z, 0, 0, 0);
            }
            return;
        }

        //fluid was removed
        FluidState fs = level().getFluidState(blockPosition());
        if (!fs.is(FluidTags.WATER) && !fs.is(FluidTags.LAVA))
        {
            discard();
            return;
        }

        //2.5 minutes
        lifetime--;
        if (lifetime <= 0)
        {
            discard();
            return;
        }

        //spawns at a random time before it runs out
        if (fishLeft > 0 && random.nextInt(lifetime) == 0)
            spawnFish();
    }

    void spawnFish()
    {
        FishProperties fp = FishApi.getFP(level(), fish);

        if (fp == null)
        {
            discard();
            return;
        }

        //random size, never golden
        ItemStack stack = fp.catchInfo().fish().toStack();
        float percentile = random.nextFloat() * 100;
        FishApi.storeCaughtFishInfo(stack, fp, percentile, false);

        FishEntity fishEntity = SCEntities.FISH.get().create(level());
        fishEntity.setFish(stack);
        fishEntity.naturalSpawn = true;
        fishEntity.fromBait = true;
        fishEntity.refreshDimensions();
        fishEntity.moveTo(getX() + random.nextFloat() - 0.5f, getY() - 0.5f, getZ() + random.nextFloat() - 0.5f, random.nextFloat() * 360, 0);

        //middle of the block if there's no space
        if (!level().noCollision(fishEntity) || level().getFluidState(fishEntity.blockPosition()).isEmpty())
            fishEntity.setPos(Vec3.atBottomCenterOf(blockPosition()));

        level().addFreshEntity(fishEntity);

        //all fish spawned
        fishLeft--;
        if (fishLeft <= 0)
            discard();
    }

    @Override
    protected void defineSynchedData()
    {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound)
    {
        ValueHelper.store("fish", ResourceLocation.CODEC, fish, compound, level().registryAccess());
        ValueHelper.store("fish_left", Codec.INT, fishLeft, compound, level().registryAccess());
        ValueHelper.store("lifetime", Codec.INT, lifetime, compound, level().registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound)
    {
        fish = ValueHelper.read("fish", ResourceLocation.CODEC, compound, level().registryAccess()).orElse(Starcatcher.MISSINGNO);
        fishLeft = ValueHelper.read("fish_left", Codec.INT, compound, level().registryAccess()).orElse(0);
        lifetime = ValueHelper.read("lifetime", Codec.INT, compound, level().registryAccess()).orElse(0);
    }
}
