package com.wdiscute.starcatcher.blocks.fishcrate;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class FishCrateRenderState extends BlockEntityRenderState
{
    public int fillHeight = 0;
    public List<ItemStack> displayed = new ArrayList<>();

    //item models of the fish without an entity model, same order as displayed
    public List<ItemStackRenderState> items = new ArrayList<>();
}
