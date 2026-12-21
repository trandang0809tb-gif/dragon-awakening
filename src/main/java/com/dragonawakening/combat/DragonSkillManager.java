package com.dragonawakening.combat;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.entity.DragonBeamProjectile;
import com.dragonawakening.entity.DragonMeteorProjectile;
import com.dragonawakening.entity.DragonSlashEntity;
import com.dragonawakening.network.ModNetworking;
import com.dragonawakening.registry.ModEntities;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Server-authoritative execution for all Dragon skills:
 * actionId: 0=M1, 1=Z(Heatwave Cannon), 2=X(Infernal Pincer), 3=C(Scorching Downfall),
 *           4=V(Imperial Evolution), 5=F(Draconic Soar), 6=R(Soru), 7=J(Armament), 8=K(Observation)
 * phase: 0=PRESS, 1=HOLD, 2=RELEASE
 */
public class DragonSkillManager {

    public static void handleAction(ServerPlayer player, int actionId, int phase, int chargeTicks) {
        if (actionId == 6 && phase == 0) {
            AuxiliaryAbilityManager.triggerSoru(player);
            return;
        }
        if (actionId == 7 && phase == 0) {
            AuxiliaryAbilityManager.toggleArmament(player);
            return;
        }
        if (actionId == 8 && phase == 0) {
            AuxiliaryAbilityManager.toggleObservation(player);
            return;
        }

        DragonPlayerData data = ModAttachments.get(player);
        if (!data.hasDragon() || data.getVariant() == DragonVariant.NONE) return;

        switch (actionId) {
            case 0 -> handleM1(player, data, phase);
            case 1 -> handleHeatwaveCannon(player, data, phase, chargeTicks);
            case 2 -> handleInfernalPincer(player, data, phase);
            case 3 -> handleScorchingDownfall(player, data, phase, chargeTicks);
            case 4 -> { if (phase == 0) DragonTransformationManager.triggerEvolution(player); }
            case 5 -> handleDraconicSoar(player, data, phase);
        }
    }

    private static boolean checkMastery(ServerPlayer player, DragonPlayerData data, String skillName, int req) {
        if (data.getMastery() < req) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.mastery_locked", skillName, req)
                    .withStyle(ChatFormatting.RED));
            return false;
        }
        return true;
    }

    private static void consumeFury(DragonPlayerData data, float cost) {
        if (data.getForm() == DragonForm.FULL) {
            data.setRedFury(data.getRedFury() - cost);
            data.setFuryDraining(true);
        } else if (data.getForm() == DragonForm.HYBRID) {
            data.setOrangeFury(data.getOrangeFury() - cost * 0.6f);
            data.setFuryDraining(true);
        }
    }

    private static void awardHitRewards(ServerPlayer player, DragonPlayerData data, int masteryExp) {
        float gain = DragonConfig.COMMON.redFuryGainPerHit.get().floatValue();
        data.setRedFury(data.getRedFury() + gain);
        int prevMastery = data.getMastery();
        if (data.addMasteryExp(masteryExp)) {
            checkMilestoneUnlock(player, prevMastery, data.getMastery());
        }
        if (data.isArmamentActive() && data.addArmamentExp(8)) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.armament_stage_up", data.getArmamentStage())
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
        }
    }

    private static void checkMilestoneUnlock(ServerPlayer player, int oldM, int newM) {
        int[] milestones = {
                DragonConfig.COMMON.masteryZ.get(),
                DragonConfig.COMMON.masteryF.get(),
                DragonConfig.COMMON.masteryX.get(),
                DragonConfig.COMMON.masteryC.get(),
                DragonConfig.COMMON.masteryV.get(),
                DragonConfig.COMMON.masterySaddle.get()
        };
        String[] names = {
                "Heatwave Cannon (Z)",
                "Draconic Soar (F)",
                "Infernal Pincer (X)",
                "Scorching Downfall (C)",
                "Imperial Evolution (V)",
                "Dragon Saddle (Ride Allies)"
        };
        for (int i = 0; i < milestones.length; i++) {
            if (oldM < milestones[i] && newM >= milestones[i]) {
                player.sendSystemMessage(Component.translatable("message.dragonawakening.skill_unlocked", names[i], milestones[i])
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            }
        }
    }

    // =========================================================================
    // 1. M1 - Normal Attack / Continuous Flame Breath
    // =========================================================================
    private static void handleM1(ServerPlayer player, DragonPlayerData data, int phase) {
        ServerLevel sl = player.serverLevel();
        DragonForm form = data.getForm();

        if (form == DragonForm.FULL) {
            data.setHoldingPrimary(phase != 2);
            if (phase == 2) {
                ModNetworking.syncAll(player);
                return;
            }
            // Dragon continuous fire breath cone
            boolean eastern = data.getVariant() == DragonVariant.EASTERN;
            data.setActionAnim("breath", 10);
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();
            float dmg = DragonConfig.COMMON.m1DragonDamage.get().floatValue();
            if (data.isArmamentActive()) {
                dmg += data.getArmamentStage() * DragonConfig.COMMON.armamentAttackBonusPerStage.get().floatValue();
            }

            Vec3 mouth = eye.add(look.scale(2.2));
            sl.sendParticles(eastern ? ModParticles.DRAGON_FIRE.get() : ModParticles.MAGMA_EMBER.get(),
                    mouth.x + look.x * 2.5, mouth.y + look.y * 2.5, mouth.z + look.z * 2.5,
                    6, 0.8, 0.8, 0.8, 0.14);

            double coneRange = eastern ? 16.0 : 14.0;
            AABB coneBox = player.getBoundingBox().expandTowards(look.scale(coneRange)).inflate(3.0);
            List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, coneBox,
                    e -> e.isAlive() && e != player && !e.isAlliedTo(player));
            for (LivingEntity target : targets) {
                Vec3 toTarget = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eye).normalize();
                if (toTarget.dot(look) > 0.72) {
                    target.hurt(sl.damageSources().playerAttack(player), dmg * 0.45f);
                    target.igniteForSeconds(DragonConfig.COMMON.burnDurationSeconds.get());
                    awardHitRewards(player, data, 4);
                }
            }
            consumeFury(data, 0.8f);
            ModNetworking.syncAll(player);
            return;
        }

        if (phase != 0) return;

        // Normal (3-hit combo) or Hybrid (5-hit combo) claw attack
        int maxCombo = (form == DragonForm.HYBRID) ? 5 : 3;
        int nextCombo = (data.getM1Combo() % maxCombo) + 1;
        data.setM1Combo(nextCombo);
        data.setM1ResetTimer(30);
        data.setActionAnim("attack_" + nextCombo, 12);

        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(player.getDeltaMovement().add(look.x * 0.45, 0.05, look.z * 0.45));
        player.hurtMarked = true;

        float dmg = (form == DragonForm.HYBRID)
                ? DragonConfig.COMMON.m1HybridDamage.get().floatValue()
                : DragonConfig.COMMON.m1NormalDamage.get().floatValue();
        if (data.isArmamentActive()) {
            dmg += data.getArmamentStage() * DragonConfig.COMMON.armamentAttackBonusPerStage.get().floatValue();
        }
        double reach = (form == DragonForm.HYBRID) ? 5.2 : 3.8;
        AABB box = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.5);
        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && e != player && !e.isAlliedTo(player));

        for (LivingEntity t : targets) {
            t.hurt(sl.damageSources().playerAttack(player), dmg);
            if (form == DragonForm.HYBRID || nextCombo == maxCombo) {
                t.igniteForSeconds(DragonConfig.COMMON.burnDurationSeconds.get());
            }
            t.push(look.x * 0.45, 0.2, look.z * 0.45);
            awardHitRewards(player, data, 10);
        }

        Vec3 slashPos = player.getEyePosition().add(look.scale(2.0));
        sl.sendParticles(ModParticles.DRAGON_FIRE.get(), slashPos.x, slashPos.y, slashPos.z,
                form == DragonForm.HYBRID ? 8 : 5, 0.6, 0.4, 0.6, 0.06);
        sl.playSound(null, player.blockPosition(), ModSounds.INFERNAL_PINCER.get(),
                SoundSource.PLAYERS, 0.6f, 0.9f + nextCombo * 0.12f);

        ModNetworking.syncAll(player);
    }

    // =========================================================================
    // 2. Z - Heatwave Cannon
    // =========================================================================
    private static void handleHeatwaveCannon(ServerPlayer player, DragonPlayerData data, int phase, int chargeTicks) {
        if (!checkMastery(player, data, "Heatwave Cannon (Z)", DragonConfig.COMMON.masteryZ.get())) return;
        if (data.getCdZ() > 0 && phase == 0) return;

        if (phase == 0 || phase == 1) {
            data.setChargeTicks(Math.min(60, chargeTicks));
            data.setActionAnim("charge_z", 15);
            if (player.level() instanceof ServerLevel sl && phase == 1 && chargeTicks % 6 == 0) {
                Vec3 mouth = player.getEyePosition().add(player.getLookAngle().scale(2.2));
                boolean purple = chargeTicks >= 35 && data.getVariant() == DragonVariant.EASTERN;
                sl.sendParticles(purple ? ModParticles.DRAGON_PLASMA.get() : ModParticles.ENERGY_RING.get(),
                        mouth.x, mouth.y, mouth.z, 3, 0.25, 0.25, 0.25, 0.02);
            }
            return;
        }

        // Release -> Fire Heatwave Cannon
        ServerLevel sl = player.serverLevel();
        float chargeBonus = 1.0f + Math.min(1.0f, chargeTicks / 40.0f);
        boolean purple = data.getVariant() == DragonVariant.EASTERN && chargeTicks >= 30;
        DragonForm form = data.getForm();
        float formMult = form == DragonForm.FULL ? 1.55f : (form == DragonForm.HYBRID ? 1.25f : 1.0f);

        float damage = DragonConfig.COMMON.heatwaveDamage.get().floatValue() * formMult * chargeBonus;
        float radius = (form == DragonForm.FULL ? 6.0f : (form == DragonForm.HYBRID ? 4.5f : 3.2f)) * chargeBonus;

        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawn = player.getEyePosition().add(look.scale(2.0));

        DragonBeamProjectile beam = new DragonBeamProjectile(ModEntities.HEATWAVE_BEAM.get(), sl);
        beam.setOwner(player);
        beam.setPos(spawn.x, spawn.y, spawn.z);
        beam.setDeltaMovement(look.scale(2.2));
        beam.configure(damage, radius, purple, formMult * chargeBonus * 0.85f, 38);
        sl.addFreshEntity(beam);

        sl.playSound(null, player.blockPosition(), ModSounds.HEATWAVE_BEAM.get(),
                SoundSource.PLAYERS, 1.3f, purple ? 0.75f : 1.0f);

        data.setCdZ(DragonConfig.COMMON.heatwaveCooldown.get());
        data.setChargeTicks(0);
        data.setActionAnim("beam", 20);
        consumeFury(data, DragonConfig.COMMON.skillFuryCost.get().floatValue());
        awardHitRewards(player, data, 18);
        ModNetworking.syncAll(player);
    }

    // =========================================================================
    // 3. X - Infernal Pincer
    // =========================================================================
    private static void handleInfernalPincer(ServerPlayer player, DragonPlayerData data, int phase) {
        if (phase != 0) return;
        if (!checkMastery(player, data, "Infernal Pincer (X)", DragonConfig.COMMON.masteryX.get())) return;
        if (data.getCdX() > 0) return;

        ServerLevel sl = player.serverLevel();
        DragonForm form = data.getForm();
        Vec3 look = player.getLookAngle().normalize();
        float dmg = DragonConfig.COMMON.pincerDamage.get().floatValue();

        if (form == DragonForm.FULL && data.getVariant() == DragonVariant.WESTERN) {
            // Western Dragon: 6-slash plasma & fire barrage
            data.setActionAnim("pincer_slash", 26);
            Vec3 origin = player.getEyePosition().add(look.scale(2.5));
            for (int i = 0; i < 6; i++) {
                DragonSlashEntity slash = new DragonSlashEntity(ModEntities.DRAGON_SLASH.get(), sl);
                slash.setOwner(player);
                Vec3 offset = look.scale(i * 0.9).add(0, (i % 2 == 0 ? 0.4 : -0.3), 0);
                slash.setPos(origin.x + offset.x, origin.y + offset.y, origin.z + offset.z);
                slash.setDeltaMovement(look.scale(1.8 + i * 0.12));
                slash.configure(dmg * (i == 5 ? 0.85f : 0.42f), (i - 2.5f) * 28.0f);
                sl.addFreshEntity(slash);
            }
            sl.playSound(null, player.blockPosition(), ModSounds.INFERNAL_PINCER.get(), SoundSource.PLAYERS, 1.3f, 0.8f);
        } else {
            // Normal, Hybrid, and Eastern Dragon spiral dive lunge
            double dashPower = form == DragonForm.FULL ? 2.4 : (form == DragonForm.HYBRID ? 1.85 : 1.35);
            player.setDeltaMovement(look.x * dashPower,
                    (form == DragonForm.FULL && data.getVariant() == DragonVariant.EASTERN) ? 0.55 : look.y * dashPower + 0.2,
                    look.z * dashPower);
            player.hurtMarked = true;
            data.setActionAnim("pincer", 22);

            AABB area = player.getBoundingBox().expandTowards(look.scale(8.0)).inflate(form == DragonForm.FULL ? 4.5 : 2.5);
            List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && e != player && !e.isAlliedTo(player));
            for (LivingEntity t : targets) {
                t.hurt(sl.damageSources().playerAttack(player), dmg * (form == DragonForm.FULL ? 1.45f : 1.0f));
                t.igniteForSeconds(DragonConfig.COMMON.burnDurationSeconds.get());
                t.push(look.x * 1.1, 0.45, look.z * 1.1);
                awardHitRewards(player, data, 15);
            }

            sl.sendParticles(ModParticles.DRAGON_FIRE.get(), player.getX(), player.getY() + 1.0, player.getZ(),
                    16, 1.5, 1.0, 1.5, 0.15);
            sl.sendParticles(ModParticles.SHOCKWAVE.get(), player.getX(), player.getY() + 0.5, player.getZ(), 2, 0.3, 0.1, 0.3, 0.0);
            sl.playSound(null, player.blockPosition(), ModSounds.INFERNAL_PINCER.get(), SoundSource.PLAYERS, 1.2f, 1.0f);
        }

        data.setCdX(DragonConfig.COMMON.pincerCooldown.get());
        consumeFury(data, DragonConfig.COMMON.skillFuryCost.get().floatValue());
        ModNetworking.syncAll(player);
    }

    // =========================================================================
    // 4. C - Scorching Downfall
    // =========================================================================
    private static void handleScorchingDownfall(ServerPlayer player, DragonPlayerData data, int phase, int chargeTicks) {
        if (!checkMastery(player, data, "Scorching Downfall (C)", DragonConfig.COMMON.masteryC.get())) return;
        if (data.getCdC() > 0 && phase == 0) return;

        if (phase != 2 && phase != 0) return;
        if (phase == 0 && data.getForm() == DragonForm.HYBRID) {
            data.setActionAnim("charge_c", 16);
            return;
        }

        ServerLevel sl = player.serverLevel();
        DragonForm form = data.getForm();
        boolean eastern = data.getVariant() == DragonVariant.EASTERN;
        float dmg = DragonConfig.COMMON.downfallDamage.get().floatValue();

        Vec3 look = player.getLookAngle().normalize();
        Vec3 targetCenter = player.position().add(look.scale(14.0));

        if (form != DragonForm.FULL) {
            player.setDeltaMovement(player.getDeltaMovement().add(0, 0.75, 0));
            player.hurtMarked = true;
        }

        int count = form == DragonForm.FULL ? (eastern ? 8 : 10) : (form == DragonForm.HYBRID ? 6 : 4);
        boolean plasma = eastern && form == DragonForm.FULL;

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double spread = (form == DragonForm.FULL) ? 5.5 : 3.5;
            double ox = Math.cos(angle) * spread * (0.4 + sl.random.nextDouble() * 0.6);
            double oz = Math.sin(angle) * spread * (0.4 + sl.random.nextDouble() * 0.6);

            DragonMeteorProjectile meteor = new DragonMeteorProjectile(ModEntities.DRAGON_METEOR.get(), sl);
            meteor.setOwner(player);
            meteor.setPos(targetCenter.x + ox, targetCenter.y + 18.0 + i * 1.4, targetCenter.z + oz);
            meteor.setDeltaMovement(0, -0.45, 0);
            meteor.configure(dmg * 0.65f, form == DragonForm.FULL ? 5.0f : 3.5f, plasma, form == DragonForm.FULL ? 1.5f : 1.0f);
            sl.addFreshEntity(meteor);
        }

        sl.sendParticles(plasma ? ModParticles.DRAGON_PLASMA.get() : ModParticles.ENERGY_RING.get(),
                targetCenter.x, targetCenter.y + 14.0, targetCenter.z, 12, 2.0, 1.0, 2.0, 0.08);
        sl.playSound(null, player.blockPosition(), ModSounds.SCORCHING_DOWNFALL.get(), SoundSource.PLAYERS, 1.4f, 0.85f);

        data.setCdC(DragonConfig.COMMON.downfallCooldown.get());
        data.setActionAnim("downfall", 28);
        consumeFury(data, DragonConfig.COMMON.skillFuryCost.get().floatValue() * 1.4f);
        awardHitRewards(player, data, 25);
        ModNetworking.syncAll(player);
    }

    // =========================================================================
    // 5. F - Draconic Soar
    // =========================================================================
    private static void handleDraconicSoar(ServerPlayer player, DragonPlayerData data, int phase) {
        if (!checkMastery(player, data, "Draconic Soar (F)", DragonConfig.COMMON.masteryF.get())) return;
        if (phase == 2) {
            data.setHoldingSoar(false);
            ModNetworking.syncAll(player);
            return;
        }
        if (phase == 0 && data.getCdF() > 0) return;

        data.setHoldingSoar(true);
        data.setActionAnim("soar", 14);
        Vec3 look = player.getLookAngle().normalize();
        double speed = DragonConfig.COMMON.soarDashSpeed.get()
                * (data.getForm() == DragonForm.FULL ? 1.15 : (data.getForm() == DragonForm.HYBRID ? 0.95 : 0.78));
        player.setDeltaMovement(look.scale(speed));
        player.hurtMarked = true;
        player.fallDistance = 0;

        ServerLevel sl = player.serverLevel();
        if (phase == 0) {
            sl.playSound(null, player.blockPosition(), ModSounds.DRACONIC_SOAR.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            data.setCdF(DragonConfig.COMMON.soarCooldown.get());
        }
        sl.sendParticles(ModParticles.SORU_WIND.get(), player.getX(), player.getY() + 1.0, player.getZ(),
                4, 0.5, 0.5, 0.5, 0.06);

        // Collision grab/knockback
        AABB box = player.getBoundingBox().inflate(1.8);
        List<LivingEntity> hit = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && e != player && !e.isAlliedTo(player));
        if (!hit.isEmpty()) {
            float dmg = DragonConfig.COMMON.soarImpactDamage.get().floatValue();
            for (LivingEntity t : hit) {
                t.hurt(sl.damageSources().playerAttack(player), dmg);
                t.push(look.x * 1.25, 0.45, look.z * 1.25);
                awardHitRewards(player, data, 10);
            }
        }
        ModNetworking.syncAll(player);
    }
}
