package com.spiritcraft.config;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.alchemy.*;
import com.spiritcraft.crop.*;
import com.spiritcraft.farming.RealmDefinition;
import com.spiritcraft.fertilizer.FertilizerDefinition;
import com.spiritcraft.item.Quality;
import com.spiritcraft.soil.*;
import com.spiritcraft.tool.ToolDefinition;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.logging.Logger;

public class ConfigManager {

    private final SpiritCraftPlugin plugin;
    private final Logger log;

    // settings
    private int growthCheckInterval;
    private double maxGrowthMultiplier;
    private double maxAlchemySuccessRate;
    private int autoSaveInterval;

    // definitions
    private final Map<String, SoilDefinition> soils = new LinkedHashMap<>();
    private final Map<String, FertilizerDefinition> fertilizers = new LinkedHashMap<>();
    private final Map<String, ToolDefinition> tools = new LinkedHashMap<>();
    private final Map<String, CropDefinition> crops = new LinkedHashMap<>();
    private final Map<String, FurnaceDefinition> furnaces = new LinkedHashMap<>();
    private final Map<String, FireDefinition> fires = new LinkedHashMap<>();
    private final Map<String, RecipeDefinition> recipes = new LinkedHashMap<>();

    // farming progression
    private int farmMaxLevel, farmExpBase, farmExpPerLevel;
    private double farmGrowthPerLevel, farmExpGainPerLevel;
    private final List<RealmDefinition> farmingRealms = new ArrayList<>();

    // alchemy progression
    private int alchMaxLevel, alchExpBase, alchExpPerLevel;
    private double alchSuccessPerLevel, alchExpGainPerLevel;
    private final List<RealmDefinition> alchemyRealms = new ArrayList<>();

    // messages
    private YamlConfiguration messagesConfig;

    public ConfigManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
        this.log = plugin.getLogger();
    }

    public void loadAll() {
        soils.clear(); fertilizers.clear(); tools.clear(); crops.clear();
        furnaces.clear(); fires.clear(); recipes.clear();
        farmingRealms.clear(); alchemyRealms.clear();

        saveDefaults();
        loadSettings();
        loadSoils();
        loadFertilizers();
        loadTools();
        loadCrops();
        loadAlchemy();
        loadFarming();
        loadMessages();

        log.info("配置加载完成: " + soils.size() + " 土壤, " + fertilizers.size() + " 肥料, "
                + tools.size() + " 工具, " + crops.size() + " 作物, "
                + recipes.size() + " 丹方, " + furnaces.size() + " 丹炉, " + fires.size() + " 丹火");
    }

    private void saveDefaults() {
        plugin.saveDefaultConfig();
        String[] files = {"soils.yml", "fertilizers.yml", "tools.yml", "farming.yml",
                "alchemy.yml", "gui.yml", "messages.yml"};
        for (String f : files) {
            if (!new File(plugin.getDataFolder(), f).exists()) {
                plugin.saveResource(f, false);
            }
        }
        File cropsDir = new File(plugin.getDataFolder(), "crops");
        if (!cropsDir.exists()) {
            cropsDir.mkdirs();
            plugin.saveResource("crops/spirit_grass.yml", false);
            plugin.saveResource("crops/spirit_cane.yml", false);
        }
    }

    private void loadSettings() {
        plugin.reloadConfig();
        var cfg = plugin.getConfig();
        growthCheckInterval = cfg.getInt("settings.growth-check-interval", 100);
        maxGrowthMultiplier = cfg.getDouble("settings.max-growth-multiplier", 5.0);
        maxAlchemySuccessRate = cfg.getDouble("settings.max-alchemy-success-rate", 0.8);
        autoSaveInterval = cfg.getInt("settings.auto-save-interval", 5);
    }

    private void loadSoils() {
        YamlConfiguration cfg = loadYaml("soils.yml");
        ConfigurationSection sec = cfg.getConfigurationSection("soils");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(key);
            if (s == null) continue;
            soils.put(key, new SoilDefinition(key,
                    s.getString("name", key),
                    SoilType.valueOf(s.getString("type", "SPIRIT_SOIL")),
                    SoilQuality.valueOf(s.getString("quality", "LOW")),
                    Material.valueOf(s.getString("material", "FARMLAND")),
                    s.getInt("custom-model-data", 0),
                    s.getDouble("growth-speed-bonus", 0),
                    s.getDouble("yield-bonus", 0),
                    s.getDouble("quality-bonus", 0),
                    s.getInt("required-farming-realm", 0)));
        }
    }

    private void loadFertilizers() {
        YamlConfiguration cfg = loadYaml("fertilizers.yml");
        ConfigurationSection sec = cfg.getConfigurationSection("fertilizers");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(key);
            if (s == null) continue;
            fertilizers.put(key, new FertilizerDefinition(key,
                    s.getString("name", key),
                    Material.valueOf(s.getString("material", "BONE_MEAL")),
                    s.getInt("custom-model-data", 0),
                    s.getString("item-source", "VANILLA"),
                    s.getString("item-id", ""),
                    FertilizerDefinition.DurationType.valueOf(s.getString("duration-type", "COUNT")),
                    s.getInt("duration-count", 5),
                    s.getDouble("growth-speed-bonus", 0),
                    s.getDouble("yield-bonus", 0),
                    s.getDouble("quality-bonus", 0),
                    s.getDouble("seed-retention-bonus", 0)));
        }
    }

    private void loadTools() {
        YamlConfiguration cfg = loadYaml("tools.yml");
        ConfigurationSection sec = cfg.getConfigurationSection("tools");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(key);
            if (s == null) continue;
            tools.put(key, new ToolDefinition(key,
                    s.getString("name", key),
                    Material.valueOf(s.getString("material", "IRON_HOE")),
                    s.getInt("custom-model-data", 0),
                    s.getString("item-source", "VANILLA"),
                    s.getString("item-id", ""),
                    s.getDouble("drop-multiplier", 0),
                    s.getDouble("double-drop-chance", 0),
                    s.getDouble("exp-bonus", 0),
                    s.getDouble("quality-bonus", 0),
                    s.getDouble("seed-retention-bonus", 0)));
        }
    }

    @SuppressWarnings("unchecked")
    private void loadCrops() {
        File cropsDir = new File(plugin.getDataFolder(), "crops");
        if (!cropsDir.exists()) return;
        File[] files = cropsDir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files == null) return;
        for (File file : files) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            String id = cfg.getString("id");
            if (id == null) continue;

            List<Material> stageMats = new ArrayList<>();
            for (String m : cfg.getStringList("stages")) {
                try { stageMats.add(Material.valueOf(m)); } catch (Exception e) { stageMats.add(Material.WHEAT); }
            }
            List<Integer> stageData = cfg.getIntegerList("stage-data");

            List<CropDrop> dropList = new ArrayList<>();
            var dropsSec = cfg.getMapList("drops");
            for (var dm : dropsSec) {
                Map<String, Object> dmMap = toStringMap(dm);
                dropList.add(new CropDrop(
                        str(dmMap, "item", "unknown"),
                        Material.valueOf(str(dmMap, "material", "STONE")),
                        intVal(dmMap, "custom-model-data", 0),
                        str(dmMap, "item-source", "VANILLA"),
                        intVal(dmMap, "min-amount", 1),
                        intVal(dmMap, "max-amount", 1),
                        dblVal(dmMap, "chance", 1.0)));
            }

            Map<Quality, Double> qc = new EnumMap<>(Quality.class);
            ConfigurationSection qSec = cfg.getConfigurationSection("quality-chances");
            if (qSec != null) {
                for (String k : qSec.getKeys(false)) {
                    try { qc.put(Quality.valueOf(k), qSec.getDouble(k)); } catch (Exception ignored) {}
                }
            }

            ConfigurationSection cond = cfg.getConfigurationSection("conditions");
            List<Material> supportBlocks = new ArrayList<>();
            if (cond != null) {
                for (String sb : cond.getStringList("support-blocks")) {
                    try { supportBlocks.add(Material.valueOf(sb)); } catch (Exception ignored) {}
                }
            }

            ConfigurationSection exp = cfg.getConfigurationSection("exp");

            crops.put(id, new CropDefinition(id,
                    cfg.getString("name", id),
                    GrowthType.valueOf(cfg.getString("growth-type", "SINGLE_STAGE")),
                    Material.valueOf(cfg.getString("seed.material", "WHEAT_SEEDS")),
                    cfg.getInt("seed.custom-model-data", 0),
                    cfg.getString("seed.item-source", "VANILLA"),
                    cfg.getString("seed.item-id", ""),
                    stageMats, stageData,
                    cfg.getInt("max-height", 3),
                    cfg.getInt("base-growth-time", 300),
                    cond != null && cond.getBoolean("need-moisture", true),
                    cond != null ? cond.getInt("moisture-radius", 4) : 4,
                    cond != null && cond.getBoolean("need-light", true),
                    cond != null ? cond.getInt("min-light-level", 9) : 9,
                    cond == null || cond.getBoolean("need-air-above", true),
                    supportBlocks,
                    cond != null ? cond.getStringList("world-whitelist") : List.of(),
                    cond != null ? cond.getStringList("world-blacklist") : List.of(),
                    SoilType.valueOf(cfg.getString("required-soil-type", "SPIRIT_SOIL")),
                    cfg.getBoolean("harvest.left-click", true),
                    cfg.getBoolean("harvest.right-click-regrow", true),
                    cfg.getInt("harvest.regrow-stage", 0),
                    cfg.getDouble("harvest.base-seed-retention", 0.7),
                    dropList, qc,
                    exp != null ? exp.getInt("plant", 5) : 5,
                    exp != null ? exp.getInt("harvest-base", 10) : 10,
                    exp != null ? exp.getInt("harvest-per-quality-tier", 5) : 5,
                    cfg.getInt("required-farming-realm", 0)));
        }
    }

    private void loadAlchemy() {
        YamlConfiguration cfg = loadYaml("alchemy.yml");
        // furnaces
        ConfigurationSection fSec = cfg.getConfigurationSection("furnaces");
        if (fSec != null) for (String key : fSec.getKeys(false)) {
            ConfigurationSection s = fSec.getConfigurationSection(key);
            if (s == null) continue;
            furnaces.put(key, new FurnaceDefinition(key, s.getString("name", key),
                    Material.valueOf(s.getString("material", "CAULDRON")),
                    s.getInt("custom-model-data", 0), s.getString("item-source", "VANILLA"),
                    s.getDouble("success-rate-bonus", 0), s.getInt("required-alchemy-realm", 0)));
        }
        // fires
        ConfigurationSection fireSec = cfg.getConfigurationSection("fires");
        if (fireSec != null) for (String key : fireSec.getKeys(false)) {
            ConfigurationSection s = fireSec.getConfigurationSection(key);
            if (s == null) continue;
            fires.put(key, new FireDefinition(key, s.getString("name", key),
                    Material.valueOf(s.getString("material", "BLAZE_POWDER")),
                    s.getInt("custom-model-data", 0), s.getString("item-source", "VANILLA"),
                    s.getDouble("success-rate-bonus", 0), s.getDouble("quality-bonus", 0),
                    s.getInt("required-alchemy-realm", 0)));
        }
        // recipes
        ConfigurationSection rSec = cfg.getConfigurationSection("recipes");
        if (rSec != null) for (String key : rSec.getKeys(false)) {
            ConfigurationSection s = rSec.getConfigurationSection(key);
            if (s == null) continue;
            List<AlchemyMaterial> mats = new ArrayList<>();
            for (var m : s.getMapList("materials")) {
                Map<String, Object> mm = toStringMap(m);
                mats.add(new AlchemyMaterial(str(mm, "id", ""), Material.valueOf(str(mm, "material", "STONE")),
                        intVal(mm, "custom-model-data", 0), str(mm, "item-source", "VANILLA"),
                        intVal(mm, "amount", 1)));
            }
            ConfigurationSection out = s.getConfigurationSection("output");
            ConfigurationSection exp = s.getConfigurationSection("exp");
            recipes.put(key, new RecipeDefinition(key, s.getString("name", key),
                    s.getDouble("base-success-rate", 0.5),
                    Material.valueOf(out != null ? out.getString("material", "POTION") : "POTION"),
                    out != null ? out.getInt("custom-model-data", 0) : 0,
                    out != null ? out.getString("item-source", "VANILLA") : "VANILLA",
                    out != null ? out.getInt("min-amount", 1) : 1,
                    out != null ? out.getInt("max-amount", 1) : 1,
                    mats,
                    exp != null ? exp.getInt("success", 20) : 20,
                    exp != null ? exp.getInt("fail", 5) : 5,
                    exp != null ? exp.getInt("per-quality-tier", 10) : 10,
                    s.getInt("required-alchemy-realm", 0)));
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFarming() {
        YamlConfiguration cfg = loadYaml("farming.yml");
        // farming levels
        ConfigurationSection fl = cfg.getConfigurationSection("farming.levels");
        if (fl != null) {
            farmMaxLevel = fl.getInt("max-level", 100);
            farmExpBase = fl.getInt("exp-base", 100);
            farmExpPerLevel = fl.getInt("exp-per-level", 50);
            farmGrowthPerLevel = fl.getDouble("growth-speed-per-level", 0.005);
            farmExpGainPerLevel = fl.getDouble("exp-gain-per-level", 0.01);
        }
        // farming realms
        var fRealms = cfg.getMapList("farming.realms");
        for (var rm : fRealms) {
            Map<String, Object> rmMap = toStringMap(rm);
            Map<String, Object> bonuses = toStringMap(rmMap.getOrDefault("bonuses", new HashMap<>()));
            Map<String, Object> cost = toStringMap(rmMap.getOrDefault("breakthrough-cost", new HashMap<>()));
            Object itemsObj = cost.getOrDefault("items", new ArrayList<>());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = itemsObj instanceof List<?> l ? (List<Map<String, Object>>) (List<?>) l : new ArrayList<>();
            farmingRealms.add(new RealmDefinition(
                    str(rmMap, "id", ""), str(rmMap, "name", ""),
                    intVal(rmMap, "required-level", 10), dblVal(rmMap, "breakthrough-chance", 0.5),
                    dblVal(cost, "money", 0), items,
                    dblVal(bonuses, "growth-speed", 0), dblVal(bonuses, "seed-retention", 0),
                    dblVal(bonuses, "quality-bonus", 0), dblVal(bonuses, "exp-bonus", 0), 0));
        }
        // alchemy levels
        ConfigurationSection al = cfg.getConfigurationSection("alchemy-progression.levels");
        if (al != null) {
            alchMaxLevel = al.getInt("max-level", 100);
            alchExpBase = al.getInt("exp-base", 100);
            alchExpPerLevel = al.getInt("exp-per-level", 50);
            alchSuccessPerLevel = al.getDouble("success-rate-per-level", 0.003);
            alchExpGainPerLevel = al.getDouble("exp-gain-per-level", 0.01);
        }
        // alchemy realms
        var aRealms = cfg.getMapList("alchemy-progression.realms");
        for (var rm : aRealms) {
            Map<String, Object> rmMap = toStringMap(rm);
            Map<String, Object> bonuses = toStringMap(rmMap.getOrDefault("bonuses", new HashMap<>()));
            Map<String, Object> cost = toStringMap(rmMap.getOrDefault("breakthrough-cost", new HashMap<>()));
            Object itemsObj = cost.getOrDefault("items", new ArrayList<>());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = itemsObj instanceof List<?> l ? (List<Map<String, Object>>) (List<?>) l : new ArrayList<>();
            alchemyRealms.add(new RealmDefinition(
                    str(rmMap, "id", ""), str(rmMap, "name", ""),
                    intVal(rmMap, "required-level", 10), dblVal(rmMap, "breakthrough-chance", 0.5),
                    dblVal(cost, "money", 0), items,
                    0, 0, dblVal(bonuses, "quality-bonus", 0),
                    dblVal(bonuses, "exp-bonus", 0), dblVal(bonuses, "success-rate", 0)));
        }
    }

    private void loadMessages() {
        messagesConfig = loadYaml("messages.yml");
    }

    public String getMessage(String key) {
        return messagesConfig != null ? messagesConfig.getString(key, key) : key;
    }

    // ─── Helpers ───
    private YamlConfiguration loadYaml(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            InputStream is = plugin.getResource(name);
            if (is != null) return YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toStringMap(Object obj) {
        if (obj instanceof Map<?, ?> m) {
            Map<String, Object> result = new HashMap<>();
            m.forEach((k, v) -> result.put(String.valueOf(k), v));
            return result;
        }
        return new HashMap<>();
    }

    private static String str(Map<String, Object> m, String k, String def) {
        Object v = m.get(k); return v != null ? v.toString() : def;
    }
    private static int intVal(Map<String, Object> m, String k, int def) {
        Object v = m.get(k); if (v instanceof Number n) return n.intValue(); return def;
    }
    private static double dblVal(Map<String, Object> m, String k, double def) {
        Object v = m.get(k); if (v instanceof Number n) return n.doubleValue(); return def;
    }

    // ─── Getters ───
    public int getGrowthCheckInterval() { return growthCheckInterval; }
    public double getMaxGrowthMultiplier() { return maxGrowthMultiplier; }
    public double getMaxAlchemySuccessRate() { return maxAlchemySuccessRate; }
    public int getAutoSaveInterval() { return autoSaveInterval; }

    public Map<String, SoilDefinition> getSoils() { return Collections.unmodifiableMap(soils); }
    public SoilDefinition getSoil(String id) { return soils.get(id); }
    public Map<String, FertilizerDefinition> getFertilizers() { return Collections.unmodifiableMap(fertilizers); }
    public FertilizerDefinition getFertilizer(String id) { return fertilizers.get(id); }
    public Map<String, ToolDefinition> getTools() { return Collections.unmodifiableMap(tools); }
    public ToolDefinition getTool(String id) { return tools.get(id); }
    public Map<String, CropDefinition> getCrops() { return Collections.unmodifiableMap(crops); }
    public CropDefinition getCrop(String id) { return crops.get(id); }
    public Map<String, FurnaceDefinition> getFurnaces() { return Collections.unmodifiableMap(furnaces); }
    public FurnaceDefinition getFurnace(String id) { return furnaces.get(id); }
    public Map<String, FireDefinition> getFires() { return Collections.unmodifiableMap(fires); }
    public FireDefinition getFire(String id) { return fires.get(id); }
    public Map<String, RecipeDefinition> getRecipes() { return Collections.unmodifiableMap(recipes); }
    public RecipeDefinition getRecipe(String id) { return recipes.get(id); }

    public int getFarmMaxLevel() { return farmMaxLevel; }
    public int getFarmExpBase() { return farmExpBase; }
    public int getFarmExpPerLevel() { return farmExpPerLevel; }
    public double getFarmGrowthPerLevel() { return farmGrowthPerLevel; }
    public double getFarmExpGainPerLevel() { return farmExpGainPerLevel; }
    public List<RealmDefinition> getFarmingRealms() { return farmingRealms; }

    public int getAlchMaxLevel() { return alchMaxLevel; }
    public int getAlchExpBase() { return alchExpBase; }
    public int getAlchExpPerLevel() { return alchExpPerLevel; }
    public double getAlchSuccessPerLevel() { return alchSuccessPerLevel; }
    public double getAlchExpGainPerLevel() { return alchExpGainPerLevel; }
    public List<RealmDefinition> getAlchemyRealms() { return alchemyRealms; }

    public YamlConfiguration getGuiConfig() { return loadYaml("gui.yml"); }
}
