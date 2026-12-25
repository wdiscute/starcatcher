package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.data.network.CBFishCrateContentsPayload;
import com.wdiscute.starcatcher.registry.SCMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class FishCrateMenu extends AbstractContainerMenu
{
    //null on client
    @Nullable
    public final FishCrateBlockEntity be;
    public final FishCrateStorage storage;
    private final Player player;

    //client only, tells the screen to refresh
    public boolean changed = true;

    public FishCrateMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData)
    {
        this(containerId, playerInventory, (FishCrateBlockEntity) null);
    }

    public FishCrateMenu(int containerId, Inventory playerInventory, @Nullable FishCrateBlockEntity be)
    {
        super(SCMenuTypes.FISH_CRATE.get(), containerId);
        this.be = be;
        this.storage = be == null ? new FishCrateStorage() : be.storage;
        this.player = playerInventory.player;

        //add player inventory
        for (int i = 0; i < 3; ++i)
            for (int j = 0; j < 9; ++j)
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 142 + i * 18, Slot.Section.INVENTORY));

        //add player hotbar
        for (int i = 0; i < 9; ++i)
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 200, Slot.Section.HOTBAR));
    }

    @Override
    public void sendAllDataToRemote()
    {
        super.sendAllDataToRemote();

        if (player instanceof ServerPlayer sp)
        {
            //clear the client
            PacketDistributor.sendToPlayer(sp, new CBFishCrateContentsPayload(true, List.of()));

            //send 500 stacks per packet
            List<ItemStack> list = storage.fishes.stream().map(ItemStack::copy).toList();
            for (int i = 0; i < list.size(); i += 500)
                PacketDistributor.sendToPlayer(sp, new CBFishCrateContentsPayload(false, list.subList(i, Math.min(i + 500, list.size()))));
        }
    }

    @Override
    public boolean stillValid(Player player)
    {
        if (be == null) return true;
        return Container.stillValidBlockEntity(be, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        if (be == null) return ItemStack.EMPTY;

        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.is(SCTags.STORABLE_FISHES))
        {
            stack.shrink(be.addFish(stack));
            slot.setChanged();
        }

        return ItemStack.EMPTY;
    }

    public void clickFish(ItemStack fish, Action action)
    {
        if (be == null) return;
        ItemStack carried = getCarried();

        //carried fish into the crate
        if (carried.is(SCTags.STORABLE_FISHES))
        {
            if (action == Action.STORE)
                carried.shrink(be.addFish(carried));
            if (action == Action.STORE_ONE)
                carried.shrink(be.addFish(carried.copyWithCount(1)));
        }

        //fish onto the cursor
        if (carried.isEmpty())
        {
            if (action == Action.TAKE)
                setCarried(be.takeFish(fish, fish.getMaxStackSize()));
            if (action == Action.TAKE_ONE)
                setCarried(be.takeFish(fish, 1));
        }

        //fish into the inventory
        if (action == Action.MOVE)
            moveToInventory(fish);

        //every fish of the same type into the inventory
        if (action == Action.MOVE_ALL)
        {
            boolean hasSpace = true;
            for (ItemStack stack : storage.fishes.stream().filter(o -> o.is(fish.getItem())).map(ItemStack::copy).toList())
                if (hasSpace)
                    hasSpace = moveToInventory(stack);
        }

        broadcastChanges();
    }

    //returns false if the inventory is full
    private boolean moveToInventory(ItemStack fish)
    {
        ItemStack taken = be.takeFish(fish, fish.getMaxStackSize());
        moveItemStackTo(taken, 0, slots.size(), true);
        if (taken.isEmpty()) return true;

        be.returnFish(taken);
        return false;
    }

    public enum Action
    {
        STORE,
        STORE_ONE,
        TAKE,
        TAKE_ONE,
        MOVE,
        MOVE_ALL;

        public static final StreamCodec<FriendlyByteBuf, Action> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Action.class);
    }
}
