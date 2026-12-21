package com.dragonawakening.combat;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.network.ModNetworking;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public class DragonTransformationManager {
    public static void triggerEvolution(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        if (!data.hasDragon() || data.getVariant() == DragonVariant.NONE) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.no_variant")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        if (data.getCdV() > 0 || data.getTransformAnimTimer() > 0) return;

        int reqMastery = DragonConfig.COMMON.masteryV.get();
        if (data.getMastery() < reqMastery) {
            player.sendSystemMessage(Component.translatable("message.dragonawakening.mastery_locked", "Imperial Evolution (V)", reqMastery)
                    .withStyle(ChatFormatting.RED));
            return;
        }

        double hybridThresh = DragonConfig.COMMON.hybridFuryThreshold.get();
        double fullThresh = DragonConfig.COMMON.fullDragonFuryThreshold.get();

        if (data.getForm() == DragonForm.FULL) {
            detransform(player, false);
        } else if (data.getForm() == DragonForm.HYBRID) {
            if (data.getRedFury() >= fullThresh) {
                transformTo(player, DragonForm.FULL);
            } else {
                detransform(player, false);
            }
        } else {
            if (data.getRedFury() >= fullThresh) {
                transformTo(player, DragonForm.FULL);
            } else if (data.getOrangeFury() >= hybridThresh) {
                transformTo(player, DragonForm.HYBRID);
            } else {
                player.sendSystemMessage(Component.translatable("message.dragonawakening.need_fury", (int) hybridThresh)
                        .withStyle(ChatFormatting.GOLD));
            }
        }
    }

    public static void transformTo(ServerPlayer player, DragonForm targetForm) {
        DragonPlayerData data = ModAttachments.get(player);
        data.setForm(targetForm);
        data.setTransformingOut(false);
        data.setTransformAnimTimer(targetForm == DragonForm.FULL ? 32 : 20);
        data.setActiveTransformTicks(0);
        data.setCdV(DragonConfig.COMMON.transformCooldown.get());
        data.setActionAnim("transform", targetForm == DragonForm.FULL ? 32 : 20);
        data.setFuryDraining(targetForm != DragonForm.NORMAL);

        applyFlightCapabilities(player, targetForm);

        ServerLevel sl = player.serverLevel();
        sl.playSound(null, player.blockPosition(), ModSounds.DRAGON_TRANSFORM.get(),
                SoundSource.PLAYERS, 1.3f, targetForm == DragonForm.FULL ? 0.8f : 1.05f);
        sl.playSound(null, player.blockPosition(), ModSounds.DRAGON_ROAR.get(),
                SoundSource.PLAYERS, 1.0f, data.getVariant() == DragonVariant.EASTERN ? 1.1f : 0.75f);

        int count = Math.min(24, DragonConfig.COMMON.maxParticlesPerEffect.get());
        sl.sendParticles(data.getVariant() == DragonVariant.EASTERN ? ModParticles.ENERGY_RING.get() : ModParticles.DRAGON_FIRE.get(),
                player.getX(), player.getY() + 1.2, player.getZ(), count, 1.2, 1.1, 1.2, 0.12);
        sl.sendParticles(ModParticles.SHOCKWAVE.get(),
                player.getX(), player.getY() + 0.5, player.getZ(), 2, 0.4, 0.1, 0.4, 0.0);

        player.refreshDimensions();
        ModNetworking.syncAll(player);
    }

    public static void detransform(ServerPlayer player, boolean silent) {
        DragonPlayerData data = ModAttachments.get(player);
        if (data.getForm() == DragonForm.NORMAL) return;

        DragonSaddleManager.dismountAll(player);

        data.setForm(DragonForm.NORMAL);
        data.setTransformingOut(true);
        data.setTransformAnimTimer(18);
        data.setFuryDraining(false);
        data.setHoldingPrimary(false);
        data.setHoldingSoar(false);
        data.setActionAnim("detransform", 18);

        applyFlightCapabilities(player, DragonForm.NORMAL);

        if (!silent) {
            ServerLevel sl = player.serverLevel();
            sl.playSound(null, player.blockPosition(), ModSounds.DRAGON_DETRANSFORM.get(),
                    SoundSource.PLAYERS, 1.0f, 1.0f);
            sl.sendParticles(ModParticles.MAGMA_EMBER.get(),
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    14, 0.7, 0.8, 0.7, 0.08);
        }

        player.refreshDimensions();
        ModNetworking.syncAll(player);
    }

    public static void applyFlightCapabilities(ServerPlayer player, DragonForm form) {
        if (player.isCreative() || player.isSpectator()) return;
        if (form == DragonForm.FULL || form == DragonForm.HYBRID) {
            player.getAbilities().mayfly = true;
            player.getAbilities().setFlyingSpeed(form == DragonForm.FULL ? 0.08f : 0.06f);
        } else {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getAbilities().setFlyingSpeed(0.05f);
        }
        player.onUpdateAbilities();
    }
}
