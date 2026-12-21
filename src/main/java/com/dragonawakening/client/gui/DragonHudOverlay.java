package com.dragonawakening.client.gui;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.client.ClientDragonCache;
import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class DragonHudOverlay {
    private static final ResourceLocation ICON_FRUIT = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/gui/icon_fruit.png");
    private static final ResourceLocation ICON_SORU = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/gui/icon_soru.png");
    private static final ResourceLocation ICON_ARM = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/gui/icon_armament.png");
    private static final ResourceLocation ICON_OBS = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/gui/icon_observation.png");

    public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        if (!DragonConfig.CLIENT.showHud.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        DragonPlayerData data = ClientDragonCache.getSelf();
        Font font = mc.font;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float scale = DragonConfig.CLIENT.hudScale.get().floatValue();
        int ox = DragonConfig.CLIENT.hudOffsetX.get();
        int oy = DragonConfig.CLIENT.hudOffsetY.get();

        // Anchor bottom-left above corner (compact for 1366x768)
        g.pose().pushPose();
        g.pose().translate(ox, sh - (108 * scale) - oy, 0);
        g.pose().scale(scale, scale, 1.0f);

        // Background panel
        g.fill(0, 0, 178, 102, 0xA811131B);
        g.fill(0, 0, 178, 2, data.getVariant() == DragonVariant.WESTERN ? 0xFF39D957 : 0xFFFF9B26);

        // Fruit Icon & Header
        g.blit(ICON_FRUIT, 6, 7, 0, 0, 20, 20, 20, 20);
        String formLabel = !data.hasDragon() ? "No Dragon"
                : data.getVariant().getDisplayName().replace(" Dragon", "") + " • " + data.getForm().getDisplayName();
        g.drawString(font, formLabel, 30, 7, 0xFFFFD166, true);

        // Mastery Bar
        int mastery = data.getMastery();
        float mPct = data.getMasteryExpNeeded() > 0 ? Math.min(1f, (float) data.getMasteryExp() / data.getMasteryExpNeeded()) : 0f;
        drawBar(g, 30, 19, 140, 7, mPct, 0xFF9B5DE5, 0xFF2B1C3D);
        g.drawString(font, "Mas. " + mastery + (data.isSaddleUnlocked() ? " [SADDLE]" : ""), 32, 18, 0xFFFFFFFF, true);

        // Orange Fury Bar (with fire glow flicker when draining)
        float oPct = Math.min(1f, data.getOrangeFury() / 100.0f);
        boolean flicker = data.isFuryDraining() && (System.currentTimeMillis() / 120) % 2 == 0;
        drawBar(g, 8, 33, 162, 10, oPct, flicker ? 0xFFFFD166 : 0xFFFF8800, 0xFF3A220A);
        g.drawString(font, "ORANGE FURY " + (int) data.getOrangeFury() + "%", 12, 34, 0xFFFFFFFF, true);

        // Red Fury Bar
        float rPct = Math.min(1f, data.getRedFury() / 100.0f);
        drawBar(g, 8, 46, 162, 10, rPct, flicker ? 0xFFFF5555 : 0xFFD92027, 0xFF3A0E0F);
        g.drawString(font, "RED FURY " + (int) data.getRedFury() + "%", 12, 47, 0xFFFFFFFF, true);

        // Energy Bar
        float ePct = Math.min(1f, data.getEnergy() / 100.0f);
        drawBar(g, 8, 59, 162, 7, ePct, 0xFF00BBF9, 0xFF0D283B);
        g.drawString(font, "EN " + (int) data.getEnergy(), 12, 58, 0xFFFFFFFF, true);

        // Skill Cooldown Badges (Z, X, C, V, F)
        int bx = 8;
        int by = 71;
        String[] keys = {"Z", "X", "C", "V", "F"};
        int[] cds = {data.getCdZ(), data.getCdX(), data.getCdC(), data.getCdV(), data.getCdF()};
        for (int i = 0; i < 5; i++) {
            boolean onCd = cds[i] > 0;
            g.fill(bx, by, bx + 28, by + 18, onCd ? 0xCC331111 : 0xCC1E2633);
            g.drawCenteredString(font, onCd ? (cds[i] / 20 + 1) + "s" : keys[i], bx + 14, by + 5,
                    onCd ? 0xFFFF6B6B : 0xFFFFD166);
            bx += 32;
        }

        // Auxiliary Icons Row (Soru, Armament Haki, Observation Haki + Dodges)
        g.blit(ICON_SORU, 8, 91, 0, 0, 9, 9, 9, 9);
        g.drawString(font, data.getCdSoru() > 0 ? (data.getCdSoru() / 20 + 1) + "s" : "R", 20, 92,
                data.getCdSoru() > 0 ? 0xFFFF6B6B : 0xFF90E0EF, true);

        g.blit(ICON_ARM, 56, 91, 0, 0, 9, 9, 9, 9);
        g.drawString(font, "J:" + data.getArmamentStage(), 68, 92,
                data.isArmamentActive() ? 0xFFFF4D6D : 0xFFAAAAAA, true);

        g.blit(ICON_OBS, 108, 91, 0, 0, 9, 9, 9, 9);
        g.drawString(font, "K:" + data.getObservationDodges(), 120, 92,
                data.isObservationActive() ? 0xFF4CC9F0 : 0xFFAAAAAA, true);

        g.pose().popPose();

        // Observation Haki subtle screen-edge flash on successful dodge
        if (data.getObservationDodgeFlash() > 0) {
            int alpha = Math.min(90, data.getObservationDodgeFlash() * 8);
            g.fill(0, 0, sw, 6, (alpha << 24) | 0x00BBF9);
            g.fill(0, sh - 6, sw, sh, (alpha << 24) | 0x00BBF9);
        }
    }

    private static void drawBar(GuiGraphics g, int x, int y, int w, int h, float pct, int fg, int bg) {
        g.fill(x, y, x + w, y + h, bg);
        int fillW = Math.round(w * Math.max(0, Math.min(1, pct)));
        if (fillW > 0) {
            g.fill(x, y, x + fillW, y + h, fg);
        }
    }
}
