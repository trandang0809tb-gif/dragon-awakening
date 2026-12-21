package com.dragonawakening.registry;

import com.dragonawakening.DragonAwakening;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, DragonAwakening.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DRAGON_FIRE =
            PARTICLE_TYPES.register("dragon_fire", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DRAGON_PLASMA =
            PARTICLE_TYPES.register("dragon_plasma", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ENERGY_RING =
            PARTICLE_TYPES.register("energy_ring", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MAGMA_EMBER =
            PARTICLE_TYPES.register("magma_ember", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHOCKWAVE =
            PARTICLE_TYPES.register("shockwave", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SORU_WIND =
            PARTICLE_TYPES.register("soru_wind", () -> new SimpleParticleType(false));
}
