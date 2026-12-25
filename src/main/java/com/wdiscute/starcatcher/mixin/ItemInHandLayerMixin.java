package com.wdiscute.starcatcher.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.IrisCompat;
import com.wdiscute.starcatcher.fishentity.SCArmPoses;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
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
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void starcatcher$hideHeldFish(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext displayContext, HumanoidArm arm,
                                          PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci)
    {
        //hide in-hand item for held fish
        if (!SCConfig.ENABLE_FISH_HOLDING.get()) return;
        if (!(livingEntity instanceof Player)) return;
        if (!itemStack.is(SCTags.DISPLAYABLE_FISHES)) return;

        ci.cancel();
    }

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void starcatcher$rodTip(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext displayContext, HumanoidArm arm,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci)
    {
        if (!itemStack.is(SCTags.RODS)) return;
        if (!(((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> hm)) return;

        //skip the shaders shadow pass
        if (IrisCompat.isLoaded() && IrisCompat.isRenderingShadowPass()) return;

        HumanoidModel.ArmPose pose = hm.rightArmPose;
        if (arm == HumanoidArm.LEFT)
            pose = hm.leftArmPose;

        if (pose != SCArmPoses.HOLD_ROD)
        {
            SCArmPoses.ROD_TIPS.remove(livingEntity.getUUID());
            return;
        }

        boolean leftArm = arm == HumanoidArm.LEFT;

        //same transforms as the held item
        PoseStack ps = new PoseStack();
        ps.last().pose().set(poseStack.last().pose());
        hm.translateToHand(arm, ps);
        ps.mulPose(Axis.XP.rotationDegrees(-90.0F));
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        ps.translate((leftArm ? -1 : 1) / 16.0F, 0.125F, -0.625F);

        //rod model display transform
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(itemStack, livingEntity.level(), livingEntity, 0);
        model.applyTransform(displayContext, ps, leftArm);
        ps.translate(-0.5, -0.5, -0.5);

        //top right pixel of the rod sprite
        Vector3f tip = ps.last().pose().transformPosition(new Vector3f(14.5f / 16, 15.5f / 16, 0.5f));

        //undo the camera rotation
        tip.mul(RenderSystem.getInverseViewRotationMatrix());

        //camera relative to player relative
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float partialTick = Minecraft.getInstance().getFrameTime();
        Vec3 world = camera.add(tip.x, tip.y, tip.z);
        SCArmPoses.ROD_TIPS.put(livingEntity.getUUID(), world.subtract(livingEntity.getPosition(partialTick)));
    }
}
