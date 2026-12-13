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

public class PureStrain<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "pure_strain";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public PureStrain(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition crab = partdefinition.addOrReplaceChild("crab", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -3.0F, -2.0F, 9.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 14).addBox(-3.5F, -0.75F, -1.5F, 7.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(18, 22).addBox(4.5F, -2.5F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(38, 28).addBox(4.0F, -2.5F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 39).addBox(-5.0F, -2.5F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 40).addBox(4.0F, -2.5F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 22).addBox(-4.0F, -2.5F, 4.0F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 40).addBox(-5.0F, -2.5F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 24).addBox(-5.5F, -2.5F, -2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 8).addBox(-4.0F, -3.5F, -2.0F, 8.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(22, 14).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 19).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(22, 16).addBox(-3.0F, -1.0F, 3.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 19).addBox(-4.0F, -3.0F, 3.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));
		PartDefinition cube_r1 = crab.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(38, 25).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.9F, -2.1F, 0.0F, 0.0F, -0.0436F));
		PartDefinition cube_r2 = crab.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(38, 22).addBox(0.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.9F, -2.1F, 0.0F, 0.0F, 0.0436F));
		PartDefinition shelf1 = crab.addOrReplaceChild("shelf1", CubeListBuilder.create().texOffs(22, 28).addBox(0.0F, -2.0F, -2.25F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.75F, -2.5F, 3.5F, 0.0F, 0.0F, 0.5672F));
		PartDefinition shelf2 = crab.addOrReplaceChild("shelf2", CubeListBuilder.create().texOffs(28, 0).addBox(0.0F, -2.0F, -3.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, -2.5F, 3.5F, 0.0F, 0.0F, 0.3491F));
		PartDefinition shelf3 = crab.addOrReplaceChild("shelf3", CubeListBuilder.create().texOffs(0, 30).addBox(-1.0F, -2.0F, -2.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.75F, -2.5F, 0.5F, 0.0F, 0.0F, -1.1781F));
		PartDefinition l_eye = crab.addOrReplaceChild("l_eye", CubeListBuilder.create().texOffs(24, 35).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(22, 40).addBox(-0.5F, -2.25F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)).texOffs(0, 35).addBox(-1.0109F, -3.2498F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.75F, -2.75F, -2.25F, 0.0F, 0.0F, 0.0436F));
		PartDefinition r_eye = crab.addOrReplaceChild("r_eye", CubeListBuilder.create().texOffs(28, 37).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 30).addBox(-0.5F, -2.25F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)).texOffs(16, 35).addBox(-0.9891F, -3.2498F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.75F, -2.75F, -2.25F, 0.0F, 0.0F, -0.0436F));
		PartDefinition l_arm = crab.addOrReplaceChild("l_arm", CubeListBuilder.create().texOffs(30, 22).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -1.0F, -2.0F, 0.0873F, -0.5672F, 0.0F));
		PartDefinition l_claw = l_arm.addOrReplaceChild("l_claw", CubeListBuilder.create().texOffs(8, 34).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(36, 36).addBox(-0.5F, 0.25F, -2.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(8, 30).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(0, 38).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, -0.3491F, -3.1416F));
		PartDefinition l_pincer = l_claw.addOrReplaceChild("l_pincer", CubeListBuilder.create().texOffs(12, 24).addBox(-0.5F, -1.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition l_leg1 = crab.addOrReplaceChild("l_leg1", CubeListBuilder.create().texOffs(26, 12).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.7348F, -1.1236F, -1.0F, 0.0F, 0.0F, -0.3491F));
		PartDefinition l_foot1 = l_leg1.addOrReplaceChild("l_foot1", CubeListBuilder.create().texOffs(36, 12).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 1.0F, -0.5F, 0.0F, 0.0F, 1.9199F));
		PartDefinition cube_r3 = l_foot1.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(32, 37).addBox(0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.749F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0436F));
		PartDefinition l_leg2 = crab.addOrReplaceChild("l_leg2", CubeListBuilder.create().texOffs(28, 6).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.7348F, -1.1236F, 1.25F, 0.0914F, -0.2457F, -0.3604F));
		PartDefinition l_foot2 = l_leg2.addOrReplaceChild("l_foot2", CubeListBuilder.create().texOffs(36, 14).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 1.0F, -0.5F, 0.0F, 0.0F, 1.9199F));
		PartDefinition cube_r4 = l_foot2.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(38, 0).addBox(0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.749F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0436F));
		PartDefinition l_leg3 = crab.addOrReplaceChild("l_leg3", CubeListBuilder.create().texOffs(30, 30).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(3.4848F, -1.1236F, 3.25F, 0.195F, -0.4891F, -0.3979F));
		PartDefinition l_foot3 = l_leg3.addOrReplaceChild("l_foot3", CubeListBuilder.create().texOffs(36, 16).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 1.0F, -0.5F, 0.0F, 0.0F, 1.9199F));
		PartDefinition cube_r5 = l_foot3.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(38, 4).addBox(0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.749F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0436F));
		PartDefinition r_arm = crab.addOrReplaceChild("r_arm", CubeListBuilder.create().texOffs(30, 26).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -1.0F, -2.0F, 0.0873F, 0.5672F, 0.0F));
		PartDefinition r_claw = r_arm.addOrReplaceChild("r_claw", CubeListBuilder.create().texOffs(26, 8).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 28).addBox(-1.0F, 0.5F, -3.5F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(8, 40).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.01F)).texOffs(8, 37).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.3491F, 3.1416F));
		PartDefinition r_pincer = r_claw.addOrReplaceChild("r_pincer", CubeListBuilder.create().texOffs(28, 34).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition r_leg1 = crab.addOrReplaceChild("r_leg1", CubeListBuilder.create().texOffs(8, 32).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-4.7348F, -1.1236F, -1.0F, 0.0F, 0.0F, 0.3491F));
		PartDefinition r_foot1 = r_leg1.addOrReplaceChild("r_foot1", CubeListBuilder.create().texOffs(36, 18).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 1.0F, -0.5F, 0.0F, 0.0F, -1.9199F));
		PartDefinition cube_r6 = r_foot1.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(38, 8).addBox(-0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.749F, 0.0F, 0.5F, 0.0F, 0.0F, -0.0436F));
		PartDefinition r_leg2 = crab.addOrReplaceChild("r_leg2", CubeListBuilder.create().texOffs(30, 32).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-4.7348F, -1.1236F, 1.25F, 0.0914F, 0.2457F, 0.3604F));
		PartDefinition r_foot2 = r_leg2.addOrReplaceChild("r_foot2", CubeListBuilder.create().texOffs(36, 20).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 1.0F, -0.5F, 0.0F, 0.0F, -1.9199F));
		PartDefinition cube_r7 = r_foot2.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(14, 38).addBox(-0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.749F, 0.0F, 0.5F, 0.0F, 0.0F, -0.0436F));
		PartDefinition r_leg3 = crab.addOrReplaceChild("r_leg3", CubeListBuilder.create().texOffs(18, 33).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-3.4848F, -1.1236F, 3.25F, 0.195F, 0.4891F, 0.3979F));
		PartDefinition r_foot3 = r_leg3.addOrReplaceChild("r_foot3", CubeListBuilder.create().texOffs(36, 34).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 1.0F, -0.5F, 0.0F, 0.0F, -1.9199F));
		PartDefinition cube_r8 = r_foot3.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(18, 38).addBox(-0.001F, -2.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.749F, 0.0F, 0.5F, 0.0F, 0.0F, -0.0436F));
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
