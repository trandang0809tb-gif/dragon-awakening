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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DragonBeamProjectile extends Projectile {
    private static final EntityDataAccessor<Boolean> PURPLE_CHARGED =
            SynchedEntityData.defineId(DragonBeamProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SCALE =
            SynchedEntityData.defineId(DragonBeamProjectile.class, EntityDataSerializers.FLOAT);

    private float damage = 20.0f;
    private float explosionRadius = 4.0f;
    private int life = 0;
    private int maxLife = 36;

    public DragonBeamProjectile(EntityType<? extends DragonBeamProjectile> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(float damage, float explosionRadius, boolean purpleCharged, float scale, int maxLife) {
        this.damage = damage;
        this.explosionRadius = explosionRadius;
        this.entityData.set(PURPLE_CHARGED, purpleCharged);
        this.entityData.set(SCALE, scale);
        this.maxLife = maxLife;
    }

    public boolean isPurpleCharged() {
        return this.entityData.get(PURPLE_CHARGED);
    }

    public float getScale() {
        return this.entityData.get(SCALE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PURPLE_CHARGED, false);
        builder.define(SCALE, 1.0f);
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life > maxLife) {
            discard();
            return;
        }

        Vec3 motion = getDeltaMovement();
        Vec3 next = position().add(motion);

        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            if (!level().isClientSide) {
                explode(hit.getLocation());
            }
            discard();
            return;
        }

        setPos(next.x, next.y, next.z);

        if (level().isClientSide) {
            level().addParticle(isPurpleCharged() ? ModParticles.DRAGON_PLASMA.get() : ModParticles.DRAGON_FIRE.get(),
                    getX(), getY(), getZ(), 0, 0.02, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide) {
            explode(result.getLocation());
            discard();
        }
    }

    private void explode(Vec3 center) {
        if (!(level() instanceof ServerLevel sl)) return;
        Entity owner = getOwner();

        AABB area = new AABB(center, center).inflate(explosionRadius);
        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != owner && !e.isAlliedTo(owner));

        int burnSec = DragonConfig.COMMON.burnDurationSeconds.get();
        for (LivingEntity target : targets) {
            target.hurt(sl.damageSources().mobProjectile(this, owner instanceof LivingEntity lo ? lo : null), damage);
            target.igniteForSeconds(burnSec);
            Vec3 push = target.position().subtract(center).normalize().scale(0.85 * getScale());
            target.push(push.x, 0.35, push.z);
        }

        int count = Math.min(18, DragonConfig.COMMON.maxParticlesPerEffect.get());
        sl.sendParticles(isPurpleCharged() ? ModParticles.DRAGON_PLASMA.get() : ModParticles.DRAGON_FIRE.get(),
                center.x, center.y, center.z, count, explosionRadius * 0.3, explosionRadius * 0.25, explosionRadius * 0.3, 0.12);
        sl.sendParticles(ModParticles.SHOCKWAVE.get(),
                center.x, center.y, center.z, 2, 0.2, 0.1, 0.2, 0.0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.explosionRadius = tag.getFloat("Radius");
        this.life = tag.getInt("Life");
        this.maxLife = tag.getInt("MaxLife");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Damage", damage);
        tag.putFloat("Radius", explosionRadius);
        tag.putInt("Life", life);
        tag.putInt("MaxLife", maxLife);
    }
}
