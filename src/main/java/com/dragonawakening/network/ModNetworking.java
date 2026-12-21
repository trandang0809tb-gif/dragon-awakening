package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.client.ClientDragonCache;
import com.dragonawakening.combat.AuxiliaryAbilityManager;
import com.dragonawakening.combat.DragonSaddleManager;
import com.dragonawakening.combat.DragonSkillManager;
import com.dragonawakening.combat.DragonTransformationManager;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonSkin;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetworking {
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(DragonAwakening.MOD_ID).versioned("1.0.0");

        registrar.playToClient(
                SyncDragonDataPayload.TYPE,
                SyncDragonDataPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientDragonCache.handleSelfSync(payload.data()))
        );

        registrar.playToClient(
                SyncOtherPlayerPayload.TYPE,
                SyncOtherPlayerPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientDragonCache.handleOtherSync(payload))
        );

        registrar.playToClient(
                OpenSelectionGuiPayload.TYPE,
                OpenSelectionGuiPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(ClientDragonCache::openSelectionScreen)
        );

        registrar.playToServer(
                SkillActionPayload.TYPE,
                SkillActionPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (!(ctx.player() instanceof ServerPlayer sp)) return;
                    DragonSkillManager.handleAction(sp, payload.actionId(), payload.phase(), payload.chargeTicks());
                })
        );

        registrar.playToServer(
                SelectVariantPayload.TYPE,
                SelectVariantPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (!(ctx.player() instanceof ServerPlayer sp)) return;
                    DragonPlayerData data = ModAttachments.get(sp);
                    if (!data.hasDragon()) return;
                    DragonVariant target = DragonVariant.byOrdinal(payload.variantOrdinal());
                    if (target == DragonVariant.EASTERN && data.isEasternUnlocked()) {
                        data.setVariant(DragonVariant.EASTERN);
                        sp.sendSystemMessage(Component.translatable("message.dragonawakening.variant_selected", "Eastern Dragon")
                                .withStyle(ChatFormatting.AQUA));
                    } else if (target == DragonVariant.WESTERN && data.isWesternUnlocked()) {
                        data.setVariant(DragonVariant.WESTERN);
                        sp.sendSystemMessage(Component.translatable("message.dragonawakening.variant_selected", "Western Dragon")
                                .withStyle(ChatFormatting.GREEN));
                    }
                    syncAll(sp);
                })
        );

        registrar.playToServer(
                SelectSkinPayload.TYPE,
                SelectSkinPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (!(ctx.player() instanceof ServerPlayer sp)) return;
                    DragonPlayerData data = ModAttachments.get(sp);
                    DragonSkin skin = DragonSkin.byOrdinal(payload.skinOrdinal());
                    data.setActiveSkin(skin);
                    sp.sendSystemMessage(Component.translatable("message.dragonawakening.skin_changed", skin.getDisplayName())
                            .withStyle(ChatFormatting.GOLD));
                    syncAll(sp);
                })
        );

        registrar.playToServer(
                SaddlePermissionPayload.TYPE,
                SaddlePermissionPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (!(ctx.player() instanceof ServerPlayer sp)) return;
                    DragonPlayerData data = ModAttachments.get(sp);
                    data.setAllowSaddleRiders(payload.allow());
                    if (!payload.allow()) {
                        DragonSaddleManager.dismountAll(sp);
                    }
                    sp.sendSystemMessage(Component.translatable(payload.allow()
                            ? "message.dragonawakening.saddle_allowed"
                            : "message.dragonawakening.saddle_denied").withStyle(ChatFormatting.YELLOW));
                    syncAll(sp);
                })
        );
    }

    public static void syncPlayer(ServerPlayer player) {
        DragonPlayerData data = ModAttachments.get(player);
        PacketDistributor.sendToPlayer(player, new SyncDragonDataPayload(data));
    }

    public static void syncAll(ServerPlayer player) {
        syncPlayer(player);
        DragonPlayerData data = ModAttachments.get(player);
        SyncOtherPlayerPayload other = new SyncOtherPlayerPayload(
                player.getUUID(),
                data.getVariant().ordinal(),
                data.getForm().ordinal(),
                data.getActiveSkin().ordinal(),
                data.getActiveActionAnim(),
                data.isArmamentActive(),
                data.getArmamentStage(),
                data.isObservationActive(),
                data.getTransformAnimTimer() > 0,
                data.isTransformingOut(),
                data.isAllowSaddleRiders(),
                data.isSaddleUnlocked()
        );
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, other);
    }
}
