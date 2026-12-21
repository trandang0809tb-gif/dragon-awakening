package com.dragonawakening.client.gui;

import com.dragonawakening.client.ClientDragonCache;
import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonSkin;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.network.SaddlePermissionPayload;
import com.dragonawakening.network.SelectSkinPayload;
import com.dragonawakening.network.SelectVariantPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class DragonSkinScreen extends Screen {
    public DragonSkinScreen() {
        super(Component.translatable("gui.dragonawakening.settings_title"));
    }

    @Override
    protected void init() {
        DragonPlayerData data = ClientDragonCache.getSelf();
        int cx = this.width / 2;
        int top = this.height / 2 - 90;

        // Variant switcher
        addRenderableWidget(Button.builder(
                Component.literal("Eastern"),
                btn -> {
                    PacketDistributor.sendToServer(new SelectVariantPayload(DragonVariant.EASTERN.ordinal()));
                    this.rebuildWidgets();
                }).bounds(cx - 140, top + 24, 130, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Western"),
                btn -> {
                    PacketDistributor.sendToServer(new SelectVariantPayload(DragonVariant.WESTERN.ordinal()));
                    this.rebuildWidgets();
                }).bounds(cx + 10, top + 24, 130, 20).build());

        // Independent skins for active variant
        DragonVariant activeVar = data.getVariant() == DragonVariant.NONE ? DragonVariant.EASTERN : data.getVariant();
        List<DragonSkin> skins = DragonSkin.forVariant(activeVar);
        int y = top + 54;
        for (DragonSkin skin : skins) {
            boolean selected = data.getActiveSkin() == skin;
            String label = (selected ? "★ " : "") + skin.getDisplayName() + (skin.isChromatic() ? " [RGB]" : "");
            addRenderableWidget(Button.builder(
                    Component.literal(label),
                    btn -> PacketDistributor.sendToServer(new SelectSkinPayload(skin.ordinal()))
            ).bounds(cx - 110, y, 220, 18).build());
            y += 21;
        }

        // Saddle toggle (Mastery 500)
        addRenderableWidget(Button.builder(
                Component.literal("Saddle Riders: " + (data.isAllowSaddleRiders() ? "ALLOW" : "DENY")),
                btn -> PacketDistributor.sendToServer(new SaddlePermissionPayload(!data.isAllowSaddleRiders()))
        ).bounds(cx - 140, y + 6, 135, 20).build());

        // HUD visibility toggle
        addRenderableWidget(Button.builder(
                Component.literal("HUD: " + (DragonConfig.CLIENT.showHud.get() ? "ON" : "OFF")),
                btn -> {
                    DragonConfig.CLIENT.showHud.set(!DragonConfig.CLIENT.showHud.get());
                    this.rebuildWidgets();
                }
        ).bounds(cx + 5, y + 6, 135, 20).build());

        // VFX quality cycle
        addRenderableWidget(Button.builder(
                Component.literal("VFX Quality: " + switch (DragonConfig.CLIENT.vfxQuality.get()) {
                    case 0 -> "LOW";
                    case 1 -> "MEDIUM";
                    default -> "HIGH";
                }),
                btn -> {
                    int next = (DragonConfig.CLIENT.vfxQuality.get() + 1) % 3;
                    DragonConfig.CLIENT.vfxQuality.set(next);
                    this.rebuildWidgets();
                }
        ).bounds(cx - 90, y + 30, 180, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int top = this.height / 2 - 90;

        g.fill(cx - 165, top, cx + 165, top + 215, 0xCC0E111A);
        g.fill(cx - 165, top, cx + 165, top + 3, 0xFFFF9B26);
        g.drawCenteredString(this.font, this.title, cx, top + 9, 0xFFFFD166);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
