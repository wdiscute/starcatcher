package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class TackleBoxRenderState extends BlockEntityRenderState implements TackleBoxBoatModel.AnimatedState
{
    public AnimationState openState = new AnimationState();
    public AnimationState closeState = new AnimationState();
    public float animationTime;
    public float yRot;
    public boolean handleUp = false;
    public Identifier texture;

    @Override
    public AnimationState openState()
    {
        return openState;
    }

    @Override
    public AnimationState closeState()
    {
        return closeState;
    }

    @Override
    public float animationTime()
    {
        return animationTime;
    }

    @Override
    public boolean handleUp()
    {
        return handleUp;
    }
}
