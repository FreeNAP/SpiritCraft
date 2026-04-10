package com.spiritcraft.gui;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.alchemy.RecipeDefinition;
import com.spiritcraft.data.PlayerData;
import com.spiritcraft.farming.ProgressionProfile;
import com.spiritcraft.farming.RealmDefinition;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class GuiManager implements Listener {

    private final SpiritCraftPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Map<UUID, String> openGui = new HashMap<>();
    private final Map<UUID, Map<String, Object>> guiMeta = new HashMap<>();

    public GuiManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    // ─── Main Menu ───
    public void openMainMenu(Player player) {
        YamlConfiguration cfg = plugin.getConfigManager().getGuiConfig();
        ConfigurationSection sec = cfg.getConfigurationSection("main-menu");
        if (sec == null) return;

        int rows = sec.getInt("rows", 3);
        Inventory inv = Bukkit.createInventory(null, rows * 9, mm.deserialize(sec.getString("title", "灵植阁")));
        fillDecor(inv, sec);

        ConfigurationSection buttons = sec.getConfigurationSection("buttons");
        if (buttons != null) {
            for (String key : buttons.getKeys(false)) {
                ConfigurationSection b = buttons.getConfigurationSection(key);
                if (b == null) continue;
                inv.setItem(b.getInt("slot"), makeButton(b));
            }
        }

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "main");
    }

    // ─── Personal Info ───
    public void openPersonalInfo(Player player) {
        YamlConfiguration cfg = plugin.getConfigManager().getGuiConfig();
        ConfigurationSection sec = cfg.getConfigurationSection("personal-menu");
        if (sec == null) return;

        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        int rows = sec.getInt("rows", 5);
        Inventory inv = Bukkit.createInventory(null, rows * 9, mm.deserialize(sec.getString("title", "个人信息")));
        fillDecor(inv, sec);

        // A - farming info
        ProgressionProfile farming = pd.getFarming();
        String farmRealmName = getFarmingRealmName(farming.getRealmIndex());
        double farmRequired = farming.getRequiredExp(plugin.getConfigManager().getFarmExpBase(), plugin.getConfigManager().getFarmExpPerLevel());
        inv.setItem(11, makeInfoItem(Material.WHEAT, "<green>种地角色信息</green>", List.of(
                "<gray>玩家ID: " + player.getName() + "</gray>",
                "<gray>种地等级: Lv." + farming.getLevel() + "</gray>",
                "<gray>种地境界: " + farmRealmName + "</gray>",
                "<gray>经验进度: (" + (int) farming.getExp() + "/" + (int) farmRequired + ")</gray>")));

        // B - farming bonuses
        double growthBonus = farming.getLevel() * plugin.getConfigManager().getFarmGrowthPerLevel();
        if (farming.getRealmIndex() >= 0 && farming.getRealmIndex() < plugin.getConfigManager().getFarmingRealms().size()) {
            growthBonus += plugin.getConfigManager().getFarmingRealms().get(farming.getRealmIndex()).getGrowthSpeedBonus();
        }
        inv.setItem(13, makeInfoItem(Material.GOLDEN_CARROT, "<yellow>种地属性加成</yellow>", List.of(
                "<gray>生长速度加成: +" + String.format("%.1f", growthBonus * 100) + "%</gray>",
                "<gray>经验获取加成: +" + String.format("%.1f", farming.getLevel() * plugin.getConfigManager().getFarmExpGainPerLevel() * 100) + "%</gray>")));

        // C - farming breakthrough
        int nextFarmRealm = farming.getRealmIndex() + 1;
        if (nextFarmRealm < plugin.getConfigManager().getFarmingRealms().size()) {
            RealmDefinition rd = plugin.getConfigManager().getFarmingRealms().get(nextFarmRealm);
            inv.setItem(15, makeInfoItem(Material.NETHER_STAR, "<light_purple>种地突破</light_purple>", List.of(
                    "<gray>下一境界: " + rd.getName() + "</gray>",
                    "<gray>需要等级: Lv." + rd.getRequiredLevel() + "</gray>",
                    "<gray>成功率: " + (int) (rd.getBreakthroughChance() * 100) + "%</gray>",
                    "",
                    "<yellow>点击尝试突破!</yellow>")));
        } else {
            inv.setItem(15, makeInfoItem(Material.NETHER_STAR, "<light_purple>种地突破</light_purple>", List.of("<gold>已达到最高境界!</gold>")));
        }

        // D - alchemy info
        ProgressionProfile alchemy = pd.getAlchemy();
        String alchRealmName = getAlchemyRealmName(alchemy.getRealmIndex());
        double alchRequired = alchemy.getRequiredExp(plugin.getConfigManager().getAlchExpBase(), plugin.getConfigManager().getAlchExpPerLevel());
        inv.setItem(29, makeInfoItem(Material.BREWING_STAND, "<green>炼丹角色信息</green>", List.of(
                "<gray>玩家ID: " + player.getName() + "</gray>",
                "<gray>炼丹等级: Lv." + alchemy.getLevel() + "</gray>",
                "<gray>炼丹境界: " + alchRealmName + "</gray>",
                "<gray>经验进度: (" + (int) alchemy.getExp() + "/" + (int) alchRequired + ")</gray>")));

        // E - alchemy bonuses
        double successBonus = alchemy.getLevel() * plugin.getConfigManager().getAlchSuccessPerLevel();
        inv.setItem(31, makeInfoItem(Material.BLAZE_POWDER, "<yellow>炼丹属性加成</yellow>", List.of(
                "<gray>成丹率加成: +" + String.format("%.1f", successBonus * 100) + "%</gray>")));

        // F - alchemy breakthrough
        int nextAlchRealm = alchemy.getRealmIndex() + 1;
        if (nextAlchRealm < plugin.getConfigManager().getAlchemyRealms().size()) {
            RealmDefinition rd = plugin.getConfigManager().getAlchemyRealms().get(nextAlchRealm);
            inv.setItem(33, makeInfoItem(Material.NETHER_STAR, "<light_purple>炼丹突破</light_purple>", List.of(
                    "<gray>下一境界: " + rd.getName() + "</gray>",
                    "<gray>需要等级: Lv." + rd.getRequiredLevel() + "</gray>",
                    "<gray>成功率: " + (int) (rd.getBreakthroughChance() * 100) + "%</gray>",
                    "",
                    "<yellow>点击尝试突破!</yellow>")));
        } else {
            inv.setItem(33, makeInfoItem(Material.NETHER_STAR, "<light_purple>炼丹突破</light_purple>", List.of("<gold>已达到最高境界!</gold>")));
        }

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "personal");
    }

    // ─── Compendium ───
    public void openCompendium(Player player) {
        YamlConfiguration cfg = plugin.getConfigManager().getGuiConfig();
        ConfigurationSection sec = cfg.getConfigurationSection("compendium-menu");
        if (sec == null) return;

        int rows = sec.getInt("rows", 4);
        Inventory inv = Bukkit.createInventory(null, rows * 9, mm.deserialize(sec.getString("title", "图鉴")));
        fillDecor(inv, sec);

        ConfigurationSection buttons = sec.getConfigurationSection("buttons");
        if (buttons != null) {
            for (String key : buttons.getKeys(false)) {
                ConfigurationSection b = buttons.getConfigurationSection(key);
                if (b == null) continue;
                inv.setItem(b.getInt("slot"), makeButton(b));
            }
        }

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "compendium");
    }

    // ─── Storage Category Menu ───
    public void openStorageMenu(Player player) {
        YamlConfiguration cfg = plugin.getConfigManager().getGuiConfig();
        ConfigurationSection sec = cfg.getConfigurationSection("storage-menu");
        if (sec == null) return;

        int rows = sec.getInt("rows", 4);
        Inventory inv = Bukkit.createInventory(null, rows * 9, mm.deserialize(sec.getString("title", "仓库")));
        fillDecor(inv, sec);

        ConfigurationSection cats = sec.getConfigurationSection("categories");
        if (cats != null) {
            for (String key : cats.getKeys(false)) {
                ConfigurationSection c = cats.getConfigurationSection(key);
                if (c == null) continue;
                inv.setItem(c.getInt("slot"), makeButton(c));
            }
        }

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "storage");
    }

    // ─── Storage Page ───
    public void openStoragePage(Player player, String category, int page) {
        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        List<PlayerData.StorageEntry> entries = pd.getStorageCategory(category);

        int slotsPerPage = 45;
        int totalPages = Math.max(1, (int) Math.ceil((double) entries.size() / slotsPerPage));
        page = Math.max(0, Math.min(page, totalPages - 1));

        String title = "<aqua>" + category + "仓库 - 第" + (page + 1) + "页</aqua>";
        Inventory inv = Bukkit.createInventory(null, 54, mm.deserialize(title));

        int start = page * slotsPerPage;
        for (int i = 0; i < slotsPerPage && start + i < entries.size(); i++) {
            PlayerData.StorageEntry e = entries.get(start + i);
            ItemStack item = plugin.getItemFactory().createItem(e.getItemId(),
                    Material.PAPER, 0, "VANILLA", "", "<white>" + e.getItemId() + "</white>",
                    List.of("<gray>数量: " + e.getAmount() + "</gray>"), Math.min(e.getAmount(), 64));
            inv.setItem(i, item);
        }

        // 导航
        if (page > 0) inv.setItem(48, makeSimpleItem(Material.ARROW, "<yellow>上一页</yellow>"));
        inv.setItem(49, makeSimpleItem(Material.BARRIER, "<red>返回</red>"));
        if (page < totalPages - 1) inv.setItem(50, makeSimpleItem(Material.ARROW, "<yellow>下一页</yellow>"));

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "storage_page");
        guiMeta.put(player.getUniqueId(), Map.of("category", category, "page", page));
    }

    // ─── Alchemy GUI ───
    public void openAlchemyGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, mm.deserialize("<light_purple>炼丹台</light_purple>"));

        // 丹炉槽位
        inv.setItem(10, makeSimpleItem(Material.GRAY_STAINED_GLASS_PANE, "<gray>放入丹炉</gray>"));
        // 丹火槽位
        inv.setItem(12, makeSimpleItem(Material.GRAY_STAINED_GLASS_PANE, "<gray>放入丹火</gray>"));
        // 材料槽位 (19-25)
        for (int i = 19; i <= 25; i++) {
            inv.setItem(i, makeSimpleItem(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "<gray>材料槽</gray>"));
        }
        // 丹方列表
        int slot = 37;
        for (RecipeDefinition recipe : plugin.getConfigManager().getRecipes().values()) {
            if (slot > 43) break;
            inv.setItem(slot++, makeInfoItem(recipe.getOutputMaterial(), recipe.getName(), List.of(
                    "<gray>基础成丹率: " + (int) (recipe.getBaseSuccessRate() * 100) + "%</gray>",
                    "<yellow>点击选择此丹方</yellow>")));
        }

        // 开始炼丹按钮
        inv.setItem(16, makeSimpleItem(Material.LIME_STAINED_GLASS_PANE, "<green><bold>开始炼丹</bold></green>"));

        player.openInventory(inv);
        openGui.put(player.getUniqueId(), "alchemy");
        guiMeta.put(player.getUniqueId(), new HashMap<>(Map.of("recipe", "", "furnace", "", "fire", "")));
    }

    // ─── Click Handler ───
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String gui = openGui.get(player.getUniqueId());
        if (gui == null) return;

        event.setCancelled(true);
        int slot = event.getRawSlot();

        switch (gui) {
            case "main" -> {
                if (slot == 11) openCompendium(player);
                else if (slot == 13) openPersonalInfo(player);
                else if (slot == 15) openStorageMenu(player);
            }
            case "personal" -> {
                if (slot == 15) plugin.getAlchemyManager().attemptBreakthrough(player, true);
                else if (slot == 33) plugin.getAlchemyManager().attemptBreakthrough(player, false);
                if (slot == 15 || slot == 33) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> openPersonalInfo(player), 2L);
                }
            }
            case "compendium" -> {
                // 图鉴浏览 — 简化: 每个按钮展示对应列表
            }
            case "storage" -> {
                // 根据 slot 映射 category
                Map<Integer, String> catMap = Map.of(10, "crops", 11, "soils", 12, "fertilizers",
                        13, "tools", 14, "recipes", 15, "furnaces", 16, "fires");
                String cat = catMap.get(slot);
                if (cat != null) openStoragePage(player, cat, 0);
            }
            case "storage_page" -> {
                Map<String, Object> meta = guiMeta.get(player.getUniqueId());
                if (meta == null) return;
                String category = (String) meta.get("category");
                int page = (int) meta.get("page");
                if (slot == 48) openStoragePage(player, category, page - 1);
                else if (slot == 50) openStoragePage(player, category, page + 1);
                else if (slot == 49) openStorageMenu(player);
                else if (slot < 45) {
                    // 取出物品
                    PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
                    List<PlayerData.StorageEntry> entries = pd.getStorageCategory(category);
                    int idx = page * 45 + slot;
                    if (idx < entries.size()) {
                        PlayerData.StorageEntry e = entries.get(idx);
                        ItemStack item = plugin.getItemFactory().createItem(e.getItemId(),
                                Material.PAPER, 0, "VANILLA", "", e.getItemId(), List.of(), e.getAmount());
                        player.getInventory().addItem(item);
                        entries.remove(idx);
                        openStoragePage(player, category, page);
                    }
                }
            }
            case "alchemy" -> {
                Map<String, Object> meta = guiMeta.get(player.getUniqueId());
                if (meta == null) return;
                // 选择丹方
                if (slot >= 37 && slot <= 43) {
                    int idx = slot - 37;
                    var recipes = new ArrayList<>(plugin.getConfigManager().getRecipes().keySet());
                    if (idx < recipes.size()) meta.put("recipe", recipes.get(idx));
                }
                // 开始炼丹
                if (slot == 16) {
                    String recipeId = (String) meta.get("recipe");
                    String furnaceId = (String) meta.get("furnace");
                    String fireId = (String) meta.get("fire");
                    if (recipeId != null && !recipeId.isEmpty()) {
                        plugin.getAlchemyManager().performAlchemy(player, recipeId,
                                furnaceId.isEmpty() ? null : furnaceId,
                                fireId.isEmpty() ? null : fireId);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        openGui.remove(event.getPlayer().getUniqueId());
        guiMeta.remove(event.getPlayer().getUniqueId());
    }

    // ─── Helpers ───
    private void fillDecor(Inventory inv, ConfigurationSection sec) {
        ConfigurationSection filler = sec.getConfigurationSection("filler");
        if (filler == null) return;
        Material mat = Material.valueOf(filler.getString("material", "BLACK_STAINED_GLASS_PANE"));
        ItemStack item = makeSimpleItem(mat, filler.getString("name", " "));
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, item);
    }

    private ItemStack makeButton(ConfigurationSection sec) {
        Material mat = Material.valueOf(sec.getString("material", "PAPER"));
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(mm.deserialize(sec.getString("name", "")));
            List<String> loreList = sec.getStringList("lore");
            if (!loreList.isEmpty()) meta.lore(loreList.stream().map(mm::deserialize).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack makeSimpleItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.displayName(mm.deserialize(name)); item.setItemMeta(meta); }
        return item;
    }

    private ItemStack makeInfoItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(mm.deserialize(name));
            meta.lore(lore.stream().map(mm::deserialize).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private String getFarmingRealmName(int idx) {
        if (idx < 0 || idx >= plugin.getConfigManager().getFarmingRealms().size()) return "<gray>无境界</gray>";
        return plugin.getConfigManager().getFarmingRealms().get(idx).getName();
    }

    private String getAlchemyRealmName(int idx) {
        if (idx < 0 || idx >= plugin.getConfigManager().getAlchemyRealms().size()) return "<gray>无境界</gray>";
        return plugin.getConfigManager().getAlchemyRealms().get(idx).getName();
    }
}
