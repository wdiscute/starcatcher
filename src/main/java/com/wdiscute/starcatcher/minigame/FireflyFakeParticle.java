package com.wdiscute.starcatcher.minigame;

import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;

public class FireflyFakeParticle extends AmbientFakeParticle
{
    public FireflyFakeParticle(ScreenUtils.Image texture)
    {
        super(texture);
        y = Utils.r.nextFloat() * 130 - 75;
        lifetime = 60 + Utils.r.nextInt(80);
    }

    @Override
    public boolean tick()
    {
        //wander around
        speedX = speedX * 0.95f + Utils.r.nextFloat() * 0.1f - 0.05f;
        speedY = speedY * 0.95f + Utils.r.nextFloat() * 0.1f - 0.05f;

        return super.tick();
    }
}
