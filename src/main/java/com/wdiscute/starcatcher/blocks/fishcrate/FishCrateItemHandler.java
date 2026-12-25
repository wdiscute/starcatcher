package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.SCTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

public class FishCrateItemHandler extends SnapshotJournal<Integer> implements ResourceHandler<ItemResource>
{
    record Change(ItemStack fish, int amount)
    {
    }

    FishCrateBlockEntity be;

    //fish added and taken by the current transaction
    List<Change> changes = new ArrayList<>();

    public FishCrateItemHandler(FishCrateBlockEntity be)
    {
        this.be = be;
    }

    //slot 0 is always empty and takes new fish, the others are the stored stacks
    @Override
    public int size()
    {
        return be.storage.fishes.size() + 1;
    }

    private ItemStack getStack(int index)
    {
        if (index < 1) return ItemStack.EMPTY;
        if (index >= size()) return ItemStack.EMPTY;
        return be.storage.fishes.get(index - 1);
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
        if (index == 0) return be.getFreeSpace();
        return getStack(index).getCount();
    }

    @Override
    public boolean isValid(int index, ItemResource resource)
    {
        return index == 0 && resource.toStack().is(SCTags.STORABLE_FISHES);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        if (!isValid(index, resource)) return 0;

        int added = Math.min(amount, be.getFreeSpace());
        if (added <= 0) return 0;

        updateSnapshots(transaction);
        be.storage.add(resource.toStack(), added);
        changes.add(new Change(resource.toStack(), added));
        return added;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        if (!resource.matches(getStack(index))) return 0;
        return extract(resource, Math.min(amount, getStack(index).getCount()), transaction);
    }

    //matching fish can be split between stacks
    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction)
    {
        if (amount <= 0) return 0;
        if (!be.storage.has(resource.toStack(), 1)) return 0;

        updateSnapshots(transaction);
        int taken = take(resource.toStack(), amount);
        changes.add(new Change(resource.toStack(), -taken));
        return taken;
    }

    private int take(ItemStack fish, int amount)
    {
        int taken = 0;
        while (taken < amount && be.storage.has(fish, 1))
            taken += be.storage.take(fish, amount - taken).getCount();
        return taken;
    }

    @Override
    protected Integer createSnapshot()
    {
        return changes.size();
    }

    //undo the changes made after the snapshot
    @Override
    protected void revertToSnapshot(Integer snapshot)
    {
        while (changes.size() > snapshot)
        {
            Change change = changes.removeLast();
            if (change.amount > 0)
                take(change.fish, change.amount);
            else
                be.storage.add(change.fish, -change.amount);
        }
    }

    @Override
    protected void onRootCommit(Integer originalState)
    {
        List<Change> list = List.copyOf(changes);
        changes.clear();
        for (Change change : list)
            be.onFishChanged(change.fish, change.amount);
    }
}
