package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCMenuTypes;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

public class TackleBoxMenu extends AbstractContainerMenu
{
    private final TackleBoxContainer container;
    @Nullable
    public final DyeColor color;

    //1 when the fish storage is full, synced to client
    public final DataSlot full = DataSlot.standalone();

    public TackleBoxMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData)
    {
        this(containerId, playerInventory, new TackleBoxContainer()
        {
            @Override
            public void setChanged()
            {

            }

            @Override
            public boolean stillValid(Player player)
            {
                return true;
            }
        }, extraData.readNullable(o -> o.readEnum(DyeColor.class)));
    }

    public TackleBoxMenu(int containerId, Inventory playerInventory, TackleBoxContainer container, @Nullable DyeColor color)
    {
        super(SCMenuTypes.TACKLE_BOX.get(), containerId);
        this.container = container;
        this.color = color;
        container.startOpen(playerInventory.player);
        addDataSlot(full);


        this.addSlot(new TackleBoxRodSlot(this, container, TackleBoxContainer.ROD_SLOT, 134, 37));

        this.addSlot(new TackleBoxAttachmentSlot(this, SCTags.BOBBERS, container, TackleBoxContainer.BOBBER_SLOT, 158, 11, Starcatcher.rl("bobber_white")));
        this.addSlot(new TackleBoxAttachmentSlot(this, SCTags.BAITS, container, TackleBoxContainer.BAIT_SLOT, 158, 31, Starcatcher.rl("bait_white")));
        this.addSlot(new TackleBoxAttachmentSlot(this, SCTags.HOOKS, container, TackleBoxContainer.HOOK_SLOT, 158, 51, Starcatcher.rl("hook_white")));

        this.addSlot(new TackleBoxInfiniteStorageSlot(container, TackleBoxContainer.FISH_SLOT, 134, 55));

        //add storage slots
        for (int k = 0; k < 2; ++k)
            for (int l = 0; l < 7; ++l)
                this.addSlot(new TackleBoxStorageSlot(container, 5 + l + k * 7, l * 18 + 4, 37 + k * 18));

        //add player inventory
        for (int i1 = 0; i1 < 3; ++i1)
            for (int k1 = 0; k1 < 9; ++k1)
                this.addSlot(new Slot(playerInventory, k1 + i1 * 9 + 9, 8 + k1 * 18, 84 + i1 * 18, Slot.Section.INVENTORY));

        //add player hotbar
        for (int j1 = 0; j1 < 9; ++j1)
            this.addSlot(new Slot(playerInventory, j1, 8 + j1 * 18, 142, Slot.Section.HOTBAR));

    }

    public boolean stillValid(Player player)
    {
        return this.container.stillValid(player);
    }

    @Override
    public void broadcastChanges()
    {
        full.set(container.isFull() ? 1 : 0);
        super.broadcastChanges();
    }

    public ItemStack quickMoveStack(Player player, int index)
    {
        container.updateFishSlot();

        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem())
        {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < this.container.getContainerSize())
            {
                if (!this.moveItemStackTo(itemstack1, this.container.getContainerSize(), this.slots.size(), true))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(itemstack1, 0, this.container.getContainerSize(), false))
            {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty())
                slot.setByPlayer(ItemStack.EMPTY);
            else
                slot.setChanged();
        }

        container.updateFishSlot();
        return itemstack;
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput containerInput, Player player)
    {
        //stores the fish in the fish slot when placing a different one
        if (slotId == TackleBoxContainer.FISH_SLOT && containerInput == ContainerInput.PICKUP && !getCarried().isEmpty() && slots.get(TackleBoxContainer.FISH_SLOT).mayPlace(getCarried()))
        {
            container.storeIfBlocking(getCarried());

            //storage full, don't swap
            if (container.isBlocking(getCarried())) return;
        }

        super.clicked(slotId, button, containerInput, player);
    }

    public void removed(Player player)
    {
        super.removed(player);
        this.container.stopOpen(player);
    }

    public void update()
    {
        SCDataComponents.set(container.getItem(TackleBoxContainer.ROD_SLOT), SCDataComponents.BOBBER, new MaybeStack(container.getItem(TackleBoxContainer.BOBBER_SLOT)));
        SCDataComponents.set(container.getItem(TackleBoxContainer.ROD_SLOT), SCDataComponents.BAIT, new MaybeStack(container.getItem(TackleBoxContainer.BAIT_SLOT)));
        SCDataComponents.set(container.getItem(TackleBoxContainer.ROD_SLOT), SCDataComponents.HOOK, new MaybeStack(container.getItem(TackleBoxContainer.HOOK_SLOT)));

        container.setItem(TackleBoxContainer.BOBBER_SLOT, FishApi.getBobber(container.getItem(TackleBoxContainer.ROD_SLOT)));
        container.setItem(TackleBoxContainer.BAIT_SLOT, FishApi.getBait(container.getItem(TackleBoxContainer.ROD_SLOT)));
        container.setItem(TackleBoxContainer.HOOK_SLOT, FishApi.getHook(container.getItem(TackleBoxContainer.ROD_SLOT)));
    }

    public ItemStack getRod()
    {
        return container.getItem(TackleBoxContainer.ROD_SLOT);
    }

    public void onPlaceRod(ItemStack newStack)
    {
        container.setItem(TackleBoxContainer.BOBBER_SLOT, FishApi.getBobber(newStack));
        container.setItem(TackleBoxContainer.BAIT_SLOT, FishApi.getBait(newStack));
        container.setItem(TackleBoxContainer.HOOK_SLOT, FishApi.getHook(newStack));
    }
}
