package com.wdiscute.starcatcher.fishentity;

import com.wdiscute.starcatcher.SCTags;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public interface SCArmPoses
{
    //rod tip of players in the two handed rod pose, relative to the player
    Map<UUID, Vec3> ROD_TIPS = new HashMap<>();

    static void register()
    {

    }

    EnumProxy<HumanoidModel.ArmPose> HOLD_ABOVE_HEAD = new EnumProxy<>(
            HumanoidModel.ArmPose.class,
            false, // twoHanded
            false, // affectsOffhandPose
            (IArmPoseTransformer) SCArmPoses::applyHoldAboveHead
    );

    EnumProxy<HumanoidModel.ArmPose> HOLD_ROD = new EnumProxy<>(
            HumanoidModel.ArmPose.class,
            false, // twoHanded
            false, // affectsOffhandPose
            (IArmPoseTransformer) SCArmPoses::applyHoldRod
    );

    enum ArmsUp
    {
        BOTH_ARMS,
        LEFT,
        RIGHT,
        BOTH_SPLIT
    }

    static ArmsUp getArmsUp(HumanoidArm mainArm, ItemStack main, ItemStack off)
    {
        if(main.is(SCTags.DISPLAYABLE_FISHES) && off.is(SCTags.DISPLAYABLE_FISHES))
            return ArmsUp.BOTH_SPLIT;

        if (mainArm == HumanoidArm.RIGHT)
        {
            if (main.is(SCTags.DISPLAYABLE_FISHES))
            {
                if (off.isEmpty())
                    return ArmsUp.BOTH_ARMS;

                return ArmsUp.RIGHT;
            }
            else
            {
                if (off.is(SCTags.DISPLAYABLE_FISHES))
                {
                    if (main.isEmpty())
                        return ArmsUp.BOTH_ARMS;
                    else
                        return ArmsUp.LEFT;
                }
            }
        }
        else
        {
            if (main.is(SCTags.DISPLAYABLE_FISHES))
            {
                if (off.isEmpty())
                    return ArmsUp.BOTH_ARMS;

                return ArmsUp.LEFT;
            }
            else
            {
                if (off.is(SCTags.DISPLAYABLE_FISHES))
                {
                    if (main.isEmpty())
                        return ArmsUp.BOTH_ARMS;
                    else
                        return ArmsUp.RIGHT;
                }

            }
        }

        return ArmsUp.BOTH_SPLIT;
    }

    static void applyHoldAboveHead(HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm)
    {
        ItemStack main = state.mainArm == HumanoidArm.RIGHT ? state.rightHandItemStack : state.leftHandItemStack;
        ItemStack off = state.mainArm == HumanoidArm.RIGHT ? state.leftHandItemStack : state.rightHandItemStack;

        switch (getArmsUp(state.mainArm, main, off))
        {
            case BOTH_ARMS, BOTH_SPLIT ->
            {
                model.rightArm.xRot = -(float) Math.PI * 0.95F;
                model.rightArm.yRot = 0.0F;
                model.rightArm.zRot = 0.0F;

                model.leftArm.xRot = -(float) Math.PI * 0.95F;
                model.leftArm.yRot = 0.0F;
                model.leftArm.zRot = 0.0F;
            }

            case LEFT ->
            {
                model.leftArm.xRot = -(float) Math.PI * 0.95F;
                model.leftArm.yRot = 0.0F;
                model.leftArm.zRot = 0.0F;
            }

            case RIGHT ->
            {
                model.rightArm.xRot = -(float) Math.PI * 0.95F;
                model.rightArm.yRot = 0.0F;
                model.rightArm.zRot = 0.0F;
            }
        }
    }

    static void applyHoldRod(HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm)
    {
        //no swing twist
        model.body.yRot = 0.0F;
        model.rightArm.x = -5.0F;
        model.rightArm.z = 0.0F;
        model.leftArm.x = 5.0F;
        model.leftArm.z = 0.0F;

        //sharp pull up on swing, fast up and slower back down
        float pull = 0;
        if (state.swingAnimation > 0)
            pull = Mth.sin(Mth.sqrt(state.swingAnimation) * (float) Math.PI);

        //30 degrees at the top of the pull
        float raise = pull * (float) Math.toRadians(30);

        ModelPart rodArm = model.rightArm;
        ModelPart otherArm = model.leftArm;
        float side = 1;
        if (arm == HumanoidArm.LEFT)
        {
            rodArm = model.leftArm;
            otherArm = model.rightArm;
            side = -1;
        }

        //rod arm forward and slightly in
        rodArm.xRot = -0.8F - raise;
        rodArm.yRot = -0.3F * side;
        rodArm.zRot = -0.25F * side;

        //other arm across the body, hand on the rod handle
        otherArm.xRot = -0.8F - raise;
        otherArm.yRot = 0.6F * side;
        otherArm.zRot = 0.32F * side;
    }
}
