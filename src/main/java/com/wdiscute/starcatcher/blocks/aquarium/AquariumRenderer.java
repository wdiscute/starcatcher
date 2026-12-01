package com.wdiscute.starcatcher.blocks.aquarium;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.aquarium.models.AquariumDecorationModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.AquariumGroundModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineLargeModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineMediumModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineSmallModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.PatricksHouseModel;
import com.wdiscute.starcatcher.registry.interaction.NavalMineInteraction;
import com.wdiscute.starcatcher.blocks.aquarium.models.SpongebobsHouseModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.SquidwardsHouseModel;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.interaction.AbstractInteraction;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.registry.interaction.BoatInteraction;
import com.wdiscute.starcatcher.registry.interaction.SunkenChestInteraction;
import com.wdiscute.starcatcher.registry.interaction.TackleBoxBoatInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.vehicle.Boat;
import com.wdiscute.starcatcher.registry.interaction.SCAquariumInteractions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class AquariumRenderer implements BlockEntityRenderer<AquariumBlockEntity>
{
    ItemRenderer itemRenderer;
    final AquariumGroundModel groundModel;
    final Map<AbstractInteraction, AquariumDecorationModel> decorationModels = new HashMap<>();
    final Map<Boat.Type, ListModel<Boat>> boatModels = new EnumMap<>(Boat.Type.class);
    final TackleBoxBoatModel tackleBoxModel;
    final AquariumDecorationModel[] navalMineModels = new AquariumDecorationModel[3];
    //chest with the lid open, openness is normally animated by the lid controller
    //skulls have no block model, they are only drawn by their block entity renderer
    final Map<BlockState, SkullBlockEntity> dummySkulls = new HashMap<>();
    final ChestBlockEntity dummyChest = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState())
    {
        @Override
        public float getOpenNess(float partialTicks)
        {
            return 0.35f;
        }
    };
    final AnimationState tackleBoxOpenState = new AnimationState();
    final AnimationState tackleBoxClosedState = new AnimationState();

    public AquariumRenderer(BlockEntityRendererProvider.Context context)
    {
        itemRenderer = context.getItemRenderer();
        FishRenderer.createMap(context.getModelSet());
        this.groundModel = new AquariumGroundModel(context.bakeLayer(AquariumGroundModel.LAYER_LOCATION));

        //custom model decorations
        decorationModels.put(SCAquariumInteractions.PATRICKS_HOUSE.get(), new PatricksHouseModel(context.bakeLayer(PatricksHouseModel.LAYER_LOCATION)));
        decorationModels.put(SCAquariumInteractions.SPONGEBOBS_HOUSE.get(), new SpongebobsHouseModel(context.bakeLayer(SpongebobsHouseModel.LAYER_LOCATION)));
        decorationModels.put(SCAquariumInteractions.SQUIDWARDS_HOUSE.get(), new SquidwardsHouseModel(context.bakeLayer(SquidwardsHouseModel.LAYER_LOCATION)));

        navalMineModels[0] = new NavalMineSmallModel(context.bakeLayer(NavalMineSmallModel.LAYER_LOCATION));
        navalMineModels[1] = new NavalMineMediumModel(context.bakeLayer(NavalMineMediumModel.LAYER_LOCATION));
        navalMineModels[2] = new NavalMineLargeModel(context.bakeLayer(NavalMineLargeModel.LAYER_LOCATION));

        this.tackleBoxModel = new TackleBoxBoatModel(context.bakeLayer(TackleBoxBoatModel.LAYER_LOCATION));

        //vanilla boats only
        for (Boat.Type type : new Boat.Type[]{
                Boat.Type.OAK, Boat.Type.SPRUCE, Boat.Type.BIRCH, Boat.Type.JUNGLE, Boat.Type.ACACIA,
                Boat.Type.CHERRY, Boat.Type.DARK_OAK, Boat.Type.MANGROVE, Boat.Type.BAMBOO})
        {
            ModelPart part = context.bakeLayer(ModelLayers.createBoatModelName(type));

            //no paddles in the aquarium
            part.getChild("left_paddle").visible = false;
            part.getChild("right_paddle").visible = false;

            boatModels.put(type, type == Boat.Type.BAMBOO ? new RaftModel(part) : new BoatModel(part));
        }
    }

    private AquariumDecorationModel getDecorationModel(Decoration.Placed placed)
    {
        if (placed.type() instanceof NavalMineInteraction)
            return navalMineModels[Math.min(2, (int) (placed.seed() * 3))];

        return decorationModels.get(placed.type());
    }

    private void moveFish(AquariumBlockEntity be)
    {
        //speed in blocks per second
        double fishSpeed = 1f;

        //shitty math
        long now = System.nanoTime();
        if (be.partialHelper == 0) be.partialHelper = now;
        double partial = (now - be.partialHelper) / 1000000000;
        partial = Math.clamp(partial, 0, 0.2);
        be.partialHelper = now;

        //move fish vertically right away
        double lerp = Mth.lerp(partial / 5, be.y, be.fishTarget.y);
        be.y = lerp * fishSpeed;

        //move fish towards destination bullshit
        Vec3 targetAngleVec = new Vec3(be.fishTarget.x - be.x, be.fishTarget.y - be.y, be.fishTarget.z - be.z);
        double targetAngle = Math.atan2(targetAngleVec.z, targetAngleVec.x);

        double delta2 = Math.abs(Math.atan2(
                Math.sin(be.fishRotation - targetAngle),
                Math.cos(be.fishRotation - targetAngle)));

        double closenessAngle = 1.0 - delta2 / Math.PI * 3;
        closenessAngle = Math.clamp(closenessAngle, 0, 1);

        double closenessDistance = 1 - 1.0 / Math.abs((be.fishTarget.x + be.fishTarget.z) - (be.x + be.z)) / 10;
        closenessDistance = Mth.clamp(closenessDistance, 0, 1);

        be.x += Math.cos(be.fishRotation) * fishSpeed * partial * closenessAngle * closenessDistance;
        be.z += Math.sin(be.fishRotation) * fishSpeed * partial * closenessAngle * closenessDistance;

        be.fishRotation += Math.atan2(Math.sin(targetAngle - be.fishRotation), Math.cos(targetAngle - be.fishRotation)) * partial * closenessDistance;
    }

    @Override
    public void render(AquariumBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        ItemStack fish = be.getFish();

        //render ground
        if (be.ground != null)
        {
            poseStack.pushPose();

            poseStack.translate(0.5f, -1.45f, 0.5f);

            ResourceLocation rl = be.ground;
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucentCull(rl));
            groundModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay);

            poseStack.popPose();
        }

        //render decoration
        if (be.decoration != null)
        {
            poseStack.pushPose();
            float scale = be.decoration.scale();
            Vec3 offset = be.decoration.offset();

            //translate from offset
            poseStack.translate(offset.x, offset.y, offset.z);

            //scale
            poseStack.translate(0.5f, 0f, 0.5f);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5f, 0f, -0.5f);

            //rotate to face the direction it was placed in
            poseStack.translate(0.5f, 0f, 0.5f);
            poseStack.mulPose(Axis.YP.rotationDegrees(be.decoration.getYRotation()));
            poseStack.translate(-0.5f, 0f, -0.5f);

            AquariumDecorationModel decorationModel = getDecorationModel(be.decoration);

            if (be.decoration.type() instanceof BoatInteraction boat && boatModels.containsKey(boat.getBoatType()))
            {
                //hull bottom is at y = 0, the long axis of the boat is z
                poseStack.translate(0.5f, 0f, 0.5f);

                float boatTime = be.getLevel() == null ? 0 : be.getLevel().getGameTime() + partialTick;

                //every boat gets its own tilt and bobbing phase from the seed picked when placed
                float angle = be.decoration.seed() * Mth.TWO_PI;

                if (BoatInteraction.isSunk(be.decoration))
                {
                    //sunk, upright with a slight random tilt to one side
                    poseStack.translate(0f, 0.28f + 0.06f, 0f);
                    poseStack.mulPose(Axis.ZP.rotationDegrees((be.decoration.seed() < 0.5f ? -10f : 10f) + Mth.sin(angle * 3f) * 4f));
                    poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(angle * 5f) * 4f));
                    poseStack.mulPose(Axis.YP.rotationDegrees(Mth.sin(angle * 7f) * 10f));
                    poseStack.translate(0f, -0.28f, 0f);
                }
                else
                {
                    //floating, slightly tilted and bobbing up and down
                    poseStack.translate(0f, 0.4 + Mth.sin(boatTime * 0.15f + angle) * 0.15f, 0f);
                }

                //same transforms as the vanilla boat renderer
                poseStack.translate(0f, 0.375f, 0f);
                poseStack.scale(-1f, -1f, 1f);
                poseStack.mulPose(Axis.YP.rotationDegrees(90f));

                ListModel<Boat> boatModel = boatModels.get(boat.getBoatType());
                VertexConsumer vertexConsumer = buffer.getBuffer(boatModel.renderType(boat.getTexture()));
                boatModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);

                //water mask so the water doesnt render inside the hull, vanilla skips it when the boat is underwater
                if (!BoatInteraction.isSunk(be.decoration) && boatModel instanceof WaterPatchModel waterPatchModel)
                    waterPatchModel.waterPatch().render(poseStack, buffer.getBuffer(RenderType.waterMask()), packedLight, OverlayTexture.NO_OVERLAY);

                //tackle box on top, same placement as the tackle box boat entity renderer
                if (boat instanceof TackleBoxBoatInteraction)
                {
                    poseStack.mulPose(Axis.YP.rotationDegrees(270f));
                    poseStack.translate(0f, -1.32f, 0.5f);

                    if (boat.getBoatType().isRaft())
                        poseStack.translate(0f, -0.31f, 0f);

                    //closed lid
                    tackleBoxClosedState.startIfStopped(-20);
                    tackleBoxModel.setupAnim(tackleBoxOpenState, tackleBoxClosedState, boatTime);

                    DyeColor boxColor = SCDataComponents.getOrDefault(be.decoration.item().toStack(), SCDataComponents.TACKLE_BOX_COLOR, DyeColor.CYAN);
                    ResourceLocation boxTexture = Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + boxColor + ".png");

                    tackleBoxModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(boxTexture)), packedLight, packedOverlay, 0xffffffff);
                }
            }
            else if (be.decoration.type() instanceof SunkenChestInteraction)
            {
                //slight random tilt from the seed, around the middle of the chest
                float chestAngle = be.decoration.seed() * Mth.TWO_PI;
                poseStack.translate(0.5f, 0.3f, 0.5f);
                poseStack.mulPose(Axis.ZP.rotationDegrees((be.decoration.seed() < 0.5f ? -1f : 1f) * (6f + Mth.sin(chestAngle * 3f) * 4f)));
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(chestAngle * 5f) * 6f));
                poseStack.translate(-0.5f, -0.3f, -0.5f);

                //vanilla chest renderer, chests are authored facing south so turn it around
                poseStack.translate(0.5f, 0f, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
                poseStack.translate(-0.5f, 0f, -0.5f);

                Minecraft.getInstance().getBlockEntityRenderDispatcher()
                        .renderItem(dummyChest, poseStack, buffer, packedLight, packedOverlay);
            }
            else if (be.decoration.bs().getBlock() instanceof AbstractSkullBlock)
            {
                SkullBlockEntity skull = dummySkulls.computeIfAbsent(be.decoration.bs(), o -> new SkullBlockEntity(BlockPos.ZERO, o));

                Minecraft.getInstance().getBlockEntityRenderDispatcher()
                        .renderItem(skull, poseStack, buffer, packedLight, packedOverlay);
            }
            else if (decorationModel != null)
            {
                //render custom model, upside down like every entity model
                poseStack.translate(0.5f, 1.5f, 0.5f);
                poseStack.scale(-1f, -1f, 1f);

                float time = be.getLevel() == null ? 0 : be.getLevel().getGameTime() + partialTick;
                decorationModel.animate(time);

                VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(decorationModel.getTexture()));
                decorationModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);
            }
            else
            {
                //render bs
                Minecraft.getInstance().getBlockRenderer()
                        .renderSingleBlock(be.decoration.bs(), poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, null);
            }

            poseStack.popPose();
        }

        //render fish
        {
            if (!fish.isEmpty()) moveFish(be);

            poseStack.pushPose();

            //offset from be
            poseStack.translate(be.x, be.y, be.z);

            //block centering
            Vec3 offsetCenter = new Vec3(0.5f, -0.35f, 0.5f);
            poseStack.translate(offsetCenter.x, offsetCenter.y, offsetCenter.z);

            //scale
            poseStack.translate(0, 1, 0);
            poseStack.mulPose(Axis.YN.rotationDegrees(180));
            poseStack.mulPose(Axis.XN.rotationDegrees(180));
            float scale = SCDataComponents.getOrDefault(fish, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.AVERAGE).getScale();
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, -1, 0);

            poseStack.rotateAround(Axis.YN.rotation((float) ((float) be.fishRotation + Math.PI / 2)), 0, 0, 0);

            //render fish model
            if (!be.getFish().isEmpty())
                FishRenderer.renderFishFromItem(fish, buffer, poseStack, packedLight, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(AquariumBlockEntity aquariumBlockEntity)
    {
        BlockPos pos = aquariumBlockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0F, pos.getY() + 1.5F, pos.getZ() + 1.0F);
    }
}
