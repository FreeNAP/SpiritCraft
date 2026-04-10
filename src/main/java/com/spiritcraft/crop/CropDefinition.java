package com.spiritcraft.crop;

import com.spiritcraft.item.Quality;
import com.spiritcraft.soil.SoilType;
import org.bukkit.Material;

import java.util.List;
import java.util.Map;

public class CropDefinition {
    private final String id;
    private final String name;
    private final GrowthType growthType;

    // 种子
    private final Material seedMaterial;
    private final int seedCustomModelData;
    private final String seedItemSource;
    private final String seedItemId;

    // 生长阶段
    private final List<Material> stageMaterials;
    private final List<Integer> stageData;
    private final int maxHeight; // for VERTICAL_STACK
    private final int baseGrowthTime; // seconds

    // 条件
    private final boolean needMoisture;
    private final int moistureRadius;
    private final boolean needLight;
    private final int minLightLevel;
    private final boolean needAirAbove;
    private final List<Material> supportBlocks;
    private final List<String> worldWhitelist;
    private final List<String> worldBlacklist;
    private final SoilType requiredSoilType;

    // 收获
    private final boolean leftClickHarvest;
    private final boolean rightClickRegrow;
    private final int regrowStage;
    private final double baseSeedRetention;

    // 掉落
    private final List<CropDrop> drops;
    private final Map<Quality, Double> qualityChances;

    // 经验
    private final int plantExp;
    private final int harvestBaseExp;
    private final int harvestPerQualityTier;

    private final int requiredFarmingRealm;

    public CropDefinition(String id, String name, GrowthType growthType,
                           Material seedMaterial, int seedCustomModelData, String seedItemSource, String seedItemId,
                           List<Material> stageMaterials, List<Integer> stageData, int maxHeight, int baseGrowthTime,
                           boolean needMoisture, int moistureRadius, boolean needLight, int minLightLevel,
                           boolean needAirAbove, List<Material> supportBlocks,
                           List<String> worldWhitelist, List<String> worldBlacklist, SoilType requiredSoilType,
                           boolean leftClickHarvest, boolean rightClickRegrow, int regrowStage, double baseSeedRetention,
                           List<CropDrop> drops, Map<Quality, Double> qualityChances,
                           int plantExp, int harvestBaseExp, int harvestPerQualityTier, int requiredFarmingRealm) {
        this.id = id; this.name = name; this.growthType = growthType;
        this.seedMaterial = seedMaterial; this.seedCustomModelData = seedCustomModelData;
        this.seedItemSource = seedItemSource; this.seedItemId = seedItemId;
        this.stageMaterials = stageMaterials; this.stageData = stageData;
        this.maxHeight = maxHeight; this.baseGrowthTime = baseGrowthTime;
        this.needMoisture = needMoisture; this.moistureRadius = moistureRadius;
        this.needLight = needLight; this.minLightLevel = minLightLevel;
        this.needAirAbove = needAirAbove; this.supportBlocks = supportBlocks;
        this.worldWhitelist = worldWhitelist; this.worldBlacklist = worldBlacklist;
        this.requiredSoilType = requiredSoilType;
        this.leftClickHarvest = leftClickHarvest; this.rightClickRegrow = rightClickRegrow;
        this.regrowStage = regrowStage; this.baseSeedRetention = baseSeedRetention;
        this.drops = drops; this.qualityChances = qualityChances;
        this.plantExp = plantExp; this.harvestBaseExp = harvestBaseExp;
        this.harvestPerQualityTier = harvestPerQualityTier; this.requiredFarmingRealm = requiredFarmingRealm;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public GrowthType getGrowthType() { return growthType; }
    public Material getSeedMaterial() { return seedMaterial; }
    public int getSeedCustomModelData() { return seedCustomModelData; }
    public String getSeedItemSource() { return seedItemSource; }
    public String getSeedItemId() { return seedItemId; }
    public List<Material> getStageMaterials() { return stageMaterials; }
    public List<Integer> getStageData() { return stageData; }
    public int getMaxHeight() { return maxHeight; }
    public int getBaseGrowthTime() { return baseGrowthTime; }
    public boolean isNeedMoisture() { return needMoisture; }
    public int getMoistureRadius() { return moistureRadius; }
    public boolean isNeedLight() { return needLight; }
    public int getMinLightLevel() { return minLightLevel; }
    public boolean isNeedAirAbove() { return needAirAbove; }
    public List<Material> getSupportBlocks() { return supportBlocks; }
    public List<String> getWorldWhitelist() { return worldWhitelist; }
    public List<String> getWorldBlacklist() { return worldBlacklist; }
    public SoilType getRequiredSoilType() { return requiredSoilType; }
    public boolean isLeftClickHarvest() { return leftClickHarvest; }
    public boolean isRightClickRegrow() { return rightClickRegrow; }
    public int getRegrowStage() { return regrowStage; }
    public double getBaseSeedRetention() { return baseSeedRetention; }
    public List<CropDrop> getDrops() { return drops; }
    public Map<Quality, Double> getQualityChances() { return qualityChances; }
    public int getPlantExp() { return plantExp; }
    public int getHarvestBaseExp() { return harvestBaseExp; }
    public int getHarvestPerQualityTier() { return harvestPerQualityTier; }
    public int getRequiredFarmingRealm() { return requiredFarmingRealm; }
    public int getTotalStages() { return stageMaterials.size(); }
}
