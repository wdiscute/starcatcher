package com.wdiscute.starcatcher.blocks.aquarium.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class SquidwardsHouseModel extends AquariumDecorationModel
{
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl("squidwards_house"), "main");
    public static final ResourceLocation TEXTURE = Starcatcher.rl("textures/block/aquarium/squidwards_house.png");

    private final ModelPart house;

    public SquidwardsHouseModel(ModelPart root)
    {
        this.house = root.getChild("house");
    }

    public static LayerDefinition createBodyLayer()
    {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition house = partdefinition.addOrReplaceChild("house", CubeListBuilder.create()
                .texOffs(18, 24).addBox(-4.0F, -7.4858F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(18, 33).addBox(-4.0F, 6.9142F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(36, 42).addBox(-2.0F, 3.0142F, -4.25F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.9858F, 0.0F));

        PartDefinition cube_r1 = house.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-4.6466F, -7.8189F, -4.0F, 1.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -0.25F, 1.5708F, 1.5272F, 1.5708F));

        PartDefinition cube_r2 = house.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                .texOffs(18, 42).addBox(4.6466F, -4.8189F, -4.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(36, 0).addBox(3.6466F, -7.8189F, -4.0F, 1.0F, 11.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(8, 48).addBox(3.6466F, 3.1811F, -4.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, -1.5708F, 1.5272F, -1.5708F));

        PartDefinition cube_r3 = house.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                .texOffs(50, 40).addBox(3.6466F, 3.1811F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 0.0F, 0.25F, -1.5708F, 1.5272F, -1.5708F));

        PartDefinition cube_r4 = house.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                .texOffs(44, 19).addBox(-4.6466F, 3.1811F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.25F, -1.5708F, -1.5272F, 1.5708F));

        PartDefinition cube_r5 = house.addOrReplaceChild("cube_r5", CubeListBuilder.create()
                .texOffs(36, 48).addBox(-4.6466F, 3.1811F, -4.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, -1.5708F, -1.5272F, 1.5708F));

        PartDefinition cube_r6 = house.addOrReplaceChild("cube_r6", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -16.0F, 1.0F, 1.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.75F, 8.0142F, -5.0F, 0.0F, 0.0F, 0.0436F));

        PartDefinition cube_r7 = house.addOrReplaceChild("cube_r7", CubeListBuilder.create()
                .texOffs(0, 24).addBox(0.0F, -16.0F, 1.0F, 1.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.75F, 8.0142F, -5.0F, 0.0F, 0.0F, -0.0436F));

        PartDefinition cube_r8 = house.addOrReplaceChild("cube_r8", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.0F, -6.0F, 0.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.4873F, 1.9763F, -1.0F, 0.0F, 0.0F, 0.0349F));

        PartDefinition cube_r9 = house.addOrReplaceChild("cube_r9", CubeListBuilder.create()
                .texOffs(46, 42).addBox(-1.0F, -6.0F, 0.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.4873F, 1.9763F, -1.0F, 0.0F, 0.0F, -0.0349F));

        PartDefinition l_eye = house.addOrReplaceChild("l_eye", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r10 = l_eye.addOrReplaceChild("cube_r10", CubeListBuilder.create()
                .texOffs(42, 21).addBox(-0.5F, -1.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
                .texOffs(36, 21).addBox(-0.5F, 0.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(2.5F, -2.5085F, -4.0413F, 3.1416F, 1.5272F, -1.5708F));

        PartDefinition cube_r11 = l_eye.addOrReplaceChild("cube_r11", CubeListBuilder.create()
                .texOffs(50, 34).addBox(3.8966F, -4.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(50, 31).addBox(3.8966F, -2.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, -1.5708F, 1.5272F, -1.5708F));

        PartDefinition r_eye = house.addOrReplaceChild("r_eye", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r12 = r_eye.addOrReplaceChild("cube_r12", CubeListBuilder.create()
                .texOffs(50, 28).addBox(-0.5F, -1.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
                .texOffs(50, 25).addBox(-0.5F, 0.5F, -1.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(-2.5F, -2.5085F, -4.0413F, 3.1416F, -1.5272F, 1.5708F));

        PartDefinition cube_r13 = r_eye.addOrReplaceChild("cube_r13", CubeListBuilder.create()
                .texOffs(46, 50).addBox(-4.8966F, -4.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(50, 37).addBox(-4.8966F, -2.0689F, 1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, -1.5708F, -1.5272F, 1.5708F));

        PartDefinition nose = house.addOrReplaceChild("nose", CubeListBuilder.create(), PartPose.offset(8.0F, 8.0142F, -8.0F));

        PartDefinition cube_r14 = nose.addOrReplaceChild("cube_r14", CubeListBuilder.create()
                .texOffs(36, 19).addBox(-1.5F, 5.0F, -1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(50, 19).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, -12.0F, 4.25F, -0.1309F, 0.0F, 0.0F));

        PartDefinition cube_r15 = nose.addOrReplaceChild("cube_r15", CubeListBuilder.create()
                .texOffs(42, 48).addBox(0.0F, -5.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(-9.5F, -7.1733F, 2.6059F, -0.1302F, 0.0136F, 0.1038F));

        PartDefinition cube_r16 = nose.addOrReplaceChild("cube_r16", CubeListBuilder.create()
                .texOffs(14, 48).addBox(-1.0F, -5.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(-6.5F, -7.1733F, 2.6059F, -0.1302F, -0.0136F, -0.1038F));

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
