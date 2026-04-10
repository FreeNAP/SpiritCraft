package com.spiritcraft.tool;

import org.bukkit.Material;

public class ToolDefinition {
    private final String id;
    private final String name;
    private final Material material;
    private final int customModelData;
    private final String itemSource;
    private final String itemId;
    private final double dropMultiplier;
    private final double doubleDropChance;
    private final double expBonus;
    private final double qualityBonus;
    private final double seedRetentionBonus;

    public ToolDefinition(String id, String name, Material material, int customModelData,
                           String itemSource, String itemId,
                           double dropMultiplier, double doubleDropChance, double expBonus,
                           double qualityBonus, double seedRetentionBonus) {
        this.id = id; this.name = name; this.material = material;
        this.customModelData = customModelData; this.itemSource = itemSource; this.itemId = itemId;
        this.dropMultiplier = dropMultiplier; this.doubleDropChance = doubleDropChance;
        this.expBonus = expBonus; this.qualityBonus = qualityBonus;
        this.seedRetentionBonus = seedRetentionBonus;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public String getItemSource() { return itemSource; }
    public String getItemId() { return itemId; }
    public double getDropMultiplier() { return dropMultiplier; }
    public double getDoubleDropChance() { return doubleDropChance; }
    public double getExpBonus() { return expBonus; }
    public double getQualityBonus() { return qualityBonus; }
    public double getSeedRetentionBonus() { return seedRetentionBonus; }
}
