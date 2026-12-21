package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenSelectionGuiPayload() implements CustomPacketPayload {
    public static final Type<OpenSelectionGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "open_selection_gui"));

    public static final StreamCodec<FriendlyByteBuf, OpenSelectionGuiPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenSelectionGuiPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
