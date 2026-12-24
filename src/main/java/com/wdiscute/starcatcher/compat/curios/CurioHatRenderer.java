package com.wdiscute.starcatcher.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

public class CurioHatRenderer implements ICurioRenderer
{
    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slotContext,
            PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
            int packedLight, S renderState, RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context context, float yRotation, float xRotation)
    {
        ICurioRenderer.super.render(stack, slotContext, poseStack, submitNodeCollector, packedLight, renderState, renderLayerParent, context, yRotation, xRotation);

        poseStack.pushPose();

        //move and rotate with the head
        if (renderLayerParent.getModel() instanceof HeadedModel headed)
            headed.translateToHead(poseStack);

        poseStack.mulPose(Axis.XP.rotationDegrees(180f));
        poseStack.mulPose(Axis.YP.rotationDegrees(180f));

        poseStack.translate(0.0, 0.25, 0.0);
        poseStack.scale(0.62f, 0.62f, 0.62f);

        ItemStackRenderState hat = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(hat, stack, ItemDisplayContext.HEAD, slotContext.entity().level(), slotContext.entity(), 0);
        hat.submit(poseStack, submitNodeCollector, packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor);

        poseStack.popPose();
    }
}

