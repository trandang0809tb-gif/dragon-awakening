package com.dragonawakening.registry;

import com.dragonawakening.DragonAwakening;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, DragonAwakening.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_TRANSFORM = register("dragon_transform");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_DETRANSFORM = register("dragon_detransform");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_ROAR = register("dragon_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEATWAVE_BEAM = register("heatwave_beam");
    public static final DeferredHolder<SoundEvent, SoundEvent> INFERNAL_PINCER = register("infernal_pincer");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORCHING_DOWNFALL = register("scorching_downfall");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRACONIC_SOAR = register("draconic_soar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SORU_STEP = register("soru_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> HAKI_ACTIVATE = register("haki_activate");
    public static final DeferredHolder<SoundEvent, SoundEvent> OBSERVATION_DODGE = register("observation_dodge");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () ->
                SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, name)));
    }
}
