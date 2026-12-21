package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SaddlePermissionPayload(boolean allow) implements CustomPacketPayload {
    public static final Type<SaddlePermissionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "saddle_permission"));

    public static final StreamCodec<FriendlyByteBuf, SaddlePermissionPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, SaddlePermissionPayload::allow, SaddlePermissionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
