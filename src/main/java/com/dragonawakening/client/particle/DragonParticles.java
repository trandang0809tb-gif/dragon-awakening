package com.dragonawakening.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class DragonParticles extends TextureSheetParticle {
    private final boolean expand;

    protected DragonParticles(ClientLevel level, double x, double y, double z,
                              double vx, double vy, double vz, SpriteSet sprites,
                              float scale, int lifetime, boolean expand) {
        super(level, x, y, z, vx, vy, vz);
        this.quadSize = scale;
        this.lifetime = lifetime;
        this.expand = expand;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (expand) {
            this.quadSize *= 1.09f;
        }
        this.alpha = Math.max(0.0f, 1.0f - (float) this.age / (float) this.lifetime);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0; // Full bright emissive glow for fire, plasma, rings
    }

    public static class GlowProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final float scale;
        private final int lifetime;
        private final boolean expand;

        public GlowProvider(SpriteSet sprites, float scale, int lifetime, boolean expand) {
            this.sprites = sprites;
            this.scale = scale;
            this.lifetime = lifetime;
            this.expand = expand;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new DragonParticles(level, x, y, z, vx, vy, vz, sprites, scale, lifetime, expand);
        }
    }
}
