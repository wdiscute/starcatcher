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

public class FrostbitJelly<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "frostbit_jelly";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public FrostbitJelly(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition jellyfish = partdefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -2.0F, -5.5F, 11.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition bell = jellyfish.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 13).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition tentacles = jellyfish.addOrReplaceChild("tentacles", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition tentacle1 = tentacles.addOrReplaceChild("tentacle1", CubeListBuilder.create().texOffs(18, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-3.6464F, 0.0F, -3.6464F, 0.0F, 0.7854F, 0.0F));
		PartDefinition seg2_tentacle1 = tentacle1.addOrReplaceChild("seg2_tentacle1", CubeListBuilder.create().texOffs(24, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle1 = seg2_tentacle1.addOrReplaceChild("seg3_tentacle1", CubeListBuilder.create().texOffs(6, 29).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle2 = tentacles.addOrReplaceChild("tentacle2", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offset(-1.5F, 0.0F, -4.0F));
		PartDefinition seg2_tentacle2 = tentacle2.addOrReplaceChild("seg2_tentacle2", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle2 = seg2_tentacle2.addOrReplaceChild("seg3_tentacle2", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle3 = tentacles.addOrReplaceChild("tentacle3", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offset(1.5F, 0.0F, -4.0F));
		PartDefinition seg2_tentacle3 = tentacle3.addOrReplaceChild("seg2_tentacle3", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle3 = seg2_tentacle3.addOrReplaceChild("seg3_tentacle3", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle4 = tentacles.addOrReplaceChild("tentacle4", CubeListBuilder.create().texOffs(18, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(3.6465F, 0.0F, -3.6464F, 0.0F, -0.7854F, 0.0F));
		PartDefinition seg2_tentacle4 = tentacle4.addOrReplaceChild("seg2_tentacle4", CubeListBuilder.create().texOffs(24, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle4 = seg2_tentacle4.addOrReplaceChild("seg3_tentacle4", CubeListBuilder.create().texOffs(6, 29).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle5 = tentacles.addOrReplaceChild("tentacle5", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(4.0F, 0.0F, -1.5F, 0.0F, -1.5708F, 0.0F));
		PartDefinition seg2_tentacle5 = tentacle5.addOrReplaceChild("seg2_tentacle5", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle5 = seg2_tentacle5.addOrReplaceChild("seg3_tentacle5", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle6 = tentacles.addOrReplaceChild("tentacle6", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(4.0F, 0.0F, 1.5F, 0.0F, -1.5708F, 0.0F));
		PartDefinition seg2_tentacle6 = tentacle6.addOrReplaceChild("seg2_tentacle6", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle6 = seg2_tentacle6.addOrReplaceChild("seg3_tentacle6", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle7 = tentacles.addOrReplaceChild("tentacle7", CubeListBuilder.create().texOffs(18, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(3.6465F, 0.0F, 3.6465F, 0.0F, 0.7854F, 0.0F));
		PartDefinition seg2_tentacle7 = tentacle7.addOrReplaceChild("seg2_tentacle7", CubeListBuilder.create().texOffs(24, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle7 = seg2_tentacle7.addOrReplaceChild("seg3_tentacle7", CubeListBuilder.create().texOffs(6, 29).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle8 = tentacles.addOrReplaceChild("tentacle8", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offset(1.5F, 0.0F, 4.0F));
		PartDefinition seg2_tentacle8 = tentacle8.addOrReplaceChild("seg2_tentacle8", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle8 = seg2_tentacle8.addOrReplaceChild("seg3_tentacle8", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle9 = tentacles.addOrReplaceChild("tentacle9", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offset(-1.5F, 0.0F, 4.0F));
		PartDefinition seg2_tentacle9 = tentacle9.addOrReplaceChild("seg2_tentacle9", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle9 = seg2_tentacle9.addOrReplaceChild("seg3_tentacle9", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle10 = tentacles.addOrReplaceChild("tentacle10", CubeListBuilder.create().texOffs(18, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-3.6464F, 0.0F, 3.6465F, 0.0F, -0.7854F, 0.0F));
		PartDefinition seg2_tentacle10 = tentacle10.addOrReplaceChild("seg2_tentacle10", CubeListBuilder.create().texOffs(24, 26).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle10 = seg2_tentacle10.addOrReplaceChild("seg3_tentacle10", CubeListBuilder.create().texOffs(6, 29).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle11 = tentacles.addOrReplaceChild("tentacle11", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-4.0F, 0.0F, 1.5F, 0.0F, 1.5708F, 0.0F));
		PartDefinition seg2_tentacle11 = tentacle11.addOrReplaceChild("seg2_tentacle11", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle11 = seg2_tentacle11.addOrReplaceChild("seg3_tentacle11", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition tentacle12 = tentacles.addOrReplaceChild("tentacle12", CubeListBuilder.create().texOffs(6, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(-4.0F, 0.0F, -1.5F, 0.0F, 1.5708F, 0.0F));
		PartDefinition seg2_tentacle12 = tentacle12.addOrReplaceChild("seg2_tentacle12", CubeListBuilder.create().texOffs(12, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition seg3_tentacle12 = seg2_tentacle12.addOrReplaceChild("seg3_tentacle12", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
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
