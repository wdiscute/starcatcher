package com.wdiscute.starcatcher.blocks.aquarium;

import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.registry.interaction.AbstractInteraction;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class AquariumRenderState extends BlockEntityRenderState implements TackleBoxBoatModel.AnimatedState
{
    ItemStack fish = ItemStack.EMPTY;
    public BlockPos fishTargetBP = BlockPos.ZERO;
    public Vec3 fishTarget = Vec3.ZERO;
    double partialHelper = 0;
    public double fishRotation = 0;
    public double x = 0;
    public double y = 0;
    public double z = 0;

    public Identifier ground = null;
    public int groundTint = -1;

    public final BlockModelRenderState decorationModel = new BlockModelRenderState();
    public boolean hasDecoration = false;
    public Vec3 decorationOffset = Vec3.ZERO;
    public float decorationScale = 1;
    public @Nullable AbstractInteraction decorationType = null;
    public BlockState decorationBS = Blocks.AIR.defaultBlockState();
    public float decorationYRot = 0;
    public float decorationSeed = 0;
    public boolean decorationSunk = false;
    public DyeColor boxColor = DyeColor.CYAN;
    public float time = 0;

    //boats in the aquarium dont move, so the state just needs to exist
    public final BoatRenderState boatState = new BoatRenderState();

    //tackle box on tackle box boats, always closed
    final AnimationState tackleBoxOpenState = new AnimationState();
    final AnimationState tackleBoxClosedState = new AnimationState();

    public AquariumRenderState()
    {
        tackleBoxClosedState.startIfStopped(-20);
    }

    @Override
    public AnimationState openState()
    {
        return tackleBoxOpenState;
    }

    @Override
    public AnimationState closeState()
    {
        return tackleBoxClosedState;
    }

    @Override
    public float animationTime()
    {
        return time;
    }
}
