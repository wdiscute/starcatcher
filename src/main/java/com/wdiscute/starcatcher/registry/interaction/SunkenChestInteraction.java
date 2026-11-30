package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import net.minecraft.core.BlockPos;
import com.wdiscute.starcatcher.registry.SCParticles;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class SunkenChestInteraction extends ModelDecorationInteraction
{
    @Override
    public String getTypeName()
    {
        return "chest";
    }

    public SunkenChestInteraction()
    {
        super(Blocks.CHEST);
    }

    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (!super.interact(decoration, abe, is, player))
            return false;

        //random direction and a random seed for the tilt
        RandomSource r = abe.getLevel().getRandom();
        abe.decoration = abe.decoration.withYaw(r.nextFloat() * 360f).withSeed(r.nextFloat());

        return true;
    }

    @Override
    public void onClientTick(AquariumBlockEntity abe)
    {
        Level level = abe.getLevel();
        if (level == null || abe.decoration == null) return;

        RandomSource r = level.getRandom();
        if (r.nextInt(20) != 0) return;

        BlockPos pos = abe.getBlockPos();
        Vec3 offset = abe.decoration.offset();
        float scale = abe.decoration.scale();

        double x = pos.getX() + 0.5d + offset.x + (r.nextDouble() - 0.5d) * 0.4d * scale;
        double y = pos.getY() + offset.y + (11d / 16d) * scale;
        double z = pos.getZ() + 0.5d + offset.z + (r.nextDouble() - 0.5d) * 0.4d * scale;

        level.addParticle(SCParticles.AQUARIUM_BUBBLE.get(), x, y, z, 0d, 0d, 0d);
    }
}
