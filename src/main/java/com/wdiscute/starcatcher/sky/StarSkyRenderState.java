package com.wdiscute.starcatcher.sky;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class StarSkyRenderState extends EntityRenderState
{
    //everything is gathered on extract, submit only draws it
    public List<StarQuad> stars = new ArrayList<>();
    public List<StarLine> lines = new ArrayList<>();
    public List<StarLabel> labels = new ArrayList<>();
    public List<StarRing> rings = new ArrayList<>();
    public Vector3f left = new Vector3f();
    public Vector3f up = new Vector3f();
    public float scale = 1;

    public record StarQuad(Vector3f pos, float radius, int color)
    {
    }

    public record StarLine(Vector3f start, Vector3f end, Vector3f side, int color)
    {
    }

    public record StarLabel(Component text, Vector3f pos, int color)
    {
    }

    //square outline, radius is the middle of the outline
    public record StarRing(Vector3f pos, float radius, float halfWidth, int color)
    {
    }
}
