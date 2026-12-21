package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.data.DragonPlayerData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncDragonDataPayload(DragonPlayerData data) implements CustomPacketPayload {
    public static final Type<SyncDragonDataPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "sync_dragon_data"));

    public static final StreamCodec<FriendlyByteBuf, SyncDragonDataPayload> STREAM_CODEC =
            StreamCodec.composite(DragonPlayerData.STREAM_CODEC, SyncDragonDataPayload::data, SyncDragonDataPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
