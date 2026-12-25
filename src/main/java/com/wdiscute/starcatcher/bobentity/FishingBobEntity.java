package com.wdiscute.starcatcher.bobentity;

import com.mojang.datafixers.util.Pair;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.MinigameResult;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.SyncedSavedDataEntity;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FishingBobEntity extends Projectile implements SyncedSavedDataEntity
{
    public static final EntityDataAccessor<Integer> HOOKED_ENTITY = SynchedEntityData.defineId(FishingBobEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> BITING = SynchedEntityData.defineId(FishingBobEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> VOID = SynchedEntityData.defineId(FishingBobEntity.class, EntityDataSerializers.BOOLEAN);

    //null on the client until the owner is known, set in tick
    public Player player;
    public ItemStack rod = ItemStack.EMPTY;
    public AbstractTackleSkin tackleSkin;
    public MaybeStack bobber = MaybeStack.EMPTY;
    public MaybeStack hook = MaybeStack.EMPTY;
    public final List<AbstractCatchModifier> modifiers;

    //picked when reeling in
    public FishProperties fpToFish;
    public Identifier rlToAwardUponFishingComplete;
    public ItemStack treasure;

    public boolean survivesLava = false;
    boolean noGravity = false;

    public int minTicksToFish;
    public int maxTicksToFish;
    public float chanceToFishEachTick;

    public int ticksInFluid;
    public int timeBiting;
    //how long the fish nibbles before it gets away, rolled on the bite like vanilla
    public int nibble;
    //synced, the bobber gets tugged under while true
    public boolean biting;

    //entity the bobber is stuck in, pulled towards the player when reeled in
    @Nullable
    public Entity hookedIn;

    //ticksInFluid when the fish bites, rolled when the bobber starts waiting
    public int biteTick = -1;
    //how long the approaching fish trail lasts before the bite
    public int approachTicks;
    private float fishAngle;

    private FishHookState currentState = FishHookState.FLYING;

    //same seed on server and client every tick so the bobbing movement matches on both sides (same as vanilla)
    private final RandomSource syncedRandom = RandomSource.create();

    enum FishHookState
    {
        FLYING,
        BOBBING,
        BITING,
        FISHING,
        HOOKED_IN_ENTITY
    }

    //client
    public FishingBobEntity(EntityType<? extends FishingBobEntity> entityType, Level level)
    {
        super(entityType, level);
        this.modifiers = new ArrayList<>();
    }

    //server
    public FishingBobEntity(@NotNull Level level, @NotNull Player player, @NotNull ItemStack rod, @NotNull AbstractTackleSkin tackleSkin)
    {
        super(SCEntities.FISHING_BOB.get(), level);

        setOwner(player);
        this.player = player;
        this.tackleSkin = tackleSkin;
        this.rod = rod;

        //player modifiers and default modifiers (fish messages etc)
        this.modifiers = new ArrayList<>(Modifier.getCatchModifiers(player));
        modifiers.addAll(Modifier.getDefaultCatchModifiers());

        noGravity = modifiers.stream().anyMatch(o -> o.noGravity(this));
        entityData.set(VOID, noGravity);

        //rod's bobber and hook for rendering
        bobber = SCDataComponents.getOrDefault(rod, SCDataComponents.BOBBER, MaybeStack.EMPTY);
        hook = SCDataComponents.getOrDefault(rod, SCDataComponents.HOOK, MaybeStack.EMPTY);

        survivesLava = SCDataComponents.getOrDefault(rod, SCDataComponents.NETHERITE_UPGRADE, false) || modifiers.stream().anyMatch(o -> o.survivesLava(this));

        //modify rod chances
        minTicksToFish = SCConfig.BASE_MIN_TICKS_TO_FISH.getAsInt();
        maxTicksToFish = SCConfig.BASE_MAX_TICKS_TO_FISH.getAsInt();
        //% per second to chance per tick
        chanceToFishEachTick = (float) (1 - Math.pow(1 - SCConfig.BASE_CHANCE_TO_FISH.getAsDouble() / 100, 0.05));

        for (AbstractCatchModifier acm : modifiers)
        {
            minTicksToFish = acm.adjustMinTicksToFish(this, minTicksToFish);
            maxTicksToFish = acm.adjustMaxTicksToFish(this, maxTicksToFish);
            chanceToFishEachTick = acm.adjustChanceToFishEachTick(this, chanceToFishEachTick);
        }

        minTicksToFish = Math.max(1, minTicksToFish);
        maxTicksToFish = Math.max(1, maxTicksToFish);

        //trigger onBobSummon
        modifiers.forEach(acm -> acm.onAdd(this));

        throwFrom(player);

        //link player to this bobber
        SCDataAttachments.get(player, SCDataAttachments.FISHING_BOB).setUuid(player, this.uuid);
    }

    //positions the bobber at the player's eyes and throws it where they look (same as vanilla FishingHook)
    private void throwFrom(Player player)
    {
        float playerXRot = player.getXRot();
        float playerYRot = player.getYRot();
        float f2 = Mth.cos(-playerYRot * ((float) Math.PI / 180F) - (float) Math.PI);
        float f3 = Mth.sin(-playerYRot * ((float) Math.PI / 180F) - (float) Math.PI);
        float f4 = -Mth.cos(-playerXRot * ((float) Math.PI / 180F));
        float f5 = Mth.sin(-playerXRot * ((float) Math.PI / 180F));
        double d0 = player.getX() - (double) f3 * 0.3;
        double d1 = player.getEyeY();
        double d2 = player.getZ() - (double) f2 * 0.3;
        snapTo(d0, d1, d2, playerYRot, playerXRot);

        Vec3 vec3 = new Vec3(-f3, Math.clamp(-(f5 / f4), -5.0F, 5.0F), -f2);
        double d3 = vec3.length();
        vec3 = vec3.multiply(0.6 / d3 + random.triangle(0.5F, 0.0103365), 0.6 / d3 + random.triangle(0.5F, 0.0103365), 0.6 / d3 + random.triangle(0.5F, 0.0103365));

        for (AbstractCatchModifier modifier : modifiers)
            vec3 = modifier.modifyThrowVec(this, vec3);

        setDeltaMovement(vec3);
        setYRot((float) (Mth.atan2(vec3.x, vec3.z) * (double) 180.0F / (double) (float) Math.PI));
        setXRot((float) (Mth.atan2(vec3.y, vec3.horizontalDistance()) * (double) 180.0F / (double) (float) Math.PI));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    //reels in if a fish is biting, returns false if nothing is biting
    public boolean tryReel()
    {
        if (currentState != FishHookState.BITING) return false;

        //only the server can start the minigame
        if (!(player instanceof ServerPlayer sp)) return false;

        if (tackleSkin != null) tackleSkin.onMinigameStarted(player);
        currentState = FishHookState.FISHING;
        entityData.set(BITING, false);

        Pair<FishProperties, Identifier> pair = FishApi.getFP(this, player, modifiers, rod);
        if (pair == null)
        {
            kill((ServerLevel) level());
            return true;
        }

        fpToFish = pair.getFirst();
        rlToAwardUponFishingComplete = pair.getSecond();

        //load treasure itemstack, also when skipping since modifiers can award it
        treasure = FishApi.getTreasure(sp, fpToFish, modifiers);

        //trigger modifiers to modify treasure fished
        for (AbstractCatchModifier modifier : modifiers)
            treasure = modifier.modifyTreasure(this, treasure, fpToFish);

        //skips minigame if (skipsminigame() or server config of minigame enabled = false) OR any modifier wants to
        if (fpToFish.skipMinigame() || !SCConfig.ENABLE_MINIGAME.get() || modifiers.stream().anyMatch(m -> m.forceSkipMinigame(this)))
        {
            FishApi.finishFishing(this, sp, MinigameResult.SKIPPED);
            return true;
        }

        //should hide catch from config or modifiers
        boolean shouldHideCatch = SCConfig.HIDE_CATCHES.get() || modifiers.stream().anyMatch(o -> o.shouldHideCatch(this));
        FishProperties fpToShow = shouldHideCatch ? fpToFish.withCatchInfo(fpToFish.catchInfo().withFish(new MaybeStack(SCItems.UNKNOWN_FISH))) : fpToFish;

        //minigame modifiers added by catch modifiers
        List<AbstractMinigameModifier> extraModifiers = new ArrayList<>();
        modifiers.forEach(o -> extraModifiers.addAll(o.addToMinigame(this)));

        //start minigame, the result comes back to this bobber
        FishApi.startMinigame(sp, fpToShow, rod, treasure, extraModifiers, o -> FishApi.finishFishing(this, sp, o));
        return true;
    }

    @Override
    public void kill(ServerLevel level)
    {
        if (player instanceof ServerPlayer sp)
        {
            player.awardStat(SCStats.TICKS_SPENT_FISHING.get(), tickCount);
            sp.getStats().sendStats(sp);

            //unlink from player
            SCDataAttachments.remove(player, SCDataAttachments.FISHING_BOB);
        }
        super.kill(level);

        //bobber removed while its minigame is open, drop the callback so the result is ignored
        if (currentState == FishHookState.FISHING && player instanceof ServerPlayer sp) FishApi.cancelMinigame(sp);
    }

    //reels the bobber back in when nothing is biting, pulling a hooked entity towards the player like vanilla
    public void retrieve()
    {
        if (hookedIn != null && player != null)
        {
            pullEntity(hookedIn);
            level().broadcastEntityEvent(this, (byte) 31);
            FishApi.damageRod(rod, player, hookedIn instanceof ItemEntity ? 3 : 5);
        }

        kill((ServerLevel) level());
    }

    private void pullEntity(Entity entity)
    {
        Entity owner = getOwner();
        if (owner == null) return;

        Vec3 pull = new Vec3(owner.getX() - getX(), owner.getY() - getY(), owner.getZ() - getZ()).scale(0.1);
        entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
    }

    @Override
    public void handleEntityEvent(byte id)
    {
        //players move on their own client, so the pull is applied there
        if (id == 31 && level().isClientSide() && hookedIn instanceof Player p && p.isLocalPlayer()) pullEntity(hookedIn);
        super.handleEntityEvent(id);
    }

    //only takes the rotation from the server, position is simulated on the client
    @Override
    protected InterpolationHandler createInterpolationHandler()
    {
        return new InterpolationHandler.NoOpInterpolationHandler()
        {
            @Override
            public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, boolean hasRotation)
            {
                if (hasRotation)
                    setRot(yRot, xRot);
                return true;
            }
        };
    }

    private void setHookedEntity(@Nullable Entity entity)
    {
        hookedIn = entity;
        entityData.set(HOOKED_ENTITY, entity == null ? 0 : entity.getId() + 1);
    }

    //same as vanilla FishingHook, runs on both sides, only the fish logic is server side
    @Override
    public void tick()
    {
        //same on client and server so both predict the same bobbing, mixed so consecutive ticks dont give almost the same values
        syncedRandom.setSeed(RandomSupport.mixStafford13(getUUID().getLeastSignificantBits() ^ level().getGameTime()));
        super.tick();

        //only passed in on the server when cast, the client gets it from the attachment
        if (tackleSkin == null)
            tackleSkin = Starcatcher.TACKLE_SKIN_REGISTRY.getValue(SCDataAttachments.get(this, SCDataAttachments.TACKLE_SKIN));

        modifiers.forEach(o -> o.tick(this));
        tackleSkin.onTick(this);

        noGravity = entityData.get(VOID);

        if (player == null && getOwner() instanceof Player owner) player = owner;

        if (player == null || shouldStopFishing())
        {
            if (level() instanceof ServerLevel sl)
                kill(sl);
            return;
        }

        //water and lava can be fished in, height is how high the fluid goes in this block
        BlockPos pos = blockPosition();
        FluidState fluid = level().getFluidState(pos);
        float height = fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA) ? fluid.getHeight(level(), pos) : 0;
        boolean inFluid = height > 0;

        if (currentState == FishHookState.FLYING)
        {
            if (hookedIn != null)
            {
                setDeltaMovement(Vec3.ZERO);
                currentState = FishHookState.HOOKED_IN_ENTITY;
                return;
            }

            //landed in fluid, or floated long enough in the void
            if (inFluid || (noGravity && tickCount > 50))
            {
                setDeltaMovement(getDeltaMovement().multiply(0.3, 0.2, 0.3));
                currentState = FishHookState.BOBBING;
                return;
            }

            checkCollision();
        }
        else if (currentState == FishHookState.HOOKED_IN_ENTITY)
        {
            //follow the hooked entity, fly again if it's gone
            if (hookedIn != null)
            {
                if (!hookedIn.isRemoved() && hookedIn.level().dimension() == level().dimension())
                    setPos(hookedIn.getX(), hookedIn.getY(0.8), hookedIn.getZ());
                else
                {
                    setHookedEntity(null);
                    currentState = FishHookState.FLYING;
                }
            }
            return;
        }
        else
        {
            //bobbing, biting or in the minigame, pulled towards the fluid surface
            Vec3 vec3 = getDeltaMovement();
            if (noGravity)
                setDeltaMovement(vec3.x, vec3.y * 0.9, vec3.z);
            else
            {
                double offset = getY() + vec3.y - pos.getY() - height;
                if (Math.abs(offset) < 0.01) offset += Math.signum(offset) * 0.1;
                setDeltaMovement(vec3.x * 0.9, vec3.y - offset * syncedRandom.nextFloat() * 0.2, vec3.z * 0.9);
            }

            if (inFluid || noGravity)
            {
                //fish tugging on the line
                if (biting && !noGravity)
                    setDeltaMovement(getDeltaMovement().add(0, -0.1 * syncedRandom.nextFloat() * syncedRandom.nextFloat(), 0));

                if (!level().isClientSide()) catchingFish();
            }
        }

        if (!inFluid && !noGravity)
            setDeltaMovement(getDeltaMovement().add(0, -0.03, 0));

        //no updateRotation like vanilla, the 3d bobber keeps facing the way it was cast instead of spinning with its movement
        move(MoverType.SELF, getDeltaMovement());

        if (currentState == FishHookState.FLYING && (onGround() || horizontalCollision))
            setDeltaMovement(Vec3.ZERO);

        setDeltaMovement(getDeltaMovement().scale(0.92));
        reapplyPosition();
    }

    private void checkCollision()
    {
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) onHit(hit);
    }

    @Override
    protected boolean canHitEntity(Entity target)
    {
        return super.canHitEntity(target) || target.isAlive() && target instanceof ItemEntity;
    }

    @Override
    protected void onHitEntity(EntityHitResult result)
    {
        super.onHitEntity(result);
        if (!level().isClientSide()) setHookedEntity(result.getEntity());
    }

    @Override
    protected void onHitBlock(BlockHitResult result)
    {
        super.onHitBlock(result);
        //stop right at the block
        setDeltaMovement(getDeltaMovement().normalize().scale(result.distanceTo(this)));
    }

    private boolean shouldStopFishing()
    {
        if (level().isClientSide()) return false;

        //if any modifier wants to stop fishing
        if (modifiers.stream().anyMatch(o -> o.shouldStopFishing(this))) return true;

        boolean holdingRod = !FishApi.getHeldRod(player).isEmpty();

        return player.isRemoved() || !player.isAlive() || !holdingRod || distanceToSqr(player) > 7024;
    }

    //waits for a fish, shows it swimming in, then bites (vanilla FishingHook.catchingFish with starcatcher's lure times)
    private void catchingFish()
    {
        //minigame is open
        if (currentState == FishHookState.FISHING) return;

        //fish nibbling, gets away if not reeled in on time
        if (currentState == FishHookState.BITING)
        {
            timeBiting++;
            if (timeBiting > nibble) missedBite();
            return;
        }

        ticksInFluid++;
        if (biteTick < 0) rollBiteTick();

        int ticksUntilBite = biteTick - ticksInFluid;
        if (ticksUntilBite > approachTicks)
            spawnSplashParticles(ticksUntilBite - approachTicks);
        else if (ticksUntilBite > 0)
            spawnApproachParticles(ticksUntilBite);
        else
            bite();
    }

    private void bite()
    {
        currentState = FishHookState.BITING;
        timeBiting = 0;
        nibble = Mth.nextInt(random, 20, 40);
        entityData.set(BITING, true);

        spawnBiteParticles();

        //trigger tackle skin on biting
        tackleSkin.onBiting(player, this);
    }

    //starcatcher penalty, the bobber is removed, bait is used and it counts as a missed fish
    private void missedBite()
    {
        tackleSkin.onMissed(player);
        player.awardStat(SCStats.STARCAUGHT_FISH_MISSED.get());
        SCDataAttachments.set(player, SCDataAttachments.PERFECT_STREAK, 0);
        FishApi.consumeBait(rod, player, false);
        kill((ServerLevel) level());
    }

    //same odds as rolling every tick: after minTicksToFish each tick has chanceToFishEachTick to bite, forced after maxTicksToFish
    private void rollBiteTick()
    {
        biteTick = maxTicksToFish + 1;
        for (int t = ticksInFluid; t <= maxTicksToFish; t++)
        {
            if (t > minTicksToFish && Utils.r.nextFloat() < chanceToFishEachTick)
            {
                biteTick = t;
                break;
            }
        }

        //trail takes 1-4 seconds like vanilla, shorter (so the fish starts closer) if the bite is sooner
        approachTicks = Math.min(Mth.nextInt(random, 20, 80), biteTick - ticksInFluid);
        fishAngle = Mth.nextFloat(random, 0.0F, 360.0F);
    }

    //fish swimming towards the bobber (same as vanilla FishingHook), the distance is based on the ticks left so it always arrives on the bite
    private void spawnApproachParticles(int ticksUntilBite)
    {
        if (!(level() instanceof ServerLevel sl)) return;

        fishAngle += (float) random.triangle(0.0, 9.188);
        float angle = fishAngle * Mth.DEG_TO_RAD;
        float sin = Mth.sin(angle);
        float cos = Mth.cos(angle);
        double x = getX() + sin * ticksUntilBite * 0.1f;
        double y = Mth.floor(getY()) + 1.0f;
        double z = getZ() + cos * ticksUntilBite * 0.1f;

        FluidState fluidAtFish = sl.getFluidState(BlockPos.containing(x, y - 1.0, z));
        boolean lava = fluidAtFish.is(FluidTags.LAVA);
        if (!lava && !fluidAtFish.is(FluidTags.WATER)) return;

        //bubbles (lava pops and smoke in lava)
        if (random.nextFloat() < 0.15f)
        {
            if (lava)
            {
                sl.sendParticles(ParticleTypes.LAVA, x, y - 0.1f, z, 1, 0, 0, 0, 0);
                sl.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0, 0.05, 0, 0.01);
            }
            else
                sl.sendParticles(ParticleTypes.BUBBLE, x, y - 0.1f, z, 1, sin, 0.1, cos, 0.0);
        }

        //wake on both sides of the fish (flames in lava)
        var wake = lava ? ParticleTypes.FLAME : ParticleTypes.FISHING;
        float speed = lava ? 0.01f : 0.04f;
        sl.sendParticles(wake, x, y, z, 0, cos * speed, 0.01, -sin * speed, 1.0);
        sl.sendParticles(wake, x, y, z, 0, -cos * speed, 0.01, sin * speed, 1.0);
    }

    //splash when the fish bites (same as vanilla FishingHook)
    private void spawnBiteParticles()
    {
        if (!(level() instanceof ServerLevel sl)) return;

        boolean lava = level().getFluidState(blockPosition()).is(FluidTags.LAVA);
        double y = getY() + 0.5;
        int count = (int) (1.0F + getBbWidth() * 20.0F);
        sl.sendParticles(lava ? ParticleTypes.LAVA : ParticleTypes.BUBBLE, getX(), y, getZ(), count, getBbWidth(), 0.0, getBbWidth(), 0.2F);
        sl.sendParticles(lava ? ParticleTypes.FLAME : ParticleTypes.FISHING, getX(), y, getZ(), count, getBbWidth(), 0.0, getBbWidth(), lava ? 0.02F : 0.2F);
    }

    //splashes around the bobber while waiting, more often right before the fish starts swimming in (same as vanilla FishingHook)
    private void spawnSplashParticles(int ticksUntilApproach)
    {
        if (!(level() instanceof ServerLevel sl)) return;

        float chance = 0.15F;
        if (ticksUntilApproach < 20) chance += (20 - ticksUntilApproach) * 0.05F;
        else if (ticksUntilApproach < 40) chance += (40 - ticksUntilApproach) * 0.02F;
        else if (ticksUntilApproach < 60) chance += (60 - ticksUntilApproach) * 0.01F;

        if (random.nextFloat() >= chance) return;

        float f6 = Mth.nextFloat(random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
        float f7 = Mth.nextFloat(random, 25.0F, 60.0F);
        double d4 = getX() + (double) (Mth.sin(f6) * f7) * 0.1;
        double d5 = (float) Mth.floor(getY()) + 1.0F;
        double d6 = getZ() + (double) (Mth.cos(f6) * f7) * 0.1;
        BlockState blockstate1 = sl.getBlockState(BlockPos.containing(d4, d5 - 1.0, d6));
        if (blockstate1.is(Blocks.WATER))
            sl.sendParticles(ParticleTypes.SPLASH, d4, d5, d6, 2 + random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key)
    {
        if (HOOKED_ENTITY.equals(key))
        {
            int id = entityData.get(HOOKED_ENTITY);
            hookedIn = id > 0 ? level().getEntity(id - 1) : null;
        }

        //pulled under when the fish bites, same as vanilla
        if (BITING.equals(key))
        {
            biting = entityData.get(BITING);
            if (biting && !entityData.get(VOID))
                setDeltaMovement(getDeltaMovement().x, -0.4F * Mth.nextFloat(syncedRandom, 0.6F, 1.0F), getDeltaMovement().z);
        }

        super.onSyncedDataUpdated(key);
    }

    @Override
    public boolean fireImmune()
    {
        return survivesLava;
    }

    @Override
    public void lavaHurt()
    {
        super.lavaHurt();
        if (!survivesLava && level() instanceof ServerLevel sl) kill(sl);
    }

    @Override
    public boolean shouldRender(double x, double y, double z)
    {
        return true;
    }

    //only the bobber and hook are synced
    @Override
    public void writeSyncedSavedData(ValueOutput output)
    {
        ValueHelper.store("bobber", MaybeStack.CODEC, bobber, output);
        ValueHelper.store("hook", MaybeStack.CODEC, hook, output);
    }

    @Override
    public void readSyncedSavedData(ValueInput input)
    {
        bobber = ValueHelper.read("bobber", MaybeStack.CODEC, input).orElse(MaybeStack.EMPTY);
        hook = ValueHelper.read("hook", MaybeStack.CODEC, input).orElse(MaybeStack.EMPTY);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(HOOKED_ENTITY, 0);
        builder.define(BITING, false);
        builder.define(VOID, false);
    }
}
