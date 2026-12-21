package com.dragonawakening.combat;

import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mastery 500 Dragon Saddle:
 * - Eastern Dragon: up to 4 riders
 * - Western Dragon: up to 5 riders
 */
public class DragonSaddleManager {
    private static final Map<UUID, List<UUID>> RIDERS_BY_DRAGON = new ConcurrentHashMap<>();

    public static boolean tryMount(ServerPlayer rider, ServerPlayer dragonOwner) {
        if (rider.getUUID().equals(dragonOwner.getUUID())) return false;
        DragonPlayerData data = ModAttachments.get(dragonOwner);

        if (!data.isSaddleUnlocked()) {
            rider.sendSystemMessage(Component.translatable("message.dragonawakening.saddle_locked")
                    .withStyle(ChatFormatting.RED));
            return false;
        }
        if (data.getForm() != DragonForm.FULL) return false;
        if (!data.isAllowSaddleRiders()) {
            rider.sendSystemMessage(Component.translatable("message.dragonawakening.saddle_denied_other")
                    .withStyle(ChatFormatting.RED));
            return false;
        }

        List<UUID> riders = RIDERS_BY_DRAGON.computeIfAbsent(dragonOwner.getUUID(), k -> new ArrayList<>());
        if (riders.contains(rider.getUUID())) {
            riders.remove(rider.getUUID());
            rider.setNoGravity(false);
            rider.sendSystemMessage(Component.translatable("message.dragonawakening.saddle_dismounted")
                    .withStyle(ChatFormatting.GRAY));
            return true;
        }

        int max = data.getMaxSaddleRiders();
        if (riders.size() >= max) {
            rider.sendSystemMessage(Component.translatable("message.dragonawakening.saddle_full", max)
                    .withStyle(ChatFormatting.YELLOW));
            return false;
        }

        riders.add(rider.getUUID());
        rider.setNoGravity(true);
        rider.fallDistance = 0;
        rider.sendSystemMessage(Component.translatable("message.dragonawakening.saddle_mounted", dragonOwner.getScoreboardName())
                .withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static void tickRiders(ServerPlayer dragonOwner) {
        List<UUID> riders = RIDERS_BY_DRAGON.get(dragonOwner.getUUID());
        if (riders == null || riders.isEmpty()) return;

        DragonPlayerData data = ModAttachments.get(dragonOwner);
        if (data.getForm() != DragonForm.FULL || !data.isAllowSaddleRiders() || !dragonOwner.isAlive()) {
            dismountAll(dragonOwner);
            return;
        }

        double yawRad = Math.toRadians(dragonOwner.getYRot());
        double backX = Math.sin(yawRad);
        double backZ = -Math.cos(yawRad);
        double rightX = Math.cos(yawRad);
        double rightZ = Math.sin(yawRad);

        riders.removeIf(riderUuid -> {
            ServerPlayer rider = dragonOwner.server.getPlayerList().getPlayer(riderUuid);
            if (rider == null || !rider.isAlive() || rider.isShiftKeyDown() || rider.level() != dragonOwner.level()) {
                if (rider != null) rider.setNoGravity(false);
                return true;
            }
            return false;
        });

        for (int i = 0; i < riders.size(); i++) {
            ServerPlayer rider = dragonOwner.server.getPlayerList().getPlayer(riders.get(i));
            if (rider == null) continue;

            Vec3 seatPos;
            if (data.getVariant() == DragonVariant.EASTERN) {
                // Seated along the long serpentine back
                double along = 1.6 + i * 1.45;
                seatPos = dragonOwner.position().add(backX * along, 2.2, backZ * along);
            } else {
                // Seated on the broad muscular Western dragon back & shoulders
                double side = (i == 0) ? 0.0 : (i % 2 == 1 ? -1.1 : 1.1);
                double along = 0.8 + (i / 2) * 1.3;
                seatPos = dragonOwner.position().add(backX * along + rightX * side, 2.6, backZ * along + rightZ * side);
            }

            rider.teleportTo(dragonOwner.serverLevel(), seatPos.x, seatPos.y, seatPos.z,
                    dragonOwner.getYRot(), dragonOwner.getXRot());
            rider.setDeltaMovement(Vec3.ZERO);
            rider.fallDistance = 0;
        }
    }

    public static void dismountAll(ServerPlayer dragonOwner) {
        List<UUID> riders = RIDERS_BY_DRAGON.remove(dragonOwner.getUUID());
        if (riders == null) return;
        for (UUID uuid : riders) {
            ServerPlayer rider = dragonOwner.server.getPlayerList().getPlayer(uuid);
            if (rider != null) {
                rider.setNoGravity(false);
                rider.fallDistance = 0;
            }
        }
    }

    public static void onPlayerDisconnect(UUID uuid) {
        RIDERS_BY_DRAGON.remove(uuid);
        RIDERS_BY_DRAGON.values().forEach(list -> list.remove(uuid));
    }
}
