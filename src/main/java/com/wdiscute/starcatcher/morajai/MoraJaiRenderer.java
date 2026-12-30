package com.wdiscute.starcatcher.morajai;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class MoraJaiRenderer implements BlockEntityRenderer<MoraJaiBlockEntity>
{
    public static final ModelResourceLocation LID = ModelResourceLocation.standalone(Starcatcher.rl("block/mora_jai_box_lid"));

    public MoraJaiRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(MoraJaiBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        if (be.moraJai == null) return;

        poseStack.pushPose();

        //in pixels, x to the right and z to the front
        poseStack.translate(0.5f, 0, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(MoraJaiBlock.FACING).toYRot()));
        poseStack.scale(1 / 16f, 1 / 16f, 1 / 16f);

        //opens backwards after the last click
        float open = Mth.clamp((System.currentTimeMillis() - be.openedMS - 200) / 400f, 0, 1);
        if (!be.isOpen())
            open = 0;
        poseStack.translate(0, 7, -7.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-100 * Mth.sin(open * Mth.HALF_PI)));
        poseStack.translate(0, -7, 7.5f);

        //lid, the front of the model faces the other way
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.scale(16, 16, 16);
        poseStack.translate(-0.5f, 0, -0.5f);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), be.getBlockState(),
                Minecraft.getInstance().getModelManager().getModel(LID), 1, 1, 1, packedLight, packedOverlay);
        poseStack.popPose();

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(Starcatcher.rl("textures/block/mora_jai_box.png")));

        //clicked tile sinks and comes back up
        long elapsed = System.currentTimeMillis() - be.clickedMS;
        float press = Mth.sin(Mth.clamp(elapsed / 200f, 0, 1) * Mth.PI);

        //everything goes down on a reset, stays there for a second and comes back up
        long sinceReset = System.currentTimeMillis() - be.resetMS;
        float lowered = Mth.clamp(Math.min(sinceReset / 200f, (1400 - sinceReset) / 200f), 0, 1);

        //old colors until halfway
        MoraJai moraJai = be.moraJai;
        if (sinceReset < 700 && be.beforeReset != null)
            moraJai = be.beforeReset;

        //tile or corner being looked at
        int hoveredTile = -1;
        int hoveredCorner = -1;
        if (Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(be.getBlockPos())
            && Minecraft.getInstance().levelRenderer.shouldShowEntityOutlines())
        {
            hoveredTile = MoraJaiBlock.getTile(be.getBlockState(), be.getBlockPos(), hit.getLocation());
            hoveredCorner = MoraJaiBlock.getCorner(be.getBlockState(), be.getBlockPos(), hit.getLocation());
        }

        //tiles
        for (int i = 0; i < 9; i++)
        {
            float y = 9.25f - lowered;
            if (be.lastClick == i)
                y = 9.25f - Math.max(press, lowered);

            poseStack.pushPose();
            poseStack.translate(i % 3 * 4 - 4, y, i / 3 * 4 - 4);
            renderBox(consumer, poseStack, 1.5f, 0.5f, 32, 4, 3, moraJai.getTint(1 + i), packedLight, packedOverlay);
            if (hoveredTile == i)
                renderBox(getOutline(), poseStack, 1.5f, 0.5f, 32, 4, 3, -1, packedLight, packedOverlay);
            poseStack.popPose();
        }

        //gems
        for (int i = 0; i < 4; i++)
        {
            //raised when correct, sunk when not
            float rise = Mth.clamp((System.currentTimeMillis() - be.cornersMS[i]) / 200f, 0, 1);
            if (!moraJai.isCornerCorrect(i))
                rise = 1 - rise;
            float y = Mth.lerp(lowered, 8 + rise * 1.25f, 7.25f);

            poseStack.pushPose();
            poseStack.translate(i % 2 * 13 - 6.5f, y, i / 2 * 13 - 6.5f);
            poseStack.mulPose(Axis.YP.rotationDegrees(45));
            renderBox(consumer, poseStack, 0.625f, 1.75f, 32, 4, 3, moraJai.getTint(10 + i), packedLight, packedOverlay);
            poseStack.popPose();

            if (hoveredCorner == i)
            {
                VertexConsumer outline = getOutline();
                poseStack.pushPose();
                poseStack.translate(i % 2 * 13 - 6.5f, 9, i / 2 * 13 - 6.5f);

                //gem above the lid
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(45));
                renderBox(outline, poseStack, 0.625f, y - 7.25f, 32, 4, 3, -1, packedLight, packedOverlay);
                poseStack.popPose();

                //3x2 along x
                poseStack.pushPose();
                poseStack.scale(1.5f, 1, 1);
                renderBox(outline, poseStack, 1, 1, 32, 4, 3, -1, packedLight, packedOverlay);
                poseStack.popPose();

                //3x2 along z
                poseStack.pushPose();
                poseStack.scale(1, 1, 1.5f);
                renderBox(outline, poseStack, 1, 1, 32, 4, 3, -1, packedLight, packedOverlay);
                poseStack.popPose();

                poseStack.popPose();
            }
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

                MoraJai.Color color = moraJai.tiles().get(i);
                if (color == MoraJai.Color.GRAY) continue;

                //top of the tile
                float y = 9.8f - lowered;
                if (be.lastClick == i)
                    y = 9.8f - Math.max(press, lowered);

                //10% to 50% when hovered
                float fade = Mth.lerp(be.iconFade[i], 0.1f, 0.5f);

                poseStack.pushPose();
                int row = i / 3;
                poseStack.translate(i % 3 * 4 - 4, y, row * 4 - 4);
                poseStack.scale(0.75f, 1, 0.75f);
                renderIcon(consumer, poseStack, color, fade, packedLight);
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
        int tint = FastColor.ARGB32.lerp(fade, color.color, target);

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

    //white glowing outline
    private VertexConsumer getOutline()
    {
        Minecraft.getInstance().levelRenderer.requestOutlineEffect();
        OutlineBufferSource outline = Minecraft.getInstance().renderBuffers().outlineBufferSource();
        outline.setColor(255, 255, 255, 255);
        return outline.getBuffer(RenderType.outline(Starcatcher.rl("textures/block/mora_jai_box.png")));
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
