package com.wdiscute.starcatcher.fishentity;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.fishrestrictions.FluidRestriction;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.SyncedSavedDataEntity;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FishEntity extends AbstractFish implements SyncedSavedDataEntity
{
    boolean hasWarned = false;
    public boolean naturalSpawn = false;
    public boolean fromBait = false;
    ItemStack fish = ItemStack.EMPTY;
    public float swimTime;
    public float swimTimeO;

    public FishEntity(EntityType<? extends FishEntity> entityType, Level level)
    {
        super(entityType, level);
        if (fireImmune()) this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
    }

    @Override
    protected void registerGoals()
    {
        super.registerGoals();

        //swim around in lava
        goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1, 40)
        {
            @Override
            public boolean canUse()
            {
                if (!fireImmune()) return false;
                return super.canUse();
            }

            @Override
            protected Vec3 getPosition()
            {
                for (int i = 0; i < 10; i++)
                {
                    Vec3 vec3 = DefaultRandomPos.getPos(mob, 10, 7);
                    if (vec3 != null && level().getFluidState(BlockPos.containing(vec3)).is(FluidTags.LAVA)) return vec3;
                }

                return null;
            }
        });
    }

    @Override
    protected boolean canRandomSwim()
    {
        return !fireImmune();
    }

    @Override
    protected PathNavigation createNavigation(Level level)
    {
        return new WaterBoundPathNavigation(this, level)
        {
            @Override
            protected PathFinder createPathFinder(int maxVisitedNodes)
            {
                nodeEvaluator = new FishNodeEvaluator();
                return new PathFinder(nodeEvaluator, maxVisitedNodes);
            }
        };
    }

    @Override
    public float getPathfindingMalus(BlockPathTypes pathType)
    {
        if (pathType == BlockPathTypes.LAVA && fireImmune()) return 0;
        return super.getPathfindingMalus(pathType);
    }

    @Override
    public void aiStep()
    {
        //float in lava
        if (isEffectiveAi() && fireImmune() && isEyeInFluid(FluidTags.LAVA))
            setDeltaMovement(getDeltaMovement().add(0, 0.005, 0));

        super.aiStep();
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

        for (FishProperties fp : FishApi.getAllFPs(level()))
        {
            //bucketable
            if (!fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES)) continue;
            //max rarity
            if (fp.rarity().ordinal() > SCConfig.NATURAL_SPAWNING_MAX_RARITY.get().ordinal()) continue;
            //water or lava fluid restriction
            if (fp.restrictions().stream().noneMatch(o -> o instanceof FluidRestriction fr && fr.hasWaterOrLava())) continue;
            //passes restrictions
            int chance = fp.calculateChance(this, level(), SCItems.ROD.toStack(), AbstractFishRestriction.Context.FISH_ENTITY);
            for (int i = 0; i < chance; i++) available.add(fp);
        }

        if (available.isEmpty()) return false;

        //picks the fish
        FishProperties fp = available.get(Utils.r.nextInt(available.size()));
        ItemStack stack = fp.catchInfo().fish().toStack();

        //golden, always the biggest
        boolean golden = FishApi.countsForTrophies(level(), fp) && Utils.r.nextFloat() * 100 < SCConfig.NATURAL_SPAWNING_GOLDEN_CHANCE.get();
        if (golden)
            FishApi.storeCaughtFishInfo(stack, fp, 0, true);

        //random size and weight
        if (!golden && SCConfig.NATURAL_SPAWNING_SIZE_AND_WEIGHT.get())
        {
            int biggest = SCConfig.NATURAL_SPAWNING_MAX_SIZE_AND_WEIGHT.get();
            FishApi.storeCaughtFishInfo(stack, fp, biggest + Utils.r.nextFloat() * (100 - biggest), false);
        }

        setFish(stack);
        naturalSpawn = true;
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound)
    {
        super.addAdditionalSaveData(compound);
        ValueHelper.store("natural_spawn", Codec.BOOL, naturalSpawn, compound, level().registryAccess());
        ValueHelper.store("from_bait", Codec.BOOL, fromBait, compound, level().registryAccess());
        ValueHelper.store("fish", MaybeStack.CODEC, new MaybeStack(fish), compound, level().registryAccess());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound)
    {
        super.readAdditionalSaveData(compound);
        naturalSpawn = ValueHelper.read("natural_spawn", Codec.BOOL, compound, level().registryAccess()).orElse(false);
        fromBait = ValueHelper.read("from_bait", Codec.BOOL, compound, level().registryAccess()).orElse(false);
        fish = ValueHelper.read("fish", MaybeStack.CODEC, compound, level().registryAccess()).orElse(MaybeStack.EMPTY).toStack();

        //old fish saved in the chest slot
        if (!getItemBySlot(EquipmentSlot.CHEST).isEmpty())
        {
            fish = getItemBySlot(EquipmentSlot.CHEST);
            setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }

        refreshDimensions();
    }

    //only the fish is synced
    @Override
    public void writeSyncedSavedData(CompoundTag tag)
    {
        ValueHelper.store("fish", MaybeStack.CODEC, new MaybeStack(fish), tag, level().registryAccess());
    }

    @Override
    public void readSyncedSavedData(CompoundTag tag)
    {
        fish = ValueHelper.read("fish", MaybeStack.CODEC, tag, level().registryAccess()).orElse(MaybeStack.EMPTY).toStack();
    }

    //hitbox matches the size of the fish
    @Override
    public void onSavedDataSynced()
    {
        refreshDimensions();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource damageSource, int looting, boolean recentlyHit)
    {
        //drops a starcaught fish
        if (naturalSpawn && !fromBait && SCConfig.NATURAL_SPAWNING_DROP_STARCAUGHT_FISH.get())
        {
            ItemEntity item = spawnAtLocation(SCItems.STARCAUGHT_FISH.toStack());

            //doesn't burn in lava
            if (item != null && fireImmune())
                item.setInvulnerable(true);
            return;
        }

        super.dropCustomDeathLoot(damageSource, looting, recentlyHit);

        //drops the fish
        spawnAtLocation(fish);
        setFish(ItemStack.EMPTY);
    }

    @Override
    public boolean isPersistenceRequired()
    {
        return !naturalSpawn;
    }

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
        return getFish().copy();
    }

    @Override
    protected SoundEvent getFlopSound()
    {
        return SoundEvents.TROPICAL_FISH_FLOP;
    }

    @Override
    public boolean fireImmune()
    {
        return getFish().getItem().isFireResistant();
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0F);
    }

    @Override
    public boolean isInWater()
    {
        if (fireImmune())
            return !this.firstTick && this.forgeFluidTypeHeight.getDouble(ForgeMod.LAVA_TYPE.get()) > 0.0D;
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

        if (isAlive() && getFish().isEmpty() && !level().isClientSide())
        {
            List<FishProperties> available = new ArrayList<>();

            for (FishProperties fp : FishApi.getAllFPs(level()))
            {
                if (!fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES)) continue;

                int chance = fp.calculateChance(this, level(), SCItems.ROD.toStack(), AbstractFishRestriction.Context.FISH_ENTITY);
                for (int i = 0; i < chance; i++) available.add(fp);
            }

            if (available.isEmpty())
                kill();
            else
            {
                FishProperties fp = available.get(Utils.r.nextInt(available.size()));
                ItemStack is = fp.catchInfo().fish().toStack();
                setFish(is);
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

    public void setFish(ItemStack is)
    {
        fish = is;
        refreshDimensions();
        syncSavedData();
    }

    public ItemStack getFish()
    {
        return fish;
    }

    @Override
    protected Component getTypeName()
    {
        if (getFish().isEmpty()) return super.getTypeName();
        return getFish().getHoverName();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        if (!fireImmune()) return super.mobInteract(player, hand);

        //lava fish need a lava bucket
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.LAVA_BUCKET)) return InteractionResult.PASS;

        playSound(getPickupSound(), 1, 1);
        ItemStack bucket = getBucketItemStack();
        saveToBucketTag(bucket);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, bucket, false));

        if (player instanceof ServerPlayer sp)
            CriteriaTriggers.FILLED_BUCKET.trigger(sp, bucket);

        discard();
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    @Override
    public ItemStack getBucketItemStack()
    {
        ItemStack is = new ItemStack(fireImmune() ? SCItems.STARCAUGHT_LAVA_BUCKET.asItem() : SCItems.STARCAUGHT_BUCKET.asItem());
        SCDataComponents.set(is, SCDataComponents.BUCKETED_FISH, new MaybeStack(getFish().copy()));
        return is;
    }
}
