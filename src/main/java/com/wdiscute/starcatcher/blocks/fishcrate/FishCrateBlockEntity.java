package com.wdiscute.starcatcher.blocks.fishcrate;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.network.CBFishCrateChangePayload;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FishCrateBlockEntity extends BlockEntity implements MenuProvider
{
    public FishCrateStorage storage = new FishCrateStorage();

    //fish rendered inside the crate, synced to client
    public List<ItemStack> displayed = new ArrayList<>();

    //height of the fish layer in pixels, synced to client
    public int fillHeight = 0;

    public FishCrateBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.FISH_CRATE.get(), pos, blockState);
    }

    public boolean isEmpty()
    {
        return storage.fishes.isEmpty();
    }

    public int getFreeSpace()
    {
        return Math.max(0, SCConfig.MAX_FISH_CRATE_STORAGE.get() - storage.count());
    }

    //returns how many were added
    public int addFish(ItemStack stack)
    {
        int amount = Math.min(stack.getCount(), getFreeSpace());
        if (amount == 0) return 0;

        storage.add(stack, amount);
        onFishChanged(stack, amount);
        return amount;
    }

    //puts taken fish back, even over the limit
    public void returnFish(ItemStack stack)
    {
        storage.add(stack, stack.getCount());
        onFishChanged(stack, stack.getCount());
    }

    public ItemStack takeFish(ItemStack stack, int amount)
    {
        ItemStack taken = storage.take(stack, amount);
        if (!taken.isEmpty())
            onFishChanged(taken, -taken.getCount());
        return taken;
    }

    private void onFishChanged(ItemStack stack, int change)
    {
        setChanged();

        if (level instanceof ServerLevel sl)
        {
            //players with this crate open
            for (ServerPlayer sp : sl.players())
                if (sp.containerMenu instanceof FishCrateMenu fcm && fcm.be == this)
                    PacketDistributor.sendToPlayer(sp, new CBFishCrateChangePayload(stack.copyWithCount(1), change));

            //rendered fish
            List<ItemStack> list = getFishToDisplay();
            int height = getFillHeight();
            if (height != fillHeight || !ItemStack.listMatches(list, displayed))
            {
                displayed = list;
                fillHeight = height;
                sl.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    }

    //keeps the fish already shown in their spots, only the removed ones are replaced
    private List<ItemStack> getFishToDisplay()
    {
        List<ItemStack> list = new ArrayList<>(displayed);

        //clear removed fish
        for (int i = 0; i < list.size(); i++)
            if (!storage.has(list.get(i), countShown(list, list.get(i))))
                list.set(i, ItemStack.EMPTY);

        //fill empty spots
        for (int i = 0; i < 12; i++)
        {
            if (i == list.size())
                list.add(ItemStack.EMPTY);
            if (list.get(i).isEmpty())
                list.set(i, pickFish(list));
        }

        return list;
    }

    private ItemStack pickFish(List<ItemStack> list)
    {
        //type not shown yet
        for (ItemStack fish : storage.fishes)
            if (list.stream().noneMatch(o -> o.is(fish.getItem())))
                return fish.copyWithCount(1);

        //fish not shown yet
        for (ItemStack fish : storage.fishes)
            if (countShown(list, fish) == 0)
                return fish.copyWithCount(1);

        //repeat a fish with more than one
        for (ItemStack fish : storage.fishes)
            if (storage.has(fish, countShown(list, fish) + 1))
                return fish.copyWithCount(1);

        return ItemStack.EMPTY;
    }

    private int countShown(List<ItemStack> list, ItemStack stack)
    {
        int count = 0;
        for (ItemStack fish : list)
            if (ItemStack.isSameItemSameComponents(fish, stack))
                count++;
        return count;
    }

    private int getFillHeight()
    {
        if (isEmpty()) return 0;

        //5 pixels with a single fish, 12 when full
        return Math.min(12, 5 + storage.count() * 7 / SCConfig.MAX_FISH_CRATE_STORAGE.get());
    }

    private void setFishes(List<MaybeStack> list)
    {
        storage.fishes.clear();
        for (MaybeStack fish : list)
            if (!fish.isEmpty())
                storage.fishes.add(fish.toStack());

        displayed = getFishToDisplay();
        fillHeight = getFillHeight();
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput)
    {
        super.applyImplicitComponents(componentInput);
        setFishes(componentInput.getOrDefault(SCDataComponents.FISH_CRATE_FISHES, List.of()));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        if (!storage.fishes.isEmpty())
            components.set(SCDataComponents.FISH_CRATE_FISHES, storage.fishes.stream().map(MaybeStack::new).toList());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        ValueHelper.store("fishes", MaybeStack.CODEC.listOf(), storage.fishes.stream().map(MaybeStack::new).toList(), tag, registries);
        storeDisplayed(tag, registries);
    }

    private void storeDisplayed(CompoundTag tag, HolderLookup.Provider registries)
    {
        ValueHelper.store("displayed_fishes", MaybeStack.CODEC.listOf(), displayed.stream().map(MaybeStack::new).toList(), tag, registries);
        ValueHelper.store("fill_height", Codec.INT, fillHeight, tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);

        //saved and synced to client
        if (tag.contains("displayed_fishes"))
        {
            displayed = new ArrayList<>();
            for (MaybeStack fish : ValueHelper.read("displayed_fishes", MaybeStack.CODEC.listOf(), tag, registries).orElse(List.of()))
                displayed.add(fish.toStack());
            fillHeight = ValueHelper.read("fill_height", Codec.INT, tag, registries).orElse(0);
        }

        //saved on server
        if (tag.contains("fishes"))
            setFishes(ValueHelper.read("fishes", MaybeStack.CODEC.listOf(), tag, registries).orElse(List.of()));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        storeDisplayed(tag, registries);
        return tag;
    }

    @Override
    public Component getDisplayName()
    {
        return components().getOrDefault(DataComponents.CUSTOM_NAME, Component.translatable("block.starcatcher.fish_crate"));
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player)
    {
        if (player.isSpectator()) return null;
        return new FishCrateMenu(containerId, playerInventory, this);
    }
}
