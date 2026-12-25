package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.util.Prediction;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractInteraction
{
    public abstract boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player);

    //what type of thing this is for display, translated with emi.starcatcher.aquarium.type.<name>
    public String getTypeName()
    {
        return "decoration";
    }

    //called every tick on the client, for particles and such
    public void onClientTick(AquariumBlockEntity abe)
    {
    }

    //called every tick on the server
    public void onServerTick(AquariumBlockEntity abe)
    {
    }

    //clicked with an empty hand, true if something happened
    public boolean use(AquariumBlockEntity abe, Player player, BlockHitResult hitResult)
    {
        return false;
    }

    //called on the server when the aquarium is updated (neighbor changed), for decorations that depend on their surroundings
    public void onUpdate(AquariumBlockEntity abe)
    {
    }

    public Vec3 getRandomOffset(Decoration decoration, RandomSource r)
    {
        Vec3 offset = decoration.offset();
        Vec3 randomOffset = decoration.randomOffset();
        float randomX = (float) (r.nextFloat() * randomOffset.x - randomOffset.x / 2);
        float randomY = (float) (r.nextFloat() * randomOffset.y - randomOffset.y / 2);
        float randomZ = (float) (r.nextFloat() * randomOffset.z - randomOffset.z / 2);
        return new Vec3(offset.x + randomX, offset.y + randomY, offset.z + randomZ);
    }

    public float getRandomScale(Decoration decoration, RandomSource r)
    {
        float randomScale = decoration.randomScale();
        return decoration.scale() + (r.nextFloat() * randomScale - randomScale / 2);
    }

    public void onDestroyed(Decoration.Placed decoration, AquariumBlockEntity abe, @Nullable Player player)
    {
        abe.decoration = null;
        playDestroyedSound(decoration, abe,player);
        returnItem(decoration.item(), abe, player);
    }

    //whether placing the item over the given existing decoration (null if empty) uses up the item
    public boolean consumesItem(@Nullable Decoration.Placed before)
    {
        return before == null;
    }

    //gives the item to the player, or drops it in the aquarium if there is no player (aquarium broken)
    public void returnItem(MaybeStack item, AquariumBlockEntity abe, @Nullable Player player)
    {
        Level level = abe.getLevel();
        if (level == null || level.isClientSide() || item.isEmpty()) return;

        ItemStack stack = item.toStack();

        if (player != null)
        {
            if (!player.isCreative())
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            return;
        }

        BlockPos pos = abe.getBlockPos();
        ItemEntity itementity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 1, pos.getZ() + 0.5D, stack);
        itementity.setDefaultPickUpDelay();
        level.addFreshEntity(itementity);
    }

    public void playPlacedSound(AquariumBlockEntity abe, BlockState bs)
    {
        AbstractInteraction.playBlockSound(abe.getLevel(), abe.getBlockPos(), bs, null, true);
    }

    public void playDestroyedSound(Decoration.Placed decoration, AquariumBlockEntity abe, @Nullable Player player)
    {
        BlockSoundSet sounds = decoration.bs().getSounds(abe.getLevel(), abe.getBlockPos(), player);
        sounds.breakSound().ifPresent(o ->
                abe.getLevel().playSound(player, abe.getBlockPos(), o, SoundSource.BLOCKS, 1.0F, 1.0F));
    }

    //block sounds are data driven now, so the place or break sound might be missing
    public static void playBlockSound(Level level, BlockPos pos, BlockState bs, @Nullable Entity entity, boolean place)
    {
        BlockSoundSet sounds = bs.getSounds(level, pos, entity);
        (place ? sounds.placeSound() : sounds.breakSound()).ifPresent(o ->
                level.playLocalSound(pos, o, SoundSource.BLOCKS, 1.0F, 1.0F, false));
    }
}
