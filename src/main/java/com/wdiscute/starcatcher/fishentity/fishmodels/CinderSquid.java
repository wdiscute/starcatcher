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

public class CinderSquid<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "cinder_squid";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public CinderSquid(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition squid = partdefinition.addOrReplaceChild("squid", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -3.5F, -13.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-2.0F, -4.0F, -9.0F, 5.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(26, 0).addBox(-1.0F, -3.0F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 17).addBox(0.75F, -3.0F, -12.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 21).addBox(-1.75F, -3.0F, -12.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, 23.5F, 11.0F));
		PartDefinition cube_r1 = squid.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(10, 21).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -1.5F, -13.0F, -0.7854F, 0.0F, 0.0F));
		PartDefinition r_fin = squid.addOrReplaceChild("r_fin", CubeListBuilder.create().texOffs(16, 13).mirror().addBox(-5.0F, 0.0F, -2.0F, 5.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -1.5F, -4.0F));
		PartDefinition l_fin = squid.addOrReplaceChild("l_fin", CubeListBuilder.create().texOffs(16, 13).addBox(0.0F, 0.0F, -2.0F, 5.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -1.5F, -4.0F));
		PartDefinition arms_tentacles = squid.addOrReplaceChild("arms_tentacles", CubeListBuilder.create(), PartPose.offset(0.5F, 0.5F, -12.0F));
		PartDefinition arm1 = arms_tentacles.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(26, 4).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-0.65F, -3.5F, -1.0F, -0.0436F, 0.0F, 0.0F));
		PartDefinition seg2arm1 = arm1.addOrReplaceChild("seg2arm1", CubeListBuilder.create().texOffs(26, 8).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm1 = seg2arm1.addOrReplaceChild("seg3arm1", CubeListBuilder.create().texOffs(26, 17).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm2 = arms_tentacles.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(0, 27).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.65F, -3.5F, -1.0F, -0.0436F, 0.0F, 0.0F));
		PartDefinition seg2arm2 = arm2.addOrReplaceChild("seg2arm2", CubeListBuilder.create().texOffs(8, 28).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm2 = seg2arm2.addOrReplaceChild("seg3arm2", CubeListBuilder.create().texOffs(16, 28).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm3 = arms_tentacles.addOrReplaceChild("arm3", CubeListBuilder.create().texOffs(24, 28).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offsetAndRotation(1.5F, -3.25F, -1.0F, 0.0F, -0.0436F, 0.0F));
		PartDefinition seg2arm3 = arm3.addOrReplaceChild("seg2arm3", CubeListBuilder.create().texOffs(30, 21).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm3 = seg2arm3.addOrReplaceChild("seg3arm3", CubeListBuilder.create().texOffs(0, 31).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm4 = arms_tentacles.addOrReplaceChild("arm4", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offsetAndRotation(1.5F, -2.0F, -1.0F, 0.0F, -0.0436F, 0.0F));
		PartDefinition seg2arm4 = arm4.addOrReplaceChild("seg2arm4", CubeListBuilder.create().texOffs(16, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm4 = seg2arm4.addOrReplaceChild("seg3arm4", CubeListBuilder.create().texOffs(24, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm5 = arms_tentacles.addOrReplaceChild("arm5", CubeListBuilder.create().texOffs(32, 25).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.55F, -0.5F, -1.0F, 0.0436F, 0.0F, 0.0F));
		PartDefinition seg2arm5 = arm5.addOrReplaceChild("seg2arm5", CubeListBuilder.create().texOffs(32, 29).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm5 = seg2arm5.addOrReplaceChild("seg3arm5", CubeListBuilder.create().texOffs(32, 33).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm6 = arms_tentacles.addOrReplaceChild("arm6", CubeListBuilder.create().texOffs(34, 0).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-0.55F, -0.5F, -1.0F, 0.0436F, 0.0F, 0.0F));
		PartDefinition seg2arm6 = arm6.addOrReplaceChild("seg2arm6", CubeListBuilder.create().texOffs(34, 4).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm6 = seg2arm6.addOrReplaceChild("seg3arm6", CubeListBuilder.create().texOffs(34, 8).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm7 = arms_tentacles.addOrReplaceChild("arm7", CubeListBuilder.create().texOffs(34, 12).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offsetAndRotation(-1.5F, -2.0F, -1.0F, 0.0F, 0.0436F, 0.0F));
		PartDefinition seg2arm7 = arm7.addOrReplaceChild("seg2arm7", CubeListBuilder.create().texOffs(34, 16).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm7 = seg2arm7.addOrReplaceChild("seg3arm7", CubeListBuilder.create().texOffs(0, 35).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition arm8 = arms_tentacles.addOrReplaceChild("arm8", CubeListBuilder.create().texOffs(8, 36).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offsetAndRotation(-1.5F, -3.25F, -1.0F, 0.0F, 0.0436F, 0.0F));
		PartDefinition seg2arm8 = arm8.addOrReplaceChild("seg2arm8", CubeListBuilder.create().texOffs(16, 36).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3arm8 = seg2arm8.addOrReplaceChild("seg3arm8", CubeListBuilder.create().texOffs(24, 36).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition tentacle1 = arms_tentacles.addOrReplaceChild("tentacle1", CubeListBuilder.create().texOffs(32, 37).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(1.5F, -0.75F, -1.0F));
		PartDefinition seg2tentacle1 = tentacle1.addOrReplaceChild("seg2tentacle1", CubeListBuilder.create().texOffs(38, 20).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3tentacle1 = seg2tentacle1.addOrReplaceChild("seg3tentacle1", CubeListBuilder.create().texOffs(10, 23).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition tentacle2 = arms_tentacles.addOrReplaceChild("tentacle2", CubeListBuilder.create().texOffs(0, 39).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(-1.5F, -0.75F, -1.0F));
		PartDefinition seg2tentacle2 = tentacle2.addOrReplaceChild("seg2tentacle2", CubeListBuilder.create().texOffs(8, 40).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition seg3tentacle2 = seg2tentacle2.addOrReplaceChild("seg3tentacle2", CubeListBuilder.create().texOffs(20, 23).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.0F));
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
