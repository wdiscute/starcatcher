package com.wdiscute.starcatcher.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

//vanilla bubble column particle without block collision
public class AquariumBubbleParticle extends BubbleColumnUpParticle
{
    protected AquariumBubbleParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd)
    {
        super(level, x, y, z, xd, yd, zd);
        this.hasPhysics = false;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType>
    {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites)
        {
            this.sprites = sprites;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed)
        {
            AquariumBubbleParticle particle = new AquariumBubbleParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
