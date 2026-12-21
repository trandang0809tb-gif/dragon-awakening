package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SelectVariantPayload(int variantOrdinal) implements CustomPacketPayload {
    public static final Type<SelectVariantPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "select_variant"));

    public static final StreamCodec<FriendlyByteBuf, SelectVariantPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SelectVariantPayload::variantOrdinal, SelectVariantPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
