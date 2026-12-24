package com.wdiscute.starcatcher.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public class SparkleParticle extends SingleQuadParticle
{
    private final SpriteSet sprites;

    protected SparkleParticle(ClientLevel level, double x, double y, double z, SpriteSet spriteSet)
    {
        super(level, x, y, z, spriteSet.first());

        this.xd = 0;
        this.yd = 0;
        this.zd = 0;

        this.quadSize = 0.04f + random.nextFloat() * 0.03f;
        this.lifetime = 16 + random.nextInt(8);
        this.hasPhysics = false;

        this.sprites = spriteSet;
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public void tick()
    {
        this.setSpriteFromAge(this.sprites);

        //fade out on the last frames
        if (this.lifetime - this.age < 5)
            this.alpha = (this.lifetime - this.age) / 5f;

        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) this.remove();

        this.move(this.xd, this.yd, this.zd);
    }

    @Override
    protected Layer getLayer()
    {
        return Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float partialTick)
    {
        return 0xF000F0;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType>
    {
        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet)
        {
            this.spriteSet = spriteSet;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType simpleParticleType, ClientLevel clientLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random)
        {
            return new SparkleParticle(clientLevel, x, y, z, this.spriteSet);
        }
    }
}
