package com.wdiscute.starcatcher.blocks.calendar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CalendarBlockRenderer implements BlockEntityRenderer<CalendarBlockEntity, CalendarBlockRenderState>
{
    final ItemModelResolver itemModelResolver;

    public CalendarBlockRenderer(BlockEntityRendererProvider.Context context)
    {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public CalendarBlockRenderState createRenderState()
    {
        return new CalendarBlockRenderState();
    }

    @Override
    public void extractRenderState(CalendarBlockEntity be, CalendarBlockRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        state.facing = be.getBlockState().getOptionalValue(HorizontalDirectionalBlock.FACING).orElse(Direction.NORTH);

        FishProperties fp = FishOfTheDay.getFP(be.getLevel());
        ItemStack fish = fp == null ? ItemStack.EMPTY : fp.catchInfo().fish().toStack();

        //unknown fish until found, same as the guide entries
        Player player = Minecraft.getInstance().player;
        if (fp != null && player != null && FishCaughtCounter.isHidden(FishApi.getCaughtCounter(player, fp)))
            fish = new ItemStack(SCItems.UNKNOWN_FISH.get());

        itemModelResolver.updateForTopItem(state.fish, fish, ItemDisplayContext.FIXED, be.getLevel(), null, (int) be.getBlockPos().asLong());
    }

    @Override
    public void submit(CalendarBlockRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
    {
        if (state.fish.isEmpty()) return;

        poseStack.pushPose();

        //centered on the page, below the red header (page is y 2 to 11)
        poseStack.translate(0.5, 6.5 / 16f, 0.5);

        //same as item frames, after this +z points into the wall and the item faces out
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - state.facing.toYRot()));

        //sit just in front of the calendar face (calendar is 1px thick against the wall, item is 1/32 thick at this scale)
        poseStack.translate(0, 0, 0.40);
        poseStack.scale(0.5f, 0.5f, 0.5f);

        state.fish.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

        poseStack.popPose();
    }
}
