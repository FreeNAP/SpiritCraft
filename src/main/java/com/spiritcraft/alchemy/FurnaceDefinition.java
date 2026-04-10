package com.spiritcraft.alchemy;

import org.bukkit.Material;

public class FurnaceDefinition {
    private final String id;
    private final String name;
    private final Material material;
    private final int customModelData;
    private final String itemSource;
    private final double successRateBonus;
    private final int requiredAlchemyRealm;

    public FurnaceDefinition(String id, String name, Material material, int customModelData,
                              String itemSource, double successRateBonus, int requiredAlchemyRealm) {
        this.id = id; this.name = name; this.material = material;
        this.customModelData = customModelData; this.itemSource = itemSource;
        this.successRateBonus = successRateBonus; this.requiredAlchemyRealm = requiredAlchemyRealm;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public String getItemSource() { return itemSource; }
    public double getSuccessRateBonus() { return successRateBonus; }
    public int getRequiredAlchemyRealm() { return requiredAlchemyRealm; }
}
