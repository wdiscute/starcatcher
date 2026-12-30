package com.wdiscute.starcatcher.morajai;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class MoraJaiBlockEntity extends BlockEntity
{
    //null until a puzzle is picked
    public MoraJai moraJai;

    public List<MaybeStack> treasure = List.of();

    Component name;

    //last click, synced to client
    public int lastClick = 0;
    public int clicks = 0;
    public int resets = 0;

    //game time when the reset ends, server only
    public long resetEnd;

    //client only
    public long clickedMS;
    public long[] cornersMS = new long[4];
    public long resetMS;
    public MoraJai beforeReset;
    public long openedMS;
    public boolean hovered;
    public float[] iconFade = new float[9];
    public long iconFadeMS;

    public MoraJaiBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.MORA_JAI_BOX.get(), pos, blockState);
    }

    @Override
    public void onLoad()
    {
        super.onLoad();
        if (level.isClientSide) return;
        if (moraJai == null)
            setMoraJai(MoraJai.random(MoraJai.getAllPuzzles(), level.random));

        //solved but picked up before it broke
        if (isOpen())
            level.scheduleTick(getBlockPos(), getBlockState().getBlock(), 10);
    }

    public void click(int tile)
    {
        lastClick = tile;
        clicks++;
        setMoraJai(moraJai.clickTile(tile));
    }

    public void reset()
    {
        resets++;
        resetEnd = level.getGameTime() + 28;
        setMoraJai(moraJai.reset());
    }

    public boolean isResetting()
    {
        return level.getGameTime() < resetEnd;
    }

    public boolean isOpen()
    {
        return moraJai != null && moraJai.isSolved();
    }

    public void popTreasure()
    {
        BlockPos bp = getBlockPos();
        Direction front = getBlockState().getValue(MoraJaiBlock.FACING);
        Direction right = front.getCounterClockWise();

        //up and to the front, spread to the sides
        for (int i = 0; i < treasure.size(); i++)
        {
            double side = (i - (treasure.size() - 1) / 2f) * 0.05;
            ItemEntity item = new ItemEntity(level, bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, treasure.get(i).toStack(),
                    front.getStepX() * 0.08 + right.getStepX() * side, 0.3, front.getStepZ() * 0.08 + right.getStepZ() * side);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }

        treasure = List.of();
        setChanged();
    }

    public void setMoraJai(MoraJai moraJai)
    {
        this.moraJai = moraJai;
        setChanged();
        level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public void applyImplicitComponents(ItemStack stack)
    {
        moraJai = SCDataComponents.get(stack, SCDataComponents.MORA_JAI);
        MoraJai.Difficulty difficulty = SCDataComponents.get(stack, SCDataComponents.MORA_JAI_DIFFICULTY);
        if (!level.isClientSide && moraJai == null && difficulty != null)
            setMoraJai(MoraJai.random(difficulty.getPuzzles(), level.random));

        treasure = SCDataComponents.getOrDefault(stack, SCDataComponents.MORA_JAI_TREASURE, List.of());
        if (stack.hasCustomHoverName())
            name = stack.getHoverName();
        setChanged();
    }

    @Override
    public void saveToItem(ItemStack stack)
    {
        if (name != null)
            stack.setHoverName(name);
        if (moraJai != null)
            SCDataComponents.set(stack, SCDataComponents.MORA_JAI, moraJai);
        if (!treasure.isEmpty())
            SCDataComponents.set(stack, SCDataComponents.MORA_JAI_TREASURE, treasure);
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        ValueHelper.store("mora_jai", MoraJai.CODEC, moraJai, tag);
        ValueHelper.store("treasure", MaybeStack.CODEC.listOf(), treasure, tag, registries);
        if (name != null)
            tag.putString("CustomName", Component.Serializer.toJson(name));
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        if (tag.contains("mora_jai"))
            moraJai = ValueHelper.read("mora_jai", MoraJai.CODEC, tag).orElse(null);
        if (tag.contains("treasure"))
            treasure = ValueHelper.read("treasure", MaybeStack.CODEC.listOf(), tag, registries).orElse(List.of());
        if (tag.contains("CustomName"))
            name = Component.Serializer.fromJson(tag.getString("CustomName"));

        //synced to client
        if (tag.contains("clicks"))
        {
            lastClick = ValueHelper.read("last_click", Codec.INT, tag).orElse(0);
            clicks = ValueHelper.read("clicks", Codec.INT, tag).orElse(0);
            resets = ValueHelper.read("resets", Codec.INT, tag).orElse(0);
        }
    }

    //starts the animations
    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt)
    {
        MoraJai oldMoraJai = moraJai;
        int oldClicks = clicks;
        int oldResets = resets;
        super.onDataPacket(net, pkt);

        if (clicks != oldClicks)
            clickedMS = System.currentTimeMillis();

        if (oldMoraJai == null) return;
        if (moraJai == null) return;

        if (resets != oldResets)
        {
            resetMS = System.currentTimeMillis();
            beforeReset = oldMoraJai;
            return;
        }

        if (moraJai.isSolved() && !oldMoraJai.isSolved())
            openedMS = System.currentTimeMillis();

        for (int i = 0; i < 4; i++)
            if (moraJai.isCornerCorrect(i) != oldMoraJai.isCornerCorrect(i))
                cornersMS[i] = System.currentTimeMillis();
    }

    //outline of the tile or corner being looked at
    @Override
    public boolean hasCustomOutlineRendering(Player player)
    {
        return hovered;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = saveWithoutMetadata();
        ValueHelper.store("last_click", Codec.INT, lastClick, tag);
        ValueHelper.store("clicks", Codec.INT, clicks, tag);
        ValueHelper.store("resets", Codec.INT, resets, tag);
        return tag;
    }
}
