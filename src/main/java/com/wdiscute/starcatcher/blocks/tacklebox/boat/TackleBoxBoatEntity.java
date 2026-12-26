package com.wdiscute.starcatcher.blocks.tacklebox.boat;

import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxContainer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxMenu;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxWorldlyContainerHelper;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.StringRepresentableAutoForEnums;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.nikdo53.neobackports.io.components.DataComponents;

import java.util.Locale;
import java.util.function.Supplier;

public class TackleBoxBoatEntity extends Boat implements HasCustomInventoryScreen, TackleBoxWorldlyContainerHelper, MenuProvider
{
    public static final EntityDataAccessor<Integer> BOX_COLOR = SynchedEntityData.defineId(TackleBoxBoatEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> OPEN_COUNTER = SynchedEntityData.defineId(TackleBoxBoatEntity.class, EntityDataSerializers.INT);
    public final AnimationState openAnimationState = new AnimationState();
    public final AnimationState closeAnimationState = new AnimationState();
    public TackleBoxContainer container = new TackleBoxContainer()
    {
        @Override
        public void setChanged()
        {
            TackleBoxBoatEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player)
        {
            return !TackleBoxBoatEntity.this.isRemoved() && TackleBoxBoatEntity.this.position().closerThan(player.position(), player.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()) + 5.0); // Vanilla uses 8 default reach is 3.0 so add 5.0 padding
        }

        @Override
        public void startOpen(Player player)
        {
            TackleBoxBoatEntity.this.startOpen(player);
        }

        @Override
        public void stopOpen(Player player)
        {
            TackleBoxBoatEntity.this.stopOpen(player);
        }
    };

    LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> new TackleBoxItemHandler(container, null));

    public enum Type implements StringRepresentableAutoForEnums
    {
        OAK(Boat.Type.OAK, SCItems.OAK_TACKLE_BOX_BOAT, false),
        SPRUCE(Boat.Type.SPRUCE, SCItems.SPRUCE_TACKLE_BOX_BOAT, false),
        BIRCH(Boat.Type.BIRCH, SCItems.BIRCH_TACKLE_BOX_BOAT, false),
        JUNGLE(Boat.Type.JUNGLE, SCItems.JUNGLE_TACKLE_BOX_BOAT, false),
        ACACIA(Boat.Type.ACACIA, SCItems.ACACIA_TACKLE_BOX_BOAT, false),
        CHERRY(Boat.Type.CHERRY, SCItems.CHERRY_TACKLE_BOX_BOAT, false),
        DARK_OAK(Boat.Type.DARK_OAK, SCItems.DARK_OAK_TACKLE_BOX_BOAT, false),
        MANGROVE(Boat.Type.MANGROVE, SCItems.MANGROVE_TACKLE_BOX_BOAT, false),
        BAMBOO(Boat.Type.BAMBOO, SCItems.BAMBOO_TACKLE_BOX_BOAT, true);

        public final Boat.Type boatType;
        final Supplier<Item> supplier;
        final boolean isRaft;

        Type(Boat.Type boatType, Supplier<Item> supplier, boolean isRaft)
        {
            this.boatType = boatType;
            this.supplier = supplier;
            this.isRaft = isRaft;
        }

        static Type byBoatType(Boat.Type boatType)
        {
            for (Type value : values())
            {
                if (value.boatType == boatType)
                    return value;
            }
            return OAK;
        }

        public boolean isRaft()
        {
            return isRaft;
        }

        public String getName()
        {
            return name().toLowerCase(Locale.ROOT);
        }

        public Block getPlanks()
        {
            return boatType.getPlanks();
        }
    }

    public TackleBoxBoatEntity(EntityType<? extends Boat> entityType, Level level)
    {
        super(entityType, level);
        closeAnimationState.startIfStopped(-20);
    }

    public TackleBoxBoatEntity(Level level, double x, double y, double z)
    {
        super(SCEntities.TACKLE_BOX_BOAT_ENTITY.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData()
    {
        super.defineSynchedData();
        entityData.define(OPEN_COUNTER, 0);
        entityData.define(BOX_COLOR, 0);
    }

    @Override
    protected float getSinglePassengerXOffset()
    {
        return 0.15F;
    }

    @Override
    protected int getMaxPassengers()
    {
        return 1;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);

        tag.putInt("color", entityData.get(BOX_COLOR));

        container.saveToTag(tag, level().registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);

        if (tag.contains("color"))
            entityData.set(BOX_COLOR, tag.getInt("color"));

        container.loadFromTag(tag, level().registryAccess());
    }

    @Override
    public boolean hurt(DamageSource source, float amount)
    {
        boolean wasRemoved = isRemoved();
        boolean hurt = super.hurt(source, amount);

        //broken in creative, drops the boat if it has something inside
        if (!level().isClientSide && !wasRemoved && isRemoved() && !container.isEmpty())
            if (source.getEntity() instanceof Player player && player.isCreative())
                this.spawnAtLocation(getDropStack());

        return hurt;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos)
    {
        boolean wasRemoved = isRemoved();
        super.checkFallDamage(y, onGround, state, pos);

        //boat broke into planks and sticks from the fall, drop the tackle box
        if (!level().isClientSide && !wasRemoved && isRemoved() && level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))
        {
            ItemStack stack = TackleBoxBlock.getColoredItemStack(DyeColor.byId(entityData.get(BOX_COLOR)));
            container.saveToStack(stack);
            this.spawnAtLocation(stack);
        }
    }

    @Override
    public void destroy(DamageSource source)
    {
        this.kill();
        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))
            this.spawnAtLocation(getDropStack());
    }

    //boat item with the color, name and contents
    private ItemStack getDropStack()
    {
        ItemStack stack = getPickResult();
        stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        container.saveToStack(stack);
        return stack;
    }

    @Override
    public ItemStack getPickResult()
    {
        ItemStack stack = super.getPickResult();
        SCDataComponents.set(stack, SCDataComponents.TACKLE_BOX_COLOR, DyeColor.byId(entityData.get(BOX_COLOR)));
        return stack;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand)
    {
        //dye the tackle box (only vanilla colors, modded dye colors have no texture)
        ItemStack stack = player.getItemInHand(hand);
        DyeColor dyeColor = DyeColor.getColor(stack);
        if (TackleBoxBlock.hasTackleBox(dyeColor) && dyeColor.getId() != entityData.get(BOX_COLOR))
        {
            if (!level().isClientSide)
            {
                entityData.set(BOX_COLOR, dyeColor.getId());
                level().playSound(null, blockPosition(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);

                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            }

            return !level().isClientSide ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
        }

        if (!player.isSecondaryUseActive())
        {
            InteractionResult interactionresult = super.interact(player, hand);
            if (interactionresult != InteractionResult.PASS)
                return interactionresult;
        }

        if (this.canAddPassenger(player) && !player.isSecondaryUseActive())
        {
            return InteractionResult.PASS;
        }
        else
        {
            openCustomInventoryScreen(player);
            return !player.level().isClientSide ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
        }
    }

    @Override
    public void openCustomInventoryScreen(Player player)
    {
        player.openMenu(this, o -> o.writeNullable(DyeColor.byId(entityData.get(BOX_COLOR)), FriendlyByteBuf::writeEnum));
    }

    @Override
    public Item getDropItem()
    {
        return getBoatType().supplier.get();
    }

    //wood type from the vanilla boat variant
    public Type getBoatType()
    {
        return Type.byBoatType(getVariant());
    }

    @Override
    public TackleBoxContainer getTackleBoxContainer()
    {
        return container;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player)
    {
        if (!player.isSpectator())
            return new TackleBoxMenu(containerId, playerInventory, container, DyeColor.byId(entityData.get(BOX_COLOR)));
        else
            return null;
    }

    @Override
    public void setChanged()
    {
    }

    @Override
    public void stopOpen(Player player)
    {
        TackleBoxWorldlyContainerHelper.super.stopOpen(player);
        entityData.set(OPEN_COUNTER, Math.max(entityData.get(OPEN_COUNTER) - 1, 0));

        TackleBoxContainer.playCloseSounds(level(), Vec3.atCenterOf(blockPosition()), SoundSource.BLOCKS);
    }

    @Override
    public void startOpen(Player player)
    {
        TackleBoxWorldlyContainerHelper.super.startOpen(player);
        entityData.set(OPEN_COUNTER, entityData.get(OPEN_COUNTER) + 1);

        TackleBoxContainer.playOpenSounds(level(), Vec3.atCenterOf(blockPosition()), SoundSource.BLOCKS);
    }

    @Override
    public void tick()
    {
        super.tick();

        //if should be open
        if (entityData.get(OPEN_COUNTER) > 0)
        {
            openAnimationState.startIfStopped(tickCount);
            closeAnimationState.stop();
        }
        else
        {
            closeAnimationState.startIfStopped(tickCount);
            openAnimationState.stop();
        }
    }

    @Override
    public <C> LazyOptional<C> getCapability(Capability<C> cap, @Nullable Direction side)
    {
        if (cap == ForgeCapabilities.ITEM_HANDLER && isAlive())
            return itemHandler.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    public void reviveCaps()
    {
        super.reviveCaps();
        itemHandler = LazyOptional.of(() -> new TackleBoxItemHandler(container, null));
    }
}
