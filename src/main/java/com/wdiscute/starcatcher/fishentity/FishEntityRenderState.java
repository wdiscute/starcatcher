package com.wdiscute.starcatcher.fishentity;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;

public class FishEntityRenderState extends LivingEntityRenderState
{
    public boolean hasWarned;
    public float swimTime = 0;
    public boolean flopping = false;
    public boolean lyingOnSide = false;
    ItemStack fishStack;

}
