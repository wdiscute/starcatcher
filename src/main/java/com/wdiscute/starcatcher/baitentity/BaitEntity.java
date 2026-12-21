package com.wdiscute.starcatcher.baitentity;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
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

public class BaitEntity extends Entity
{
    public ResourceLocation fish = Starcatcher.MISSINGNO;
    public int fishLeft = 0;
    public int lifetime = 6000;

    public BaitEntity(EntityType<?> entityType, Level level)
    {
        super(entityType, level);
        noPhysics = true;
    }

    public void setFish(FishProperties fp)
    {
        fish = level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKey(fp);

        //fewer fish the higher the rarity
        fishLeft = 6;
        if (fp.rarity() == Rarity.COMMON)
            fishLeft = 5;
        else if (fp.rarity() == Rarity.UNCOMMON)
            fishLeft = 4;
        else if (fp.rarity() == Rarity.RARE)
            fishLeft = 3;
        else if (fp.rarity() == Rarity.EPIC)
            fishLeft = 2;
        else if (fp.rarity() == Rarity.LEGENDARY)
            fishLeft = 1;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (level().isClientSide())
        {
            //particles on the fluid
            if (random.nextInt(4) == 0)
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

        //5 minutes
        lifetime--;
        if (lifetime <= 0)
        {
            //always spawns one at the end
            spawnFish();
            discard();
            return;
        }

        //random chance to spawn a fish
        if (random.nextInt(2200) == 0)
            spawnFish();
    }

    void spawnFish()
    {
        FishProperties fp = level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).get(fish);

        if (fp == null)
        {
            discard();
            return;
        }

        //random size, never golden
        ItemStack stack = fp.catchInfo().fish().toStack();
        float percentile = random.nextFloat() * 100;
        if (SCConfig.SAVE_DATA_TO_ITEMS.get())
            SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, new CaughtFishInfo(fp.sizeWeight().getSizeForPercentile(percentile), fp.sizeWeight().getWeightForPercentile(percentile), percentile, fp.rarity()));

        FishEntity fishEntity = SCEntities.FISH.get().create(level());
        fishEntity.setFish(stack);
        fishEntity.moveTo(getX() + random.nextFloat() - 0.5f, getY() - 0.5f, getZ() + random.nextFloat() - 0.5f, random.nextFloat() * 360, 0);
        level().addFreshEntity(fishEntity);

        //all fish spawned
        fishLeft--;
        if (fishLeft <= 0)
            discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound)
    {
        ValueHelper.store("fish", ResourceLocation.CODEC, fish, compound);
        ValueHelper.store("fish_left", Codec.INT, fishLeft, compound);
        ValueHelper.store("lifetime", Codec.INT, lifetime, compound);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound)
    {
        fish = ValueHelper.read("fish", ResourceLocation.CODEC, compound).orElse(Starcatcher.MISSINGNO);
        fishLeft = ValueHelper.read("fish_left", Codec.INT, compound).orElse(0);
        lifetime = ValueHelper.read("lifetime", Codec.INT, compound).orElse(0);
    }
}
