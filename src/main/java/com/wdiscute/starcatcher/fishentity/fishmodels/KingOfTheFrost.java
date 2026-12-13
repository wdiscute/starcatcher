package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.Utils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class KingOfTheFrost<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "king_of_the_frost";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public KingOfTheFrost(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition octopus = partdefinition.addOrReplaceChild("octopus", CubeListBuilder.create(), PartPose.offset(0.0F, 18.5F, -0.7F));
		PartDefinition body = octopus.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-3.0F, -2.0F, 0.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 20).addBox(-3.0F, -4.0F, -0.25F, 6.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(32, 32).addBox(2.02F, -3.5F, -0.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)).texOffs(16, 34).addBox(-3.02F, -3.5F, -0.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, -2.3F, -0.1745F, 0.0F, 0.0F));
		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 38).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.75F, -1.5F, 1.5F, -0.0154F, -0.1739F, 0.0886F));
		PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(38, 0).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.75F, -1.5F, 1.5F, -0.0154F, 0.1739F, -0.0886F));
		PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(24, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.25F, 3.0F, -0.7854F, 0.0F, 0.0F));
		PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.0F, 0.0F, 7.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, 1.75F, 0.0873F, 0.0F, 0.0F));
		PartDefinition l_arm1 = octopus.addOrReplaceChild("l_arm1", CubeListBuilder.create().texOffs(20, 20).addBox(0.0F, 0.0F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, -0.3F, -0.9163F, -0.1745F, 0.0F));
		PartDefinition seg2_l_arm1 = l_arm1.addOrReplaceChild("seg2_l_arm1", CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 3.0F, -1.0F, -0.5993F, -0.1321F, -0.1741F));
		PartDefinition seg3_l_arm1 = seg2_l_arm1.addOrReplaceChild("seg3_l_arm1", CubeListBuilder.create().texOffs(24, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.1324F, -0.0113F, -0.2616F));
		PartDefinition seg4_l_arm1 = seg3_l_arm1.addOrReplaceChild("seg4_l_arm1", CubeListBuilder.create().texOffs(16, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.104F, -0.0934F, -0.5603F));
		PartDefinition l_arm2 = octopus.addOrReplaceChild("l_arm2", CubeListBuilder.create().texOffs(24, 12).addBox(0.0F, 0.0F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.0F, 3.5F, 0.7F, -0.139F, 0.1059F, -0.9237F));
		PartDefinition seg2_l_arm2 = l_arm2.addOrReplaceChild("seg2_l_arm2", CubeListBuilder.create().texOffs(30, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 3.0F, -1.0F, -0.218F, 0.0094F, -0.6119F));
		PartDefinition seg3_l_arm2 = seg2_l_arm2.addOrReplaceChild("seg3_l_arm2", CubeListBuilder.create().texOffs(0, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.258F, 0.045F, 0.1251F));
		PartDefinition seg4_l_arm2 = seg3_l_arm2.addOrReplaceChild("seg4_l_arm2", CubeListBuilder.create().texOffs(4, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.5668F, 0.0234F, -0.1377F));
		PartDefinition l_arm3 = octopus.addOrReplaceChild("l_arm3", CubeListBuilder.create().texOffs(20, 25).addBox(0.0F, 0.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.0F, 3.5F, 0.7F, 0.139F, -0.1059F, -0.9237F));
		PartDefinition seg2_l_arm3 = l_arm3.addOrReplaceChild("seg2_l_arm3", CubeListBuilder.create().texOffs(30, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 3.0F, 1.0F, 0.218F, -0.0094F, -0.6119F));
		PartDefinition seg3_l_arm3 = seg2_l_arm3.addOrReplaceChild("seg3_l_arm3", CubeListBuilder.create().texOffs(8, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.258F, -0.045F, 0.1251F));
		PartDefinition seg4_l_arm3 = seg3_l_arm3.addOrReplaceChild("seg4_l_arm3", CubeListBuilder.create().texOffs(12, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.5668F, -0.0234F, -0.1377F));
		PartDefinition l_arm4 = octopus.addOrReplaceChild("l_arm4", CubeListBuilder.create().texOffs(0, 26).addBox(0.0F, 0.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, 1.7F, 0.9163F, 0.1745F, 0.0F));
		PartDefinition seg2_l_arm4 = l_arm4.addOrReplaceChild("seg2_l_arm4", CubeListBuilder.create().texOffs(16, 30).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 3.0F, 1.0F, 0.5993F, 0.1321F, -0.1741F));
		PartDefinition seg3_l_arm4 = seg2_l_arm4.addOrReplaceChild("seg3_l_arm4", CubeListBuilder.create().texOffs(32, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1324F, 0.0113F, -0.2616F));
		PartDefinition seg4_l_arm4 = seg3_l_arm4.addOrReplaceChild("seg4_l_arm4", CubeListBuilder.create().texOffs(36, 16).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.104F, 0.0934F, -0.5603F));
		PartDefinition r_arm1 = octopus.addOrReplaceChild("r_arm1", CubeListBuilder.create().texOffs(8, 26).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, -0.3F, -0.9163F, 0.1745F, 0.0F));
		PartDefinition seg2_r_arm1 = r_arm1.addOrReplaceChild("seg2_r_arm1", CubeListBuilder.create().texOffs(0, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 3.0F, -1.0F, -0.5993F, 0.1321F, 0.1741F));
		PartDefinition seg3_r_arm1 = seg2_r_arm1.addOrReplaceChild("seg3_r_arm1", CubeListBuilder.create().texOffs(36, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.1324F, 0.0113F, 0.2616F));
		PartDefinition seg4_r_arm1 = seg3_r_arm1.addOrReplaceChild("seg4_r_arm1", CubeListBuilder.create().texOffs(22, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.104F, 0.0934F, 0.5603F));
		PartDefinition r_arm2 = octopus.addOrReplaceChild("r_arm2", CubeListBuilder.create().texOffs(28, 17).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.0F, 3.5F, 0.7F, -0.139F, -0.1059F, 0.9237F));
		PartDefinition seg2_r_arm2 = r_arm2.addOrReplaceChild("seg2_r_arm2", CubeListBuilder.create().texOffs(8, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 3.0F, -1.0F, -0.218F, -0.0094F, 0.6119F));
		PartDefinition seg3_r_arm2 = seg2_r_arm2.addOrReplaceChild("seg3_r_arm2", CubeListBuilder.create().texOffs(36, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.258F, -0.045F, -0.1251F));
		PartDefinition seg4_r_arm2 = seg3_r_arm2.addOrReplaceChild("seg4_r_arm2", CubeListBuilder.create().texOffs(36, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.5668F, -0.0234F, 0.1377F));
		PartDefinition r_arm3 = octopus.addOrReplaceChild("r_arm3", CubeListBuilder.create().texOffs(28, 22).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.0F, 3.5F, 0.7F, 0.139F, 0.1059F, 0.9237F));
		PartDefinition seg2_r_arm3 = r_arm3.addOrReplaceChild("seg2_r_arm3", CubeListBuilder.create().texOffs(32, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 3.0F, 1.0F, 0.218F, 0.0094F, 0.6119F));
		PartDefinition seg3_r_arm3 = seg2_r_arm3.addOrReplaceChild("seg3_r_arm3", CubeListBuilder.create().texOffs(26, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.258F, 0.045F, -0.1251F));
		PartDefinition seg4_r_arm3 = seg3_r_arm3.addOrReplaceChild("seg4_r_arm3", CubeListBuilder.create().texOffs(36, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.5668F, 0.0234F, 0.1377F));
		PartDefinition r_arm4 = octopus.addOrReplaceChild("r_arm4", CubeListBuilder.create().texOffs(28, 27).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, 1.7F, 0.9163F, -0.1745F, 0.0F));
		PartDefinition seg2_r_arm4 = r_arm4.addOrReplaceChild("seg2_r_arm4", CubeListBuilder.create().texOffs(24, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 3.0F, 1.0F, 0.5993F, -0.1321F, 0.1741F));
		PartDefinition seg3_r_arm4 = seg2_r_arm4.addOrReplaceChild("seg3_r_arm4", CubeListBuilder.create().texOffs(36, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1324F, -0.0113F, 0.2616F));
		PartDefinition seg4_r_arm4 = seg3_r_arm4.addOrReplaceChild("seg4_r_arm4", CubeListBuilder.create().texOffs(16, 37).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.104F, -0.0934F, 0.5603F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int i1, int i2)
	{
		root.render(poseStack, vertexConsumer, i, i1, i2);
	}

	@Override
	public void setupAnim(T fishEntity, float v, float v1, float v2, float v3, float v4)
	{

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
	{
		renderToBuffer(poseStack, buffer, packedLight, packedOverlay, Utils.toColorF(red, green, blue, alpha));
	}
}
