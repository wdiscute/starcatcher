package com.wdiscute.starcatcher.blocks.fishcrate;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public class FishCrateRenderer implements BlockEntityRenderer<FishCrateBlockEntity, FishCrateRenderState>
{
    ItemModelResolver itemModelResolver;

    //models with the body near the ground
    Set<Item> low = new HashSet<>();

    public FishCrateRenderer(BlockEntityRendererProvider.Context context)
    {
        FishRenderer.createMap(context.entityModelSet());
        itemModelResolver = context.itemModelResolver();

        SCItems.NON_FISH_FISH_REGISTRY.getEntries().forEach(o -> low.add(o.get()));
        low.add(SCItems.PINK_KOI.get());
    }

    @Override
    public FishCrateRenderState createRenderState()
    {
        return new FishCrateRenderState();
    }

    @Override
    public void extractRenderState(FishCrateBlockEntity be, FishCrateRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        state.fillHeight = be.fillHeight;
        state.displayed = be.displayed;

        state.items.clear();
        for (ItemStack fish : be.displayed)
        {
            ItemStackRenderState item = new ItemStackRenderState();
            if (!fish.is(SCTags.DISPLAYABLE_FISHES))
                itemModelResolver.updateForTopItem(item, fish, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
            state.items.add(item);
        }
    }

    @Override
    public void submit(FishCrateRenderState state, PoseStack poseStack, SubmitNodeCollector node, CameraRenderState camera)
    {
        if (state.fillHeight == 0) return;

        //top of the fish layer, the crate floor is 2 pixels thick
        float height = (2 + state.fillHeight) / 16f;

        poseStack.pushPose();
        poseStack.translate(0.5f, 0, 0.5f);

        renderLayer(height, poseStack, node, state.lightCoords);

        //same angles every frame, different for each crate
        RandomSource random = RandomSource.create(Mth.getSeed(state.blockPos));
        float startAngle = random.nextFloat() * 360;

        for (int i = 0; i < state.displayed.size(); i++)
        {
            ItemStack fish = state.displayed.get(i);

            //spiral from the walls to the middle, half buried in the layer
            float angle = startAngle + i * 137.5f;
            float distance = Mth.sqrt((11.5f - i) / 12) * 0.3f;
            float y = height - 0.03f + random.nextFloat() * 0.0625f;

            //head facing outwards
            float yaw = -135 + random.nextFloat() * 90;
            float pitch = 15 + random.nextFloat() * 25;
            //a third have the head down
            if (random.nextInt(3) == 0)
                pitch = -pitch;
            float roll = random.nextFloat() * 120 - 60;

            poseStack.pushPose();

            poseStack.translate(0, y, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.translate(distance, 0, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));

            if (fish.is(SCTags.DISPLAYABLE_FISHES))
                renderFish(fish, pitch, roll, poseStack, node, state.lightCoords);
            else
            {
                //standing item
                poseStack.mulPose(Axis.ZP.rotationDegrees(roll / 2));
                poseStack.scale(0.4f, 0.4f, 0.4f);
                state.items.get(i).submit(poseStack, node, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            }

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void renderLayer(float height, PoseStack poseStack, SubmitNodeCollector node, int packedLight)
    {
        RenderType renderType = RenderTypes.entityCutoutCull(Starcatcher.rl("textures/block/fish_crate/fish_crate_fish.png"));
        float min = 0.125f;
        float max = 0.875f;

        //top
        node.submitCustomGeometry(poseStack, renderType, (pose, consumer) ->
        {
            vertex(consumer, pose, -0.375f, height, -0.375f, min, min, 1, 0, packedLight);
            vertex(consumer, pose, -0.375f, height, 0.375f, min, max, 1, 0, packedLight);
            vertex(consumer, pose, 0.375f, height, 0.375f, max, max, 1, 0, packedLight);
            vertex(consumer, pose, 0.375f, height, -0.375f, max, min, 1, 0, packedLight);
        });

        //sides, seen between the slats
        for (int i = 0; i < 4; i++)
        {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(i * 90));
            node.submitCustomGeometry(poseStack, renderType, (pose, consumer) ->
            {
                vertex(consumer, pose, 0.375f, height, -0.375f, min, min, 0, -1, packedLight);
                vertex(consumer, pose, 0.375f, min, -0.375f, min, height, 0, -1, packedLight);
                vertex(consumer, pose, -0.375f, min, -0.375f, max, height, 0, -1, packedLight);
                vertex(consumer, pose, -0.375f, height, -0.375f, max, min, 0, -1, packedLight);
            });
            poseStack.popPose();
        }
    }

    private void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float normalY, float normalZ, int packedLight)
    {
        consumer.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0, normalY, normalZ);
    }

    //fish can stick out of the top
    @Override
    public AABB getRenderBoundingBox(FishCrateBlockEntity be)
    {
        return new AABB(be.getBlockPos()).inflate(0.25).expandTowards(0, 0.5, 0);
    }

    private void renderFish(ItemStack fish, float pitch, float roll, PoseStack poseStack, SubmitNodeCollector node, int packedLight)
    {
        //head up or down
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));

        //shrunk to fit the crate
        float scale = SCDataComponents.getOrDefault(
                fish, SCDataComponents.CAUGHT_FISH_INFO,
                CaughtFishInfo.AVERAGE
        ).getScale();
        scale = 0.3f + Math.min(scale, 1.5f) * 0.1f;

        //long fish
        if (fish.is(SCTags.EELS) || fish.is(SCItems.AURORA))
            scale = 0.25f;

        //longest fish
        if (fish.is(SCItems.LIVID_BAMBOO))
            scale = 0.2f;

        //scaling + pivot adjusting
        poseStack.scale(scale, -scale, scale);
        poseStack.translate(0, low.contains(fish.getItem()) || fish.is(SCTags.EELS) ? -1.375f : -1, 0);

        FishEntityRenderState ir = new FishEntityRenderState();
        ir.lightCoords = packedLight;
        FishRenderer.renderFishFromItem(ir, fish, node, poseStack);
    }
}
