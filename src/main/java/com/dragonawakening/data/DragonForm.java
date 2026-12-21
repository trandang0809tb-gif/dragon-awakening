package com.dragonawakening.data;

public enum DragonForm {
    NORMAL("normal", "Normal"),
    HYBRID("hybrid", "Hybrid"),
    FULL("full", "Full Dragon");

    private final String id;
    private final String displayName;

    DragonForm(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DragonForm byOrdinal(int ord) {
        DragonForm[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : NORMAL;
    }
}
