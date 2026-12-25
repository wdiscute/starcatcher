package com.wdiscute.starcatcher.fishentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.SCTags;
import dev.ftb.mods.ftbteams.api.event.PlayerLoggedInAfterTeamEvent;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class HeldFishLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>
{
    public HeldFishLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models)
    {
        super(parent);
        FishRenderer.createMap(models);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch)
    {
        if (!SCConfig.ENABLE_FISH_HOLDING.get()) return;

        for (InteractionHand hand : InteractionHand.values())
        {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(SCTags.DISPLAYABLE_FISHES))
                continue;

            HumanoidArm mainArm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();

            ModelPart arm = mainArm == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;
            boolean modelOnRight = mainArm == HumanoidArm.RIGHT;

            ps.pushPose();
            arm.translateAndRotate(ps);
            SCArmPoses.ArmsUp armsUp = SCArmPoses.getArmsUp(mainArm, player.getMainHandItem(), player.getOffhandItem());

            float scale = SCDataComponents.getOrDefault(
                    stack, SCDataComponents.CAUGHT_FISH_INFO,
                    CaughtFishInfo.AVERAGE
            ).getScale();

            ps.translate(0, -0.35 + scale * 0.2, 0);

            ps.translate(0, 1, 0);
            ps.mulPose(Axis.YN.rotationDegrees(180));
            ps.mulPose(Axis.XN.rotationDegrees(180));

            if (armsUp == SCArmPoses.ArmsUp.BOTH_ARMS)
                ps.translate(modelOnRight ? -0.3f : 0.3f, 0, 0);

            ps.mulPose(Axis.YP.rotationDegrees(90));

            if (armsUp == SCArmPoses.ArmsUp.BOTH_SPLIT)
                ps.mulPose(Axis.YP.rotationDegrees(90));

            ps.scale(scale, scale, scale);

            ps.translate(0, -1, 0);

            FishRenderer.renderFishFromItem(stack, buffer, ps, packedLight, OverlayTexture.NO_OVERLAY, 0);
            ps.popPose();
        }
    }
}
