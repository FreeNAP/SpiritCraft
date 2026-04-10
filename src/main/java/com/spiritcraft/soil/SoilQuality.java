package com.spiritcraft.soil;

public enum SoilQuality {
    LOW("下品"),
    MEDIUM("中品"),
    HIGH("上品"),
    SUPREME("极品");

    private final String displayName;
    SoilQuality(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
