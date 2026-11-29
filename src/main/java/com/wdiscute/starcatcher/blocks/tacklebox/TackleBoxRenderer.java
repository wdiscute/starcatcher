package com.wdiscute.starcatcher.blocks.tacklebox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

public class TackleBoxRenderer implements BlockEntityRenderer<TackleBoxBlockEntity>
{
    private final TackleBoxBoatModel model;

    public TackleBoxRenderer(BlockEntityRendererProvider.Context context)
    {
        model = new TackleBoxBoatModel(context.bakeLayer(TackleBoxBoatModel.LAYER_LOCATION));
    }

    @Override
    public void render(TackleBoxBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        if (be.getLevel() == null) return;

        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - be.getBlockState().getValue(TackleBoxBlock.FACING).toYRot()));
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        model.setupAnim(be.openAnimationState, be.closeAnimationState, be.getLevel().getGameTime() + partialTick);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(getTexture(be))), packedLight, packedOverlay, 0xffffffff);

        poseStack.popPose();
    }

    private static ResourceLocation getTexture(TackleBoxBlockEntity be)
    {
        //base tackle box has no color, it uses the cyan texture like the boat does
        DyeColor color = TackleBoxBlock.getColorFromBlock(be.getBlockState().getBlock());
        return Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + (color == null ? DyeColor.CYAN : color) + ".png");
    }
}
