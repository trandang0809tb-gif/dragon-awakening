package com.dragonawakening;

import com.dragonawakening.combat.DragonEventHandlers;
import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.network.ModNetworking;
import com.dragonawakening.registry.ModCommands;
import com.dragonawakening.registry.ModCreativeTabs;
import com.dragonawakening.registry.ModEntities;
import com.dragonawakening.registry.ModItems;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.entity.EasternDragonGuardianEntity;
import com.dragonawakening.entity.WesternDragonGuardianEntity;
import com.dragonawakening.registry.ModSounds;
import com.dragonawakening.world.DragonStructureGenerator;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DragonAwakening.MOD_ID)
public class DragonAwakening {
    public static final String MOD_ID = "dragonawakening";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public DragonAwakening(IEventBus modEventBus, ModContainer modContainer) {
        // Registries on Mod Event Bus
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        // Network payload registration
        modEventBus.addListener(ModNetworking::registerPayloads);
        modEventBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(ModEntities.EASTERN_GUARDIAN.get(), EasternDragonGuardianEntity.createAttributes().build());
            e.put(ModEntities.WESTERN_GUARDIAN.get(), WesternDragonGuardianEntity.createAttributes().build());
        });

        // Config registration
        modContainer.registerConfig(ModConfig.Type.COMMON, DragonConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, DragonConfig.CLIENT_SPEC);

        // Gameplay Event Bus listeners
        NeoForge.EVENT_BUS.register(DragonEventHandlers.class);
        NeoForge.EVENT_BUS.register(DragonStructureGenerator.class);
        NeoForge.EVENT_BUS.addListener(ModCommands::register);

        LOGGER.info("Dragon Awakening initialized for Minecraft 1.21.1 (NeoForge + GeckoLib).");
    }
}
