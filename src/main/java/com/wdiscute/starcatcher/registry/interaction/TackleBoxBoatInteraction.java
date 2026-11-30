package com.wdiscute.starcatcher.registry.interaction;

import net.minecraft.world.entity.vehicle.Boat;

public class TackleBoxBoatInteraction extends BoatInteraction
{
    @Override
    public String getTypeName()
    {
        return "tackle_box_boat";
    }

    public TackleBoxBoatInteraction(Boat.Type boatType)
    {
        super(boatType);
    }
}
