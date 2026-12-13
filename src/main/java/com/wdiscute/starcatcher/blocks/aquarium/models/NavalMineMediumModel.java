package com.wdiscute.starcatcher.blocks.aquarium.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class NavalMineMediumModel extends AquariumDecorationModel
{
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl("naval_mine_m"), "main");
    public static final ResourceLocation TEXTURE = Starcatcher.rl("textures/block/aquarium/naval_mine.png");

    private final ModelPart chain;
    private final ModelPart mine;

    public NavalMineMediumModel(ModelPart root)
    {
        this.chain = root.getChild("chain");
        this.mine = root.getChild("mine");
    }

    public static LayerDefinition createBodyLayer()
    {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition chain = partdefinition.addOrReplaceChild("chain", CubeListBuilder.create()
                .texOffs(10, 18).addBox(-2.75F, 2.5F, 1.25F, 3.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(1.25F, 13.4688F, -1.25F));

        PartDefinition cube_r1 = chain.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(16, 21).addBox(-1.5F, -7.0F, 0.0F, 3.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.25F, 9.5F, 1.25F, 0.0F, -1.5708F, 0.0F));

        PartDefinition mine = partdefinition.addOrReplaceChild("mine", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.25F, -2.4687F, -0.75F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 0).addBox(-4.25F, -2.4687F, -0.75F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 8).addBox(0.75F, -2.4687F, -0.75F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 8).addBox(-3.25F, -3.4687F, -0.75F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(22, 21).addBox(-4.25F, -3.4687F, -0.25F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 23).addBox(0.75F, -3.4687F, -0.25F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(22, 25).addBox(0.75F, 1.5313F, -0.25F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(26, 0).addBox(-4.25F, 1.5313F, -0.25F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(26, 19).addBox(-2.75F, -3.4687F, -1.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(30, 25).addBox(-2.75F, 1.5313F, -1.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(30, 21).addBox(-2.75F, -3.4687F, 3.25F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(30, 23).addBox(-2.75F, 1.5313F, 3.25F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 13).addBox(-3.25F, 1.5313F, -0.75F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 16).addBox(-3.25F, -2.4687F, -1.75F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(30, 33).addBox(0.75F, -1.9687F, -1.75F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 34).addBox(-4.25F, -1.9687F, -1.75F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(34, 0).addBox(-4.25F, -1.9687F, 3.25F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(34, 4).addBox(0.75F, -1.9687F, 3.25F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 18).addBox(-3.25F, -2.4687F, 3.25F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 35).addBox(-1.75F, 2.0313F, 0.75F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.25F, 15.4688F, -1.25F));

        PartDefinition horn1 = mine.addOrReplaceChild("horn1", CubeListBuilder.create()
                .texOffs(26, 13).addBox(-9.0F, -6.25F, 7.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(34, 8).addBox(-8.5F, -8.0F, 7.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(6.75F, 2.5313F, -6.75F));

        PartDefinition horn2 = mine.addOrReplaceChild("horn2", CubeListBuilder.create()
                .texOffs(24, 29).addBox(-11.25F, -4.0F, 7.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(18, 32).addBox(-13.0F, -3.5F, 7.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(6.75F, 2.5313F, -6.75F));

        PartDefinition horn3 = mine.addOrReplaceChild("horn3", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-5.75F, -4.0F, 7.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(24, 33).addBox(-5.0F, -3.5F, 7.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(6.75F, 2.5313F, -6.75F));

        PartDefinition horn4 = mine.addOrReplaceChild("horn4", CubeListBuilder.create()
                .texOffs(30, 27).addBox(-9.0F, -4.0F, 4.75F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(30, 30).addBox(-8.5F, -3.5F, 3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.75F, 2.5313F, -6.75F));

        PartDefinition horn5 = mine.addOrReplaceChild("horn5", CubeListBuilder.create()
                .texOffs(6, 32).addBox(-9.0F, -4.0F, 10.25F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(12, 32).addBox(-8.5F, -3.5F, 11.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.75F, 2.5313F, -6.75F));

        PartDefinition horn6 = mine.addOrReplaceChild("horn6", CubeListBuilder.create()
                .texOffs(26, 4).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(34, 33).addBox(-0.5F, -2.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2973F, -2.4981F, -0.7974F, 0.6847F, -0.4205F, -1.1071F));

        PartDefinition horn7 = mine.addOrReplaceChild("horn7", CubeListBuilder.create()
                .texOffs(26, 7).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(4, 35).addBox(-0.5F, -2.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.7973F, -2.4981F, -0.7974F, 0.6847F, 0.4205F, 1.1071F));

        PartDefinition horn8 = mine.addOrReplaceChild("horn8", CubeListBuilder.create()
                .texOffs(8, 26).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(8, 35).addBox(-0.5F, -2.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.7973F, -2.4981F, 3.2974F, -0.6847F, -0.4205F, 1.1071F));

        PartDefinition horn9 = mine.addOrReplaceChild("horn9", CubeListBuilder.create()
                .texOffs(26, 10).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(12, 35).addBox(-0.5F, -2.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2973F, -2.4981F, 3.2974F, -0.6847F, 0.4205F, -1.1071F));

        PartDefinition horn10 = mine.addOrReplaceChild("horn10", CubeListBuilder.create()
                .texOffs(26, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(34, 11).addBox(-0.5F, 0.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2973F, 1.5606F, -0.7974F, -0.6847F, -0.4205F, 1.1071F));

        PartDefinition horn11 = mine.addOrReplaceChild("horn11", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(34, 14).addBox(-0.5F, 0.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.7973F, 1.5606F, -0.7974F, -0.6847F, 0.4205F, -1.1071F));

        PartDefinition horn12 = mine.addOrReplaceChild("horn12", CubeListBuilder.create()
                .texOffs(8, 29).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(34, 17).addBox(-0.5F, 0.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.7973F, 1.5606F, 3.2974F, 0.6847F, -0.4205F, -1.1071F));

        PartDefinition horn13 = mine.addOrReplaceChild("horn13", CubeListBuilder.create()
                .texOffs(16, 29).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(18, 34).addBox(-0.5F, 0.75F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2973F, 1.5606F, 3.2974F, 0.6847F, 0.4205F, 1.1071F));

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
        chain.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        mine.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
