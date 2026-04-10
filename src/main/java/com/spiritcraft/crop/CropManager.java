package com.spiritcraft.crop;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.PlayerData;
import com.spiritcraft.farming.ProgressionProfile;
import com.spiritcraft.farming.RealmDefinition;
import com.spiritcraft.fertilizer.FertilizerDefinition;
import com.spiritcraft.item.Quality;
import com.spiritcraft.soil.SoilData;
import com.spiritcraft.soil.SoilDefinition;
import com.spiritcraft.tool.ToolDefinition;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CropManager {

    private final SpiritCraftPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public CropManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean plantCrop(Player player, Location soilLoc, ItemStack seedItem) {
        SoilData soilData = plugin.getDataManager().getSoilData(soilLoc);
        if (soilData == null) return false;
        if (soilData.hasCrop()) return false;

        // 找到对应的作物
        CropDefinition crop = matchSeedToCrop(seedItem);
        if (crop == null) return false;

        // 检查土壤类型
        SoilDefinition soilDef = plugin.getConfigManager().getSoil(soilData.getSoilId());
        if (soilDef == null) return false;
        if (crop.getRequiredSoilType() != soilDef.getType()) {
            sendMsg(player, plugin.getConfigManager().getMessage("plant-fail-soil"));
            return false;
        }

        // 检查境界
        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        int realmIdx = pd.getFarming().getRealmIndex();
        if (crop.getRequiredFarmingRealm() > 0 && realmIdx + 1 < crop.getRequiredFarmingRealm()) {
            sendMsg(player, plugin.getConfigManager().getMessage("plant-fail-realm"));
            return false;
        }

        // 种植
        soilData.setCropId(crop.getId());
        soilData.setCropPlantTime(System.currentTimeMillis());
        soilData.setCropProgress(0.0);

        // 放置作物方块
        Location cropLoc = soilLoc.clone().add(0, 1, 0);
        if (crop.getGrowthType() == GrowthType.SINGLE_STAGE && !crop.getStageMaterials().isEmpty()) {
            cropLoc.getBlock().setType(crop.getStageMaterials().get(0), false);
        } else if (crop.getGrowthType() == GrowthType.VERTICAL_STACK && !crop.getStageMaterials().isEmpty()) {
            cropLoc.getBlock().setType(crop.getStageMaterials().get(0), false);
        }

        // 消耗种子
        seedItem.setAmount(seedItem.getAmount() - 1);

        // 经验
        addFarmingExp(player, pd, crop.getPlantExp());

        sendMsg(player, plugin.getConfigManager().getMessage("plant-success")
                .replace("{crop}", crop.getName()));
        return true;
    }

    public void harvestCrop(Player player, Location soilLoc, boolean rightClick) {
        SoilData soilData = plugin.getDataManager().getSoilData(soilLoc);
        if (soilData == null || !soilData.hasCrop() || !soilData.isCropMature()) return;

        CropDefinition crop = plugin.getConfigManager().getCrop(soilData.getCropId());
        if (crop == null) return;

        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        ToolDefinition tool = getPlayerTool(player);
        SoilDefinition soilDef = plugin.getConfigManager().getSoil(soilData.getSoilId());
        FertilizerDefinition fert = soilData.hasFertilizer() ?
                plugin.getConfigManager().getFertilizer(soilData.getFertilizerId()) : null;

        // 随机品质
        Quality quality = rollQuality(crop, soilDef, fert, tool, pd);

        // 计算掉落
        List<ItemStack> drops = calcDrops(crop, soilDef, fert, tool, quality);

        // 发放掉落物
        Location dropLoc = soilLoc.clone().add(0.5, 1.5, 0.5);
        for (ItemStack drop : drops) {
            if (pd.isAutoPickup() && player.hasPermission("spiritcraft.autopickup")) {
                // 尝试进仓库
                String category = "crops";
                String itemId = plugin.getItemFactory().getSpiritId(drop);
                if (itemId != null) {
                    pd.addToStorage(category, itemId, drop.getAmount());
                } else {
                    player.getInventory().addItem(drop).values().forEach(
                            leftover -> player.getWorld().dropItemNaturally(dropLoc, leftover));
                }
            } else {
                player.getWorld().dropItemNaturally(dropLoc, drop);
            }
        }

        // 经验结算
        int expAmount = crop.getHarvestBaseExp() + quality.getTier() * crop.getHarvestPerQualityTier();
        if (tool != null) expAmount = (int) (expAmount * (1 + tool.getExpBonus()));
        addFarmingExp(player, pd, expAmount);

        // 肥料消耗
        if (fert != null && soilData.getFertilizerRemaining() > 0) {
            soilData.consumeFertilizer();
        }

        // 收获后处理
        if (rightClick && crop.isRightClickRegrow()) {
            // 留种判定
            double retention = calcSeedRetention(crop, soilDef, fert, tool, pd);
            if (ThreadLocalRandom.current().nextDouble() < retention) {
                // 留种成功
                soilData.setCropPlantTime(System.currentTimeMillis());
                soilData.setCropProgress(0.0);
                sendMsg(player, plugin.getConfigManager().getMessage("harvest-seed-retained"));
            } else {
                // 留种失败
                soilData.clearCrop();
                Location cropLoc = soilLoc.clone().add(0, 1, 0);
                cropLoc.getBlock().setType(org.bukkit.Material.AIR, false);
                sendMsg(player, plugin.getConfigManager().getMessage("harvest-seed-lost"));
            }
        } else {
            // 一次性收获
            soilData.clearCrop();
            Location cropLoc = soilLoc.clone().add(0, 1, 0);
            cropLoc.getBlock().setType(org.bukkit.Material.AIR, false);
        }
    }

    private Quality rollQuality(CropDefinition crop, SoilDefinition soil, FertilizerDefinition fert,
                                 ToolDefinition tool, PlayerData pd) {
        Map<Quality, Double> chances = new EnumMap<>(crop.getQualityChances());
        double bonus = (soil != null ? soil.getQualityBonus() : 0)
                + (fert != null ? fert.getQualityBonus() : 0)
                + (tool != null ? tool.getQualityBonus() : 0);

        // 增加高品质概率
        for (Quality q : Quality.values()) {
            if (q.getTier() > 0) {
                chances.merge(q, bonus * q.getTier() * 0.5, Double::sum);
            }
        }

        double roll = ThreadLocalRandom.current().nextDouble();
        double cumulative = 0;
        // 从最高品质往下
        Quality[] values = Quality.values();
        for (int i = values.length - 1; i >= 0; i--) {
            Double c = chances.get(values[i]);
            if (c == null) continue;
            cumulative += c;
            if (roll < cumulative) return values[i];
        }
        return Quality.COMMON;
    }

    private List<ItemStack> calcDrops(CropDefinition crop, SoilDefinition soil, FertilizerDefinition fert,
                                       ToolDefinition tool, Quality quality) {
        List<ItemStack> result = new ArrayList<>();
        double yieldMult = 1.0 + (soil != null ? soil.getYieldBonus() : 0)
                + (fert != null ? fert.getYieldBonus() : 0)
                + (tool != null ? tool.getDropMultiplier() : 0);

        for (CropDrop drop : crop.getDrops()) {
            if (ThreadLocalRandom.current().nextDouble() > drop.getChance()) continue;
            int amount = ThreadLocalRandom.current().nextInt(drop.getMinAmount(), drop.getMaxAmount() + 1);
            amount = (int) Math.ceil(amount * yieldMult);

            // 翻倍判定
            if (tool != null && ThreadLocalRandom.current().nextDouble() < tool.getDoubleDropChance()) {
                amount *= 2;
            }

            if (amount > 0) {
                String displayName = crop.getName() + " " + quality.getColor() + quality.getDisplayName();
                ItemStack item = plugin.getItemFactory().createItem(
                        drop.getItemId(), drop.getMaterial(), drop.getCustomModelData(),
                        drop.getItemSource(), "", displayName,
                        List.of("<gray>品质: " + quality.getColor() + quality.getDisplayName() + "</gray>"),
                        amount);
                result.add(item);
            }
        }
        return result;
    }

    private double calcSeedRetention(CropDefinition crop, SoilDefinition soil, FertilizerDefinition fert,
                                      ToolDefinition tool, PlayerData pd) {
        double rate = crop.getBaseSeedRetention();
        if (fert != null) rate += fert.getSeedRetentionBonus();
        if (tool != null) rate += tool.getSeedRetentionBonus();

        // 境界加成
        int realmIdx = pd.getFarming().getRealmIndex();
        if (realmIdx >= 0 && realmIdx < plugin.getConfigManager().getFarmingRealms().size()) {
            rate += plugin.getConfigManager().getFarmingRealms().get(realmIdx).getSeedRetentionBonus();
        }
        return Math.min(1.0, rate);
    }

    private CropDefinition matchSeedToCrop(ItemStack item) {
        String spiritId = plugin.getItemFactory().getSpiritId(item);
        for (CropDefinition crop : plugin.getConfigManager().getCrops().values()) {
            if (spiritId != null && spiritId.equals(crop.getSeedItemId())) return crop;
            if (crop.getSeedMaterial() == item.getType()) {
                if (item.hasItemMeta() && item.getItemMeta().hasCustomModelData()
                        && item.getItemMeta().getCustomModelData() == crop.getSeedCustomModelData()) {
                    return crop;
                }
                if (crop.getSeedCustomModelData() == 0) return crop;
            }
        }
        return null;
    }

    private ToolDefinition getPlayerTool(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        String id = plugin.getItemFactory().getSpiritId(mainHand);
        if (id != null) return plugin.getConfigManager().getTool(id);
        return null;
    }

    public void addFarmingExp(Player player, PlayerData pd, double amount) {
        ProgressionProfile farming = pd.getFarming();
        // 经验加成
        double mult = 1.0 + farming.getLevel() * plugin.getConfigManager().getFarmExpGainPerLevel();
        int realmIdx = farming.getRealmIndex();
        if (realmIdx >= 0 && realmIdx < plugin.getConfigManager().getFarmingRealms().size()) {
            mult += plugin.getConfigManager().getFarmingRealms().get(realmIdx).getExpBonus();
        }
        amount *= mult;

        farming.addExp(amount);
        sendMsg(player, plugin.getConfigManager().getMessage("exp-gain")
                .replace("{amount}", String.valueOf((int) amount)));

        // 升级检测
        while (farming.tryLevelUp(plugin.getConfigManager().getFarmExpBase(),
                plugin.getConfigManager().getFarmExpPerLevel(),
                plugin.getConfigManager().getFarmMaxLevel())) {
            sendMsg(player, plugin.getConfigManager().getMessage("level-up")
                    .replace("{level}", String.valueOf(farming.getLevel())));
        }
    }

    private void sendMsg(Player player, String msg) {
        String prefix = plugin.getConfigManager().getMessage("prefix");
        player.sendMessage(mm.deserialize(prefix + msg));
    }
}
