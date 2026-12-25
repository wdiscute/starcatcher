package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.wdiscute.starcatcher.fishentity.FishEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public abstract class SwimmingFishModel<T extends Entity> extends EntityModel<T>
{
    ModelPart fish;
    ModelPart tail;
    List<ModelPart> fins = new ArrayList<>();
    List<ModelPart> oppositeFins = new ArrayList<>();

    @Override
    public void setupAnim(T fishEntity, float v, float v1, float v2, float v3, float v4)
    {
        float speed = 0.6f;
        float amount = 1;

        //flops faster out of water
        if (!fishEntity.isInWater())
        {
            speed = 1.2f;
            amount = 1.5f;
        }

        //swim time, slower when still
        float time = v2;
        if (fishEntity instanceof FishEntity fe)
            time = Mth.lerp(v2 - fe.tickCount, fe.swimTimeO, fe.swimTime);

        animate(time, speed, amount);
    }

    public void animate(float time, float speed, float amount)
    {
        //body sway
        fish.yRot = amount * 0.1f * Mth.sin(speed * time);

        //tail
        tail.yRot = tail.getInitialPose().yRot - amount * 0.45f * Mth.sin(speed * time);

        //fins
        for (ModelPart fin : fins)
            fin.yRot = fin.getInitialPose().yRot + 0.3f * Mth.sin(speed * time + 1);

        for (ModelPart fin : oppositeFins)
            fin.yRot = fin.getInitialPose().yRot - 0.3f * Mth.sin(speed * time + 1);
    }
}
