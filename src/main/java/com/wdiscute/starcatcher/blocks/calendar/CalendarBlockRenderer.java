package com.wdiscute.starcatcher.blocks.calendar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class CalendarBlockRenderer implements BlockEntityRenderer<CalendarBlockEntity>
{
    final ItemRenderer itemRenderer;

    public CalendarBlockRenderer(BlockEntityRendererProvider.Context context)
    {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(CalendarBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        FishProperties fp = FishOfTheDay.getFP(be.getLevel());
        if (fp == null) return;

        ItemStack fish = fp.catchInfo().fish().toStack();
        if (fish.isEmpty()) return;

        //unknown fish until found, same as the guide entries
        Player player = Minecraft.getInstance().player;
        if (player != null && SCConfig.HIDE_ENTRIES_UNTIL_FOUND.get())
        {
            FishCaughtCounter fcc = SCDataAttachments.get(player, SCDataAttachments.FISHING_GUIDE).fishesCaught.get(fp.toLoc(player.level()));
            if (fcc == null || fcc.count() == 0)
                fish = new ItemStack(SCItems.UNKNOWN_FISH.get());
        }

        Direction facing = be.getBlockState().getOptionalValue(HorizontalDirectionalBlock.FACING).orElse(Direction.NORTH);

        poseStack.pushPose();

        //centered on the page, below the red header (page is y 2 to 11)
        poseStack.translate(0.5, 6.5 / 16f, 0.5);

        //same as item frames, after this +z points into the wall and the item faces out
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));

        //sit just in front of the calendar face (calendar is 1px thick against the wall, item is 1/32 thick at this scale)
        poseStack.translate(0, 0, 0.40);
        poseStack.scale(0.5f, 0.5f, 0.5f);

        itemRenderer.renderStatic(fish, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, be.getLevel(), (int) be.getBlockPos().asLong());

        poseStack.popPose();
    }
}
