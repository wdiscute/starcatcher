package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fishentity.FishEntityRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

public class Pipehead extends EntityModel<FishEntityRenderState>
{
	private static final String NAME = "pipehead";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");

	public Pipehead(ModelPart root) {
		super(root);
	}

	public static Identifier getTexture()
	{
		return Starcatcher.rl("textures/entity/fishes/" + NAME + ".png");
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition fish = partdefinition.addOrReplaceChild("fish", CubeListBuilder.create().texOffs(0, 8).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(12, 14).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 17.0F, 0.0F));
		PartDefinition front = fish.addOrReplaceChild("front", CubeListBuilder.create().texOffs(20, 18).addBox(-2.0F, -1.5F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(0, 22).addBox(1.0F, -1.5F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(16, 12).addBox(-1.5F, 1.0F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 18).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));
		PartDefinition back = fish.addOrReplaceChild("back", CubeListBuilder.create().texOffs(16, 10).addBox(-1.5F, 4.0F, 1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 20).addBox(-1.5F, 4.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 2).addBox(1.0F, 4.0F, -1.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(16, 6).addBox(-2.0F, 4.0F, -1.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(0, 14).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 32, 32);
	}
}
