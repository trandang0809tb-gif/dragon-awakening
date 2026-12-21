package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SelectSkinPayload(int skinOrdinal) implements CustomPacketPayload {
    public static final Type<SelectSkinPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "select_skin"));

    public static final StreamCodec<FriendlyByteBuf, SelectSkinPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SelectSkinPayload::skinOrdinal, SelectSkinPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
