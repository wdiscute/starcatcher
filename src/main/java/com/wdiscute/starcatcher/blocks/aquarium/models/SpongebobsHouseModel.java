package com.wdiscute.starcatcher.blocks.aquarium.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class SpongebobsHouseModel extends AquariumDecorationModel
{
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl("spongebobs_house"), "main");
    public static final ResourceLocation TEXTURE = Starcatcher.rl("textures/block/aquarium/spongebobs_house.png");

    private final ModelPart house;

    public SpongebobsHouseModel(ModelPart root)
    {
        this.house = root.getChild("house");
    }

    public static LayerDefinition createBodyLayer()
    {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition house = partdefinition.addOrReplaceChild("house", CubeListBuilder.create()
                .texOffs(36, 4).addBox(-4.0F, -4.9289F, -0.3993F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.01F))
                .texOffs(36, 10).addBox(-4.0F, -4.9289F, 8.8993F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.01F))
                .texOffs(0, 0).addBox(-4.5F, -8.0F, 0.25F, 9.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(0, 15).addBox(-4.0F, -1.0F, 0.75F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 24).addBox(-3.5F, -12.0F, 1.25F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(32, 44).addBox(-1.5F, -4.0F, -0.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(52, 22).addBox(-1.0F, -3.0F, -0.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, -4.75F));

        PartDefinition cube_r1 = house.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.0F, 1.9624F, 4.7094F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, -0.2182F));

        PartDefinition cube_r2 = house.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                .texOffs(18, 39).addBox(-4.0F, 1.1517F, 4.1493F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.01F))
                .texOffs(36, 32).addBox(-4.0F, 1.1517F, -5.1493F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, 0.0F));

        PartDefinition cube_r3 = house.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.0F, -1.1861F, 3.9549F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, 0.1309F));

        PartDefinition cube_r4 = house.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                .texOffs(36, 38).addBox(-4.0F, -2.2976F, 4.0956F, 8.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F))
                .texOffs(0, 43).addBox(-3.5F, -4.2776F, 4.0956F, 7.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, 0.3054F));

        PartDefinition cube_r5 = house.addOrReplaceChild("cube_r5", CubeListBuilder.create()
                .texOffs(16, 42).addBox(-3.5F, -4.2776F, -5.0956F, 7.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F))
                .texOffs(36, 35).addBox(-4.0F, -2.2976F, -5.0956F, 8.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, -0.3054F));

        PartDefinition cube_r6 = house.addOrReplaceChild("cube_r6", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-4.0F, -1.1861F, -4.9549F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, -0.1309F));

        PartDefinition cube_r7 = house.addOrReplaceChild("cube_r7", CubeListBuilder.create()
                .texOffs(18, 32).addBox(-4.0F, 1.9624F, -5.7094F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0805F, 4.75F, 0.0F, -1.5708F, 0.2182F));

        PartDefinition cube_r8 = house.addOrReplaceChild("cube_r8", CubeListBuilder.create()
                .texOffs(36, 41).addBox(-7.5F, -4.0F, -1.0F, 7.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.0F, -7.8776F, 9.5263F, 0.3054F, 0.0F, 0.0F));

        PartDefinition cube_r9 = house.addOrReplaceChild("cube_r9", CubeListBuilder.create()
                .texOffs(18, 36).addBox(-8.0F, -2.0F, -1.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.0F, -7.8967F, 9.5203F, 0.3054F, 0.0F, 0.0F));

        PartDefinition cube_r10 = house.addOrReplaceChild("cube_r10", CubeListBuilder.create()
                .texOffs(32, 15).addBox(-8.0F, -3.0F, -1.0F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -4.9289F, 9.8993F, 0.1309F, 0.0F, 0.0F));

        PartDefinition cube_r11 = house.addOrReplaceChild("cube_r11", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4.0F, -3.0F, -1.0F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 9.25F, -0.2182F, 0.0F, 0.0F));

        PartDefinition cube_r12 = house.addOrReplaceChild("cube_r12", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-7.5F, -4.0F, 0.0F, 7.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.0F, -7.8776F, -0.0263F, -0.3054F, 0.0F, 0.0F));

        PartDefinition cube_r13 = house.addOrReplaceChild("cube_r13", CubeListBuilder.create()
                .texOffs(36, 7).addBox(-8.0F, -2.0F, 0.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.0F, -7.8967F, -0.0203F, -0.3054F, 0.0F, 0.0F));

        PartDefinition cube_r14 = house.addOrReplaceChild("cube_r14", CubeListBuilder.create()
                .texOffs(28, 28).addBox(-8.0F, -3.0F, 0.0F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -4.9289F, -0.3993F, -0.1309F, 0.0F, 0.0F));

        PartDefinition cube_r15 = house.addOrReplaceChild("cube_r15", CubeListBuilder.create()
                .texOffs(28, 24).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, 0.2182F, 0.0F, 0.0F));

        PartDefinition window_1 = house.addOrReplaceChild("window_1", CubeListBuilder.create(), PartPose.offsetAndRotation(4.2242F, -2.7826F, 0.4533F, 0.1745F, -0.7854F, 0.0F));

        PartDefinition cube_r16 = window_1.addOrReplaceChild("cube_r16", CubeListBuilder.create()
                .texOffs(12, 49).addBox(-0.5F, -1.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
                .texOffs(40, 48).addBox(-0.5F, 0.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.248F, -0.0509F, 3.1416F, 1.5272F, -1.5708F));

        PartDefinition cube_r17 = window_1.addOrReplaceChild("cube_r17", CubeListBuilder.create()
                .texOffs(46, 47).addBox(3.8966F, -4.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(46, 44).addBox(3.8966F, -2.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(40, 44).addBox(3.7966F, -3.5689F, 1.5F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 2.7565F, 4.2404F, -1.5708F, 1.5272F, -1.5708F));

        PartDefinition window_2 = house.addOrReplaceChild("window_2", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.6216F, -6.7994F, 0.0694F, -0.1314F, 0.0865F, -0.0114F));

        PartDefinition cube_r18 = window_2.addOrReplaceChild("cube_r18", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-0.5F, -1.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
                .texOffs(30, 49).addBox(-0.5F, 0.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.248F, -0.0509F, 3.1416F, 1.5272F, -1.5708F));

        PartDefinition cube_r19 = window_2.addOrReplaceChild("cube_r19", CubeListBuilder.create()
                .texOffs(24, 49).addBox(3.8966F, -4.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(18, 49).addBox(3.8966F, -2.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(16, 45).addBox(3.7966F, -3.5689F, 1.5F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 2.7565F, 4.2404F, -1.5708F, 1.5272F, -1.5708F));

        PartDefinition window_3 = house.addOrReplaceChild("window_3", CubeListBuilder.create(), PartPose.offsetAndRotation(2.6216F, -6.7994F, 9.4306F, 0.1314F, 0.0865F, 0.0114F));

        PartDefinition cube_r20 = window_3.addOrReplaceChild("cube_r20", CubeListBuilder.create()
                .texOffs(50, 19).addBox(-0.5F, -1.5F, -0.75F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
                .texOffs(50, 16).addBox(-0.5F, 0.5F, -0.75F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.248F, 0.0509F, -3.1416F, 1.5272F, 1.5708F));

        PartDefinition cube_r21 = window_3.addOrReplaceChild("cube_r21", CubeListBuilder.create()
                .texOffs(50, 13).addBox(-4.8966F, -4.0689F, -3.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(6, 50).addBox(-4.8966F, -2.0689F, -3.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(22, 45).addBox(-4.7966F, -3.5689F, -3.5F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 2.7565F, -4.2404F, 1.5708F, 1.5272F, 1.5708F));

        PartDefinition chimney = house.addOrReplaceChild("chimney", CubeListBuilder.create()
                .texOffs(36, 13).addBox(-1.152F, 0.0069F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(40, 13).addBox(-0.152F, 0.0069F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offset(5.402F, -9.0069F, 1.75F));

        PartDefinition cube_r22 = chimney.addOrReplaceChild("cube_r22", CubeListBuilder.create()
                .texOffs(12, 46).addBox(0.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.152F, 0.0069F, -0.5F, 0.0F, 0.0F, -0.0436F));

        PartDefinition top = house.addOrReplaceChild("top", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r23 = top.addOrReplaceChild("cube_r23", CubeListBuilder.create()
                .texOffs(18, 52).addBox(-1.5F, -15.3232F, -0.3738F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.75F, 2.8798F, -0.7854F, -3.1416F));

        PartDefinition cube_r24 = top.addOrReplaceChild("cube_r24", CubeListBuilder.create()
                .texOffs(46, 27).addBox(-1.5F, -16.2382F, -0.691F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.75F, 0.0F, -1.5708F, -0.2618F));

        PartDefinition cube_r25 = top.addOrReplaceChild("cube_r25", CubeListBuilder.create()
                .texOffs(46, 23).addBox(-1.5F, -4.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -12.0F, 7.25F, -0.2618F, 0.0F, 0.0F));

        PartDefinition cube_r26 = top.addOrReplaceChild("cube_r26", CubeListBuilder.create()
                .texOffs(12, 52).addBox(-1.5F, -3.0F, 0.0F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 6.75F, -0.2618F, -0.7854F, 0.0F));

        PartDefinition cube_r27 = top.addOrReplaceChild("cube_r27", CubeListBuilder.create()
                .texOffs(6, 46).addBox(-1.5F, -16.2382F, 0.691F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.75F, 0.0F, -1.5708F, 0.2618F));

        PartDefinition cube_r28 = top.addOrReplaceChild("cube_r28", CubeListBuilder.create()
                .texOffs(36, 51).addBox(-1.5F, -15.3232F, 0.3738F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.75F, -2.8798F, -0.7854F, 3.1416F));

        PartDefinition cube_r29 = top.addOrReplaceChild("cube_r29", CubeListBuilder.create()
                .texOffs(52, 25).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, -12.0F, 6.25F, -0.2618F, 0.7854F, 0.0F));

        PartDefinition cube_r30 = top.addOrReplaceChild("cube_r30", CubeListBuilder.create()
                .texOffs(24, 52).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, -12.0F, 3.25F, 0.2618F, 0.7854F, 0.0F));

        PartDefinition cube_r31 = top.addOrReplaceChild("cube_r31", CubeListBuilder.create()
                .texOffs(42, 51).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, -12.0F, 6.25F, -0.2618F, -0.7854F, 0.0F));

        PartDefinition cube_r32 = top.addOrReplaceChild("cube_r32", CubeListBuilder.create()
                .texOffs(28, 45).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, -12.0F, 3.25F, 0.2618F, -0.7854F, 0.0F));

        PartDefinition cube_r33 = top.addOrReplaceChild("cube_r33", CubeListBuilder.create()
                .texOffs(46, 50).addBox(-1.5F, -3.0F, 0.0F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -12.0F, 2.75F, 0.2618F, -0.7854F, 0.0F));

        PartDefinition cube_r34 = top.addOrReplaceChild("cube_r34", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-1.5F, -4.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -12.0F, 2.25F, 0.2618F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public ResourceLocation getTexture()
    {
        return TEXTURE;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color)
    {
        house.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
