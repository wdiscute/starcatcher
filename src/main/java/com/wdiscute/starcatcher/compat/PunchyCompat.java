package com.wdiscute.starcatcher.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockItem;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxMenu;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxRenderState;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.items.StarcatcherFishingRodItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.Mth;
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
    public static float itemSwing;
    public static float itemSwingSpeed;
    public static float itemSwingForward;
    public static float itemSwingForwardSpeed;
    public static long itemSwingTime;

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
        if (stack.getItem() instanceof TackleBoxBlockItem)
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
        ItemStackRenderState model = new ItemStackRenderState();

        Minecraft.getInstance().getItemModelResolver().updateForLiving(model, stack, context, player);

        PoseStack ps = new PoseStack();
        ps.translate(-0.5, -0.5, -0.5);

        //top right pixel of the rod sprite
        Vector3f tip;
        if (leftArm)
            tip = ps.last().pose().transformPosition(new Vector3f(3.5f / 16, 20.5f / 16, 0.5f));
        else
            tip = ps.last().pose().transformPosition(new Vector3f(12.5f / 16, 20.5f / 16, 0.5f));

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

    private static void moveToHand(PoseStack ps, Player player, float partialTick)
    {
        //hand position without the hand rotation
        Vector3f hand = ps.last().pose().getTranslation(new Vector3f());
        ps.last().pose().translation(hand);
        ps.last().normal().identity();

        //rotate with the player, level with the world when looking down, tilted with the camera when looking up
        boolean shaders = IrisCompat.isLoaded() && IrisCompat.isShaderPackInUse();
        if (shaders)
            ps.mulPose(Axis.XP.rotationDegrees(Math.max(0, player.getViewXRot(partialTick))));
        else
        {
            ps.mulPose(Axis.YP.rotationDegrees(180 - player.getViewYRot(partialTick)));
            ps.mulPose(Axis.XP.rotationDegrees(Math.max(0, -player.getViewXRot(partialTick))));
        }
    }

    private static void swingItem(PoseStack ps, Player player, float partialTick, float strength)
    {
        if (!(player instanceof LocalPlayer lp)) return;

        //seconds since last drawn
        long now = System.currentTimeMillis();
        float seconds = (now - itemSwingTime) / 1000f;
        itemSwingTime = now;

        //start still when the item is taken out
        if (seconds > 0.5f)
        {
            itemSwing = 0;
            itemSwingSpeed = 0;
            itemSwingForward = 0;
            itemSwingForwardSpeed = 0;
        }
        seconds = Math.clamp(seconds, 0f, 0.05f);

        float yaw = lp.getViewYRot(partialTick);

        //blocks moved in the last tick, z forward and x left
        Vec3 moved = new Vec3(lp.getX() - lp.xo, 0, lp.getZ() - lp.zo).yRot(yaw * Mth.DEG_TO_RAD);

        //pushed out by turning and walking sideways
        float lag = yaw - Mth.lerp(partialTick, lp.yBobO, lp.yBob);
        float push = Math.clamp(-lag * 0.6f + (float) moved.x * 60, -30f, 30f);

        //pulled towards the push, slowed down over time
        itemSwingSpeed += (push - itemSwing) * 50 * seconds;
        itemSwingSpeed -= itemSwingSpeed * 3 * seconds;
        itemSwing += itemSwingSpeed * seconds;

        //pushed back by walking forward, pushed forward by looking down
        float lagPitch = lp.getViewXRot(partialTick) - Mth.lerp(partialTick, lp.xBobO, lp.xBob);
        float pushForward = Math.clamp(lagPitch * 0.6f - (float) moved.z * 60, -30f, 30f);

        itemSwingForwardSpeed += (pushForward - itemSwingForward) * 50 * seconds;
        itemSwingForwardSpeed -= itemSwingForwardSpeed * 3 * seconds;
        itemSwingForward += itemSwingForwardSpeed * seconds;

        ps.mulPose(Axis.XP.rotationDegrees(itemSwingForward * strength));
        ps.mulPose(Axis.YP.rotationDegrees(-itemSwing * 0.5f * strength));
        ps.mulPose(Axis.ZP.rotationDegrees(itemSwing * strength));
    }

    private static boolean drawTackleBox(PunchyApi.ItemDraw draw, ItemStack stack)
    {
        if (!(draw.player() instanceof Player player)) return false;
        if (!(draw.poseStack() instanceof PoseStack ps)) return false;
        if (!(draw.sink() instanceof SubmitNodeCollector node)) return false;

        ps.pushPose();

        moveToHand(ps, player, draw.partialTick());
        swingItem(ps, player, draw.partialTick(), 0.75f);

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

        TackleBoxRenderState state = new TackleBoxRenderState();
        state.openState = tackleBoxOpenState;
        state.closeState = tackleBoxCloseState;
        state.animationTime = player.tickCount + draw.partialTick();
        state.handleUp = true;

        node.submitModel(tackleBoxModel, state, ps, Starcatcher.rl("textures/entity/tackle_box_boat/tackle_box_" + color + ".png"), draw.light(), draw.overlay(), 0, null);
        ps.popPose();
        return true;
    }

    private static boolean drawFish(PunchyApi.ItemDraw draw, ItemStack stack)
    {
        if (!(draw.player() instanceof Player player)) return false;
        if (!(draw.poseStack() instanceof PoseStack ps)) return false;
        if (!(draw.sink() instanceof SubmitNodeCollector node)) return false;

        float scale = SCDataComponents.getOrDefault(
                stack, SCDataComponents.CAUGHT_FISH_INFO,
                CaughtFishInfo.AVERAGE
        ).getScale();

        ps.pushPose();

        moveToHand(ps, player, draw.partialTick());
        swingItem(ps, player, draw.partialTick(), 1);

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

        FishEntityRenderState ir = new FishEntityRenderState();
        ir.lightCoords = draw.light();
        FishRenderer.renderFishFromItem(ir, stack, node, ps);

        ps.popPose();
        return true;
    }
}
