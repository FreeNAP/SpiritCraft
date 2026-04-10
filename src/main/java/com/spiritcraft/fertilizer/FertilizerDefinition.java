package com.spiritcraft.fertilizer;

import org.bukkit.Material;

public class FertilizerDefinition {
    private final String id;
    private final String name;
    private final Material material;
    private final int customModelData;
    private final String itemSource;
    private final String itemId;
    private final DurationType durationType;
    private final int durationCount;
    private final double growthSpeedBonus;
    private final double yieldBonus;
    private final double qualityBonus;
    private final double seedRetentionBonus;

    public enum DurationType { COUNT, PERMANENT }

    public FertilizerDefinition(String id, String name, Material material, int customModelData,
                                 String itemSource, String itemId,
                                 DurationType durationType, int durationCount,
                                 double growthSpeedBonus, double yieldBonus,
                                 double qualityBonus, double seedRetentionBonus) {
        this.id = id; this.name = name; this.material = material;
        this.customModelData = customModelData; this.itemSource = itemSource; this.itemId = itemId;
        this.durationType = durationType; this.durationCount = durationCount;
        this.growthSpeedBonus = growthSpeedBonus; this.yieldBonus = yieldBonus;
        this.qualityBonus = qualityBonus; this.seedRetentionBonus = seedRetentionBonus;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public String getItemSource() { return itemSource; }
    public String getItemId() { return itemId; }
    public DurationType getDurationType() { return durationType; }
    public int getDurationCount() { return durationCount; }
    public double getGrowthSpeedBonus() { return growthSpeedBonus; }
    public double getYieldBonus() { return yieldBonus; }
    public double getQualityBonus() { return qualityBonus; }
    public double getSeedRetentionBonus() { return seedRetentionBonus; }
}
