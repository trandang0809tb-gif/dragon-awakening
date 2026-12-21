package com.dragonawakening.combat;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.network.ModNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class DragonEventHandlers {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        DragonPlayerData data = ModAttachments.get(player);
        data.tickTimers();

        // Passive energy regeneration
        if (data.getEnergy() < 100.0f) {
            data.setEnergy(data.getEnergy() + 0.18f);
        }

        // Observation Haki dodge charge regeneration
        int maxDodges = DragonConfig.COMMON.observationMaxDodges.get();
        if (data.getObservationDodges() < maxDodges) {
            data.setObservationRegenTimer(data.getObservationRegenTimer() + 1);
            if (data.getObservationRegenTimer() >= DragonConfig.COMMON.observationRegenTicks.get()) {
                data.setObservationRegenTimer(0);
                data.setObservationDodges(data.getObservationDodges() + 1);
            }
        } else {
            data.setObservationRegenTimer(0);
        }

        // Fury regen & transformation drain
        if (data.hasDragon()) {
            if (data.getForm() == DragonForm.NORMAL) {
                float regenPerTick = DragonConfig.COMMON.orangeFuryRegenPerSec.get().floatValue() / 20.0f;
                data.setOrangeFury(data.getOrangeFury() + regenPerTick);
                data.setFuryDraining(false);
            } else {
                data.setActiveTransformTicks(data.getActiveTransformTicks() + 1);
                float drainPerTick = (data.getForm() == DragonForm.FULL
                        ? DragonConfig.COMMON.furyDrainPerSecFull.get().floatValue()
                        : DragonConfig.COMMON.furyDrainPerSecHybrid.get().floatValue()) / 20.0f;
                data.setFuryDraining(true);

                if (data.getForm() == DragonForm.FULL) {
                    data.setRedFury(data.getRedFury() - drainPerTick);
                    if (data.getRedFury() <= 0.1f) {
                        DragonTransformationManager.detransform(player, false);
                    }
                } else {
                    data.setOrangeFury(data.getOrangeFury() - drainPerTick);
                    if (data.getOrangeFury() <= 0.1f) {
                        DragonTransformationManager.detransform(player, false);
                    }
                }

                // Max transformation safety duration
                int maxTicks = DragonConfig.COMMON.maxTransformDurationSec.get() * 20;
                if (data.getActiveTransformTicks() >= maxTicks) {
                    DragonTransformationManager.detransform(player, false);
                }

                // Keep riders synced for Saddle (Mastery 500)
                if (data.getForm() == DragonForm.FULL) {
                    DragonSaddleManager.tickRiders(player);
                }
            }
        }

        // Sync periodically (every 10 ticks) to keep client HUD & MP fresh without flooding
        if (player.tickCount % 10 == 0) {
            ModNetworking.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // 1. Check Observation Haki automatic dodge first
        if (AuxiliaryAbilityManager.tryObservationDodge(player)) {
            event.setCanceled(true);
            return;
        }

        DragonPlayerData data = ModAttachments.get(player);
        float mult = 1.0f;

        // 2. Armament Haki defense reduction
        if (data.isArmamentActive()) {
            mult -= data.getArmamentStage() * DragonConfig.COMMON.armamentDefenseBonusPerStage.get().floatValue();
        }

        // 3. Dragon Form defense reduction & Fury loss on hit
        if (data.getForm() == DragonForm.FULL) {
            mult -= DragonConfig.COMMON.fullDragonDamageReduction.get().floatValue();
            data.setRedFury(data.getRedFury() - DragonConfig.COMMON.furyLossOnHit.get().floatValue());
        } else if (data.getForm() == DragonForm.HYBRID) {
            mult -= DragonConfig.COMMON.hybridDamageReduction.get().floatValue();
            data.setOrangeFury(data.getOrangeFury() - DragonConfig.COMMON.furyLossOnHit.get().floatValue() * 0.5f);
        }

        event.setAmount(Math.max(0.5f, event.getAmount() * Math.max(0.15f, mult)));
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof ServerPlayer rider)) return;
        if (!(event.getTarget() instanceof ServerPlayer dragonOwner)) return;

        if (DragonSaddleManager.tryMount(rider, dragonOwner)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            DragonPlayerData data = ModAttachments.get(sp);
            DragonTransformationManager.applyFlightCapabilities(sp, data.getForm());
            ModNetworking.syncAll(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            DragonTransformationManager.detransform(sp, true);
            ModNetworking.syncAll(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            DragonSaddleManager.dismountAll(sp);
            DragonPlayerData data = ModAttachments.get(sp);
            DragonTransformationManager.applyFlightCapabilities(sp, data.getForm());
            ModNetworking.syncAll(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            DragonSaddleManager.onPlayerDisconnect(sp.getUUID());
            DragonSaddleManager.dismountAll(sp);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target) {
            ModNetworking.syncAll(target);
        }
    }
}
