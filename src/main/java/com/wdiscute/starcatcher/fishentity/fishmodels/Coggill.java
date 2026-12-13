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

public class Coggill<T extends Entity> extends EntityModel<T>
{
	private static final String NAME = "coggill";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");
	private final ModelPart root;


	public Coggill(ModelPart root) {
		this.root = root;
	}

	public static ResourceLocation getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition fish = partdefinition.addOrReplaceChild("fish", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, -1.0F));
		PartDefinition body = fish.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.1213F, -6.6213F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition Gear = body.addOrReplaceChild("Gear", CubeListBuilder.create(), PartPose.offset(-0.5F, -10.25F, 6.5F));
		PartDefinition Half1 = Gear.addOrReplaceChild("Half1", CubeListBuilder.create(), PartPose.offset(-9.5F, -29.5F, -10.0F));
		PartDefinition Corner5 = Half1.addOrReplaceChild("Corner5", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition Side9 = Corner5.addOrReplaceChild("Side9", CubeListBuilder.create().texOffs(24, 6).addBox(8.5F, 25.25F, 5.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 23).addBox(8.5F, 25.25F, 7.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 0).addBox(8.5F, 24.25F, 5.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(0, 24).addBox(8.5F, 18.65F, 6.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side10 = Corner5.addOrReplaceChild("Side10", CubeListBuilder.create().texOffs(0, 17).addBox(8.5F, 23.8649F, -10.844F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 4).addBox(8.5F, 22.8649F, -11.844F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Corner6 = Half1.addOrReplaceChild("Corner6", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
		PartDefinition Side11 = Corner6.addOrReplaceChild("Side11", CubeListBuilder.create().texOffs(26, 25).addBox(8.5F, -8.3787F, -36.1287F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 27).addBox(8.5F, -8.3787F, -34.1287F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 12).addBox(8.5F, -9.3787F, -36.1287F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side12 = Corner6.addOrReplaceChild("Side12", CubeListBuilder.create().texOffs(20, 29).addBox(8.5F, -29.3501F, -16.5009F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 16).addBox(8.5F, -30.3501F, -17.5009F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Half2 = Gear.addOrReplaceChild("Half2", CubeListBuilder.create(), PartPose.offsetAndRotation(-9.5F, -10.5F, -10.0F, 3.1416F, 0.0F, 0.0F));
		PartDefinition Corner7 = Half2.addOrReplaceChild("Corner7", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition Side13 = Corner7.addOrReplaceChild("Side13", CubeListBuilder.create().texOffs(28, 29).addBox(8.5F, -31.0074F, -2.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(30, 0).addBox(8.5F, -31.0074F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 20).addBox(8.5F, -32.0074F, -2.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side14 = Corner7.addOrReplaceChild("Side14", CubeListBuilder.create().texOffs(30, 12).addBox(8.5F, -21.572F, 23.2791F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 8).addBox(8.5F, -22.572F, 22.2791F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition Corner8 = Half2.addOrReplaceChild("Corner8", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
		PartDefinition Side15 = Corner8.addOrReplaceChild("Side15", CubeListBuilder.create().texOffs(30, 2).addBox(8.5F, -16.3787F, 20.1287F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(30, 4).addBox(8.5F, -16.3787F, 22.1287F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 20).addBox(8.5F, -17.3787F, 20.1287F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(22, 12).addBox(8.5F, -22.9787F, 21.1287F, 3.0F, 6.0F, 1.0F, new CubeDeformation(-0.01F)).texOffs(0, 8).addBox(9.0F, -22.8787F, 20.1287F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(24, 0).addBox(9.0F, -22.3787F, 19.1287F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 24).addBox(9.0F, -22.3787F, 23.1287F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 19).addBox(9.0F, -21.3787F, 24.1287F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 24).addBox(9.0F, -21.3787F, 18.1287F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -3.0F));
		PartDefinition Side16 = Corner8.addOrReplaceChild("Side16", CubeListBuilder.create().texOffs(8, 30).addBox(8.5F, 4.773F, 28.9359F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(22, 8).addBox(8.5F, 3.773F, 27.9359F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -3.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition fin1 = fish.addOrReplaceChild("fin1", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 0.0F));
		PartDefinition fin2 = fish.addOrReplaceChild("fin2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition fin3 = fish.addOrReplaceChild("fin3", CubeListBuilder.create().texOffs(14, 24).addBox(1.5F, 0.1287F, -1.8787F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, -3.75F, 6.0F));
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
