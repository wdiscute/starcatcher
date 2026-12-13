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

public class ChorusCrab<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "chorus_crab";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public ChorusCrab(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition crab = partdefinition.addOrReplaceChild("crab", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -2.0F, -2.0F, 10.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 7).addBox(-4.0F, -2.5F, -2.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(12, 24).addBox(4.0F, -2.5F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(24, 24).addBox(-5.0F, -2.5F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 18).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 14).addBox(-4.0F, -2.0F, 3.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(18, 18).addBox(5.0F, -2.0F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 21).addBox(-6.0F, -2.0F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(32, 32).addBox(-5.0F, -2.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 34).addBox(4.0F, -2.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 34).addBox(4.0F, -2.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 6).addBox(-5.0F, -2.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 23.0F, 0.0F));
		PartDefinition cube_r1 = crab.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(20, 32).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -2.1F, 0.0F, 0.0F, -0.0436F));
		PartDefinition cube_r2 = crab.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(16, 32).addBox(0.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -2.1F, 0.0F, 0.0F, 0.0436F));
		PartDefinition l_eye = crab.addOrReplaceChild("l_eye", CubeListBuilder.create().texOffs(24, 32).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.75F, -1.75F, -2.25F));
		PartDefinition r_eye = crab.addOrReplaceChild("r_eye", CubeListBuilder.create().texOffs(28, 32).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.75F, -1.75F, -2.25F));
		PartDefinition l_arm = crab.addOrReplaceChild("l_arm", CubeListBuilder.create().texOffs(20, 14).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -1.0F, -2.0F, 0.0873F, -0.5672F, 0.0F));
		PartDefinition l_claw = l_arm.addOrReplaceChild("l_claw", CubeListBuilder.create().texOffs(12, 21).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(12, 32).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.3491F, 0.0F));
		PartDefinition l_pincer = l_claw.addOrReplaceChild("l_pincer", CubeListBuilder.create().texOffs(26, 14).addBox(-0.5F, -1.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition l_leg1 = crab.addOrReplaceChild("l_leg1", CubeListBuilder.create().texOffs(28, 10).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.25F, -0.75F, -1.0F, 0.0F, 0.0F, 0.0873F));
		PartDefinition l_foot1 = l_leg1.addOrReplaceChild("l_foot1", CubeListBuilder.create().texOffs(28, 12).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2618F));
		PartDefinition l_leg3 = crab.addOrReplaceChild("l_leg3", CubeListBuilder.create().texOffs(30, 2).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.25F, -0.75F, 0.25F, 0.0F, -0.2618F, 0.0873F));
		PartDefinition l_foot3 = l_leg3.addOrReplaceChild("l_foot3", CubeListBuilder.create().texOffs(30, 4).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2618F));
		PartDefinition l_leg4 = crab.addOrReplaceChild("l_leg4", CubeListBuilder.create().texOffs(6, 30).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.75F, -0.75F, 1.75F, 0.0F, -0.5236F, 0.0873F));
		PartDefinition l_foot4 = l_leg4.addOrReplaceChild("l_foot4", CubeListBuilder.create().texOffs(12, 30).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2618F));
		PartDefinition r_arm = crab.addOrReplaceChild("r_arm", CubeListBuilder.create().texOffs(0, 27).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -1.0F, -2.0F, 0.0873F, 0.5672F, 0.0F));
		PartDefinition r_claw = r_arm.addOrReplaceChild("r_claw", CubeListBuilder.create().texOffs(6, 27).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(32, 14).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition r_pincer = r_claw.addOrReplaceChild("r_pincer", CubeListBuilder.create().texOffs(28, 7).addBox(-0.5F, -1.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition r_leg1 = crab.addOrReplaceChild("r_leg1", CubeListBuilder.create().texOffs(30, 17).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.25F, -0.75F, -1.0F, 0.0F, 0.0F, -0.0873F));
		PartDefinition r_foot1 = r_leg1.addOrReplaceChild("r_foot1", CubeListBuilder.create().texOffs(18, 30).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));
		PartDefinition r_leg3 = crab.addOrReplaceChild("r_leg3", CubeListBuilder.create().texOffs(24, 30).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.25F, -0.75F, 0.25F, 0.0F, 0.2618F, -0.0873F));
		PartDefinition r_foot3 = r_leg3.addOrReplaceChild("r_foot3", CubeListBuilder.create().texOffs(30, 30).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));
		PartDefinition r_leg4 = crab.addOrReplaceChild("r_leg4", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.75F, -0.75F, 1.75F, 0.0F, 0.5236F, -0.0873F));
		PartDefinition r_foot4 = r_leg4.addOrReplaceChild("r_foot4", CubeListBuilder.create().texOffs(6, 32).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int i1, int i2)
	{
		poseStack.pushPose();
		poseStack.translate(0, -4 / 16f, 0);
		root.render(poseStack, vertexConsumer, i, i1, i2);
		poseStack.popPose();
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
