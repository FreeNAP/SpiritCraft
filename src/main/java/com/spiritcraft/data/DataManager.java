package com.spiritcraft.data;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.farming.ProgressionProfile;
import com.spiritcraft.soil.SoilData;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {

    private final SpiritCraftPlugin plugin;
    private final Map<UUID, PlayerData> playerCache = new ConcurrentHashMap<>();
    private final Map<String, Map<String, SoilData>> worldSoilData = new ConcurrentHashMap<>(); // world -> "x,y,z" -> data

    public DataManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    // ─── Player Data ───

    public PlayerData getPlayerData(UUID uuid) {
        return playerCache.computeIfAbsent(uuid, id -> {
            PlayerData data = loadPlayerData(id);
            return data != null ? data : new PlayerData(id);
        });
    }

    public void unloadPlayer(UUID uuid) {
        PlayerData data = playerCache.remove(uuid);
        if (data != null) savePlayerData(data);
    }

    private PlayerData loadPlayerData(UUID uuid) {
        File file = new File(plugin.getDataFolder(), "playerdata/" + uuid + ".yml");
        if (!file.exists()) return null;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid);

        data.getFarming().setLevel(cfg.getInt("farming.level", 1));
        data.getFarming().setExp(cfg.getDouble("farming.exp", 0));
        data.getFarming().setRealmIndex(cfg.getInt("farming.realm-index", -1));

        data.getAlchemy().setLevel(cfg.getInt("alchemy.level", 1));
        data.getAlchemy().setExp(cfg.getDouble("alchemy.exp", 0));
        data.getAlchemy().setRealmIndex(cfg.getInt("alchemy.realm-index", -1));

        data.setAutoPickup(cfg.getBoolean("auto-pickup", true));

        // storage
        ConfigurationSection storageSec = cfg.getConfigurationSection("storage");
        if (storageSec != null) {
            for (String cat : storageSec.getKeys(false)) {
                var list = storageSec.getMapList(cat);
                for (var m : list) {
                    String itemId = m.get("id") != null ? m.get("id").toString() : "";
                    int amount = m.get("amount") instanceof Number n ? n.intValue() : 1;
                    data.addToStorage(cat, itemId, amount);
                }
            }
        }
        return data;
    }

    public void savePlayerData(PlayerData data) {
        File file = new File(plugin.getDataFolder(), "playerdata/" + data.getUuid() + ".yml");
        file.getParentFile().mkdirs();
        YamlConfiguration cfg = new YamlConfiguration();

        cfg.set("farming.level", data.getFarming().getLevel());
        cfg.set("farming.exp", data.getFarming().getExp());
        cfg.set("farming.realm-index", data.getFarming().getRealmIndex());

        cfg.set("alchemy.level", data.getAlchemy().getLevel());
        cfg.set("alchemy.exp", data.getAlchemy().getExp());
        cfg.set("alchemy.realm-index", data.getAlchemy().getRealmIndex());

        cfg.set("auto-pickup", data.isAutoPickup());

        for (var entry : data.getStorage().entrySet()) {
            List<Map<String, Object>> list = new ArrayList<>();
            for (var se : entry.getValue()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", se.getItemId());
                m.put("amount", se.getAmount());
                list.add(m);
            }
            cfg.set("storage." + entry.getKey(), list);
        }

        try { cfg.save(file); } catch (IOException e) {
            plugin.getLogger().warning("保存玩家数据失败: " + data.getUuid());
        }
    }

    public void saveAllPlayers() {
        for (PlayerData data : playerCache.values()) savePlayerData(data);
    }

    // ─── Soil Data ───

    public SoilData getSoilData(Location loc) {
        String world = loc.getWorld().getName();
        String key = loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
        var map = worldSoilData.get(world);
        return map != null ? map.get(key) : null;
    }

    public void setSoilData(Location loc, SoilData data) {
        String world = loc.getWorld().getName();
        String key = loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
        worldSoilData.computeIfAbsent(world, k -> new ConcurrentHashMap<>()).put(key, data);
    }

    public void removeSoilData(Location loc) {
        String world = loc.getWorld().getName();
        String key = loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
        var map = worldSoilData.get(world);
        if (map != null) map.remove(key);
    }

    public Map<String, Map<String, SoilData>> getAllSoilData() { return worldSoilData; }

    public void loadSoilData() {
        File dir = new File(plugin.getDataFolder(), "soildata");
        if (!dir.exists()) return;
        File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files == null) return;
        for (File file : files) {
            String world = file.getName().replace(".yml", "");
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            Map<String, SoilData> map = new ConcurrentHashMap<>();
            for (String key : cfg.getKeys(false)) {
                ConfigurationSection s = cfg.getConfigurationSection(key);
                if (s == null) continue;
                SoilData sd = new SoilData(s.getString("soil-id", ""));
                sd.setMoist(s.getBoolean("moist", false));
                sd.setFertilizerId(s.getString("fertilizer-id", null));
                sd.setFertilizerRemaining(s.getInt("fertilizer-remaining", 0));
                sd.setCropId(s.getString("crop-id", null));
                sd.setCropPlantTime(s.getLong("crop-plant-time", 0));
                sd.setCropProgress(s.getDouble("crop-progress", 0));
                map.put(key, sd);
            }
            worldSoilData.put(world, map);
        }
        plugin.getLogger().info("土壤数据加载完成");
    }

    public void saveSoilData() {
        File dir = new File(plugin.getDataFolder(), "soildata");
        dir.mkdirs();
        for (var entry : worldSoilData.entrySet()) {
            File file = new File(dir, entry.getKey() + ".yml");
            YamlConfiguration cfg = new YamlConfiguration();
            for (var soilEntry : entry.getValue().entrySet()) {
                SoilData sd = soilEntry.getValue();
                String key = soilEntry.getKey();
                cfg.set(key + ".soil-id", sd.getSoilId());
                cfg.set(key + ".moist", sd.isMoist());
                cfg.set(key + ".fertilizer-id", sd.getFertilizerId());
                cfg.set(key + ".fertilizer-remaining", sd.getFertilizerRemaining());
                cfg.set(key + ".crop-id", sd.getCropId());
                cfg.set(key + ".crop-plant-time", sd.getCropPlantTime());
                cfg.set(key + ".crop-progress", sd.getCropProgress());
            }
            try { cfg.save(file); } catch (IOException e) {
                plugin.getLogger().warning("保存土壤数据失败: " + entry.getKey());
            }
        }
    }

    public void saveAll() {
        saveAllPlayers();
        saveSoilData();
    }
}
