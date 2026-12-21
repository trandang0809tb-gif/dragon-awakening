package com.dragonawakening.entity;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.registry.ModParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class DragonSlashEntity extends Projectile {
    private static final EntityDataAccessor<Float> TILT =
            SynchedEntityData.defineId(DragonSlashEntity.class, EntityDataSerializers.FLOAT);

    private float damage = 8.0f;
    private int life = 0;
    private final Set<UUID> hitEntities = new HashSet<>();

    public DragonSlashEntity(EntityType<? extends DragonSlashEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(float damage, float tiltAngle) {
        this.damage = damage;
        this.entityData.set(TILT, tiltAngle);
    }

    public float getTilt() {
        return this.entityData.get(TILT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TILT, 0.0f);
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life > 14) {
            discard();
            return;
        }

        Vec3 motion = getDeltaMovement();
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);

        if (level().isClientSide) {
            level().addParticle(ModParticles.DRAGON_PLASMA.get(), getX(), getY(), getZ(), 0, 0.02, 0);
        } else if (level() instanceof ServerLevel sl) {
            Entity owner = getOwner();
            AABB box = getBoundingBox().inflate(1.6, 0.9, 1.6);
            List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e.isAlive() && e != owner && !hitEntities.contains(e.getUUID()));
            int burn = DragonConfig.COMMON.burnDurationSeconds.get();
            for (LivingEntity t : targets) {
                hitEntities.add(t.getUUID());
                t.hurt(sl.damageSources().mobProjectile(this, owner instanceof LivingEntity lo ? lo : null), damage);
                t.igniteForSeconds(Math.max(1, burn / 2));
                t.push(motion.x * 0.45, 0.2, motion.z * 0.45);
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.life = tag.getInt("Life");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Damage", damage);
        tag.putInt("Life", life);
    }
}
