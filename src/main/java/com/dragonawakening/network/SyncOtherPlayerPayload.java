package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SyncOtherPlayerPayload(
        UUID playerUuid,
        int variantOrdinal,
        int formOrdinal,
        int skinOrdinal,
        String actionAnim,
        boolean armamentActive,
        int armamentStage,
        boolean observationActive,
        boolean transforming,
        boolean transformingOut,
        boolean allowSaddle,
        boolean saddleUnlocked
) implements CustomPacketPayload {
    public static final Type<SyncOtherPlayerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "sync_other_player"));

    public static final StreamCodec<FriendlyByteBuf, SyncOtherPlayerPayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncOtherPlayerPayload decode(FriendlyByteBuf buf) {
                    return new SyncOtherPlayerPayload(
                            UUIDUtil.STREAM_CODEC.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.STRING_UTF8.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf)
                    );
                }

                @Override
                public void encode(FriendlyByteBuf buf, SyncOtherPlayerPayload p) {
                    UUIDUtil.STREAM_CODEC.encode(buf, p.playerUuid);
                    ByteBufCodecs.VAR_INT.encode(buf, p.variantOrdinal);
                    ByteBufCodecs.VAR_INT.encode(buf, p.formOrdinal);
                    ByteBufCodecs.VAR_INT.encode(buf, p.skinOrdinal);
                    ByteBufCodecs.STRING_UTF8.encode(buf, p.actionAnim);
                    ByteBufCodecs.BOOL.encode(buf, p.armamentActive);
                    ByteBufCodecs.VAR_INT.encode(buf, p.armamentStage);
                    ByteBufCodecs.BOOL.encode(buf, p.observationActive);
                    ByteBufCodecs.BOOL.encode(buf, p.transforming);
                    ByteBufCodecs.BOOL.encode(buf, p.transformingOut);
                    ByteBufCodecs.BOOL.encode(buf, p.allowSaddle);
                    ByteBufCodecs.BOOL.encode(buf, p.saddleUnlocked);
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
