package com.spiritcraft.command;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.PlayerData;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class SpiritCraftCommand implements CommandExecutor, TabCompleter {

    private final SpiritCraftPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public SpiritCraftCommand(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                plugin.getGuiManager().openMainMenu(player);
            } else {
                sendMsg(sender, "<yellow>/sc menu</yellow> - 打开主菜单");
                sendMsg(sender, "<yellow>/sc reload</yellow> - 重载配置");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "menu" -> {
                if (!(sender instanceof Player player)) return true;
                plugin.getGuiManager().openMainMenu(player);
            }
            case "info" -> {
                if (!(sender instanceof Player player)) return true;
                plugin.getGuiManager().openPersonalInfo(player);
            }
            case "compendium", "guide" -> {
                if (!(sender instanceof Player player)) return true;
                plugin.getGuiManager().openCompendium(player);
            }
            case "storage" -> {
                if (!(sender instanceof Player player)) return true;
                plugin.getGuiManager().openStorageMenu(player);
            }
            case "alchemy" -> {
                if (!(sender instanceof Player player)) return true;
                plugin.getGuiManager().openAlchemyGui(player);
            }
            case "autopickup" -> {
                if (!(sender instanceof Player player)) return true;
                PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
                pd.setAutoPickup(!pd.isAutoPickup());
                sendMsg(player, plugin.getConfigManager().getMessage(
                        pd.isAutoPickup() ? "autopickup-on" : "autopickup-off"));
            }
            case "give" -> {
                if (!sender.hasPermission("spiritcraft.admin")) {
                    sendMsg(sender, "<red>权限不足!</red>");
                    return true;
                }
                if (args.length < 3) {
                    sendMsg(sender, "<yellow>/sc give <玩家> <类型> <ID> [数量]</yellow>");
                    sendMsg(sender, "<gray>类型: soil, crop-seed, fertilizer, tool, furnace, fire</gray>");
                    return true;
                }
                handleGive(sender, args);
            }
            case "reload" -> {
                if (!sender.hasPermission("spiritcraft.admin")) {
                    sendMsg(sender, "<red>权限不足!</red>");
                    return true;
                }
                plugin.getConfigManager().loadAll();
                sendMsg(sender, plugin.getConfigManager().getMessage("reload-success"));
            }
            case "save" -> {
                if (!sender.hasPermission("spiritcraft.admin")) {
                    sendMsg(sender, "<red>权限不足!</red>");
                    return true;
                }
                plugin.getDataManager().saveAll();
                sendMsg(sender, "<green>所有数据已保存!</green>");
            }
            default -> sendMsg(sender, "<red>未知子命令. 使用 /sc 查看帮助.</red>");
        }
        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { sendMsg(sender, "<red>玩家不在线!</red>"); return; }
        String type = args[2].toLowerCase();
        if (args.length < 4) { sendMsg(sender, "<red>请指定物品ID!</red>"); return; }
        String id = args[3];
        int amount = args.length >= 5 ? parseInt(args[4], 1) : 1;

        ItemStack item = null;
        switch (type) {
            case "soil" -> item = plugin.getSoilManager().createSoilItem(id, amount);
            case "crop-seed" -> {
                var crop = plugin.getConfigManager().getCrop(id);
                if (crop != null) {
                    item = plugin.getItemFactory().createItem(id + "_seed", crop.getSeedMaterial(),
                            crop.getSeedCustomModelData(), crop.getSeedItemSource(), crop.getSeedItemId(),
                            crop.getName() + " <gray>种子</gray>", List.of(), amount);
                }
            }
            case "fertilizer" -> {
                var fert = plugin.getConfigManager().getFertilizer(id);
                if (fert != null) {
                    item = plugin.getItemFactory().createItem(id, fert.getMaterial(),
                            fert.getCustomModelData(), fert.getItemSource(), fert.getItemId(),
                            fert.getName(), List.of(), amount);
                }
            }
            case "tool" -> {
                var tool = plugin.getConfigManager().getTool(id);
                if (tool != null) {
                    item = plugin.getItemFactory().createItem(id, tool.getMaterial(),
                            tool.getCustomModelData(), tool.getItemSource(), tool.getItemId(),
                            tool.getName(), List.of(
                                    "<gray>掉落倍率: +" + (int)(tool.getDropMultiplier()*100) + "%</gray>",
                                    "<gray>留种加成: +" + (int)(tool.getSeedRetentionBonus()*100) + "%</gray>"
                            ), amount);
                }
            }
            case "furnace" -> {
                var f = plugin.getConfigManager().getFurnace(id);
                if (f != null) item = plugin.getItemFactory().createItem(id, f.getMaterial(),
                        f.getCustomModelData(), f.getItemSource(), "", f.getName(), List.of(), amount);
            }
            case "fire" -> {
                var f = plugin.getConfigManager().getFire(id);
                if (f != null) item = plugin.getItemFactory().createItem(id, f.getMaterial(),
                        f.getCustomModelData(), f.getItemSource(), "", f.getName(), List.of(), amount);
            }
        }

        if (item == null) {
            sendMsg(sender, "<red>无法创建物品: " + type + "/" + id + "</red>");
            return;
        }
        target.getInventory().addItem(item);
        sendMsg(sender, "<green>已给予 " + target.getName() + " " + amount + "x " + type + "/" + id + "</green>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("menu", "info", "compendium", "storage", "alchemy", "autopickup"));
            if (sender.hasPermission("spiritcraft.admin")) subs.addAll(List.of("give", "reload", "save"));
            return filter(subs, args[0]);
        }
        if (args.length == 2 && "give".equalsIgnoreCase(args[0])) {
            return null; // player names
        }
        if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            return filter(List.of("soil", "crop-seed", "fertilizer", "tool", "furnace", "fire"), args[2]);
        }
        if (args.length == 4 && "give".equalsIgnoreCase(args[0])) {
            return switch (args[2].toLowerCase()) {
                case "soil" -> filter(new ArrayList<>(plugin.getConfigManager().getSoils().keySet()), args[3]);
                case "crop-seed" -> filter(new ArrayList<>(plugin.getConfigManager().getCrops().keySet()), args[3]);
                case "fertilizer" -> filter(new ArrayList<>(plugin.getConfigManager().getFertilizers().keySet()), args[3]);
                case "tool" -> filter(new ArrayList<>(plugin.getConfigManager().getTools().keySet()), args[3]);
                case "furnace" -> filter(new ArrayList<>(plugin.getConfigManager().getFurnaces().keySet()), args[3]);
                case "fire" -> filter(new ArrayList<>(plugin.getConfigManager().getFires().keySet()), args[3]);
                default -> List.of();
            };
        }
        return List.of();
    }

    private List<String> filter(List<String> list, String prefix) {
        return list.stream().filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase())).toList();
    }

    private void sendMsg(CommandSender sender, String msg) {
        String prefix = plugin.getConfigManager().getMessage("prefix");
        sender.sendMessage(mm.deserialize(prefix + msg));
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
