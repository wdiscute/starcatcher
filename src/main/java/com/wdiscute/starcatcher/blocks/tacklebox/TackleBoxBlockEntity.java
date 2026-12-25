package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.registry.SCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class TackleBoxBlockEntity extends BlockEntity implements MenuProvider, TackleBoxWorldlyContainerHelper
{
    public TackleBoxContainer container = new TackleBoxContainer()
    {
        @Override
        public void setChanged()
        {
            TackleBoxBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player)
        {
            return Container.stillValidBlockEntity(TackleBoxBlockEntity.this, player);
        }

        @Override
        public void startOpen(Player player)
        {
            TackleBoxBlockEntity.this.startOpen(player);
        }

        @Override
        public void stopOpen(Player player)
        {
            TackleBoxBlockEntity.this.stopOpen(player);
        }
    };

    public int openCount;
    @Nullable
    private final DyeColor color;
    private Component name;

    public final AnimationState openAnimationState = new AnimationState();
    public final AnimationState closeAnimationState = new AnimationState();

    @Override
    public boolean triggerEvent(int id, int type)
    {
        if (id == 1)
        {
            this.openCount = type;

            if (level != null && level.isClientSide)
            {
                int tick = (int) level.getGameTime();
                if (openCount > 0)
                {
                    openAnimationState.startIfStopped(tick);
                    closeAnimationState.stop();
                }
                else
                {
                    closeAnimationState.startIfStopped(tick);
                    openAnimationState.stop();
                }
            }

            return true;
        }
        else
        {
            return super.triggerEvent(id, type);
        }
    }

    @Override
    public void startOpen(Player player)
    {
        if (!this.remove && !player.isSpectator())
        {
            if (this.openCount < 0)
                this.openCount = 0;

            ++this.openCount;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount == 1)
            {
                this.level.gameEvent(player, GameEvent.CONTAINER_OPEN, this.worldPosition);
                TackleBoxContainer.playOpenSounds(this.level, Vec3.atCenterOf(this.worldPosition), SoundSource.BLOCKS);
            }
        }
    }

    @Override
    public void stopOpen(Player player)
    {
        if (!this.remove && !player.isSpectator())
        {
            --this.openCount;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount <= 0)
            {
                this.level.gameEvent(player, GameEvent.CONTAINER_CLOSE, this.worldPosition);
                TackleBoxContainer.playCloseSounds(this.level, Vec3.atCenterOf(this.worldPosition), SoundSource.BLOCKS);
            }
        }
    }

    public void applyImplicitComponents(ItemStack componentInput)
    {
        //apply fishes and items
        container.loadFromStack(componentInput);

        //apply name
        if (componentInput.hasCustomHoverName())
            this.name = componentInput.getHoverName();
    }

    @Override
    public void saveToItem(ItemStack stack)
    {
        if (name != null)
            stack.setHoverName(name);

        //store fishes and items
        container.saveToStack(stack);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);

        if (tag.contains("CustomName", 8))
            this.name = Component.Serializer.fromJson(tag.getString("CustomName"));

        container.loadFromTag(tag, registries);
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);

        container.saveToTag(tag, registries);

        if (this.name != null)
            tag.putString("CustomName", Component.Serializer.toJson(this.name));
    }

    @Nullable
    public DyeColor getColor()
    {
        return this.color;
    }

    LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> new TackleBoxItemHandler(container, null));

    public TackleBoxBlockEntity(@Nullable DyeColor color, BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.TACKLE_BOX.get(), pos, blockState);
        this.color = color;
        closeAnimationState.startIfStopped(-20);
    }

    public TackleBoxBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.TACKLE_BOX.get(), pos, blockState);
        this.color = TackleBoxBlock.getColorFromBlock(blockState.getBlock());
        closeAnimationState.startIfStopped(-20);
    }

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.starcatcher.tackle_box");
    }

    @Override
    public @org.jetbrains.annotations.Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player)
    {
        if (!player.isSpectator())
            return new TackleBoxMenu(containerId, playerInventory, container, color);
        else
            return null;
    }

    @Override
    public TackleBoxContainer getTackleBoxContainer()
    {
        return container;
    }

    @Override
    public <C> LazyOptional<C> getCapability(Capability<C> cap, @Nullable Direction side)
    {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !remove)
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
