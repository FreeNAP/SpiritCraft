package com.spiritcraft.soil;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.DataManager;
import com.spiritcraft.item.ItemFactory;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class SoilManager {

    private final SpiritCraftPlugin plugin;

    public SoilManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    public SoilDefinition matchSoil(ItemStack item) {
        if (item == null) return null;
        String spiritId = plugin.getItemFactory().getSpiritId(item);
        if (spiritId != null) {
            return plugin.getConfigManager().getSoil(spiritId);
        }
        // fallback: match by material + custom model data
        for (SoilDefinition def : plugin.getConfigManager().getSoils().values()) {
            if (def.getMaterial() == item.getType()) {
                if (item.hasItemMeta() && item.getItemMeta().hasCustomModelData()
                        && item.getItemMeta().getCustomModelData() == def.getCustomModelData()) {
                    return def;
                }
                if (def.getCustomModelData() == 0 && (!item.hasItemMeta() || !item.getItemMeta().hasCustomModelData())) {
                    return def;
                }
            }
        }
        return null;
    }

    public SoilDefinition getSoilDefAt(Location loc) {
        SoilData data = plugin.getDataManager().getSoilData(loc);
        if (data == null) return null;
        return plugin.getConfigManager().getSoil(data.getSoilId());
    }

    public boolean isSpiritSoil(Location loc) {
        return plugin.getDataManager().getSoilData(loc) != null;
    }

    public ItemStack createSoilItem(String soilId, int amount) {
        SoilDefinition def = plugin.getConfigManager().getSoil(soilId);
        if (def == null) return null;
        return plugin.getItemFactory().createItem(soilId, def.getMaterial(),
                def.getCustomModelData(), "VANILLA", "", def.getName(), new ArrayList<>(), amount);
    }
}
