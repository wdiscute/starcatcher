package com.wdiscute.starcatcher.blocks.aquarium;

import com.mojang.blaze3d.vertex.PoseStack;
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
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatRenderer;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import com.wdiscute.starcatcher.registry.interaction.AbstractInteraction;
import com.wdiscute.starcatcher.registry.interaction.BoatInteraction;
import com.wdiscute.starcatcher.registry.interaction.SCAquariumInteractions;
import com.wdiscute.starcatcher.registry.interaction.SunkenChestInteraction;
import com.wdiscute.starcatcher.registry.interaction.TackleBoxBoatInteraction;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.FoliageColor;
import java.util.function.ToIntBiFunction;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.boat.AbstractBoatModel;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Util;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class AquariumRenderer implements BlockEntityRenderer<AquariumBlockEntity, AquariumRenderState>
{
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    //how far open the sunken chest lid is, chests normally animate this with their lid controller
    static final float CHEST_OPENNESS = 0.35f;

    ItemModelResolver itemRenderer;
    final BlockModelResolver blockModelResolver;
    final AquariumGroundModel groundModel;

    private static final ToIntBiFunction<BlockAndTintGetter, BlockPos> GRASS = BiomeColors::getAverageGrassColor;
    private static final ToIntBiFunction<BlockAndTintGetter, BlockPos> FOLIAGE = BiomeColors::getAverageFoliageColor;
    private static final Map<Identifier, ToIntBiFunction<BlockAndTintGetter, BlockPos>> GROUND_TINTS = Map.of(
            groundTexture("grass_block_top"), GRASS,
            groundTexture("oak_leaves"), FOLIAGE,
            groundTexture("jungle_leaves"), FOLIAGE,
            groundTexture("acacia_leaves"), FOLIAGE,
            groundTexture("dark_oak_leaves"), FOLIAGE,
            groundTexture("mangrove_leaves"), FOLIAGE,
            groundTexture("spruce_leaves"), (o, p) -> FoliageColor.FOLIAGE_EVERGREEN,
            groundTexture("birch_leaves"), (o, p) -> FoliageColor.FOLIAGE_BIRCH
    );

    private static int getGroundTint(AquariumBlockEntity be)
    {
        //immutable maps throw on null keys, and an aquarium without ground has a null ground
        if (be.ground == null) return -1;
        ToIntBiFunction<BlockAndTintGetter, BlockPos> tint = GROUND_TINTS.get(be.ground);
        if (tint == null || !(be.getLevel() instanceof BlockAndTintGetter level)) return -1;
        return 0xFF000000 | tint.applyAsInt(level, be.getBlockPos());
    }

    private static Identifier groundTexture(String name)
    {
        return Identifier.withDefaultNamespace("textures/block/" + name + ".png");
    }

    final Map<AbstractInteraction, AquariumDecorationModel> decorationModels = new HashMap<>();
    final Map<TackleBoxBoatEntity.Type, AbstractBoatModel> boatModels = new EnumMap<>(TackleBoxBoatEntity.Type.class);
    final Model.Simple waterPatchModel;
    final TackleBoxBoatModel tackleBoxModel;
    final ChestModel chestModel;
    final SpriteGetter sprites;
    final AquariumDecorationModel[] navalMineModels = new AquariumDecorationModel[3];
    //skulls have no block model, they are only drawn by their block entity renderer
    final Function<SkullBlock.Type, SkullModelBase> skullModels;

    public AquariumRenderer(BlockEntityRendererProvider.Context context)
    {
        itemRenderer = context.itemModelResolver();
        blockModelResolver = context.blockModelResolver();
        sprites = context.sprites();
        FishRenderer.createMap(context.entityModelSet());
        this.groundModel = new AquariumGroundModel(context.bakeLayer(AquariumGroundModel.LAYER_LOCATION));

        //custom model decorations
        decorationModels.put(SCAquariumInteractions.PATRICKS_HOUSE.get(), new PatricksHouseModel(context.bakeLayer(PatricksHouseModel.LAYER_LOCATION)));
        decorationModels.put(SCAquariumInteractions.SPONGEBOBS_HOUSE.get(), new SpongebobsHouseModel(context.bakeLayer(SpongebobsHouseModel.LAYER_LOCATION)));
        decorationModels.put(SCAquariumInteractions.SQUIDWARDS_HOUSE.get(), new SquidwardsHouseModel(context.bakeLayer(SquidwardsHouseModel.LAYER_LOCATION)));

        navalMineModels[0] = new NavalMineSmallModel(context.bakeLayer(NavalMineSmallModel.LAYER_LOCATION));
        navalMineModels[1] = new NavalMineMediumModel(context.bakeLayer(NavalMineMediumModel.LAYER_LOCATION));
        navalMineModels[2] = new NavalMineLargeModel(context.bakeLayer(NavalMineLargeModel.LAYER_LOCATION));

        this.tackleBoxModel = new TackleBoxBoatModel(context.bakeLayer(TackleBoxBoatModel.LAYER_LOCATION));
        this.chestModel = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
        this.skullModels = Util.memoize(o -> SkullBlockRenderer.createModel(context.entityModelSet(), o));
        this.waterPatchModel = new Model.Simple(context.bakeLayer(ModelLayers.BOAT_WATER_PATCH), o -> RenderTypes.waterMask());

        //vanilla boats
        for (TackleBoxBoatEntity.Type type : TackleBoxBoatEntity.Type.values())
        {
            ModelPart part = context.bakeLayer(TackleBoxBoatRenderer.createBoatModelName(type));

            //no paddles in the aquarium
            part.getChild("left_paddle").visible = false;
            part.getChild("right_paddle").visible = false;

            boatModels.put(type, type.isRaft() ? new RaftModel(part) : new BoatModel(part));
        }
    }

    //the seed picks the naval mine size
    private @Nullable AquariumDecorationModel getDecorationModel(@Nullable AbstractInteraction type, float seed)
    {
        if (type instanceof NavalMineInteraction)
            return navalMineModels[Math.min(2, (int) (seed * 3))];

        return decorationModels.get(type);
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

        partial = Math.clamp(partial, 0, 0.2);

        //move fish vertically, the speed eases in and out like the turning so it doesnt jerk up or down
        double maxVerticalSpeed = 0.25;
        double wantedVerticalSpeed = Math.clamp((be.fishTarget.y - be.y) * 1.5, -maxVerticalSpeed, maxVerticalSpeed);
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
        double arriving = Math.clamp(distance / 0.3, 0, 1);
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
        be.fishTurnSpeed = Math.clamp(be.fishTurnSpeed + turnAcceleration * partial, -maxTurnSpeed, maxTurnSpeed);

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
    public AABB getRenderBoundingBox(AquariumBlockEntity blockEntity)
    {
        BlockPos pos = blockEntity.getBlockPos();
        AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0F, pos.getY() + 1.5F, pos.getZ() + 1.0F);
        if (blockEntity.getFish().isEmpty()) return box;

        //fits the fish and where its going
        AABB fishBox = new AABB(pos).inflate(1);
        box = box.minmax(fishBox.move(blockEntity.x, blockEntity.y, blockEntity.z));
        return box.minmax(fishBox.move(blockEntity.fishTarget));
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public boolean shouldRender(AquariumBlockEntity be, Vec3 cameraPos)
    {
        if (BlockEntityRenderer.super.shouldRender(be, cameraPos)) return true;
        if (be.getFish().isEmpty()) return false;

        //fish can be far from its aquarium
        return Vec3.atCenterOf(be.getBlockPos()).add(be.fishTarget).closerThan(cameraPos, getViewDistance());
    }

    @Override
    public AquariumRenderState createRenderState()
    {
        return new AquariumRenderState();
    }

    @Override
    public void submit(AquariumRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
    {
        ItemStack fish = state.fish;

        //render ground
        if (state.ground != null)
        {
            poseStack.pushPose();

            poseStack.translate(0.5f, -1.45f, 0.5f);

            RenderType groundRenderType = RenderTypes.entityCutoutCull(state.ground);
            submitNodeCollector.submitModel(
                    groundModel, Unit.INSTANCE, poseStack, groundRenderType,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.groundTint, null, 0
            );
            submitCrumbling(submitNodeCollector, groundModel, Unit.INSTANCE, poseStack, groundRenderType, state.lightCoords, state.breakProgress);

            poseStack.popPose();
        }

        //render decoration
        if (state.hasDecoration)
        {
            poseStack.pushPose();
            float scale = state.decorationScale;
            Vec3 offset = state.decorationOffset;

            //translate from offset
            poseStack.translate(offset.x, offset.y, offset.z);

            //scale
            poseStack.translate(0.5f, 0f, 0.5f);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5f, 0f, -0.5f);

            //rotate to face the direction it was placed in
            poseStack.translate(0.5f, 0f, 0.5f);
            poseStack.rotate(Axis.YP.rotationDegrees(state.decorationYRot));
            poseStack.translate(-0.5f, 0f, -0.5f);

            AquariumDecorationModel decorationModel = getDecorationModel(state.decorationType, state.decorationSeed);

            if (state.decorationType instanceof BoatInteraction boat && boatModels.containsKey(boat.getBoatType()))
            {
                //hull bottom is at y = 0, the long axis of the boat is z
                poseStack.translate(0.5f, 0f, 0.5f);

                //every boat gets its own tilt and bobbing phase from the seed picked when placed
                float angle = state.decorationSeed * Mth.TWO_PI;

                if (state.decorationSunk)
                {
                    //sunk, upright with a slight random tilt to one side
                    poseStack.translate(0f, 0.28f + 0.06f, 0f);
                    poseStack.rotate(Axis.ZP.rotationDegrees((state.decorationSeed < 0.5f ? -10f : 10f) + Mth.sin(angle * 3f) * 4f));
                    poseStack.rotate(Axis.XP.rotationDegrees(Mth.sin(angle * 5f) * 4f));
                    poseStack.rotate(Axis.YP.rotationDegrees(Mth.sin(angle * 7f) * 10f));
                    poseStack.translate(0f, -0.28f, 0f);
                }
                else
                {
                    //floating, slightly tilted and bobbing up and down
                    poseStack.translate(0f, 0.4 + Mth.sin(state.time * 0.15f + angle) * 0.15f, 0f);
                }

                //same transforms as the vanilla boat renderer
                poseStack.translate(0f, 0.375f, 0f);
                poseStack.scale(-1f, -1f, 1f);
                poseStack.rotate(Axis.YP.rotationDegrees(90f));

                AbstractBoatModel boatModel = boatModels.get(boat.getBoatType());
                submitNodeCollector.submitModel(boatModel, state.boatState, poseStack, boat.getTexture(),
                        state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                submitCrumbling(submitNodeCollector, boatModel, state.boatState, poseStack, boatModel.renderType(boat.getTexture()), state.lightCoords, state.breakProgress);

                //water mask so the water doesnt render inside the hull, vanilla skips it when the boat is underwater
                if (!state.decorationSunk && !boat.getBoatType().isRaft())
                    submitNodeCollector.submitModel(waterPatchModel, Unit.INSTANCE, poseStack, Starcatcher.MISSINGNO,
                            state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

                //tackle box on top, same placement as the tackle box boat entity renderer
                if (boat instanceof TackleBoxBoatInteraction)
                {
                    poseStack.rotate(Axis.YP.rotationDegrees(270f));
                    poseStack.translate(0f, -1.32f, 0.5f);

                    if (boat.getBoatType().isRaft())
                        poseStack.translate(0f, -0.31f, 0f);

                    //closed lid
                    Identifier boxTexture = Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + state.boxColor + ".png");
                    submitNodeCollector.submitModel(tackleBoxModel, state, poseStack, boxTexture,
                            state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    submitCrumbling(submitNodeCollector, tackleBoxModel, state, poseStack, tackleBoxModel.renderType(boxTexture), state.lightCoords, state.breakProgress);
                }
            }
            else if (state.decorationType instanceof SunkenChestInteraction)
            {
                //slight random tilt from the seed, around the middle of the chest
                float chestAngle = state.decorationSeed * Mth.TWO_PI;
                poseStack.translate(0.5f, 0.3f, 0.5f);
                poseStack.rotate(Axis.ZP.rotationDegrees((state.decorationSeed < 0.5f ? -1f : 1f) * (6f + Mth.sin(chestAngle * 3f) * 4f)));
                poseStack.rotate(Axis.XP.rotationDegrees(Mth.sin(chestAngle * 5f) * 6f));
                poseStack.translate(-0.5f, -0.3f, -0.5f);

                //vanilla chest model, same rotation the chest renderer gives a north facing chest, then turned around
                poseStack.mulPose(ChestRenderer.modelTransformation(Direction.NORTH));
                poseStack.translate(0.5f, 0f, 0.5f);
                poseStack.rotate(Axis.YP.rotationDegrees(180f));
                poseStack.translate(-0.5f, 0f, -0.5f);

                //lid slightly open, eased the same way as the chest renderer
                float open = 1f - CHEST_OPENNESS;
                open = 1f - open * open * open;

                SpriteId chestSprite = Sheets.chooseSprite(ChestRenderState.ChestMaterialType.REGULAR, ChestType.SINGLE);
                submitNodeCollector.submitModel(chestModel, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1,
                        chestSprite, sprites, 0);
                submitCrumbling(submitNodeCollector, chestModel, open, poseStack, chestSprite.renderType(chestModel.renderType()), state.lightCoords, state.breakProgress);
            }
            else if (state.decorationBS.getBlock() instanceof AbstractSkullBlock skullBlock)
            {
                SkullModelBase skullModel = skullModels.apply(skullBlock.getType());

                if (skullModel != null)
                {
                    //same transform the skull renderer gives a skull placed on the ground
                    poseStack.mulPose(SkullBlockRenderer.TRANSFORMATIONS.freeTransformations(
                            state.decorationBS.getOptionalValue(SkullBlock.ROTATION).orElse(0)));

                    SkullBlockRenderer.submitSkull(0, poseStack, submitNodeCollector, state.lightCoords, skullModel,
                            SkullBlockRenderer.getSkullRenderType(skullBlock.getType(), null), 0, state.breakProgress);
                }
            }
            else if (decorationModel != null)
            {
                //render custom model, upside down like every entity model
                poseStack.translate(0.5f, 1.5f, 0.5f);
                poseStack.scale(-1f, -1f, 1f);

                submitNodeCollector.submitModel(decorationModel, state.time, poseStack, decorationModel.getTexture(),
                        state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                submitCrumbling(submitNodeCollector, decorationModel, state.time, poseStack, decorationModel.renderType(decorationModel.getTexture()), state.lightCoords, state.breakProgress);
            }
            else
            {
                //render bs
                state.decorationModel.submitMultiLayer(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            }

            poseStack.popPose();
        }

        //render fish
        if (!fish.isEmpty())
        {
            poseStack.pushPose();

            //offset from be
            poseStack.translate(state.x, state.y, state.z);

            //block centering
            Vec3 offsetCenter = new Vec3(0.5f, -0.35f, 0.5f);
            poseStack.translate(offsetCenter.x, offsetCenter.y, offsetCenter.z);

            //scale
            poseStack.translate(0, 1, 0);
            poseStack.rotate(Axis.YN.rotationDegrees(180));
            poseStack.rotate(Axis.XN.rotationDegrees(180));
            float scale = SCDataComponents.getOrDefault(
                    fish, SCDataComponents.CAUGHT_FISH_INFO,
                    new CaughtFishInfo(100, 100, 50, Rarity.COMMON)
            ).getScale();
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, -1, 0);

            poseStack.rotateAround(Axis.YP.rotation((float) ((float) state.fishRotation + Math.PI / 2)), 0, 0, 0);

            //render fish model
            FishEntityRenderState ir = new FishEntityRenderState();
            ir.lightCoords = state.fishLight;
            ir.swimTime = state.swimTime;
            FishRenderer.renderFishFromItem(ir, fish, submitNodeCollector, poseStack);

            poseStack.popPose();
        }
    }

    @Override
    public void extractRenderState(AquariumBlockEntity be, AquariumRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);

        if (!be.fish.isEmpty()) moveFish(be);

        state.fishRotation = be.fishRotation;

        state.x = be.x;
        state.y = be.y;
        state.z = be.z;

        state.fish = be.fish;

        //light of the block the fish is in
        state.fishLight = state.lightCoords;
        if (be.getLevel() != null)
            state.fishLight = LightCoordsUtil.getLightCoords(be.getLevel(), BlockPos.containing(Vec3.atCenterOf(be.getBlockPos()).add(be.x, be.y, be.z)));

        //swim time at 20% speed
        state.swimTime = 0;
        if (be.getLevel() != null)
            state.swimTime = (be.getLevel().getGameTime() + partialTicks) * 0.2f;

        state.ground = be.ground;
        state.groundTint = getGroundTint(be);

        //decoration
        state.hasDecoration = be.decoration != null;
        if (be.decoration != null)
        {
            blockModelResolver.update(state.decorationModel, be.decoration.bs(), BLOCK_DISPLAY_CONTEXT);
            state.decorationOffset = be.decoration.offset();
            state.decorationScale = be.decoration.scale();
            state.decorationType = be.decoration.type();
            state.decorationBS = be.decoration.bs();
            state.decorationYRot = be.decoration.getYRotation();
            state.decorationSeed = be.decoration.seed();
            state.decorationSunk = BoatInteraction.isSunk(be.decoration);
            state.boxColor = SCDataComponents.getOrDefault(be.decoration.item().toStack(), SCDataComponents.TACKLE_BOX_COLOR, DyeColor.CYAN);
        }
        else
        {
            state.decorationModel.clear();
            state.decorationType = null;
        }

        state.time = be.getLevel() == null ? 0 : be.getLevel().getGameTime() + partialTicks;
    }

    //the crumbling overlay is its own submit since 26.3
    private static <S> void submitCrumbling(SubmitNodeCollector collector, Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int lightCoords, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        if (breakProgress != null)
            collector.order(1).submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, -1, breakProgress);
    }
}
