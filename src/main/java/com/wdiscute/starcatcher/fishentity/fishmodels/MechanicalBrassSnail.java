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

public class MechanicalBrassSnail<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "mechanical_brass_snail";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public MechanicalBrassSnail(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition snail = partdefinition.addOrReplaceChild("snail", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition l_eye = snail.addOrReplaceChild("l_eye", CubeListBuilder.create().texOffs(36, 34).addBox(0.01F, -3.01F, -1.01F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.49F, -1.99F, -2.99F, 0.2597F, -0.0338F, 0.1265F));
		PartDefinition r_eye = snail.addOrReplaceChild("r_eye", CubeListBuilder.create().texOffs(8, 37).addBox(-1.01F, -3.01F, -1.01F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.49F, -1.99F, -2.99F, 0.2597F, 0.0338F, -0.1265F));
		PartDefinition tail = snail.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 11).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 6.0F));
		PartDefinition Gear = snail.addOrReplaceChild("Gear", CubeListBuilder.create(), PartPose.offset(-1.5F, -4.75F, 1.5F));
		PartDefinition Half1 = Gear.addOrReplaceChild("Half1", CubeListBuilder.create(), PartPose.offset(-9.5F, -29.5F, -10.0F));
		PartDefinition Corner5 = Half1.addOrReplaceChild("Corner5", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition Side9 = Corner5.addOrReplaceChild("Side9", CubeListBuilder.create().texOffs(18, 35).addBox(9.0F, 17.0F, 11.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 22).addBox(9.0F, 17.0F, 13.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 13).addBox(9.0F, 16.0F, 11.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(28, 0).addBox(9.0F, 10.4F, 12.5F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side10 = Corner5.addOrReplaceChild("Side10", CubeListBuilder.create().texOffs(8, 29).addBox(9.0F, 22.2739F, -0.7678F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 17).addBox(9.0F, 21.2739F, -1.7678F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Corner6 = Half1.addOrReplaceChild("Corner6", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
		PartDefinition Side11 = Corner6.addOrReplaceChild("Side11", CubeListBuilder.create().texOffs(36, 7).addBox(9.0F, -2.3787F, -27.8787F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 29).addBox(9.0F, -2.3787F, -25.8787F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 21).addBox(9.0F, -3.3787F, -27.8787F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side12 = Corner6.addOrReplaceChild("Side12", CubeListBuilder.create().texOffs(8, 31).addBox(9.0F, -19.2739F, -14.9099F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 25).addBox(9.0F, -20.2739F, -15.9099F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Half2 = Gear.addOrReplaceChild("Half2", CubeListBuilder.create(), PartPose.offsetAndRotation(-9.5F, -10.5F, -10.0F, 3.1416F, 0.0F, 0.0F));
		PartDefinition Corner7 = Half2.addOrReplaceChild("Corner7", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition Side13 = Corner7.addOrReplaceChild("Side13", CubeListBuilder.create().texOffs(36, 9).addBox(9.0F, -22.7574F, -8.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 31).addBox(9.0F, -22.7574F, -6.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(14, 25).addBox(9.0F, -23.7574F, -8.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side14 = Corner7.addOrReplaceChild("Side14", CubeListBuilder.create().texOffs(28, 32).addBox(9.0F, -19.981F, 13.2028F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 13).addBox(9.0F, -20.981F, 12.2028F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Corner8 = Half2.addOrReplaceChild("Corner8", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
		PartDefinition Side15 = Corner8.addOrReplaceChild("Side15", CubeListBuilder.create().texOffs(8, 33).addBox(9.0F, -22.3787F, 11.8787F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 35).addBox(9.0F, -22.3787F, 13.8787F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 17).addBox(9.0F, -23.3787F, 11.8787F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(28, 25).addBox(9.0F, -28.9787F, 12.8787F, 4.0F, 6.0F, 1.0F, new CubeDeformation(-0.01F)).texOffs(0, 13).addBox(9.5F, -28.8787F, 11.8787F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(28, 7).addBox(9.5F, -28.3787F, 10.8787F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 29).addBox(9.5F, -28.3787F, 14.8787F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(28, 34).addBox(9.5F, -27.3787F, 15.8787F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 35).addBox(9.5F, -27.3787F, 9.8787F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side16 = Corner8.addOrReplaceChild("Side16", CubeListBuilder.create().texOffs(18, 33).addBox(9.0F, -5.3033F, 27.3449F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 21).addBox(9.0F, -6.3033F, 26.3449F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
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
