package com.wdiscute.starcatcher.morajai;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class MoraJaiRenderer implements BlockEntityRenderer<MoraJaiBlockEntity, MoraJaiRenderState>
{
    public static final StandaloneModelKey<BlockStateModelPart> LID = new StandaloneModelKey<>(() -> "starcatcher:mora_jai_box_lid");

    public MoraJaiRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public MoraJaiRenderState createRenderState()
    {
        return new MoraJaiRenderState();
    }

    @Override
    public void extractRenderState(MoraJaiBlockEntity be, MoraJaiRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        state.moraJai = be.moraJai;
        if (be.moraJai == null) return;

        state.yRot = be.getBlockState().getValue(MoraJaiBlock.FACING).toYRot();
        state.lastClick = be.lastClick;

        //opens backwards after the last click
        state.open = Mth.clamp((System.currentTimeMillis() - be.openedMS - 200) / 400f, 0, 1);
        if (!be.isOpen())
            state.open = 0;

        //clicked tile sinks and comes back up
        long elapsed = System.currentTimeMillis() - be.clickedMS;
        state.press = Mth.sin(Mth.clamp(elapsed / 200f, 0, 1) * Mth.PI);

        //everything goes down on a reset, stays there for a second and comes back up
        long sinceReset = System.currentTimeMillis() - be.resetMS;
        state.lowered = Mth.clamp(Math.min(sinceReset / 200f, (1400 - sinceReset) / 200f), 0, 1);

        //old colors until halfway
        if (sinceReset < 700 && be.beforeReset != null)
            state.moraJai = be.beforeReset;

        //raised when correct, sunk when not
        for (int i = 0; i < 4; i++)
        {
            state.rises[i] = Mth.clamp((System.currentTimeMillis() - be.cornersMS[i]) / 200f, 0, 1);
            if (!state.moraJai.isCornerCorrect(i))
                state.rises[i] = 1 - state.rises[i];
        }

        //tile or corner being looked at
        state.hoveredTile = -1;
        state.hoveredCorner = -1;
        if (Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(be.getBlockPos())
            && Minecraft.getInstance().levelRenderer.shouldShowEntityOutlines())
        {
            state.hoveredTile = MoraJaiBlock.getTile(be.getBlockState(), be.getBlockPos(), hit.getLocation());
            state.hoveredCorner = MoraJaiBlock.getCorner(be.getBlockState(), be.getBlockPos(), hit.getLocation());
        }

        //colorblind icons
        if (SCConfig.MORA_JAI_ICONS.get())
        {
            int hoveredIcon = -1;
            if (Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(be.getBlockPos()))
                hoveredIcon = MoraJaiBlock.getTile(be.getBlockState(), be.getBlockPos(), hit.getLocation());

            //150ms fade
            float fadeStep = (System.currentTimeMillis() - be.iconFadeMS) / 150f;
            be.iconFadeMS = System.currentTimeMillis();

            for (int i = 0; i < 9; i++)
            {
                if (hoveredIcon == i)
                    be.iconFade[i] = Math.min(be.iconFade[i] + fadeStep, 1);
                else
                    be.iconFade[i] = Math.max(be.iconFade[i] - fadeStep, 0);

                state.iconFade[i] = be.iconFade[i];
            }
        }
    }

    @Override
    public void submit(MoraJaiRenderState state, PoseStack poseStack, SubmitNodeCollector node, CameraRenderState camera)
    {
        if (state.moraJai == null) return;

        poseStack.pushPose();

        //in pixels, x to the right and z to the front
        poseStack.translate(0.5f, 0, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yRot));
        poseStack.scale(1 / 16f, 1 / 16f, 1 / 16f);

        poseStack.translate(0, 7, -7.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-100 * Mth.sin(state.open * Mth.HALF_PI)));
        poseStack.translate(0, -7, 7.5f);

        //lid, the front of the model faces the other way
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.scale(16, 16, 16);
        poseStack.translate(-0.5f, 0, -0.5f);
        node.submitBlockModel(poseStack, Sheets.cutoutBlockSheet(), List.of(Minecraft.getInstance().getModelManager().getStandaloneModel(LID)),
                new int[0], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        RenderType box = RenderTypes.entityCutoutCull(Starcatcher.rl("textures/block/mora_jai_box.png"));
        //white glowing outline
        RenderType outline = RenderTypes.outline(Starcatcher.rl("textures/block/mora_jai_box.png"));

        //tiles
        for (int i = 0; i < 9; i++)
        {
            float y = 9.25f - state.lowered;
            if (state.lastClick == i)
                y = 9.25f - Math.max(state.press, state.lowered);

            poseStack.pushPose();
            poseStack.translate(i % 3 * 4 - 4, y, i / 3 * 4 - 4);
            submitBox(node, box, poseStack, 1.5f, 0.5f, state.moraJai.getTint(1 + i), state.lightCoords);
            if (state.hoveredTile == i)
                submitBox(node, outline, poseStack, 1.5f, 0.5f, -1, state.lightCoords);

            //colorblind icons
            MoraJai.Color color = state.moraJai.tiles().get(i);
            if (SCConfig.MORA_JAI_ICONS.get() && color != MoraJai.Color.GRAY)
            {
                float fade = Mth.lerp(state.iconFade[i], 0.1f, 0.5f);
                poseStack.translate(0, 0.55f, 0);
                poseStack.scale(0.75f, 1, 0.75f);
                node.submitCustomGeometry(poseStack, box, (pose, consumer) ->
                {
                    PoseStack iconPose = new PoseStack();
                    iconPose.last().set(pose);
                    renderIcon(consumer, iconPose, color, fade, state.lightCoords);
                });
            }
            poseStack.popPose();
        }

        //gems
        for (int i = 0; i < 4; i++)
        {
            float y = Mth.lerp(state.lowered, 8 + state.rises[i] * 1.25f, 7.25f);

            poseStack.pushPose();
            poseStack.translate(i % 2 * 13 - 6.5f, y, i / 2 * 13 - 6.5f);
            poseStack.mulPose(Axis.YP.rotationDegrees(45));
            submitBox(node, box, poseStack, 0.625f, 1.75f, state.moraJai.getTint(10 + i), state.lightCoords);
            poseStack.popPose();

            if (state.hoveredCorner == i)
            {
                poseStack.pushPose();
                poseStack.translate(i % 2 * 13 - 6.5f, 9, i / 2 * 13 - 6.5f);

                //gem above the lid
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                submitBox(node, outline, poseStack, 0.625f, y - 7.25f, -1, state.lightCoords);
                poseStack.popPose();

                //3x2 along x
                poseStack.pushPose();
                poseStack.scale(1.5f, 1, 1);
                submitBox(node, outline, poseStack, 1, 1, -1, state.lightCoords);
                poseStack.popPose();

                //3x2 along z
                poseStack.pushPose();
                poseStack.scale(1, 1, 1.5f);
                submitBox(node, outline, poseStack, 1, 1, -1, state.lightCoords);
                poseStack.popPose();

                poseStack.popPose();
            }
        }

        poseStack.popPose();
    }

    private void renderIcon(VertexConsumer consumer, PoseStack poseStack, MoraJai.Color color, float fade, int packedLight)
    {
        int target = 0xff000000;
        if (color == MoraJai.Color.BLACK || color == MoraJai.Color.RED)
            target = 0xffffffff;
        int tint = ARGB.srgbLerp(fade, color.color, target);

        //plus
        if (color == MoraJai.Color.WHITE)
        {
            quad(consumer, poseStack, -1.1f, -0.3f, -1.1f, 0.3f, 1.1f, 0.3f, 1.1f, -0.3f, tint, packedLight);
            quad(consumer, poseStack, -0.3f, -1.1f, -0.3f, -0.3f, 0.3f, -0.3f, 0.3f, -1.1f, tint, packedLight);
            quad(consumer, poseStack, -0.3f, 0.3f, -0.3f, 1.1f, 0.3f, 1.1f, 0.3f, 0.3f, tint, packedLight);
        }

        //two bars
        if (color == MoraJai.Color.RED)
        {
            quad(consumer, poseStack, -1, -0.85f, -1, -0.25f, 1, -0.25f, 1, -0.85f, tint, packedLight);
            quad(consumer, poseStack, -1, 0.25f, -1, 0.85f, 1, 0.85f, 1, 0.25f, tint, packedLight);
        }

        //three squares in a row
        if (color == MoraJai.Color.BLACK)
        {
            quad(consumer, poseStack, -1.2f, -0.3f, -1.2f, 0.3f, -0.6f, 0.3f, -0.6f, -0.3f, tint, packedLight);
            quad(consumer, poseStack, -0.3f, -0.3f, -0.3f, 0.3f, 0.3f, 0.3f, 0.3f, -0.3f, tint, packedLight);
            quad(consumer, poseStack, 0.6f, -0.3f, 0.6f, 0.3f, 1.2f, 0.3f, 1.2f, -0.3f, tint, packedLight);
        }

        //two dots
        if (color == MoraJai.Color.GREEN)
        {
            renderDot(consumer, poseStack, -0.65f, tint, packedLight);
            renderDot(consumer, poseStack, 0.65f, tint, packedLight);
        }

        //square
        if (color == MoraJai.Color.ORANGE)
            quad(consumer, poseStack, -0.9f, -0.9f, -0.9f, 0.9f, 0.9f, 0.9f, 0.9f, -0.9f, tint, packedLight);

        //triangle pointing down
        if (color == MoraJai.Color.PURPLE)
            quad(consumer, poseStack, -1.15f, -1, 0, 1, 0, 1, 1.15f, -1, tint, packedLight);

        //triangle pointing up
        if (color == MoraJai.Color.YELLOW)
            quad(consumer, poseStack, 0, -1, -1.15f, 1, 1.15f, 1, 0, -1, tint, packedLight);

        //diamond
        if (color == MoraJai.Color.BLUE)
            quad(consumer, poseStack, 0, -1.2f, -1.2f, 0, 0, 1.2f, 1.2f, 0, tint, packedLight);

        //pentagon
        if (color == MoraJai.Color.PINK)
        {
            quad(consumer, poseStack, 0, -1.1f, -1.15f, -0.25f, -0.7f, 1.1f, 0.7f, 1.1f, tint, packedLight);
            quad(consumer, poseStack, 0, -1.1f, 0.7f, 1.1f, 1.15f, -0.25f, 1.15f, -0.25f, tint, packedLight);
        }
    }

    //octagon
    private void renderDot(VertexConsumer consumer, PoseStack poseStack, float x, int color, int packedLight)
    {
        quad(consumer, poseStack, x - 0.2f, -0.5f, x - 0.5f, -0.2f, x + 0.5f, -0.2f, x + 0.2f, -0.5f, color, packedLight);
        quad(consumer, poseStack, x - 0.5f, -0.2f, x - 0.5f, 0.2f, x + 0.5f, 0.2f, x + 0.5f, -0.2f, color, packedLight);
        quad(consumer, poseStack, x - 0.5f, 0.2f, x - 0.2f, 0.5f, x + 0.2f, 0.5f, x + 0.5f, 0.2f, color, packedLight);
    }

    //flat, corners go counterclockwise from the top left
    private void quad(VertexConsumer consumer, PoseStack poseStack, float x1, float z1, float x2, float z2, float x3, float z3, float x4, float z4, int color, int packedLight)
    {
        iconVertex(consumer, poseStack, x1, z1, color, packedLight);
        iconVertex(consumer, poseStack, x2, z2, color, packedLight);
        iconVertex(consumer, poseStack, x3, z3, color, packedLight);
        iconVertex(consumer, poseStack, x4, z4, color, packedLight);
    }

    //match the tile texture
    private void iconVertex(VertexConsumer consumer, PoseStack poseStack, float x, float z, int color, int packedLight)
    {
        float u = (33.5f + x * 0.75f) / 64f;
        float v = (1.5f + z * 0.75f) / 64f;
        vertex(consumer, poseStack, x, 0, z, u, v, 1, 0, color, packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void submitBox(SubmitNodeCollector node, RenderType renderType, PoseStack poseStack, float size, float height, int color, int packedLight)
    {
        node.submitCustomGeometry(poseStack, renderType, (pose, consumer) ->
        {
            PoseStack boxPose = new PoseStack();
            boxPose.last().set(pose);
            renderBox(consumer, boxPose, size, height, 32, 4, 3, color, packedLight, OverlayTexture.NO_OVERLAY);
        });
    }

    //the open lid sticks out of the back and top
    @Override
    public AABB getRenderBoundingBox(MoraJaiBlockEntity be)
    {
        return new AABB(be.getBlockPos()).inflate(0.5).expandTowards(0, 0.5, 0);
    }

    //top texture is at the top of the image and the sides at sideV
    private void renderBox(VertexConsumer consumer, PoseStack poseStack, float size, float height, int u, int sideV, int textureSize, int color, int packedLight, int packedOverlay)
    {
        float minU = u / 64f;
        float maxU = (u + textureSize) / 64f;
        float maxV = textureSize / 64f;
        float minSideV = sideV / 64f;
        float maxSideV = (sideV + 1) / 64f;

        //top
        vertex(consumer, poseStack, -size, height, -size, minU, 0, 1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, -size, height, size, minU, maxV, 1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, size, height, size, maxU, maxV, 1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, size, height, -size, maxU, 0, 1, 0, color, packedLight, packedOverlay);

        //bottom
        vertex(consumer, poseStack, size, 0, -size, maxU, 0, -1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, size, 0, size, maxU, maxV, -1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, -size, 0, size, minU, maxV, -1, 0, color, packedLight, packedOverlay);
        vertex(consumer, poseStack, -size, 0, -size, minU, 0, -1, 0, color, packedLight, packedOverlay);

        //sides
        for (int i = 0; i < 4; i++)
        {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(i * 90));
            vertex(consumer, poseStack, size, height, -size, minU, minSideV, 0, -1, color, packedLight, packedOverlay);
            vertex(consumer, poseStack, size, 0, -size, minU, maxSideV, 0, -1, color, packedLight, packedOverlay);
            vertex(consumer, poseStack, -size, 0, -size, maxU, maxSideV, 0, -1, color, packedLight, packedOverlay);
            vertex(consumer, poseStack, -size, height, -size, maxU, minSideV, 0, -1, color, packedLight, packedOverlay);
            poseStack.popPose();
        }
    }

    private void vertex(VertexConsumer consumer, PoseStack poseStack, float x, float y, float z, float u, float v, float normalY, float normalZ, int color, int packedLight, int packedOverlay)
    {
        consumer.addVertex(poseStack.last(), x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(packedOverlay)
                .setLight(packedLight)
                .setNormal(poseStack.last(), 0, normalY, normalZ);
    }
}
