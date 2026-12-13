package com.wdiscute.starcatcher.blocks.aquarium.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.utils.Utils;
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

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
    {
        renderToBuffer(poseStack, buffer, packedLight, packedOverlay, Utils.toColorF(red, green, blue, alpha));
    }
}
