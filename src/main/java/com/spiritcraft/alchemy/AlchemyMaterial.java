package com.spiritcraft.alchemy;

import org.bukkit.Material;

public class AlchemyMaterial {
    private final String id;
    private final Material material;
    private final int customModelData;
    private final String itemSource;
    private final int amount;

    public AlchemyMaterial(String id, Material material, int customModelData, String itemSource, int amount) {
        this.id = id; this.material = material; this.customModelData = customModelData;
        this.itemSource = itemSource; this.amount = amount;
    }

    public String getId() { return id; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public String getItemSource() { return itemSource; }
    public int getAmount() { return amount; }
}
