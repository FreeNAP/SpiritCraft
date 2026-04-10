package com.spiritcraft.listener;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.PlayerData;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerListener implements Listener {

    private final SpiritCraftPlugin plugin;

    public PlayerListener(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // 预加载玩家数据
        plugin.getDataManager().getPlayerData(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getDataManager().unloadPlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!player.hasPermission("spiritcraft.autopickup")) return;

        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (!pd.isAutoPickup()) return;

        Item itemEntity = event.getItem();
        ItemStack stack = itemEntity.getItemStack();
        String spiritId = plugin.getItemFactory().getSpiritId(stack);

        if (spiritId != null) {
            // SpiritCraft 物品 → 自动进仓库
            String category = guessCategory(spiritId);
            pd.addToStorage(category, spiritId, stack.getAmount());
            itemEntity.remove();
            event.setCancelled(true);
        }
    }

    private String guessCategory(String itemId) {
        if (plugin.getConfigManager().getCrop(itemId) != null) return "crops";
        if (plugin.getConfigManager().getSoil(itemId) != null) return "soils";
        if (plugin.getConfigManager().getFertilizer(itemId) != null) return "fertilizers";
        if (plugin.getConfigManager().getTool(itemId) != null) return "tools";
        if (plugin.getConfigManager().getRecipe(itemId) != null) return "recipes";
        if (plugin.getConfigManager().getFurnace(itemId) != null) return "furnaces";
        if (plugin.getConfigManager().getFire(itemId) != null) return "fires";
        return "misc";
    }
}
