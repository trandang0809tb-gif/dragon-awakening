package com.dragonawakening.data;

import com.dragonawakening.DragonAwakening;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.List;

public enum DragonSkin {
    // Eastern skins
    EASTERN_DEFAULT("eastern_default", "Jade Sovereign", DragonVariant.EASTERN, false, 0x29B596),
    EASTERN_CRIMSON("eastern_crimson", "Crimson Emperor", DragonVariant.EASTERN, false, 0xD93A2B),
    EASTERN_AZURE("eastern_azure", "Azure Tempest", DragonVariant.EASTERN, false, 0x2980E6),
    EASTERN_OBSIDIAN("eastern_obsidian", "Obsidian Myth", DragonVariant.EASTERN, false, 0x3D2E5C),
    EASTERN_CHROMATIC("eastern_chromatic", "Chromatic Prism", DragonVariant.EASTERN, true, 0xFFD93D),

    // Western skins
    WESTERN_DEFAULT("western_default", "Emerald Tyrant", DragonVariant.WESTERN, false, 0x2E8F3E),
    WESTERN_INFERNO("western_inferno", "Inferno Lord", DragonVariant.WESTERN, false, 0xE64D1A),
    WESTERN_FROST("western_frost", "Glacier Fang", DragonVariant.WESTERN, false, 0x5CC8FF),
    WESTERN_VOID("western_void", "Void Sovereign", DragonVariant.WESTERN, false, 0x6C29B5),
    WESTERN_CHROMATIC("western_chromatic", "Chromatic Eclipse", DragonVariant.WESTERN, true, 0xFF55FF);

    private final String id;
    private final String displayName;
    private final DragonVariant variant;
    private final boolean chromatic;
    private final int previewHex;

    DragonSkin(String id, String displayName, DragonVariant variant, boolean chromatic, int previewHex) {
        this.id = id;
        this.displayName = displayName;
        this.variant = variant;
        this.chromatic = chromatic;
        this.previewHex = previewHex;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public DragonVariant getVariant() {
        return variant;
    }

    public boolean isChromatic() {
        return chromatic;
    }

    public int getPreviewHex() {
        return previewHex;
    }

    public ResourceLocation getTextureLocation() {
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/entity/" + id + ".png");
    }

    public ResourceLocation getGlowMaskLocation() {
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/entity/" + id + "_glowmask.png");
    }

    public static List<DragonSkin> forVariant(DragonVariant variant) {
        return Arrays.stream(values()).filter(s -> s.variant == variant).toList();
    }

    public static DragonSkin byId(String id, DragonVariant fallbackVariant) {
        for (DragonSkin skin : values()) {
            if (skin.id.equalsIgnoreCase(id)) return skin;
        }
        return fallbackVariant == DragonVariant.WESTERN ? WESTERN_DEFAULT : EASTERN_DEFAULT;
    }

    public static DragonSkin byOrdinal(int ord) {
        DragonSkin[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : EASTERN_DEFAULT;
    }
}
