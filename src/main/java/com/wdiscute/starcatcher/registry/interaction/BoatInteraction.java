package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BoatInteraction extends AbstractInteraction
{
    @Override
    public String getTypeName()
    {
        return "boat";
    }

    public static final double SUNK_Y = 0.05d;
    public static final double FLOATING_Y = 0.75d;

    private final TackleBoxBoatEntity.Type boatType;

    public BoatInteraction(TackleBoxBoatEntity.Type boatType)
    {
        this.boatType = boatType;
    }

    //sunk boats are at the bottom, floating ones at the top
    public static boolean isSunk(Decoration.Placed placed)
    {
        return placed.offset().y < (SUNK_Y + FLOATING_Y) / 2;
    }

    public TackleBoxBoatEntity.Type getBoatType()
    {
        return boatType;
    }

    public Identifier getTexture()
    {
        return Identifier.withDefaultNamespace("textures/entity/boat/" + boatType.getName() + ".png");
    }

    private double getHeight(AquariumBlockEntity abe)
    {
        boolean sunk = abe.getLevel().getBlockState(abe.getBlockPos().above()).is(SCBlocks.AQUARIUM);
        return sunk ? SUNK_Y : FLOATING_Y;
    }

    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (abe.decoration != null)
            return false;

        RandomSource r = abe.getLevel().getRandom();
        BlockState bs = boatType.getPlanks().defaultBlockState();

        Vec3 offset = getRandomOffset(decoration, r);

        Decoration.Placed placed = new Decoration.Placed(
                bs,
                this,
                new Vec3(offset.x, getHeight(abe), offset.z),
                getRandomScale(decoration, r),
                //bow points the way the player is looking
                player.getDirection(),
                MaybeStack.EMPTY,
                //seed for the random tilt and bobbing phase
                r.nextFloat(),
                0f
        );

        //floating boats face exactly where the player was looking like vanilla boats, sunk ones stay on the 4 directions
        if (!isSunk(placed))
            placed = placed.withYaw(player.getYRot());

        abe.decoration = placed;

        playPlacedSound(abe, bs);

        return true;
    }

    @Override
    public void onUpdate(AquariumBlockEntity abe)
    {
        if (abe.decoration == null || abe.getLevel() == null) return;

        double y = getHeight(abe);
        Vec3 offset = abe.decoration.offset();
        if (offset.y == y) return;

        abe.decoration = abe.decoration.withOffset(new Vec3(offset.x, y, offset.z));
        abe.setChanged();

        BlockState bs = abe.getBlockState();
        abe.getLevel().sendBlockUpdated(abe.getBlockPos(), bs, bs, 3);
    }
}
