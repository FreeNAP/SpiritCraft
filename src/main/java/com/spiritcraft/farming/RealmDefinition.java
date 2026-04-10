package com.spiritcraft.farming;

import java.util.List;
import java.util.Map;

public class RealmDefinition {
    private final String id;
    private final String name;
    private final int requiredLevel;
    private final double breakthroughChance;
    private final double moneyCost;
    private final List<Map<String, Object>> itemCosts;
    private final double growthSpeedBonus;
    private final double seedRetentionBonus;
    private final double qualityBonus;
    private final double expBonus;
    // alchemy-specific
    private final double successRateBonus;

    public RealmDefinition(String id, String name, int requiredLevel, double breakthroughChance,
                            double moneyCost, List<Map<String, Object>> itemCosts,
                            double growthSpeedBonus, double seedRetentionBonus,
                            double qualityBonus, double expBonus, double successRateBonus) {
        this.id = id; this.name = name; this.requiredLevel = requiredLevel;
        this.breakthroughChance = breakthroughChance; this.moneyCost = moneyCost;
        this.itemCosts = itemCosts; this.growthSpeedBonus = growthSpeedBonus;
        this.seedRetentionBonus = seedRetentionBonus; this.qualityBonus = qualityBonus;
        this.expBonus = expBonus; this.successRateBonus = successRateBonus;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getRequiredLevel() { return requiredLevel; }
    public double getBreakthroughChance() { return breakthroughChance; }
    public double getMoneyCost() { return moneyCost; }
    public List<Map<String, Object>> getItemCosts() { return itemCosts; }
    public double getGrowthSpeedBonus() { return growthSpeedBonus; }
    public double getSeedRetentionBonus() { return seedRetentionBonus; }
    public double getQualityBonus() { return qualityBonus; }
    public double getExpBonus() { return expBonus; }
    public double getSuccessRateBonus() { return successRateBonus; }
}
