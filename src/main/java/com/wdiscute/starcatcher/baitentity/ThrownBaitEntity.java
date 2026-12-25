package com.wdiscute.starcatcher.baitentity;

import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.items.TargetedBaitItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class ThrownBaitEntity extends ThrowableItemProjectile
{
    public ThrownBaitEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level)
    {
        super(entityType, level);
    }

    public ThrownBaitEntity(Level level, LivingEntity shooter)
    {
        super(SCEntities.THROWN_BAIT.get(), shooter, level, SCItems.TARGETED_BAIT.toStack());
    }

    @Override
    protected Item getDefaultItem()
    {
        return SCItems.TARGETED_BAIT.get();
    }

    @Override
    public void tick()
    {
        super.tick();

        if (level().isClientSide()) return;
        if (isRemoved()) return;

        //landed on fluid
        if (isWaterOrLava(blockPosition()))
            land(blockPosition());
    }

    @Override
    protected void onHitBlock(BlockHitResult result)
    {
        super.onHitBlock(result);

        if (level().isClientSide()) return;

        //fluid in front of the hit block
        BlockPos bp = result.getBlockPos().relative(result.getDirection());

        if (isWaterOrLava(bp))
            land(bp);
        else
            dropItem();
    }

    @Override
    protected void onHitEntity(EntityHitResult result)
    {
        super.onHitEntity(result);

        if (level().isClientSide()) return;

        dropItem();
    }

    @Override
    public void handleEntityEvent(byte id)
    {
        //item break particles
        if (id == 3)
            for (int i = 0; i < 8; i++)
                level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, getItem().getItem()), getX(), getY(), getZ(), 0, 0, 0);
    }

    boolean isWaterOrLava(BlockPos bp)
    {
        FluidState fs = level().getFluidState(bp);
        return fs.is(FluidTags.WATER) || fs.is(FluidTags.LAVA);
    }

    void land(BlockPos bp)
    {
        FishProperties fp = TargetedBaitItem.getFish(level(), getItem());

        if (fp == null)
        {
            dropItem();
            return;
        }

        //lava fish only in lava, other fish only in water
        boolean lavaFish = fp.catchInfo().fish().toStack().has(DataComponents.DAMAGE_RESISTANT);
        if (level().getFluidState(bp).is(FluidTags.LAVA) != lavaFish)
        {
            dropItem();
            return;
        }

        //fluid surface
        while (isWaterOrLava(bp.above()))
            bp = bp.above();

        BaitEntity bait = SCEntities.BAIT.get().create(level(), EntitySpawnReason.TRIGGERED);
        bait.setFish(fp);
        bait.snapTo(getX(), bp.getY() + level().getFluidState(bp).getHeight(level(), bp), getZ());
        level().addFreshEntity(bait);

        level().broadcastEntityEvent(this, (byte) 3);
        discard();
    }

    void dropItem()
    {
        ItemEntity itemEntity = new ItemEntity(level(), getX(), getY(), getZ(), getItem());
        level().addFreshEntity(itemEntity);
        discard();
    }
}
