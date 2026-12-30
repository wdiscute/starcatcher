package com.wdiscute.starcatcher.morajai;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

public class MoraJaiRenderState extends BlockEntityRenderState
{
    //null until a puzzle is picked
    public MoraJai moraJai;

    public float yRot;
    public float open;
    public float press;
    public float lowered;
    public int lastClick;
    public float[] iconFade = new float[9];

    //raised when correct, sunk when not
    public float[] rises = new float[4];

    //-1 when none
    public int hoveredTile;
    public int hoveredCorner;
}
