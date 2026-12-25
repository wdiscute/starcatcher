package com.wdiscute.starcatcher.fishentity.fishmodels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.Utils;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Aurora<T extends Entity> extends SwimmingFishModel<T>
{
	private static final String NAME = "aurora";
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl(NAME), "main");

	List<ModelPart> tailSegments = new ArrayList<>();

	public Aurora(ModelPart root) {
		this.fish = root.getChild("fish");
		this.tail = fish.getChild("fin3");

		//tail segments, each one is attached to the previous
		ModelPart segment = tail;
		tailSegments.add(segment);
		for (int i = 2; i <= 7; i++)
		{
			segment = segment.getChild("fin3_segment" + i);
			tailSegments.add(segment);
		}

		fins.add(fish.getChild("body").getChild("rfin"));
		oppositeFins.add(fish.getChild("body").getChild("lfin"));
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition fish = partdefinition.addOrReplaceChild("fish", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, -1.0F));
		PartDefinition body = fish.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.0F, -7.0F, 2.0F, 4.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rfin = body.addOrReplaceChild("rfin", CubeListBuilder.create().texOffs(26, 6).addBox(-3.0F, -1.0F, -0.001F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -2.0F, -2.999F, 0.0F, 1.0908F, 0.0F));
		PartDefinition lfin = body.addOrReplaceChild("lfin", CubeListBuilder.create().texOffs(8, 26).addBox(0.0F, -1.0F, -0.001F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -2.0F, -2.999F, 0.0F, -1.0908F, 0.0F));
		PartDefinition fin1 = fish.addOrReplaceChild("fin1", CubeListBuilder.create().texOffs(0, 15).addBox(0.0F, -3.0F, -4.0F, 0.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));
		PartDefinition fin2 = fish.addOrReplaceChild("fin2", CubeListBuilder.create().texOffs(26, 0).addBox(0.0F, 0.0F, -4.0F, 0.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition fin3 = fish.addOrReplaceChild("fin3", CubeListBuilder.create().texOffs(2, 28).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, -2.0F, 4.0F));
		PartDefinition fin3_segment2 = fin3.addOrReplaceChild("fin3_segment2", CubeListBuilder.create().texOffs(0, 28).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition fin3_segment3 = fin3_segment2.addOrReplaceChild("fin3_segment3", CubeListBuilder.create().texOffs(19, 28).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition fin3_segment4 = fin3_segment3.addOrReplaceChild("fin3_segment4", CubeListBuilder.create().texOffs(16, 27).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 3.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition fin3_segment5 = fin3_segment4.addOrReplaceChild("fin3_segment5", CubeListBuilder.create().texOffs(20, 19).addBox(0.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition fin3_segment6 = fin3_segment5.addOrReplaceChild("fin3_segment6", CubeListBuilder.create().texOffs(18, 19).addBox(0.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition fin3_segment7 = fin3_segment6.addOrReplaceChild("fin3_segment7", CubeListBuilder.create().texOffs(16, 19).addBox(0.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offset(0.0F, 0.0F, 2.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void animate(float time, float speed, float amount)
	{
		super.animate(time, speed, amount);

		//wave going down the tail
		for (int i = 0; i < tailSegments.size(); i++)
			tailSegments.get(i).yRot = -amount * 0.17f * Mth.sin(speed * time - i * 0.5f);

		//straight when not swimming
		if (time == 0)
			for (ModelPart segment : tailSegments)
				segment.yRot = 0;
	}
	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
	{
		renderToBuffer(poseStack, buffer, packedLight, packedOverlay, Utils.toColorF(red, green, blue, alpha));
	}
	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int i1, int i2)
	{
		fish.render(poseStack, vertexConsumer, i, i1, i2);
	}
}