package com.dragonawakening.client.renderer;

import com.dragonawakening.client.model.DragonFormGeoModel;
import com.dragonawakening.config.DragonConfig;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.Color;

public class DragonFormGeoRenderer extends GeoObjectRenderer<DragonFormAnimatable> {
    public DragonFormGeoRenderer() {
        super(new DragonFormGeoModel());
    }

    @Override
    public Color getRenderColor(DragonFormAnimatable anim, float partialTick, int packedLight) {
        // Live Chromatic rainbow hue shift
        if (anim.getSkin().isChromatic()) {
            float hue = ((System.currentTimeMillis() % 4000L) / 4000.0f);
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.72f, 1.0f);
            return Color.ofOpaque(rgb);
        }

        // Armament Haki glossy dark tint overlay
        if (anim.isArmamentActive()) {
            int stage = anim.getArmamentStage();
            int hex = DragonConfig.CLIENT.armamentAuraColorHex.get();
            float blend = 0.25f + stage * 0.11f;
            int r = (int) ((1.0f - blend) * 255 + blend * ((hex >> 16) & 0xFF));
            int g = (int) ((1.0f - blend) * 255 + blend * ((hex >> 8) & 0xFF));
            int b = (int) ((1.0f - blend) * 255 + blend * (hex & 0xFF));
            return Color.ofRGB(r, g, b);
        }

        return super.getRenderColor(anim, partialTick, packedLight);
    }
}
