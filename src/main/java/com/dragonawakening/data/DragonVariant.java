package com.dragonawakening.data;

public enum DragonVariant {
    NONE("none", "None"),
    EASTERN("eastern", "Eastern Dragon"),
    WESTERN("western", "Western Dragon");

    private final String id;
    private final String displayName;

    DragonVariant(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DragonVariant byId(String id) {
        for (DragonVariant v : values()) {
            if (v.id.equalsIgnoreCase(id)) return v;
        }
        return NONE;
    }

    public static DragonVariant byOrdinal(int ord) {
        DragonVariant[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : NONE;
    }
}
