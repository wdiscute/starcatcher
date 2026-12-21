package com.wdiscute.starcatcher.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockItem;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxMenu;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.items.StarcatcherFishingRodItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.joml.Vector3f;
import punchy.api.PunchyApi;

public class PunchyCompat
{
    public static TackleBoxBoatModel tackleBoxModel;
    public static final AnimationState tackleBoxOpenState = new AnimationState();
    public static final AnimationState tackleBoxCloseState = new AnimationState();
    public static boolean tackleBoxOpen;

    public static boolean isLoaded()
    {
        return ModList.get().isLoaded("punchy");
    }

    public static void register()
    {
        //rod drawn from the stack in hand
        PunchyApi.heldItemLook(Starcatcher.MOD_ID, PunchyCompat::heldRod);

        //fish and tackle box drawn by starcatcher
        PunchyApi.drawItem(Starcatcher.MOD_ID, PunchyCompat::drawItem);

        //arm raised when holding a fish or tackle box
        PunchyApi.armPose(Starcatcher.MOD_ID, "final", PunchyCompat::raiseArm);
    }

    private static void raiseArm(PunchyApi.ArmPose pose)
    {
        if (!(pose.stack() instanceof ItemStack stack)) return;

        //fish
        if (stack.is(SCTags.DISPLAYABLE_FISHES) && SCConfig.ENABLE_FISH_HOLDING.get())
        {
            //up and a bit forward
            pose.moveView(0, 0.25f, -0.15f);

            //tilted up from the shoulder
            pose.pivot("shoulder").turnView(15, 0, 0);
        }

        //tackle box
        if(stack.getItem() instanceof TackleBoxBlockItem)
        {
            //up and a bit forward
            pose.moveView(0, 0.25f, -0.15f);

            //tilted up from the shoulder
            //pose.pivot("shoulder").turnView(15, 0, 0);
        }
    }

    private static Object heldRod(Object o, boolean leftArm, Object drawn)
    {
        if (!(o instanceof Player player)) return null;
        if (!(drawn instanceof ItemStack stack)) return null;
        if (!(stack.getItem() instanceof StarcatcherFishingRodItem)) return null;

        HumanoidArm arm = leftArm ? HumanoidArm.LEFT : HumanoidArm.RIGHT;

        ItemStack held = player.getItemInHand(handOf(player, arm));
        if (!held.is(stack.getItem())) return null;

        return held;
    }

    public static Vec3 rodTip(Player player, HumanoidArm arm)
    {
        boolean leftArm = arm == HumanoidArm.LEFT;
        ItemStack stack = player.getItemInHand(handOf(player, arm));

        ItemDisplayContext context = ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if (leftArm)
            context = ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        //rod model display transform
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, player.level(), player, 0);
        PoseStack ps = new PoseStack();
        model.applyTransform(context, ps, leftArm);
        ps.translate(-0.5, -0.5, -0.5);

        //top right pixel of the rod sprite
        Vector3f tip = ps.last().pose().transformPosition(new Vector3f(14.5f / 16, 15.5f / 16, 0.5f));

        double[] out = new double[3];
        if (!PunchyApi.handPointInWorld(leftArm, true, tip.x, tip.y, tip.z, out)) return null;

        return new Vec3(out[0], out[1], out[2]);
    }

    private static InteractionHand handOf(Player player, HumanoidArm arm)
    {
        if (arm == player.getMainArm()) return InteractionHand.MAIN_HAND;
        return InteractionHand.OFF_HAND;
    }

    private static boolean drawItem(PunchyApi.ItemDraw draw)
    {
        if (!(draw.stack() instanceof ItemStack stack)) return false;

        if (stack.is(SCTags.DISPLAYABLE_FISHES) && SCConfig.ENABLE_FISH_HOLDING.get())
            return drawFish(draw, stack);

        if (stack.getItem() instanceof TackleBoxBlockItem)
            return drawTackleBox(draw, stack);

        return false;
    }

    private static boolean drawTackleBox(PunchyApi.ItemDraw draw, ItemStack stack)
    {
        if (!(draw.player() instanceof Player player)) return false;
        if (!(draw.poseStack() instanceof PoseStack ps)) return false;
        if (!(draw.sink() instanceof MultiBufferSource buffer)) return false;

        ps.pushPose();

        //hand position without the hand rotation
        Vector3f hand = ps.last().pose().getTranslation(new Vector3f());
        ps.last().pose().translation(hand);
        ps.last().normal().identity();

        //rotate with the player, level with the world when looking down with shaders on
        boolean shaders = IrisCompat.isLoaded() && IrisCompat.isShaderPackInUse();
        if (shaders)
            ps.mulPose(Axis.XP.rotationDegrees(Math.max(0, player.getViewXRot(draw.partialTick()))));
        else
            ps.mulPose(Axis.YP.rotationDegrees(180 - player.getViewYRot(draw.partialTick())));

        //handle pointing forward
        ps.mulPose(Axis.YP.rotationDegrees(180));

        ps.scale(0.6f, 0.6f, 0.6f);

        //handle in the hand, higher the closer to looking straight down
        float down = Math.clamp(player.getViewXRot(draw.partialTick()) / 90f, 0f, 1f);
        ps.translate(0, -0.5 + 0.3 * down, -0.3);

        if (tackleBoxModel == null)
            tackleBoxModel = new TackleBoxBoatModel(Minecraft.getInstance().getEntityModels().bakeLayer(TackleBoxBoatModel.LAYER_LOCATION));

        //open while the tackle box menu is open
        boolean open = player.containerMenu instanceof TackleBoxMenu;
        if (open != tackleBoxOpen)
        {
            tackleBoxOpen = open;
            if (open)
            {
                tackleBoxOpenState.start(player.tickCount);
                tackleBoxCloseState.stop();
            }
            else
            {
                tackleBoxCloseState.start(player.tickCount);
                tackleBoxOpenState.stop();
            }
        }

        //closed from the start
        tackleBoxCloseState.startIfStopped(-20);

        //entity model space
        ps.translate(0, 1, 0);
        ps.scale(-1, -1, 1);

        DyeColor color = TackleBoxBlock.getColorFromItem(stack.getItem());
        if (color == null)
            color = DyeColor.CYAN;

        tackleBoxModel.setupAnim(tackleBoxOpenState, tackleBoxCloseState, player.tickCount + draw.partialTick());

        //handle standing up
        tackleBoxModel.handle.xRot = (float) Math.toRadians(90);
        tackleBoxModel.handle.y -= 1.5f;

        tackleBoxModel.renderToBuffer(ps, buffer.getBuffer(RenderType.entityTranslucent(Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + color + ".png"))), draw.light(), draw.overlay(), 0xffffffff);
        ps.popPose();
        return true;
    }

    private static boolean drawFish(PunchyApi.ItemDraw draw, ItemStack stack)
    {
        if (!(draw.player() instanceof Player player)) return false;
        if (!(draw.poseStack() instanceof PoseStack ps)) return false;
        if (!(draw.sink() instanceof MultiBufferSource buffer)) return false;

        float scale = SCDataComponents.getOrDefault(
                stack, SCDataComponents.CAUGHT_FISH_INFO,
                CaughtFishInfo.AVERAGE
        ).getScale();

        ps.pushPose();

        //hand position without the hand rotation
        Vector3f hand = ps.last().pose().getTranslation(new Vector3f());
        ps.last().pose().translation(hand);
        ps.last().normal().identity();

        //rotate with the player, level with the world when looking down with shaders on
        boolean shaders = IrisCompat.isLoaded() && IrisCompat.isShaderPackInUse();
        if (shaders)
            ps.mulPose(Axis.XP.rotationDegrees(Math.max(0, player.getViewXRot(draw.partialTick()))));
        else
            ps.mulPose(Axis.YP.rotationDegrees(180 - player.getViewYRot(draw.partialTick())));

        //side faces the camera
        ps.mulPose(Axis.YP.rotationDegrees(90));

        //head down
        ps.mulPose(Axis.XP.rotationDegrees(-90));

        ps.scale(scale, scale, scale);

        //tail in the hand
        ps.translate(0, -0.47, -0.5);

        //entity model space
        ps.scale(-1, -1, 1);
        ps.translate(0, -1.45, 0);

        FishRenderer.renderFishFromItem(stack, buffer, ps, draw.light(), draw.overlay(), 0);
        ps.popPose();
        return true;
    }
}
