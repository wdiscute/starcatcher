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
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;

import java.util.function.ToIntBiFunction;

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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class AquariumRenderer implements BlockEntityRenderer<AquariumBlockEntity>
{
    ItemRenderer itemRenderer;
    final AquariumGroundModel groundModel;

    private static final ToIntBiFunction<BlockAndTintGetter, BlockPos> GRASS = BiomeColors::getAverageGrassColor;
    private static final ToIntBiFunction<BlockAndTintGetter, BlockPos> FOLIAGE = BiomeColors::getAverageFoliageColor;
    private static final Map<ResourceLocation, ToIntBiFunction<BlockAndTintGetter, BlockPos>> GROUND_TINTS = Map.of(
            groundTexture("grass_block_top"), GRASS,
            groundTexture("oak_leaves"), FOLIAGE,
            groundTexture("jungle_leaves"), FOLIAGE,
            groundTexture("acacia_leaves"), FOLIAGE,
            groundTexture("dark_oak_leaves"), FOLIAGE,
            groundTexture("mangrove_leaves"), FOLIAGE,
            groundTexture("spruce_leaves"), (o, p) -> FoliageColor.getEvergreenColor(),
            groundTexture("birch_leaves"), (o, p) -> FoliageColor.getBirchColor()
    );

    private static int getGroundTint(AquariumBlockEntity be)
    {
        ToIntBiFunction<BlockAndTintGetter, BlockPos> tint = GROUND_TINTS.get(be.ground);
        if (tint == null || be.getLevel() == null) return -1;
        return 0xFF000000 | tint.applyAsInt(be.getLevel(), be.getBlockPos());
    }

    private static ResourceLocation groundTexture(String name)
    {
        return ResourceLocation.withDefaultNamespace("textures/block/" + name + ".png");
    }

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
        double fishSpeed = 0.5f;

        //shitty math
        long now = System.nanoTime();
        if (be.partialHelper == 0) be.partialHelper = now;
        double partial = (now - be.partialHelper) / 1000000000;
        be.partialHelper = now;

        //wasnt rendered for a while, already got there
        if (partial > 1)
        {
            be.x = be.fishTarget.x;
            be.y = be.fishTarget.y;
            be.z = be.fishTarget.z;
        }

        partial = Mth.clamp(partial, 0, 0.2);

        //move fish vertically, the speed eases in and out like the turning so it doesnt jerk up or down
        double maxVerticalSpeed = 0.25;
        double wantedVerticalSpeed = Mth.clamp((be.fishTarget.y - be.y) * 1.5, -maxVerticalSpeed, maxVerticalSpeed);
        double verticalAcceleration = 1.5;
        be.fishVerticalSpeed = Mth.lerp(1 - Math.exp(-verticalAcceleration * partial), be.fishVerticalSpeed, wantedVerticalSpeed);
        be.y += be.fishVerticalSpeed * partial;

        //move fish towards destination
        double dx = be.fishTarget.x - be.x;
        double dz = be.fishTarget.z - be.z;
        double distance = Math.sqrt(dx * dx + dz * dz);

        //close enough, stop so the angle to the target doesnt spin around
        if (distance < 0.02)
        {
            be.fishTurnSpeed = 0;
            be.fishTurnInput = 0;
            be.fishForwardSpeed = 0;
            return;
        }

        //slows down and stops turning smoothly when arriving, full speed from 0.3 blocks away
        double arriving = Mth.clamp(distance / 0.3, 0, 1);
        arriving = arriving * arriving * (3 - 2 * arriving);

        //shortest signed angle between where the fish faces and the target, -PI to PI
        double targetAngle = Math.atan2(dz, dx);
        double angleDiff = Mth.wrapDegrees(Math.toDegrees(targetAngle - be.fishRotation));
        angleDiff = Math.toRadians(angleDiff);

        //keep the angle continuous with the one the spring is already following, when the target is right behind the fish
        //the shortest angle flips between +PI and -PI every frame and the fish jitters left and right instead of picking a side
        angleDiff = be.fishTurnInput + Math.toRadians(Mth.wrapDegrees(Math.toDegrees(angleDiff - be.fishTurnInput)));

        //critically damped spring, speeds up from rest and slows down by itself when reaching the angle, without overshooting
        //higher stiffness turns faster, capped so big turns are a smooth arc and not a snap
        double turnStiffness = 2;
        double maxTurnSpeed = Math.PI / 2;

        //the spring follows an eased copy of the angle so the push builds up from zero instead of starting at its strongest
        //lower turnStartSmoothness makes the start of the turn softer
        double turnStartSmoothness = 1.5;
        be.fishTurnInput = Mth.lerp(1 - Math.exp(-turnStartSmoothness * partial), be.fishTurnInput, angleDiff);

        double turnAcceleration = turnStiffness * turnStiffness * be.fishTurnInput - 2 * turnStiffness * be.fishTurnSpeed;
        be.fishTurnSpeed = Mth.clamp(be.fishTurnSpeed + turnAcceleration * partial, -maxTurnSpeed, maxTurnSpeed);

        be.fishRotation += be.fishTurnSpeed * partial * arriving;

        //swims slower while facing away from the target, stops when facing more than 90 degrees away
        double facing = Math.max(0, Math.cos(angleDiff));

        //ease the forward speed, a new target makes arriving jump from 0 to 1 which would snap the fish to full speed
        double forwardAcceleration = 1.5;
        double wantedForwardSpeed = fishSpeed * facing * arriving;
        be.fishForwardSpeed = Mth.lerp(1 - Math.exp(-forwardAcceleration * partial), be.fishForwardSpeed, wantedForwardSpeed);

        be.x += Math.cos(be.fishRotation) * be.fishForwardSpeed * partial;
        be.z += Math.sin(be.fishRotation) * be.fishForwardSpeed * partial;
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
            groundModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, getGroundTint(be));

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

                    if (boat.getBoatType() == Boat.Type.BAMBOO)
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
        if (!fish.isEmpty())
        {
            moveFish(be);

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

            poseStack.rotateAround(Axis.YP.rotation((float) (be.fishRotation + Math.PI / 2)), 0, 0, 0);

            //swim time at 20% speed
            float swimTime = 0;
            if (be.getLevel() != null)
                swimTime = (be.getLevel().getGameTime() + partialTick) * 0.2f;

            //light of the block the fish is in
            int fishLight = packedLight;
            if (be.getLevel() != null)
                fishLight = LevelRenderer.getLightColor(be.getLevel(), BlockPos.containing(be.getBlockPos().getCenter().add(be.x, be.y, be.z)));

            //render fish model
            FishRenderer.renderFishFromItem(fish, buffer, poseStack, fishLight, OverlayTexture.NO_OVERLAY, swimTime);

            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(AquariumBlockEntity aquariumBlockEntity)
    {
        BlockPos pos = aquariumBlockEntity.getBlockPos();
        AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0F, pos.getY() + 1.5F, pos.getZ() + 1.0F);
        if (aquariumBlockEntity.getFish().isEmpty()) return box;

        //fits the fish and where its going
        AABB fishBox = new AABB(pos).inflate(1);
        box = box.minmax(fishBox.move(aquariumBlockEntity.x, aquariumBlockEntity.y, aquariumBlockEntity.z));
        return box.minmax(fishBox.move(aquariumBlockEntity.fishTarget));
    }

    @Override
    public boolean shouldRenderOffScreen(AquariumBlockEntity be)
    {
        return true;
    }

    @Override
    public boolean shouldRender(AquariumBlockEntity be, Vec3 cameraPos)
    {
        if (BlockEntityRenderer.super.shouldRender(be, cameraPos)) return true;
        if (be.getFish().isEmpty()) return false;

        //fish can be far from its aquarium
        return be.getBlockPos().getCenter().add(be.fishTarget).closerThan(cameraPos, getViewDistance());
    }
}
