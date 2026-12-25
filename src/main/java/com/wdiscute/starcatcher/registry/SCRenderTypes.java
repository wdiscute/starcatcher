package com.wdiscute.starcatcher.registry;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

public class SCRenderTypes
{
    public static final RenderStateShard.TexturingStateShard TEXTURING_GOLD_FISH_GLINT_ITEM = new RenderStateShard.TexturingStateShard(
            "entity_glint_texturing", SCRenderTypes::setupItemGlint, RenderSystem::resetTextureMatrix
    );

    public static final RenderType RENDERTYPE_GOLD_FISH_GLINT_ITEM = RenderType.create(
            Starcatcher.rl("gold_fish_glint_item").toString(),
            DefaultVertexFormat.POSITION_TEX,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderType.RENDERTYPE_GLINT_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(Starcatcher.rl("textures/misc/gold_fish_shine.png"), false, true))
                    .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                    .setTexturingState(TEXTURING_GOLD_FISH_GLINT_ITEM)
                    .createCompositeState(false)
    );

    public static void setupItemGlint()
    {
        float speedSec = 5f;

        long speedMs = (long)(speedSec * 1000);

        long t = System.currentTimeMillis() % (speedMs);
        float value = (float) t / speedMs;

        Matrix4f matrix4f = new Matrix4f()
                .translation(0.0f, value, 0.0F)
                .scale(1, 1 / 10f, 1)
                .rotate(Axis.ZP.rotationDegrees(-20f));
        RenderSystem.setTextureMatrix(matrix4f);
    }
}
