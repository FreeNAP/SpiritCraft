package com.spiritcraft.item;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.List;

public class ItemFactory {

    private final Plugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final NamespacedKey spiritIdKey;

    private Object mythicItemManager;
    private Method mythicGetItemStack;
    private Object neigeItemManager;
    private Method neigeGetItemStack;

    public ItemFactory(Plugin plugin) {
        this.plugin = plugin;
        this.spiritIdKey = new NamespacedKey(plugin, "spirit_item_id");
        initMythicMobs();
        initNeigeItems();
    }

    private void initMythicMobs() {
        try {
            Class<?> mythicClass = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
            Method instMethod = mythicClass.getMethod("inst");
            Object inst = instMethod.invoke(null);
            Method getIM = inst.getClass().getMethod("getItemManager");
            mythicItemManager = getIM.invoke(inst);
            mythicGetItemStack = mythicItemManager.getClass().getMethod("getItemStack", String.class);
            plugin.getLogger().info("MythicMobs 物品接口已加载");
        } catch (Exception ignored) {
            plugin.getLogger().info("MythicMobs 未找到, 跳过 MM 物品支持");
        }
    }

    private void initNeigeItems() {
        try {
            Class<?> neigeClass = Class.forName("pers.neige.neigeitems.manager.ItemManager");
            Method getInstMethod = neigeClass.getMethod("INSTANCE$get");
            neigeItemManager = getInstMethod.invoke(null);
            neigeGetItemStack = neigeItemManager.getClass().getMethod("getItemStack", String.class);
            plugin.getLogger().info("NeigeItems 物品接口已加载");
        } catch (Exception ignored) {
            plugin.getLogger().info("NeigeItems 未找到, 跳过 NI 物品支持");
        }
    }

    public ItemStack createItem(String spiritId, Material material, int customModelData,
                                String source, String externalId, String name, List<String> lore, int amount) {
        ItemStack item = null;

        if ("MM".equalsIgnoreCase(source) && externalId != null && !externalId.isEmpty()) {
            item = getFromMythicMobs(externalId);
        } else if ("NI".equalsIgnoreCase(source) && externalId != null && !externalId.isEmpty()) {
            item = getFromNeigeItems(externalId);
        }

        if (item == null) {
            item = new ItemStack(material, amount);
        } else {
            item.setAmount(amount);
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null && !name.isEmpty()) {
                meta.displayName(mm.deserialize(name));
            }
            if (lore != null && !lore.isEmpty()) {
                meta.lore(lore.stream().map(mm::deserialize).toList());
            }
            if (customModelData > 0) {
                meta.setCustomModelData(customModelData);
            }
            if (spiritId != null) {
                meta.getPersistentDataContainer().set(spiritIdKey, PersistentDataType.STRING, spiritId);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getSpiritId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(spiritIdKey, PersistentDataType.STRING);
    }

    public boolean isSpiritItem(ItemStack item) {
        return getSpiritId(item) != null;
    }

    private ItemStack getFromMythicMobs(String id) {
        if (mythicItemManager == null) return null;
        try {
            Object result = mythicGetItemStack.invoke(mythicItemManager, id);
            if (result instanceof ItemStack is) return is;
        } catch (Exception ignored) {}
        return null;
    }

    private ItemStack getFromNeigeItems(String id) {
        if (neigeItemManager == null) return null;
        try {
            Object result = neigeGetItemStack.invoke(neigeItemManager, id);
            if (result instanceof ItemStack is) return is;
        } catch (Exception ignored) {}
        return null;
    }

    public NamespacedKey getSpiritIdKey() { return spiritIdKey; }
}
