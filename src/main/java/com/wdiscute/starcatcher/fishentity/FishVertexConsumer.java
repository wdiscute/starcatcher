package com.wdiscute.starcatcher.fishentity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraftforge.client.model.pipeline.VertexConsumerWrapper;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FishVertexConsumer extends VertexConsumerWrapper
{
    record Vertex(Vector3f pos, float red, float green, float blue, float alpha, float u, float v, int overlay, int light)
    {
    }

    List<Vertex> face = new ArrayList<>();

    public FishVertexConsumer(VertexConsumer parent)
    {
        super(parent);
    }

    @Override
    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ)
    {
        face.add(new Vertex(new Vector3f(x, y, z), red, green, blue, alpha, u, v, overlay, light));
        if (face.size() < 4) return;

        //turn the face towards the camera
        Vector3f diagonal = face.get(2).pos.sub(face.get(0).pos, new Vector3f());
        Vector3f otherDiagonal = face.get(3).pos.sub(face.get(1).pos, new Vector3f());
        if (diagonal.cross(otherDiagonal).dot(face.get(0).pos) > 0)
            Collections.reverse(face);

        //light it from the same side
        Vector3f normal = new Vector3f(normalX, normalY, normalZ);
        if (normal.dot(face.get(0).pos) > 0)
            normal.negate();

        for (Vertex vertex : face)
            parent.vertex(vertex.pos.x, vertex.pos.y, vertex.pos.z, vertex.red, vertex.green, vertex.blue, vertex.alpha, vertex.u, vertex.v, vertex.overlay, vertex.light, normal.x, normal.y, normal.z);

        face.clear();
    }
}
