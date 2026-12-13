package com.wdiscute.starcatcher.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import org.jetbrains.annotations.Nullable;

//vanilla bubble column particle without block collision, copied since its constructor isnt public on 1.20.1
public class AquariumBubbleParticle extends TextureSheetParticle
{
    protected AquariumBubbleParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd)
    {
        super(level, x, y, z, xd, yd, zd);
        this.gravity = -0.125f;
        this.friction = 0.85f;
        this.setSize(0.02f, 0.02f);
        this.quadSize *= this.random.nextFloat() * 0.6f + 0.2f;
        this.xd = xd * 0.2f + (Math.random() * 2.0 - 1.0) * 0.02f;
        this.yd = yd * 0.2f + (Math.random() * 2.0 - 1.0) * 0.02f;
        this.zd = zd * 0.2f + (Math.random() * 2.0 - 1.0) * 0.02f;
        this.lifetime = (int) (40.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!this.removed && !this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER))
            this.remove();
    }

    @Override
    public ParticleRenderType getRenderType()
    {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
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
