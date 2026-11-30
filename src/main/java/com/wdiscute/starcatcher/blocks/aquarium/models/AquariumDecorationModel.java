package com.wdiscute.starcatcher.blocks.aquarium.models;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public abstract class AquariumDecorationModel extends Model
{
    public AquariumDecorationModel()
    {
        super(RenderType::entityCutoutNoCull);
    }

    public abstract ResourceLocation getTexture();

    //called every frame before rendering, for moving parts
    public void animate(float time)
    {
    }
}
