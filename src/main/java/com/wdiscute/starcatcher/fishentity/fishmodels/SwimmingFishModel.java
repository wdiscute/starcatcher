package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public abstract class SwimmingFishModel extends EntityModel<FishEntityRenderState>
{
    ModelPart fish;
    ModelPart tail;
    List<ModelPart> fins = new ArrayList<>();
    List<ModelPart> oppositeFins = new ArrayList<>();

    public SwimmingFishModel(ModelPart root)
    {
        super(root);
    }

    @Override
    public void setupAnim(FishEntityRenderState state)
    {
        super.setupAnim(state);

        float speed = 0.6f;
        float amount = 1;

        //flops faster out of water
        if (state.flopping)
        {
            speed = 1.2f;
            amount = 1.5f;
        }

        animate(state.swimTime, speed, amount);
    }

    public void animate(float time, float speed, float amount)
    {
        //body sway
        fish.yRot = amount * 0.1f * Mth.sin(speed * time);

        //tail
        tail.yRot = tail.getInitialPose().yRot() - amount * 0.45f * Mth.sin(speed * time);

        //fins
        for (ModelPart fin : fins)
            fin.yRot = fin.getInitialPose().yRot() + 0.3f * Mth.sin(speed * time + 1);

        for (ModelPart fin : oppositeFins)
            fin.yRot = fin.getInitialPose().yRot() - 0.3f * Mth.sin(speed * time + 1);
    }
}
