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

import java.util.List;

public class DragonMeteorProjectile extends Projectile {
    private static final EntityDataAccessor<Boolean> PLASMA =
            SynchedEntityData.defineId(DragonMeteorProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(DragonMeteorProjectile.class, EntityDataSerializers.FLOAT);

    private float damage = 16.0f;
    private float radius = 4.5f;
    private int life = 0;

    public DragonMeteorProjectile(EntityType<? extends DragonMeteorProjectile> type, Level level) {
        super(type, level);
    }

    public void configure(float damage, float radius, boolean plasma, float size) {
        this.damage = damage;
        this.radius = radius;
        this.entityData.set(PLASMA, plasma);
        this.entityData.set(SIZE, size);
    }

    public boolean isPlasma() {
        return this.entityData.get(PLASMA);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PLASMA, false);
        builder.define(SIZE, 1.0f);
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life > 120) {
            discard();
            return;
        }

        Vec3 motion = getDeltaMovement().add(0, -0.055, 0);
        setDeltaMovement(motion);
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);

        if (level().isClientSide) {
            level().addParticle(isPlasma() ? ModParticles.DRAGON_PLASMA.get() : ModParticles.MAGMA_EMBER.get(),
                    getX(), getY(), getZ(), 0, 0.05, 0);
        }

        if (!level().isClientSide) {
            boolean hitBlock = !level().getBlockState(blockPosition()).isAir();
            AABB touchBox = getBoundingBox().inflate(0.5);
            Entity owner = getOwner();
            boolean hitEntity = !level().getEntitiesOfClass(LivingEntity.class, touchBox,
                    e -> e.isAlive() && e != owner).isEmpty();
            if (hitBlock || hitEntity) {
                impact();
                discard();
            }
        }
    }

    private void impact() {
        if (!(level() instanceof ServerLevel sl)) return;
        Entity owner = getOwner();
        Vec3 c = position();

        AABB area = new AABB(c, c).inflate(radius);
        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != owner && !e.isAlliedTo(owner));

        int burn = DragonConfig.COMMON.burnDurationSeconds.get();
        for (LivingEntity target : targets) {
            target.hurt(sl.damageSources().mobProjectile(this, owner instanceof LivingEntity lo ? lo : null), damage);
            target.igniteForSeconds(burn);
            Vec3 knock = target.position().subtract(c).normalize().scale(0.6);
            target.push(knock.x, 0.45, knock.z);
        }

        int pCount = Math.min(20, DragonConfig.COMMON.maxParticlesPerEffect.get());
        sl.sendParticles(isPlasma() ? ModParticles.DRAGON_PLASMA.get() : ModParticles.DRAGON_FIRE.get(),
                c.x, c.y + 0.3, c.z, pCount, radius * 0.35, 0.5, radius * 0.35, 0.14);
        sl.sendParticles(ModParticles.SHOCKWAVE.get(), c.x, c.y + 0.2, c.z, 2, 0.2, 0.1, 0.2, 0.0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.radius = tag.getFloat("Radius");
        this.life = tag.getInt("Life");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Damage", damage);
        tag.putFloat("Radius", radius);
        tag.putInt("Life", life);
    }
}
