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

public class Cogtopus<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "cogtopus";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public Cogtopus(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition octopus = partdefinition.addOrReplaceChild("octopus", CubeListBuilder.create(), PartPose.offset(0.0F, 19.5F, 0.3F));
		PartDefinition body = octopus.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 10).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 16).addBox(-2.0F, -4.0F, -0.25F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(28, 26).addBox(1.02F, -3.5F, 0.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.01F)).texOffs(16, 29).addBox(-2.02F, -3.5F, 0.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 3.5F, -2.3F, -0.1745F, 0.0F, 0.0F));
		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(24, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.75F, -1.5F, 1.5F, -0.0154F, -0.1739F, 0.0886F));
		PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(28, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.75F, -1.5F, 1.5F, -0.0154F, 0.1739F, -0.0886F));
		PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(20, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, 2.0F, -0.7854F, 0.0F, 0.0F));
		PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.5F, 1.75F, 0.0873F, 0.0F, 0.0F));
		PartDefinition valve = mantle.addOrReplaceChild("valve", CubeListBuilder.create().texOffs(28, 28).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 10).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 13).addBox(1.0F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 16).addBox(-2.0F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 19).addBox(-1.0F, -1.75F, 1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 21).addBox(-1.0F, -1.75F, -2.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 3.25F));
		PartDefinition l_arm1 = octopus.addOrReplaceChild("l_arm1", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.2953F, 3.1033F, -1.5129F, -0.9599F, -0.1309F, 0.0F));
		PartDefinition seg2_l_arm1 = l_arm1.addOrReplaceChild("seg2_l_arm1", CubeListBuilder.create().texOffs(4, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 2.0F, -0.5F, -0.5074F, -0.149F, -0.2161F));
		PartDefinition seg3_l_arm1 = seg2_l_arm1.addOrReplaceChild("seg3_l_arm1", CubeListBuilder.create().texOffs(28, 6).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.082F, -0.0298F, -0.3478F));
		PartDefinition seg4_l_arm1 = seg3_l_arm1.addOrReplaceChild("seg4_l_arm1", CubeListBuilder.create().texOffs(8, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition l_arm2 = octopus.addOrReplaceChild("l_arm2", CubeListBuilder.create().texOffs(12, 22).addBox(0.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.2129F, 3.1033F, -0.5953F, -0.1074F, 0.0749F, -0.964F));
		PartDefinition seg2_l_arm2 = l_arm2.addOrReplaceChild("seg2_l_arm2", CubeListBuilder.create().texOffs(22, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 2.0F, -0.5F, -0.2608F, 0.0226F, -0.5266F));
		PartDefinition seg3_l_arm2 = seg2_l_arm2.addOrReplaceChild("seg3_l_arm2", CubeListBuilder.create().texOffs(22, 16).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.3491F, 0.0F, -0.0873F));
		PartDefinition seg4_l_arm2 = seg3_l_arm2.addOrReplaceChild("seg4_l_arm2", CubeListBuilder.create().texOffs(22, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition l_arm3 = octopus.addOrReplaceChild("l_arm3", CubeListBuilder.create().texOffs(22, 22).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.2129F, 3.1033F, -0.0047F, 0.1074F, -0.0749F, -0.964F));
		PartDefinition seg2_l_arm3 = l_arm3.addOrReplaceChild("seg2_l_arm3", CubeListBuilder.create().texOffs(16, 23).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 2.0F, 0.5F, 0.2608F, -0.0226F, -0.5266F));
		PartDefinition seg3_l_arm3 = seg2_l_arm3.addOrReplaceChild("seg3_l_arm3", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.3491F, 0.0F, -0.0873F));
		PartDefinition seg4_l_arm3 = seg3_l_arm3.addOrReplaceChild("seg4_l_arm3", CubeListBuilder.create().texOffs(24, 3).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition l_arm4 = octopus.addOrReplaceChild("l_arm4", CubeListBuilder.create().texOffs(24, 6).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.2953F, 3.1033F, 0.9129F, 0.9599F, 0.1309F, 0.0F));
		PartDefinition seg2_l_arm4 = l_arm4.addOrReplaceChild("seg2_l_arm4", CubeListBuilder.create().texOffs(24, 9).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 2.0F, 0.5F, 0.5074F, 0.149F, -0.2161F));
		PartDefinition seg3_l_arm4 = seg2_l_arm4.addOrReplaceChild("seg3_l_arm4", CubeListBuilder.create().texOffs(8, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.082F, 0.0298F, -0.3478F));
		PartDefinition seg4_l_arm4 = seg3_l_arm4.addOrReplaceChild("seg4_l_arm4", CubeListBuilder.create().texOffs(0, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
		PartDefinition r_arm1 = octopus.addOrReplaceChild("r_arm1", CubeListBuilder.create().texOffs(4, 25).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-0.2953F, 3.1033F, -1.5129F, -0.9599F, 0.1309F, 0.0F));
		PartDefinition seg2_r_arm1 = r_arm1.addOrReplaceChild("seg2_r_arm1", CubeListBuilder.create().texOffs(8, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 2.0F, -0.5F, -0.5074F, 0.149F, 0.2161F));
		PartDefinition seg3_r_arm1 = seg2_r_arm1.addOrReplaceChild("seg3_r_arm1", CubeListBuilder.create().texOffs(28, 9).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.082F, 0.0298F, 0.3478F));
		PartDefinition seg4_r_arm1 = seg3_r_arm1.addOrReplaceChild("seg4_r_arm1", CubeListBuilder.create().texOffs(12, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition r_arm2 = octopus.addOrReplaceChild("r_arm2", CubeListBuilder.create().texOffs(20, 25).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.2129F, 3.1033F, -0.5953F, -0.1074F, -0.0749F, 0.964F));
		PartDefinition seg2_r_arm2 = r_arm2.addOrReplaceChild("seg2_r_arm2", CubeListBuilder.create().texOffs(24, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 2.0F, -0.5F, -0.2608F, -0.0226F, 0.5266F));
		PartDefinition seg3_r_arm2 = seg2_r_arm2.addOrReplaceChild("seg3_r_arm2", CubeListBuilder.create().texOffs(26, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.0873F));
		PartDefinition seg4_r_arm2 = seg3_r_arm2.addOrReplaceChild("seg4_r_arm2", CubeListBuilder.create().texOffs(26, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition r_arm3 = octopus.addOrReplaceChild("r_arm3", CubeListBuilder.create().texOffs(16, 26).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.2129F, 3.1033F, -0.0047F, 0.1074F, 0.0749F, 0.964F));
		PartDefinition seg2_r_arm3 = r_arm3.addOrReplaceChild("seg2_r_arm3", CubeListBuilder.create().texOffs(26, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 2.0F, 0.5F, 0.2608F, 0.0226F, 0.5266F));
		PartDefinition seg3_r_arm3 = seg2_r_arm3.addOrReplaceChild("seg3_r_arm3", CubeListBuilder.create().texOffs(26, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.3491F, 0.0F, 0.0873F));
		PartDefinition seg4_r_arm3 = seg3_r_arm3.addOrReplaceChild("seg4_r_arm3", CubeListBuilder.create().texOffs(0, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition r_arm4 = octopus.addOrReplaceChild("r_arm4", CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-0.2953F, 3.1033F, 0.9129F, 0.9599F, -0.1309F, 0.0F));
		PartDefinition seg2_r_arm4 = r_arm4.addOrReplaceChild("seg2_r_arm4", CubeListBuilder.create().texOffs(28, 3).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 2.0F, 0.5F, 0.5074F, -0.149F, 0.2161F));
		PartDefinition seg3_r_arm4 = seg2_r_arm4.addOrReplaceChild("seg3_r_arm4", CubeListBuilder.create().texOffs(12, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.082F, -0.0298F, 0.3478F));
		PartDefinition seg4_r_arm4 = seg3_r_arm4.addOrReplaceChild("seg4_r_arm4", CubeListBuilder.create().texOffs(4, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		return LayerDefinition.create(meshdefinition, 32, 32);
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
