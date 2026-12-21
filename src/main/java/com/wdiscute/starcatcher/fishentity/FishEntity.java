package com.wdiscute.starcatcher.fishentity;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.fishrestrictions.FluidRestriction;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FishEntity extends AbstractFish
{
    boolean hasWarned = false;
    boolean naturalSpawn = false;
    public float swimTime;
    public float swimTimeO;

    public FishEntity(EntityType<? extends FishEntity> entityType, Level level)
    {
        super(entityType, level);
        if (fireImmune()) this.setPathfindingMalus(PathType.LAVA, 0.0F);
    }

    @Override
    public void checkDespawn()
    {
        if (naturalSpawn)
        {
            //natural spawns despawn like vanilla fish
            super.checkDespawn();
            return;
        }

        //vanilla resets this here, without it RandomSwimmingGoal stops after 100 ticks
        this.setNoActionTime(0);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason)
    {
        if (spawnReason != MobSpawnType.NATURAL) return super.checkSpawnRules(level, spawnReason);

        List<FishProperties> available = new ArrayList<>();

        for (FishProperties fp : level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY))
        {
            //bucketable
            if (!fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES)) continue;
            //max rarity
            if (fp.rarity().ordinal() > SCConfig.NATURAL_SPAWNING_MAX_RARITY.get().ordinal()) continue;
            //water or lava fluid restriction
            if (fp.restrictions().stream().noneMatch(o -> o instanceof FluidRestriction fr && fr.hasWaterOrLava())) continue;
            //passes restrictions
            if (fp.calculateChance(this, level(), SCItems.ROD.toStack(), AbstractFishRestriction.Context.FISH_ENTITY) > 0)
                available.add(fp);
        }

        if (available.isEmpty()) return false;

        //picks the fish
        setFish(available.get(Utils.r.nextInt(available.size())).catchInfo().fish().toStack());
        naturalSpawn = true;
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound)
    {
        super.addAdditionalSaveData(compound);
        ValueHelper.store("natural_spawn", Codec.BOOL, naturalSpawn, compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound)
    {
        super.readAdditionalSaveData(compound);
        naturalSpawn = ValueHelper.read("natural_spawn", Codec.BOOL, compound).orElse(false);
    }

    @Override
    public boolean isPersistenceRequired()
    {
        return !naturalSpawn;
    }

    private boolean shouldDropItem = true;

    @Override
    protected SoundEvent getAmbientSound()
    {
        return SoundEvents.TROPICAL_FISH_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        return SoundEvents.TROPICAL_FISH_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource)
    {
        return SoundEvents.TROPICAL_FISH_HURT;
    }

    @Override
    public @Nullable ItemStack getPickResult()
    {
        return getBodyArmorItem();
    }

    @Override
    protected SoundEvent getFlopSound()
    {
        return SoundEvents.TROPICAL_FISH_FLOP;
    }

    @Override
    public boolean fireImmune()
    {
        return getFish().has(DataComponents.FIRE_RESISTANT);
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0F);
    }

    @Override
    public boolean isInWater()
    {
        if (fireImmune())
            return !this.firstTick && this.forgeFluidTypeHeight.getDouble(net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE.value()) > 0.0D;
        else
            return super.isInWater();
    }

    @Override
    public void tick()
    {
        super.tick();

        //swim animation time, 30% speed when still
        if (level().isClientSide())
        {
            swimTimeO = swimTime;
            if (isInWater())
                swimTime += 0.3f + 0.7f * Math.min(walkAnimation.speed() * 4, 1);
            else
                swimTime += 1;
        }

        if (getBodyArmorItem().isEmpty() && !level().isClientSide())
        {
            //shouldDropItem = false;
            List<FishProperties> available = new ArrayList<>();

            for (FishProperties fp : level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY))
            {
                if (fp.calculateChance(this, level(), SCItems.ROD.toStack(), AbstractFishRestriction.Context.FISH_ENTITY) > 0 && fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES))
                    available.add(fp);
            }

            if (available.isEmpty())
                kill();
            else
            {
                FishProperties fp = available.get(Utils.r.nextInt(available.size()));
                ItemStack is = fp.catchInfo().fish().toStack();
                setBodyArmorItem(is);
            }
        }
    }

    @Override
    public float getScale()
    {
        return SCDataComponents.getOrDefault(
                getFish(), SCDataComponents.CAUGHT_FISH_INFO,
                CaughtFishInfo.AVERAGE
        ).getScale();
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel p_level, DamageSource damageSource)
    {
        if (shouldDropItem)
            super.dropAllDeathLoot(p_level, damageSource);
    }

    public void setFish(ItemStack is)
    {
        setBodyArmorItem(is);
        shouldDropItem = true;
    }

    public ItemStack getFish()
    {
        return getBodyArmorItem();
    }

    @Override
    public ItemStack getBucketItemStack()
    {
        ItemStack is = new ItemStack(fireImmune() ? SCItems.STARCAUGHT_LAVA_BUCKET.asItem() : SCItems.STARCAUGHT_BUCKET.asItem());
        SCDataComponents.set(is, SCDataComponents.BUCKETED_FISH, new MaybeStack(getBodyArmorItem().copy()));
        return is;
    }
}
