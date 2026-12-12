package com.wdiscute.starcatcher.blocks.display;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class DisplayBlockRenderer implements BlockEntityRenderer<DisplayBlockEntity, DisplayBlockRenderState>
{
    private final DisplayBookModel bookModel;
    public static final Identifier BOOK_TEXTURE = Starcatcher.rl("textures/entity/book.png");
    private final SpriteGetter sprites;

    public DisplayBlockRenderer(BlockEntityRendererProvider.Context context)
    {
        FishRenderer.createMap(context.entityModelSet());
        this.bookModel = new DisplayBookModel(context.bakeLayer(DisplayBookModel.LAYER_LOCATION));
        this.sprites = context.sprites();
    }

    @Override
    public void extractRenderState(DisplayBlockEntity be, DisplayBlockRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        state.hasBlockAbove = !be.getLevel().getBlockState(be.getBlockPos().above()).isEmpty();
        state.stack = be.getImmutableItem() == null ? ItemStack.EMPTY : be.getImmutableItem();
        state.time = be.time;
        state.partialTick = partialTicks;
        state.flip = be.flip;
        state.oFlip = be.oFlip;
        state.flipT = be.flipT;
        state.flipA = be.flipA;
        state.open = be.open;
        state.oOpen = be.oOpen;
        state.rot = be.rot;
        state.oRot = be.oRot;
        state.tRot = be.tRot;
        state.fishRotating = be.fishRotating;
    }

    @Override
    public void submit(DisplayBlockRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
    {
        if (state.stack.is(SCItems.GUIDE))
        {
            poseStack.pushPose();

            float ticks = (float) state.time + state.partialTick;
            float openPartial = Math.clamp(state.open + (state.partialTick * (0.1f * Math.signum(state.open - state.oOpen))), 0, 1);

            //move up slightly when open
            poseStack.translate(0.5F, 0.95F + 0.2f * (Math.clamp(openPartial * 4, 0, 1)), 0.5F);

            //float up and down
            poseStack.translate(0.0F, (0.1F + Mth.sin(ticks / 10 * 0.6F) * 0.03F) * openPartial, 0.0F);

            double rotation = state.rot + (state.rot - state.oRot) * state.partialTick;
            if (Math.abs(state.rot - state.oRot) > 3)
                rotation = state.rot;

            double x = Math.cos(rotation);
            double y = Math.sin(rotation);


            //move towards the player when open
            poseStack.translate(((x / 3) * openPartial) + ((-x / 5) * (1 - openPartial)), 0f, ((y / 3) * openPartial) + ((-y / 5) * (1 - openPartial)));


            float rotDiff = state.rot - state.oRot;

            while (rotDiff >= (float) Math.PI) rotDiff -= (float) (Math.PI * 2);
            while (rotDiff < (float) -Math.PI) rotDiff += (float) (Math.PI * 2);

            float f2 = state.oRot + rotDiff * state.partialTick;
            poseStack.rotate(Axis.YP.rotation(-f2));

            //rotate to lay down when closed
            poseStack.rotate(Axis.ZP.rotationDegrees(30.0F * (Math.clamp(openPartial * 2, 0, 1))));
            poseStack.rotate(Axis.XP.rotationDegrees(90.0F * (1 - Math.clamp(openPartial * 2, 0, 1))));

            float f3 = Mth.lerp(state.partialTick, state.oFlip, state.flip);
            float f4 = Mth.frac(f3 + 0.25F) * 1.6F - 0.3F;
            float f5 = Mth.frac(f3 + 0.75F) * 1.6F - 0.3F;
            float f6 = Mth.lerp(state.partialTick, state.oOpen, openPartial);

            DisplayBookModel.State bookState = DisplayBookModel.State.forAnimation(ticks, Math.clamp(f4, 0.0F, 1.0F), Math.clamp(f5, 0.0F, 1.0F), f6);
            RenderType bookRenderType = RenderTypes.entityCutout(BOOK_TEXTURE);
            submitNodeCollector.submitModel(
                    this.bookModel, bookState, poseStack, bookRenderType, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, 0
            );

            //the crumbling overlay is its own submit since 26.3
            if (state.breakProgress != null)
                submitNodeCollector.order(1).submitCrumblingOverlay(
                        this.bookModel, bookState, poseStack, bookRenderType, state.lightCoords,
                        OverlayTexture.NO_OVERLAY, -1, state.breakProgress
                );

            poseStack.popPose();
        }


        if (state.stack.is(SCTags.DISPLAYABLE_FISHES))
        {
            ItemStack fish = state.stack;

            poseStack.pushPose();

            //block centering
            Vec3 offsetCenter = new Vec3(0.5f, state.hasBlockAbove ? 0.2f : 0.5f, 0.5f);
            poseStack.translate(offsetCenter.x, offsetCenter.y, offsetCenter.z);

            float scale = SCDataComponents.getOrDefault(
                    fish, SCDataComponents.CAUGHT_FISH_INFO,
                    new CaughtFishInfo(100, 100, 50, Rarity.COMMON)
            ).getScale();

            //scaling + pivot adjusting
            poseStack.translate(0, 1, 0);
            poseStack.scale(scale, -scale, scale);
            poseStack.translate(0, -1, 0);

            poseStack.translate(0, (-scale / 10) * (SCConfig.FISH_MAX_SCALE.getAsDouble() / 15), 0);

            if (state.fishRotating)
                poseStack.rotateAround(Axis.YN.rotation((float) ((float) Util.getMillis() / 10000 + Math.PI / 2)), 0, 0, 0);

            FishEntityRenderState ir = new FishEntityRenderState();
            ir.lightCoords = state.lightCoords;
            FishRenderer.renderFishFromItem(ir, fish, submitNodeCollector, poseStack);

            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(DisplayBlockEntity blockEntity)
    {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0F, pos.getY() + 1.5F, pos.getZ() + 1.0F);
    }

    @Override
    public DisplayBlockRenderState createRenderState()
    {
        return new DisplayBlockRenderState();
    }
}
