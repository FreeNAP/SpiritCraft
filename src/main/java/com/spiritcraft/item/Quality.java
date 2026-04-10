package com.spiritcraft.item;

public enum Quality {
    COMMON("凡品", "<white>"),
    GOOD("良品", "<green>"),
    EXCELLENT("上品", "<aqua>"),
    SUPREME("极品", "<gold>"),
    LEGENDARY("绝品", "<light_purple>");

    private final String displayName;
    private final String color;

    Quality(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() { return displayName; }
    public String getColor() { return color; }
    public String getColoredName() { return color + displayName + "</" + color.substring(1); }

    public int getTier() { return ordinal(); }
}
