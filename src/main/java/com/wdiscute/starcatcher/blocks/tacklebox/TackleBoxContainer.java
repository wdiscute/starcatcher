package com.wdiscute.starcatcher.blocks.tacklebox;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class TackleBoxContainer implements WorldlyContainer
{
    public static final int ROD_SLOT = 0;
    public static final int BOBBER_SLOT = 1;
    public static final int BAIT_SLOT = 2;
    public static final int HOOK_SLOT = 3;
    public static final int FISH_SLOT = 4;

    static final Codec<List<Utils.Duo<Integer, MaybeStack>>> ITEMS_CODEC = Utils.Duo.codec(Codec.INT, MaybeStack.CODEC).listOf();
    static final Codec<List<MaybeStack>> FISHES_CODEC = MaybeStack.CODEC.listOf();

    public final Map<Integer, ItemStack> items;
    public final List<ItemStack> fishes;
    public TackleBoxItemHandler itemHandler = new TackleBoxItemHandler(this);

    public TackleBoxContainer()
    {
        items = new HashMap<>();
        fishes = new ArrayList<>();
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18};
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction)
    {
        //rod and attachment slots
        if (index < FISH_SLOT) return false;

        if (index == FISH_SLOT) return itemStack.is(SCTags.STORABLE_FISHES);

        return canStore(itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
    {
        return index >= FISH_SLOT;
    }

    public static boolean canStore(ItemStack stack)
    {
        //tackle boxes can never go inside tackle boxes, the held one would end up containing itself
        if (stack.is(SCTags.TACKLE_BOXES)) return false;

        return !SCConfig.RESTRICT_TACKLE_BOX_TO_TAG.get() || stack.is(SCTags.PLACEABLE_IN_TACKLE_BOX);
    }

    @Override
    public int getContainerSize()
    {
        return 19;
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : items.values())
            if (!itemstack.isEmpty())
                return false;

        for (ItemStack itemstack : fishes)
            if (!itemstack.isEmpty())
                return false;

        return true;
    }

    public void updateFishSlot()
    {
        //store & remove fish placed
        ItemStack itemInFishSlot = getItem(FISH_SLOT);

        //if empty fish slot, but there's fishes stored, refill
        if (itemInFishSlot.isEmpty() && !fishes.isEmpty())
        {
            setItem(FISH_SLOT, fishes.getFirst());
            fishes.removeFirst();
            itemInFishSlot = getItem(FISH_SLOT);
        }

        //cycle through the items in tackle box, if a fish is found, put it in the fish slot
        for (int i = 5; i < 19; i++)
        {
            if (getItem(i).is(SCTags.STORABLE_FISHES) && fishes.size() < SCConfig.MAX_TACKLE_BOX_FISH_STORAGE.get())
            {
                ItemStack fish = getItem(i);

                //if fish slot is not empty, move fish to fish stack
                if (!itemInFishSlot.isEmpty())
                    fishes.addFirst(itemInFishSlot);

                setItem(FISH_SLOT, fish);
                setItem(i, ItemStack.EMPTY);

                itemInFishSlot = fish;
            }
        }

        setChanged();
    }

    public void storeIfBlocking(ItemStack incoming)
    {
        ItemStack inSlot = getItem(FISH_SLOT);
        if (!isBlocking(incoming)) return;

        //storage full
        if (fishes.size() >= SCConfig.MAX_TACKLE_BOX_FISH_STORAGE.get()) return;

        fishes.addFirst(inSlot);
        items.put(FISH_SLOT, ItemStack.EMPTY);
        setChanged();
    }

    //fish slot taken and no storage left behind it
    public boolean isFull()
    {
        return !getItem(FISH_SLOT).isEmpty() && fishes.size() >= SCConfig.MAX_TACKLE_BOX_FISH_STORAGE.get();
    }

    //if the incoming item can't stack onto the fish slot item
    public boolean isBlocking(ItemStack incoming)
    {
        ItemStack inSlot = getItem(FISH_SLOT);
        if (inSlot.isEmpty()) return false;

        return !ItemStack.isSameItemSameComponents(inSlot, incoming) || inSlot.getCount() >= inSlot.getMaxStackSize();
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return items.getOrDefault(slot, ItemStack.EMPTY);
    }

    @Override
    public ItemStack removeItem(int index, int amount)
    {
        ItemStack stack = items.getOrDefault(index, ItemStack.EMPTY);

        if (stack.isEmpty())
            return ItemStack.EMPTY;

        ItemStack result = stack.split(amount);

        if (!result.isEmpty())
            setChanged();

        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        ItemStack itemStack = items.getOrDefault(slot, ItemStack.EMPTY);
        items.put(slot, ItemStack.EMPTY);
        return itemStack;
    }

    @Override
    public void setItem(int slot, ItemStack stack)
    {
        items.put(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }

    @Override
    public void clearContent()
    {
        fishes.clear();
        items.clear();
    }

    public List<MaybeStack> getFishesList()
    {
        return fishes.stream().map(MaybeStack::new).toList();
    }

    public List<Utils.Duo<Integer, MaybeStack>> getItemsList()
    {
        List<Utils.Duo<Integer, MaybeStack>> list = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : items.entrySet())
            list.add(new Utils.Duo<>(entry.getKey(), new MaybeStack(entry.getValue())));
        return list;
    }

    public void load(List<MaybeStack> fishesList, List<Utils.Duo<Integer, MaybeStack>> itemsList)
    {
        clearContent();

        for (MaybeStack fish : fishesList)
            fishes.add(fish.toStack());

        for (Utils.Duo<Integer, MaybeStack> duo : itemsList)
            items.put(duo.first(), duo.second().toStack());
    }

    public void loadFromStack(ItemStack stack)
    {
        load(
                SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.<MaybeStack>of()),
                SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.<Utils.Duo<Integer, MaybeStack>>of())
        );
    }

    public void saveToStack(ItemStack stack)
    {
        SCDataComponents.set(stack, SCDataComponents.TACKLE_BOX_FISHES, getFishesList());
        SCDataComponents.set(stack, SCDataComponents.TACKLE_BOX_ITEMS, getItemsList());
    }

    public void loadFromTag(ValueInput input)
    {
        load(
                input.read("Fishes", FISHES_CODEC).orElse(List.of()),
                input.read("Items", ITEMS_CODEC).orElse(List.of())
        );
    }

    public void saveToTag(ValueOutput output)
    {
        output.store("Fishes", FISHES_CODEC, getFishesList());
        output.store("Items", ITEMS_CODEC, getItemsList());
    }

    //copies the fishes and items of a tackle box item to another
    public static void copyContents(ItemStack from, ItemStack to)
    {
        SCDataComponents.set(to, SCDataComponents.TACKLE_BOX_FISHES, SCDataComponents.getOrDefault(from, SCDataComponents.TACKLE_BOX_FISHES, List.<MaybeStack>of()));
        SCDataComponents.set(to, SCDataComponents.TACKLE_BOX_ITEMS, SCDataComponents.getOrDefault(from, SCDataComponents.TACKLE_BOX_ITEMS, List.<Utils.Duo<Integer, MaybeStack>>of()));
    }

    //drops the fishes and items when a tackle box item is destroyed
    public static void dropContents(ItemEntity itemEntity)
    {
        ItemStack stack = itemEntity.getItem();
        List<ItemStack> contents = new ArrayList<>();

        for (MaybeStack fish : SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.<MaybeStack>of()))
            contents.add(fish.toStack());

        for (Utils.Duo<Integer, MaybeStack> duo : SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.<Utils.Duo<Integer, MaybeStack>>of()))
            contents.add(duo.second().toStack());

        SCDataComponents.remove(stack, SCDataComponents.TACKLE_BOX_FISHES);
        SCDataComponents.remove(stack, SCDataComponents.TACKLE_BOX_ITEMS);

        contents.removeIf(ItemStack::isEmpty);
        ItemUtils.onContainerDestroyed(itemEntity, contents.stream());
    }

    public static void playOpenSounds(Level level, Vec3 pos, SoundSource source)
    {
        RandomSource r = level.getRandom();
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_OPEN.get(), source, 0.2F, r.nextFloat() * 0.1F + 0.9F);
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_OPEN_BARREL.get(), source, 0.2F, r.nextFloat() * 0.1F + 0.9F);
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_OPEN_CHAIN.get(), source, 0.2F, r.nextFloat() * 0.1F + 0.4F);
    }

    public static void playCloseSounds(Level level, Vec3 pos, SoundSource source)
    {
        RandomSource r = level.getRandom();
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_CLOSE.get(), source, 0.2F, r.nextFloat() * 0.1F + 0.9F);
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_CLOSE_CHAIN.get(), source, 0.2F, r.nextFloat() * 0.1F + 0.4F);
        level.playSound(null, pos.x, pos.y, pos.z, SCSounds.TACKLE_BOX_CLOSE_SNOW.get(), source, 1.3F, r.nextFloat() * 0.1F + 0.4F);
    }
}
