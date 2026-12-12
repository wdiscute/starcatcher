package com.wdiscute.starcatcher.blocks.tacklebox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class TackleBoxRenderer implements BlockEntityRenderer<TackleBoxBlockEntity, TackleBoxRenderState>
{
    private final TackleBoxBoatModel model;

    public TackleBoxRenderer(BlockEntityRendererProvider.Context context)
    {
        model = new TackleBoxBoatModel(context.bakeLayer(TackleBoxBoatModel.LAYER_LOCATION));
    }

    @Override
    public TackleBoxRenderState createRenderState()
    {
        return new TackleBoxRenderState();
    }

    @Override
    public void extractRenderState(TackleBoxBlockEntity be, TackleBoxRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);

        state.openState = be.openAnimationState;
        state.closeState = be.closeAnimationState;
        state.animationTime = be.getLevel() == null ? 0 : be.getLevel().getGameTime() + partialTicks;
        state.yRot = be.getBlockState().getValue(TackleBoxBlock.FACING).toYRot();
        state.texture = getTexture(be);
    }

    @Override
    public void submit(TackleBoxRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
    {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.rotate(Axis.YP.rotationDegrees(180 - state.yRot));
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        submitNodeCollector.submitModel(model, state, poseStack, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.breakProgress != null)
            submitNodeCollector.order(1).submitCrumblingOverlay(model, state, poseStack, model.renderType(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);

        poseStack.popPose();
    }

    private static Identifier getTexture(TackleBoxBlockEntity be)
    {
        //base tackle box has no color, it uses the cyan texture like the boat does
        DyeColor color = TackleBoxBlock.getColorFromBlock(be.getBlockState().getBlock());
        return Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + (color == null ? DyeColor.CYAN : color) + ".png");
    }
}
