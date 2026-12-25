package com.wdiscute.starcatcher.bobentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.tackles.*;
import com.wdiscute.starcatcher.bobentity.tackles.bobbers.*;
import com.wdiscute.starcatcher.bobentity.tackles.hooks.*;
import com.wdiscute.starcatcher.compat.PunchyCompat;
import com.wdiscute.starcatcher.fishentity.SCArmPoses;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FishingBobRenderer extends EntityRenderer<FishingBobEntity, FishingBobRenderState>
{
    public FishingBobRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        createMap(context.getModelSet());
    }

    public static final Map<Identifier, EntityModel<FishingBobRenderState>> BOB_MODELS = new HashMap<>();
    public static final Map<Identifier, EntityModel<FishingBobRenderState>> BOBBER_MODELS = new HashMap<>();
    public static final Map<Identifier, EntityModel<FishingBobRenderState>> HOOK_MODELS = new HashMap<>();

    public static void createMap(EntityModelSet modelSet)
    {
        if (!BOB_MODELS.isEmpty()) return;

        //tackle skins, retextures of the base model
        EntityModel<FishingBobRenderState> base = new BaseModel(modelSet.bakeLayer(BaseModel.LAYER_LOCATION));
        BOB_MODELS.put(Starcatcher.BASE, base);
        BOB_MODELS.put(Starcatcher.rl("clear"), base);
        BOB_MODELS.put(Starcatcher.rl("colorful"), base);
        BOB_MODELS.put(Starcatcher.rl("pearl"), base);
        BOB_MODELS.put(Starcatcher.rl("valley"), base);
        BOB_MODELS.put(Starcatcher.rl("frog"), new FrogModel(modelSet.bakeLayer(FrogModel.LAYER_LOCATION)));
        BOB_MODELS.put(Starcatcher.rl("kimbe"), new KimbeModel(modelSet.bakeLayer(KimbeModel.LAYER_LOCATION)));
        BOB_MODELS.put(Starcatcher.rl("king"), new KingModel(modelSet.bakeLayer(KingModel.LAYER_LOCATION)));

        //bobbers, retextures of the base bobber
        EntityModel<FishingBobRenderState> bobber = new BobberModel(modelSet.bakeLayer(BobberModel.LAYER_LOCATION));
        BOBBER_MODELS.put(SCItems.BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.STEADY_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.CLEAR_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.DRIPSTONE_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.VANILLA_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.SLIMEY_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.GLOWING_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.GOLDEN_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.CLOUD_BOBBER.getId(), bobber);
        BOBBER_MODELS.put(SCItems.LEAF_BOBBER.getId(), new LeafBobberModel(modelSet.bakeLayer(LeafBobberModel.LAYER_LOCATION)));

        //hooks, retextures of the base hook
        EntityModel<FishingBobRenderState> hook = new HookModel(modelSet.bakeLayer(HookModel.LAYER_LOCATION));
        HOOK_MODELS.put(SCItems.HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.AMETHYST_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.SHINY_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.GOLD_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.MOSSY_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.STONE_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.SPLIT_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.HEAVY_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.VANILLA_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.COPPER_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.EXPOSED_COPPER_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.WEATHERED_COPPER_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.OXIDISED_COPPER_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.ECHOING_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.FROZEN_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.RUSTY_HOOK.getId(), hook);
        HOOK_MODELS.put(SCItems.WOOD_HOOK.getId(), hook);
    }

    @Override
    public boolean shouldRender(FishingBobEntity entity, Frustum culler, double camX, double camY, double camZ, float partialTicks)
    {
        return true;
    }

    public void submit(FishingBobRenderState state, PoseStack poseStack, SubmitNodeCollector node, CameraRenderState camera)
    {
        //render line
        poseStack.pushPose();
        float xa = (float) state.lineOriginOffset.x;
        float ya = (float) state.lineOriginOffset.y;
        float za = (float) state.lineOriginOffset.z;
        float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        node.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) ->
        {
            for (int i = 0; i < 16; i++)
            {
                float a0 = fraction(i, 16);
                float a1 = fraction(i + 1, 16);
                stringVertex(xa, ya, za, buffer, pose, a0, a1, width);
                stringVertex(xa, ya, za, buffer, pose, a1, a0, width);
            }
        });

        poseStack.popPose();

        //render tackle
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(180));
        poseStack.translate(0, 1.5, 0);
        poseStack.rotate(Axis.XP.rotationDegrees(180));
        poseStack.rotate(Axis.YP.rotationDegrees(-state.entityYaw));

        //base and survivor tackle skins, rod's bobber
        if (state.skinRL.equals(Starcatcher.BASE) || state.skinRL.equals(Starcatcher.rl("survivor")))
            submitTackle(BOBBER_MODELS.get(state.bobberRL), state.bobberRL.withPrefix("textures/entity/tackle/bobber/").withSuffix(".png"), state, poseStack, node);
        //other tackle skins replace the bobber
        else
            submitTackle(state.skin, state.skinRL.withPrefix("textures/entity/tackle/").withSuffix(".png"), state, poseStack, node);

        //rod's hook hanging under the bobber
        submitTackle(HOOK_MODELS.get(state.hookRL), state.hookRL.withPrefix("textures/entity/tackle/hook/").withSuffix(".png"), state, poseStack, node);
        poseStack.popPose();

        super.submit(state, poseStack, node, camera);
    }

    public static HumanoidArm getHoldingArm(Player owner)
    {
        return owner.getMainHandItem().is(SCTags.RODS) ? owner.getMainArm() : owner.getMainArm().getOpposite();
    }

    private Vec3 getPlayerHandPos(Player owner, float swing, float partialTicks)
    {
        int invert = getHoldingArm(owner) == HumanoidArm.RIGHT ? 1 : -1;

        //animated rod tip from punchy
        if (PunchyCompat.isLoaded())
        {
            HumanoidArm arm = invert == 1 ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
            Vec3 tip = PunchyCompat.rodTip(Minecraft.getInstance().player, arm);
            if (tip != null) return tip;
        }

        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player)
        {
            float fov = this.entityRenderDispatcher.options.fov().get().intValue();
            double viewBobbingScale = 960.0 / fov;
            Vec3 viewVec = this.entityRenderDispatcher
                    .camera
                    .getNearPlane(fov)
                    .getPointOnPlane(invert * 0.525F, -0.1F)
                    .scale(viewBobbingScale)
                    .yRot(swing * 0.5F)
                    .xRot(-swing * 0.7F);
            return owner.getEyePosition(partialTicks).add(viewVec);
        }
        else
        {
            //rod tip from the two handed rod pose
            Vec3 tip = SCArmPoses.ROD_TIPS.get(owner.getUUID());
            if (tip != null) return owner.getPosition(partialTicks).add(tip);

            float ownerYRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * (float) (Math.PI / 180.0);
            double sin = Mth.sin(ownerYRot);
            double cos = Mth.cos(ownerYRot);
            float playerScale = owner.getScale();
            double rightOffset = invert * 0.35 * playerScale;
            double forwardOffset = 0.8 * playerScale;
            float yOffset = owner.isCrouching() ? -0.1875F : 0.0F;
            return owner.getEyePosition(partialTicks)
                    .add(-cos * rightOffset - sin * forwardOffset, yOffset - 0.45 * playerScale, -sin * rightOffset + cos * forwardOffset);
        }
    }

    //id of the bobber or hook to render, items without a model use the default one
    private static Identifier getTacklePart(Map<Identifier, EntityModel<FishingBobRenderState>> models, ItemStack stack, Identifier defaultRl)
    {
        Identifier rl = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!models.containsKey(rl))
            return defaultRl;
        return rl;
    }

    private static void submitTackle(EntityModel<FishingBobRenderState> model, Identifier texture, FishingBobRenderState state, PoseStack poseStack, SubmitNodeCollector node)
    {
        node.submitModel(
                model, state, poseStack,
                RenderTypes.entityCutout(texture),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY, 0xffffffff, null, state.outlineColor
        );
    }

    private static float fraction(int i, int steps)
    {
        return (float) i / steps;
    }

    private static void stringVertex(float xa, float ya, float za, VertexConsumer stringBuffer, PoseStack.Pose stringPose, float aa, float nexta, float width)
    {
        float x = xa * aa;
        float y = ya * (aa * aa + aa) * 0.5F + 0.25F;
        float z = za * aa;
        float nx = xa * nexta - x;
        float ny = ya * (nexta * nexta + nexta) * 0.5F + 0.25F - y;
        float nz = za * nexta - z;
        float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length;
        ny /= length;
        nz /= length;
        stringBuffer.addVertex(stringPose, x, y, z).setColor(-16777216).setNormal(stringPose, nx, ny, nz).setLineWidth(width);
    }

    public FishingBobRenderState createRenderState()
    {
        return new FishingBobRenderState();
    }

    public void extractRenderState(FishingBobEntity entity, FishingBobRenderState state, float partialTicks)
    {
        super.extractRenderState(entity, state, partialTicks);

        if (entity.getOwner() instanceof Player player)
        {
            float swing = player.getSwingAnimation(partialTicks);
            float swing2 = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
            Vec3 playerPos = this.getPlayerHandPos(player, swing2, partialTicks);
            Vec3 hookPos = entity.getPosition(partialTicks).add(0.0, 0.25, 0.0);
            state.lineOriginOffset = playerPos.subtract(hookPos);
        }
        else
            state.lineOriginOffset = Vec3.ZERO;

        state.entityYaw = entity.yRotO;

        state.skinRL = SCDataAttachments.get(entity, SCDataAttachments.TACKLE_SKIN);
        state.skin = BOB_MODELS.getOrDefault(state.skinRL, BOB_MODELS.get(Starcatcher.BASE));

        //rod's bobber and hook
        state.bobberRL = getTacklePart(BOBBER_MODELS, entity.bobber.toStack(), SCItems.BOBBER.getId());
        state.hookRL = getTacklePart(HOOK_MODELS, entity.hook.toStack(), SCItems.HOOK.getId());
    }
}