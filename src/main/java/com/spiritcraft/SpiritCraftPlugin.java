package com.spiritcraft;

import com.spiritcraft.alchemy.AlchemyManager;
import com.spiritcraft.command.SpiritCraftCommand;
import com.spiritcraft.config.ConfigManager;
import com.spiritcraft.crop.CropListener;
import com.spiritcraft.crop.CropManager;
import com.spiritcraft.crop.GrowthEngine;
import com.spiritcraft.data.DataManager;
import com.spiritcraft.gui.GuiManager;
import com.spiritcraft.item.ItemFactory;
import com.spiritcraft.listener.PlayerListener;
import com.spiritcraft.soil.SoilManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class SpiritCraftPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private DataManager dataManager;
    private ItemFactory itemFactory;
    private SoilManager soilManager;
    private CropManager cropManager;
    private AlchemyManager alchemyManager;
    private GuiManager guiManager;
    private GrowthEngine growthEngine;

    @Override
    public void onEnable() {
        // 初始化管理器
        configManager = new ConfigManager(this);
        configManager.loadAll();

        dataManager = new DataManager(this);
        dataManager.loadSoilData();

        itemFactory = new ItemFactory(this);
        soilManager = new SoilManager(this);
        cropManager = new CropManager(this);
        alchemyManager = new AlchemyManager(this);
        guiManager = new GuiManager(this);

        // 注册事件
        Bukkit.getPluginManager().registerEvents(new CropListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(guiManager, this);

        // 注册指令
        var cmd = getCommand("spiritcraft");
        if (cmd != null) {
            SpiritCraftCommand cmdExecutor = new SpiritCraftCommand(this);
            cmd.setExecutor(cmdExecutor);
            cmd.setTabCompleter(cmdExecutor);
        }

        // 启动生长引擎
        growthEngine = new GrowthEngine(this);
        growthEngine.start();

        // 自动保存
        int saveInterval = configManager.getAutoSaveInterval() * 60 * 20; // minutes -> ticks
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> dataManager.saveAll(), saveInterval, saveInterval);

        // 加载在线玩家数据
        Bukkit.getOnlinePlayers().forEach(p -> dataManager.getPlayerData(p.getUniqueId()));

        getLogger().info("SpiritCraft v" + getDescription().getVersion() + " 已启动!");
    }

    @Override
    public void onDisable() {
        if (growthEngine != null) growthEngine.cancel();
        if (dataManager != null) dataManager.saveAll();
        getLogger().info("SpiritCraft 已关闭, 数据已保存.");
    }

    public ConfigManager getConfigManager() { return configManager; }
    public DataManager getDataManager() { return dataManager; }
    public ItemFactory getItemFactory() { return itemFactory; }
    public SoilManager getSoilManager() { return soilManager; }
    public CropManager getCropManager() { return cropManager; }
    public AlchemyManager getAlchemyManager() { return alchemyManager; }
    public GuiManager getGuiManager() { return guiManager; }
}
