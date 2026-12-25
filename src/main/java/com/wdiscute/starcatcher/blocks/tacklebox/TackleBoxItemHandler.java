package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCConfig;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.HashMap;
import java.util.Map;

public class TackleBoxItemHandler extends SnapshotJournal<TackleBoxItemHandler.Snapshot> implements ResourceHandler<ItemResource>
{
    record Snapshot(Map<Integer, ItemStack> items, int fishCount)
    {
    }

    TackleBoxContainer container;

    public TackleBoxItemHandler(TackleBoxContainer container)
    {
        this.container = container;
    }

    //fish slot and the ones after it
    @Override
    public int size()
    {
        return container.getContainerSize() - TackleBoxContainer.FISH_SLOT;
    }

    private ItemStack getStack(int index)
    {
        return container.getItem(index + TackleBoxContainer.FISH_SLOT);
    }

    private void setStack(int index, ItemStack stack)
    {
        container.items.put(index + TackleBoxContainer.FISH_SLOT, stack);
    }

    @Override
    public ItemResource getResource(int index)
    {
        return ItemResource.of(getStack(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return getStack(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource)
    {
        if (resource.isEmpty()) return container.getMaxStackSize();
        return container.getMaxStackSize(resource.toStack());
    }

    @Override
    public boolean isValid(int index, ItemResource resource)
    {
        return container.canPlaceItemThroughFace(index + TackleBoxContainer.FISH_SLOT, resource.toStack(), null);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        if (!isValid(index, resource)) return 0;

        ItemStack stack = getStack(index);

        //move the fish in the fish slot to the infinite storage to fit the new one
        boolean moveFish = index == 0 && container.isBlocking(resource.toStack()) && container.fishes.size() < SCConfig.MAX_TACKLE_BOX_FISH_STORAGE.get();
        if (moveFish)
            stack = ItemStack.EMPTY;

        if (!stack.isEmpty() && !resource.matches(stack)) return 0;

        int added = Math.min(amount, getCapacityAsInt(index, resource) - stack.getCount());
        if (added <= 0) return 0;

        updateSnapshots(transaction);
        if (moveFish)
            container.fishes.addFirst(getStack(index));
        setStack(index, resource.toStack(stack.getCount() + added));
        return added;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        ItemStack stack = getStack(index);
        if (stack.isEmpty()) return 0;
        if (!resource.matches(stack)) return 0;

        int taken = Math.min(amount, stack.getCount());
        if (taken <= 0) return 0;

        updateSnapshots(transaction);
        setStack(index, stack.copyWithCount(stack.getCount() - taken));
        return taken;
    }

    @Override
    protected Snapshot createSnapshot()
    {
        return new Snapshot(new HashMap<>(container.items), container.fishes.size());
    }

    @Override
    protected void revertToSnapshot(Snapshot snapshot)
    {
        container.items.clear();
        container.items.putAll(snapshot.items);
        while (container.fishes.size() > snapshot.fishCount)
            container.fishes.removeFirst();
    }

    @Override
    protected void onRootCommit(Snapshot originalState)
    {
        container.updateFishSlot();
    }
}
