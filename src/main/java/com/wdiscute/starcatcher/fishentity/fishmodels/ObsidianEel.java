package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

public class ObsidianEel extends EntityModel<FishEntityRenderState>
{
	private static final String NAME = "obsidian_eel";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");

	public ObsidianEel(ModelPart root) {
		super(root);
	}

	public static Identifier getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition eel = partdefinition.addOrReplaceChild("eel", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.04F)), PartPose.offset(0.0F, 22.5F, -2.5F));
		PartDefinition head = eel.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, -7.0F, 2.0F, 3.0F, 7.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, -0.5F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 10).addBox(-1.0F, 0.0F, -7.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition tail = eel.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 0).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.03F)).texOffs(20, 24).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, 0.5F));
		PartDefinition tailseg2 = tail.addOrReplaceChild("tailseg2", CubeListBuilder.create().texOffs(18, 6).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.02F)).texOffs(22, 17).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));
		PartDefinition tailseg3 = tailseg2.addOrReplaceChild("tailseg3", CubeListBuilder.create().texOffs(12, 18).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.01F)).texOffs(12, 23).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));
		PartDefinition tailseg4 = tailseg3.addOrReplaceChild("tailseg4", CubeListBuilder.create().texOffs(18, 12).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 18).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 4.0F));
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
