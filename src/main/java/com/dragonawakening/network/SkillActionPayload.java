package com.dragonawakening.network;

import com.dragonawakening.DragonAwakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * actionId: 0=M1, 1=Z, 2=X, 3=C, 4=V, 5=F, 6=R(Soru), 7=J(Armament), 8=K(Observation)
 * phase: 0=PRESS, 1=HOLD, 2=RELEASE
 */
public record SkillActionPayload(int actionId, int phase, int chargeTicks) implements CustomPacketPayload {
    public static final Type<SkillActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "skill_action"));

    public static final StreamCodec<FriendlyByteBuf, SkillActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SkillActionPayload::actionId,
            ByteBufCodecs.VAR_INT, SkillActionPayload::phase,
            ByteBufCodecs.VAR_INT, SkillActionPayload::chargeTicks,
            SkillActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
