package com.spiritcraft.crop;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.PlayerData;
import com.spiritcraft.farming.RealmDefinition;
import com.spiritcraft.fertilizer.FertilizerDefinition;
import com.spiritcraft.soil.SoilData;
import com.spiritcraft.soil.SoilDefinition;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class GrowthEngine extends BukkitRunnable {

    private final SpiritCraftPlugin plugin;

    public GrowthEngine(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        int interval = plugin.getConfigManager().getGrowthCheckInterval();
        this.runTaskTimer(plugin, interval, interval);
    }

    @Override
    public void run() {
        var allSoil = plugin.getDataManager().getAllSoilData();
        for (var worldEntry : allSoil.entrySet()) {
            World world = Bukkit.getWorld(worldEntry.getKey());
            if (world == null) continue;

            for (var soilEntry : worldEntry.getValue().entrySet()) {
                SoilData sd = soilEntry.getValue();
                if (!sd.hasCrop() || sd.isCropMature()) continue;

                String[] coords = soilEntry.getKey().split(",");
                if (coords.length != 3) continue;
                int x = Integer.parseInt(coords[0]);
                int y = Integer.parseInt(coords[1]);
                int z = Integer.parseInt(coords[2]);

                Location loc = new Location(world, x, y, z);
                // 仅在加载区块内生长
                if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;

                CropDefinition crop = plugin.getConfigManager().getCrop(sd.getCropId());
                if (crop == null) continue;

                SoilDefinition soil = plugin.getConfigManager().getSoil(sd.getSoilId());
                if (soil == null) continue;

                // 检查环境条件
                Location cropLoc = loc.clone().add(0, 1, 0);
                if (!checkConditions(cropLoc, crop, sd)) continue;

                // 计算生长速度倍率
                double multiplier = calcGrowthMultiplier(sd, soil, crop);

                // 计算进度增量
                double elapsed = (System.currentTimeMillis() - sd.getCropPlantTime()) / 1000.0;
                double effectiveTime = crop.getBaseGrowthTime() / multiplier;
                double progress = Math.min(1.0, elapsed / effectiveTime);

                sd.setCropProgress(progress);

                // 更新方块外观
                Bukkit.getScheduler().runTask(plugin, () -> updateCropBlock(cropLoc, crop, sd));
            }
        }
    }

    private boolean checkConditions(Location cropLoc, CropDefinition crop, SoilData sd) {
        Block block = cropLoc.getBlock();
        if (crop.isNeedLight() && block.getLightLevel() < crop.getMinLightLevel()) return false;
        if (crop.isNeedAirAbove()) {
            Block above = block.getRelative(0, 1, 0);
            if (crop.getGrowthType() == GrowthType.SINGLE_STAGE && !above.getType().isAir()) return false;
        }
        if (crop.isNeedMoisture()) sd.setMoist(checkMoisture(cropLoc, crop.getMoistureRadius()));
        // world check
        String worldName = cropLoc.getWorld().getName();
        if (!crop.getWorldWhitelist().isEmpty() && !crop.getWorldWhitelist().contains(worldName)) return false;
        if (crop.getWorldBlacklist().contains(worldName)) return false;
        return true;
    }

    private boolean checkMoisture(Location loc, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 0; dy++) {
                    Block b = loc.getBlock().getRelative(dx, dy, dz);
                    if (b.getType() == Material.WATER) return true;
                }
            }
        }
        return false;
    }

    private double calcGrowthMultiplier(SoilData sd, SoilDefinition soil, CropDefinition crop) {
        double mult = 1.0 + soil.getGrowthSpeedBonus();

        // 肥料加成
        if (sd.hasFertilizer()) {
            FertilizerDefinition fert = plugin.getConfigManager().getFertilizer(sd.getFertilizerId());
            if (fert != null) mult += fert.getGrowthSpeedBonus();
        }

        // 等级/境界加成 (使用全局 — 无具体玩家绑定到土壤, 取平均或默认)
        // 在实际实现中, 可以在 SoilData 中存储种植者UUID
        double levelBonus = plugin.getConfigManager().getFarmGrowthPerLevel();
        mult += levelBonus; // simplified

        return Math.min(mult, plugin.getConfigManager().getMaxGrowthMultiplier());
    }

    private void updateCropBlock(Location cropLoc, CropDefinition crop, SoilData sd) {
        Block block = cropLoc.getBlock();
        if (crop.getGrowthType() == GrowthType.SINGLE_STAGE) {
            int totalStages = crop.getTotalStages();
            int currentStage = (int) (sd.getCropProgress() * (totalStages - 1));
            currentStage = Math.min(currentStage, totalStages - 1);

            Material mat = crop.getStageMaterials().get(currentStage);
            if (block.getType() != mat) block.setType(mat, false);

            BlockData bd = block.getBlockData();
            if (bd instanceof Ageable ageable && currentStage < crop.getStageData().size()) {
                ageable.setAge(Math.min(crop.getStageData().get(currentStage), ageable.getMaximumAge()));
                block.setBlockData(ageable, false);
            }
        } else if (crop.getGrowthType() == GrowthType.VERTICAL_STACK) {
            int targetHeight = (int) (sd.getCropProgress() * crop.getMaxHeight());
            targetHeight = Math.max(1, Math.min(targetHeight, crop.getMaxHeight()));
            Material mat = crop.getStageMaterials().get(0);
            for (int i = 0; i < targetHeight; i++) {
                Block b = cropLoc.getBlock().getRelative(0, i, 0);
                if (b.getType().isAir() || b.getType() == mat) {
                    if (b.getType() != mat) b.setType(mat, false);
                }
            }
        }
        // VINE_FRUIT and ATTACHED_SIDE: simplified for now
    }
}
