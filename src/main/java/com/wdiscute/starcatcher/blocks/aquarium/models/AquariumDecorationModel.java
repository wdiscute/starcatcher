package com.wdiscute.starcatcher.blocks.aquarium.models;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

//state is the animation time, for moving parts
public abstract class AquariumDecorationModel extends Model<Float>
{
    public AquariumDecorationModel(ModelPart root)
    {
        super(root, RenderTypes::entityCutout);
    }

    public abstract Identifier getTexture();
}
