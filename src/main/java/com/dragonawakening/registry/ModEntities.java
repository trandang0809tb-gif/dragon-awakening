package com.dragonawakening.registry;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.entity.DragonAfterimageEntity;
import com.dragonawakening.entity.DragonBeamProjectile;
import com.dragonawakening.entity.DragonMeteorProjectile;
import com.dragonawakening.entity.DragonSlashEntity;
import com.dragonawakening.entity.EasternDragonGuardianEntity;
import com.dragonawakening.entity.WesternDragonGuardianEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, DragonAwakening.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<DragonBeamProjectile>> HEATWAVE_BEAM =
            ENTITY_TYPES.register("heatwave_beam", () -> EntityType.Builder.<DragonBeamProjectile>of(
                    DragonBeamProjectile::new, MobCategory.MISC)
                    .sized(0.8f, 0.8f)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("heatwave_beam"));

    public static final DeferredHolder<EntityType<?>, EntityType<DragonMeteorProjectile>> DRAGON_METEOR =
            ENTITY_TYPES.register("dragon_meteor", () -> EntityType.Builder.<DragonMeteorProjectile>of(
                    DragonMeteorProjectile::new, MobCategory.MISC)
                    .sized(1.4f, 1.4f)
                    .clientTrackingRange(96)
                    .updateInterval(1)
                    .build("dragon_meteor"));

    public static final DeferredHolder<EntityType<?>, EntityType<DragonSlashEntity>> DRAGON_SLASH =
            ENTITY_TYPES.register("dragon_slash", () -> EntityType.Builder.<DragonSlashEntity>of(
                    DragonSlashEntity::new, MobCategory.MISC)
                    .sized(1.8f, 0.8f)
                    .clientTrackingRange(48)
                    .updateInterval(1)
                    .build("dragon_slash"));

    public static final DeferredHolder<EntityType<?>, EntityType<EasternDragonGuardianEntity>> EASTERN_GUARDIAN =
            ENTITY_TYPES.register("eastern_dragon_guardian", () -> EntityType.Builder.of(
                    EasternDragonGuardianEntity::new, MobCategory.MONSTER)
                    .sized(2.6f, 2.8f)
                    .clientTrackingRange(64)
                    .build("eastern_dragon_guardian"));

    public static final DeferredHolder<EntityType<?>, EntityType<WesternDragonGuardianEntity>> WESTERN_GUARDIAN =
            ENTITY_TYPES.register("western_dragon_guardian", () -> EntityType.Builder.of(
                    WesternDragonGuardianEntity::new, MobCategory.MONSTER)
                    .sized(3.0f, 3.0f)
                    .fireImmune()
                    .clientTrackingRange(64)
                    .build("western_dragon_guardian"));

    public static final DeferredHolder<EntityType<?>, EntityType<DragonAfterimageEntity>> AFTERIMAGE =
            ENTITY_TYPES.register("afterimage", () -> EntityType.Builder.<DragonAfterimageEntity>of(
                    DragonAfterimageEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(48)
                    .updateInterval(2)
                    .build("afterimage"));
}
