package com.dragonawakening.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class DragonAfterimageEntity extends Entity {
    private int life = 0;
    private static final int MAX_LIFE = 12;

    public DragonAfterimageEntity(EntityType<? extends DragonAfterimageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public float getAlpha() {
        return Math.max(0.0f, 1.0f - (float) life / MAX_LIFE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life >= MAX_LIFE) {
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.life = tag.getInt("Life");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
    }
}
