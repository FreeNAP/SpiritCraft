package com.spiritcraft.crop;

import org.bukkit.Material;

public class CropDrop {
    private final String itemId;
    private final Material material;
    private final int customModelData;
    private final String itemSource;
    private final int minAmount;
    private final int maxAmount;
    private final double chance;

    public CropDrop(String itemId, Material material, int customModelData, String itemSource,
                    int minAmount, int maxAmount, double chance) {
        this.itemId = itemId;
        this.material = material;
        this.customModelData = customModelData;
        this.itemSource = itemSource;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.chance = chance;
    }

    public String getItemId() { return itemId; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public String getItemSource() { return itemSource; }
    public int getMinAmount() { return minAmount; }
    public int getMaxAmount() { return maxAmount; }
    public double getChance() { return chance; }
}
