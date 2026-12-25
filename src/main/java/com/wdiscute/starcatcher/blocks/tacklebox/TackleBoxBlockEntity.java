package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.blocks.TickableBlockEntity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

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
        public void startOpen(ContainerUser containerUser)
        {
            TackleBoxBlockEntity.this.startOpen(containerUser);
        }

        @Override
        public void stopOpen(ContainerUser containerUser)
        {
            TackleBoxBlockEntity.this.stopOpen(containerUser);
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

            if (level != null && level.isClientSide())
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
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
    }

    @Override
    public void startOpen(ContainerUser player)
    {
        if (!this.remove && !player.getLivingEntity().isSpectator())
        {
            if (this.openCount < 0)
                this.openCount = 0;

            ++this.openCount;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount == 1)
            {
                this.level.gameEvent(player.getLivingEntity(), GameEvent.CONTAINER_OPEN, this.worldPosition);
                TackleBoxContainer.playOpenSounds(this.level, Vec3.atCenterOf(this.worldPosition), SoundSource.BLOCKS);
            }
        }
    }

    @Override
    public void stopOpen(ContainerUser player)
    {
        if (!this.remove && !player.getLivingEntity().isSpectator())
        {
            --this.openCount;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount <= 0)
            {
                this.level.gameEvent(player.getLivingEntity(), GameEvent.CONTAINER_CLOSE, this.worldPosition);
                TackleBoxContainer.playCloseSounds(this.level, Vec3.atCenterOf(this.worldPosition), SoundSource.BLOCKS);
            }
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput)
    {
        super.applyImplicitComponents(componentInput);

        //apply fishes and items
        container.load(
                componentInput.getOrDefault(SCDataComponents.TACKLE_BOX_FISHES, List.<MaybeStack>of()),
                componentInput.getOrDefault(SCDataComponents.TACKLE_BOX_ITEMS, List.<Utils.Duo<Integer, MaybeStack>>of())
        );

        //apply name
        this.name = componentInput.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);

        //store fishes and items
        components.set(SCDataComponents.TACKLE_BOX_FISHES, container.getFishesList());
        components.set(SCDataComponents.TACKLE_BOX_ITEMS, container.getItemsList());
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);

        Component customName = parseCustomNameSafe(input, "CustomName");
        if (customName != null)
            this.name = customName;
        else
            this.name = null;

        container.loadFromTag(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        container.saveToTag(output);

        if (name != null)
            output.store("CustomName", ComponentSerialization.CODEC, name);
    }

    @Nullable
    public DyeColor getColor()
    {
        return this.color;
    }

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

    //sends the box color to the client menu
    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer)
    {
        buffer.writeNullable(color, FriendlyByteBuf::writeEnum);
    }

    @Override
    public TackleBoxContainer getTackleBoxContainer()
    {
        return container;
    }
}
