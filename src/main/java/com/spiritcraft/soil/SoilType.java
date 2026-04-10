package com.spiritcraft.soil;

public enum SoilType {
    SPIRIT_SOIL("灵土"),
    SPIRIT_SAND("灵沙"),
    SPIRIT_WOOD("灵木");

    private final String displayName;
    SoilType(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
