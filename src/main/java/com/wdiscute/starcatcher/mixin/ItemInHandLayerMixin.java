package com.wdiscute.starcatcher.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.IrisCompat;
import com.wdiscute.starcatcher.fishentity.SCArmPoses;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin
{
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void starcatcher$hideHeldFish(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm,
                                          PoseStack poseStack, SubmitNodeCollector node, int lightCoords, CallbackInfo ci)
    {
        //hide in-hand item for held fish
        if (!SCConfig.ENABLE_FISH_HOLDING.get()) return;
        if (!(state instanceof AvatarRenderState)) return;
        if (!itemStack.is(SCTags.DISPLAYABLE_FISHES)) return;

        ci.cancel();
    }

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void starcatcher$rodTip(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm,
                                    PoseStack poseStack, SubmitNodeCollector node, int lightCoords, CallbackInfo ci)
    {
        if (!itemStack.is(SCTags.RODS)) return;
        if (!(state instanceof AvatarRenderState ars)) return;
        if (!(((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel hm)) return;

        //skip the shaders shadow pass
        if (IrisCompat.isLoaded() && IrisCompat.isRenderingShadowPass()) return;

        Entity entity = Minecraft.getInstance().level.getEntity(ars.id);
        if (entity == null) return;

        HumanoidModel.ArmPose pose = state.rightArmPose;
        if (arm == HumanoidArm.LEFT)
            pose = state.leftArmPose;

        if (pose != SCArmPoses.HOLD_ROD.getValue())
        {
            SCArmPoses.ROD_TIPS.remove(entity.getUUID());
            return;
        }

        boolean leftArm = arm == HumanoidArm.LEFT;

        //same transforms as the held item
        PoseStack ps = new PoseStack();
        ps.last().pose().set(poseStack.last().pose());
        hm.translateToHand(ars, arm, ps);
        ps.mulPose(Axis.XP.rotationDegrees(-90.0F));
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        ps.translate((leftArm ? -1 : 1) / 16.0F, 0.125F, -0.625F);

        //fishing rod model display transform, same for both hands
        ps.translate(0, 4 / 16f, 2.5f / 16);
        ps.mulPose(Axis.YP.rotationDegrees(90));
        ps.mulPose(Axis.ZP.rotationDegrees(55));
        ps.scale(0.85f, 0.85f, 0.85f);
        ps.translate(-0.5, -0.5, -0.5);

        //top right pixel of the rod sprite
        Vector3f tip = ps.last().pose().transformPosition(new Vector3f(14.5f / 16, 15.5f / 16, 0.5f));

        //camera relative to player relative
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().position();
        Vec3 world = camera.add(tip.x, tip.y, tip.z);
        SCArmPoses.ROD_TIPS.put(entity.getUUID(), world.subtract(state.x, state.y, state.z));
    }
}
