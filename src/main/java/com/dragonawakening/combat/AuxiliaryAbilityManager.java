package com.dragonawakening.combat;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.entity.DragonAfterimageEntity;
import com.dragonawakening.network.ModNetworking;
import com.dragonawakening.registry.ModEntities;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AuxiliaryAbilityManager {

    /**
     * R - Soru / Flash Step: safe raycast teleport, never clips inside solid blocks.
     */
    public static void triggerSoru(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        if (data.getCdSoru() > 0) return;

        float cost = DragonConfig.COMMON.soruEnergyCost.get().floatValue();
        if (data.getEnergy() < cost) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.low_energy")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        double maxRange = DragonConfig.COMMON.soruRange.get();
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 desiredEnd = start.add(look.scale(maxRange));

        BlockHitResult hit = player.level().clip(new ClipContext(
                start, desiredEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));

        Vec3 targetPos = (hit.getType() == HitResult.Type.BLOCK)
                ? hit.getLocation().subtract(look.scale(0.9))
                : desiredEnd;

        // Safety check: ensure we don't land inside solid blocks
        BlockPos feet = BlockPos.containing(targetPos.x, targetPos.y, targetPos.z);
        if (!player.level().getBlockState(feet).getCollisionShape(player.level(), feet).isEmpty()) {
            targetPos = new Vec3(targetPos.x, feet.above().getY(), targetPos.z);
        }
        BlockPos head = BlockPos.containing(targetPos.x, targetPos.y + 1.0, targetPos.z);
        if (!player.level().getBlockState(head).getCollisionShape(player.level(), head).isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.soru_blocked")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        ServerLevel sl = player.serverLevel();
        spawnAfterimage(sl, player.position(), player.getYRot());
        sl.sendParticles(ModParticles.SORU_WIND.get(),
                player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.35, 0.6, 0.35, 0.12);

        player.teleportTo(sl, targetPos.x, targetPos.y, targetPos.z, player.getYRot(), player.getXRot());
        player.fallDistance = 0;

        sl.playSound(null, player.blockPosition(), ModSounds.SORU_STEP.get(), SoundSource.PLAYERS, 0.9f, 1.2f);
        sl.sendParticles(ModParticles.SORU_WIND.get(),
                player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.35, 0.6, 0.35, 0.12);

        data.setEnergy(data.getEnergy() - cost);
        data.setCdSoru(DragonConfig.COMMON.soruCooldownTicks.get());
        ModNetworking.syncAll(player);
    }

    /**
     * J - Armament Haki toggle (5 stages).
     */
    public static void toggleArmament(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        data.setArmamentActive(!data.isArmamentActive());

        ServerLevel sl = player.serverLevel();
        sl.playSound(null, player.blockPosition(), ModSounds.HAKI_ACTIVATE.get(),
                SoundSource.PLAYERS, 0.85f, data.isArmamentActive() ? 0.9f : 1.3f);

        if (data.isArmamentActive()) {
            sl.sendParticles(ModParticles.SHOCKWAVE.get(), player.getX(), player.getY() + 1.0, player.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }
        ModNetworking.syncAll(player);
    }

    /**
     * K - Observation Haki toggle (dodge charges + outline sense).
     */
    public static void toggleObservation(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        data.setObservationActive(!data.isObservationActive());

        ServerLevel sl = player.serverLevel();
        sl.playSound(null, player.blockPosition(), ModSounds.HAKI_ACTIVATE.get(),
                SoundSource.PLAYERS, 0.8f, data.isObservationActive() ? 1.45f : 0.7f);

        ModNetworking.syncAll(player);
    }

    /**
     * Attempts an automatic Observation Haki dodge on incoming damage.
     * Returns true if the attack was successfully dodged.
     */
    public static boolean tryObservationDodge(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        if (!data.isObservationActive() || data.getObservationDodges() <= 0) return false;

        data.setObservationDodges(data.getObservationDodges() - 1);
        data.setObservationDodgeFlash(12);

        ServerLevel sl = player.serverLevel();
        spawnAfterimage(sl, player.position(), player.getYRot());

        // Quick side-step impulse
        double sideRad = Math.toRadians(player.getYRot() + (player.getRandom().nextBoolean() ? 90 : -90));
        Vec3 step = new Vec3(Math.cos(sideRad) * 1.1, 0.15, Math.sin(sideRad) * 1.1);
        player.setDeltaMovement(step);
        player.hurtMarked = true;

        sl.playSound(null, player.blockPosition(), ModSounds.OBSERVATION_DODGE.get(),
                SoundSource.PLAYERS, 0.9f, 1.3f);
        sl.sendParticles(ModParticles.SORU_WIND.get(),
                player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.3, 0.5, 0.3, 0.08);

        ModNetworking.syncAll(player);
        return true;
    }

    private static void spawnAfterimage(ServerLevel sl, Vec3 pos, float yaw) {
        DragonAfterimageEntity ghost = new DragonAfterimageEntity(ModEntities.AFTERIMAGE.get(), sl);
        ghost.moveTo(pos.x, pos.y, pos.z, yaw, 0);
        sl.addFreshEntity(ghost);
    }
}
