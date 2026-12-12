package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;

public class TackleBoxBoatInteraction extends BoatInteraction
{
    @Override
    public String getTypeName()
    {
        return "tackle_box_boat";
    }

    public TackleBoxBoatInteraction(TackleBoxBoatEntity.Type boatType)
    {
        super(boatType);
    }
}
