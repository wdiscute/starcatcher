package com.wdiscute.starcatcher.blocks.aquarium.models;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

public class PatricksHouseModel extends AquariumDecorationModel
{
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Starcatcher.rl("patricks_house"), "main");
    public static final Identifier TEXTURE = Starcatcher.rl("textures/block/aquarium/patricks_house.png");

    private final ModelPart weatherVane;

    public PatricksHouseModel(ModelPart root)
    {
        super(root);
        this.weatherVane = root.getChild("house").getChild("weather_vane");
    }

    public static LayerDefinition createBodyLayer()
    {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition house = partdefinition.addOrReplaceChild("house", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -6.0F, -5.0F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition weatherVane = house.addOrReplaceChild("weather_vane", CubeListBuilder.create().texOffs(0, 18).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.4F)), PartPose.offset(0.0F, 0.5F, 0.0F));

        weatherVane.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(14, 16).addBox(0.1293F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.41F))
                .texOffs(8, 16).addBox(0.4293F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.41F))
                .texOffs(0, 16).addBox(-1.3707F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.4F)), PartPose.offsetAndRotation(-0.1293F, -7.6F, 0.0F, -0.7854F, 0.0F, 0.0F));

        weatherVane.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(20, 20).addBox(-1.0864F, -0.5F, 0.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(20, 18).addBox(-0.9064F, -0.5F, 0.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(20, 16).addBox(-0.7264F, -0.5F, 0.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(4, 20).addBox(-0.5464F, -0.5F, 0.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F)), PartPose.offsetAndRotation(-0.0293F, -7.6F, 0.0F, -0.9553F, -0.5236F, 0.6155F));

        weatherVane.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(16, 19).addBox(-0.5464F, -0.5F, -1.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(12, 19).addBox(-0.7264F, -0.5F, -1.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(8, 19).addBox(-0.9064F, -0.5F, -1.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F))
                .texOffs(4, 18).addBox(-1.0864F, -0.5F, -1.2278F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.41F)), PartPose.offsetAndRotation(-0.0293F, -7.6F, 0.0F, -0.9553F, 0.5236F, -0.6155F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public Identifier getTexture()
    {
        return TEXTURE;
    }

    @Override
    public void setupAnim(Float time)
    {
        super.setupAnim(time);
        weatherVane.yRot = time / 20f;
    }
}
