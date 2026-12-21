package com.dragonawakening.client;

import com.dragonawakening.client.gui.DragonSelectionScreen;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonSkin;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.network.SyncOtherPlayerPayload;
import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClientDragonCache {
    private static final DragonPlayerData SELF = new DragonPlayerData();
    private static final Map<UUID, OtherState> OTHERS = new ConcurrentHashMap<>();

    public record OtherState(
            DragonVariant variant,
            DragonForm form,
            DragonSkin skin,
            String actionAnim,
            boolean armamentActive,
            int armamentStage,
            boolean observationActive,
            boolean transforming,
            boolean transformingOut,
            boolean allowSaddle,
            boolean saddleUnlocked
    ) {}

    public static DragonPlayerData getSelf() {
        return SELF;
    }

    public static void handleSelfSync(DragonPlayerData incoming) {
        SELF.copyFrom(incoming);
    }

    public static void handleOtherSync(SyncOtherPlayerPayload payload) {
        OTHERS.put(payload.playerUuid(), new OtherState(
                DragonVariant.byOrdinal(payload.variantOrdinal()),
                DragonForm.byOrdinal(payload.formOrdinal()),
                DragonSkin.byOrdinal(payload.skinOrdinal()),
                payload.actionAnim(),
                payload.armamentActive(),
                payload.armamentStage(),
                payload.observationActive(),
                payload.transforming(),
                payload.transformingOut(),
                payload.allowSaddle(),
                payload.saddleUnlocked()
        ));
    }

    public static OtherState getOther(UUID uuid) {
        return OTHERS.get(uuid);
    }

    public static void openSelectionScreen() {
        Minecraft.getInstance().setScreen(new DragonSelectionScreen());
    }

    public static void clear() {
        OTHERS.clear();
    }
}
