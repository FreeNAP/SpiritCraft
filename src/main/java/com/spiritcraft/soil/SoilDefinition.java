package com.spiritcraft.soil;

import org.bukkit.Material;

public class SoilDefinition {
    private final String id;
    private final String name;
    private final SoilType type;
    private final SoilQuality quality;
    private final Material material;
    private final int customModelData;
    private final double growthSpeedBonus;
    private final double yieldBonus;
    private final double qualityBonus;
    private final int requiredFarmingRealm;

    public SoilDefinition(String id, String name, SoilType type, SoilQuality quality,
                           Material material, int customModelData,
                           double growthSpeedBonus, double yieldBonus, double qualityBonus,
                           int requiredFarmingRealm) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.quality = quality;
        this.material = material;
        this.customModelData = customModelData;
        this.growthSpeedBonus = growthSpeedBonus;
        this.yieldBonus = yieldBonus;
        this.qualityBonus = qualityBonus;
        this.requiredFarmingRealm = requiredFarmingRealm;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public SoilType getType() { return type; }
    public SoilQuality getQuality() { return quality; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public double getGrowthSpeedBonus() { return growthSpeedBonus; }
    public double getYieldBonus() { return yieldBonus; }
    public double getQualityBonus() { return qualityBonus; }
    public int getRequiredFarmingRealm() { return requiredFarmingRealm; }
}
