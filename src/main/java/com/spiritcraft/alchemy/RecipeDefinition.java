package com.spiritcraft.alchemy;

import org.bukkit.Material;
import java.util.List;

public class RecipeDefinition {
    private final String id;
    private final String name;
    private final double baseSuccessRate;
    private final Material outputMaterial;
    private final int outputCustomModelData;
    private final String outputItemSource;
    private final int outputMinAmount;
    private final int outputMaxAmount;
    private final List<AlchemyMaterial> materials;
    private final int successExp;
    private final int failExp;
    private final int perQualityTierExp;
    private final int requiredAlchemyRealm;

    public RecipeDefinition(String id, String name, double baseSuccessRate,
                             Material outputMaterial, int outputCustomModelData,
                             String outputItemSource, int outputMinAmount, int outputMaxAmount,
                             List<AlchemyMaterial> materials,
                             int successExp, int failExp, int perQualityTierExp,
                             int requiredAlchemyRealm) {
        this.id = id; this.name = name; this.baseSuccessRate = baseSuccessRate;
        this.outputMaterial = outputMaterial; this.outputCustomModelData = outputCustomModelData;
        this.outputItemSource = outputItemSource;
        this.outputMinAmount = outputMinAmount; this.outputMaxAmount = outputMaxAmount;
        this.materials = materials; this.successExp = successExp; this.failExp = failExp;
        this.perQualityTierExp = perQualityTierExp; this.requiredAlchemyRealm = requiredAlchemyRealm;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getBaseSuccessRate() { return baseSuccessRate; }
    public Material getOutputMaterial() { return outputMaterial; }
    public int getOutputCustomModelData() { return outputCustomModelData; }
    public String getOutputItemSource() { return outputItemSource; }
    public int getOutputMinAmount() { return outputMinAmount; }
    public int getOutputMaxAmount() { return outputMaxAmount; }
    public List<AlchemyMaterial> getMaterials() { return materials; }
    public int getSuccessExp() { return successExp; }
    public int getFailExp() { return failExp; }
    public int getPerQualityTierExp() { return perQualityTierExp; }
    public int getRequiredAlchemyRealm() { return requiredAlchemyRealm; }
}
