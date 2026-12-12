package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

public class EelDynamo extends EntityModel<FishEntityRenderState>
{
	private static final String NAME = "eel_dynamo";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");

	public EelDynamo(ModelPart root) {
		super(root);
	}

	public static Identifier getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition eel = partdefinition.addOrReplaceChild("eel", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offset(0.0F, 23.0F, -4.0F));
		PartDefinition head = eel.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 19).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, -2.0F));
		PartDefinition valve = eel.addOrReplaceChild("valve", CubeListBuilder.create().texOffs(20, 17).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 11).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(22, 0).addBox(1.0F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(22, 3).addBox(-2.0F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(12, 6).addBox(-1.0F, -1.75F, 1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 20).addBox(-1.0F, -1.75F, -2.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 0.0F));
		PartDefinition tail = eel.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(10, 8).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.03F)).texOffs(20, 6).addBox(0.0F, -1.5F, 0.0F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition tailseg2 = tail.addOrReplaceChild("tailseg2", CubeListBuilder.create().texOffs(12, 0).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.02F)).texOffs(0, 19).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));
		PartDefinition valve2 = tailseg2.addOrReplaceChild("valve2", CubeListBuilder.create().texOffs(0, 26).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 14).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 24).addBox(0.5F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(24, 17).addBox(-1.5F, -1.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(22, 24).addBox(-1.0F, -1.75F, 0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 22).addBox(-1.0F, -1.75F, -1.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 3.0F));
		PartDefinition tailseg3 = tailseg2.addOrReplaceChild("tailseg3", CubeListBuilder.create().texOffs(0, 14).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.01F)).texOffs(8, 19).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));
		PartDefinition tailseg4 = tailseg3.addOrReplaceChild("tailseg4", CubeListBuilder.create().texOffs(10, 14).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 4.0F));
		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(FishEntityRenderState state)
	{
		super.setupAnim(state);
		//sits 5 pixels lower than the other fishes
		root.y -= 5;
	}
}
