package com.spiritcraft.crop;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.fertilizer.FertilizerDefinition;
import com.spiritcraft.soil.SoilData;
import com.spiritcraft.soil.SoilDefinition;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class CropListener implements Listener {

    private final SpiritCraftPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public CropListener(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        Location loc = clicked.getLocation();
        SoilData soilData = plugin.getDataManager().getSoilData(loc);

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            ItemStack hand = player.getInventory().getItemInMainHand();

            // 1. 放置土壤
            if (soilData == null) {
                SoilDefinition soilDef = plugin.getSoilManager().matchSoil(hand);
                if (soilDef != null && event.getBlockFace() == BlockFace.UP) {
                    Location placeLoc = clicked.getRelative(BlockFace.UP).getLocation();
                    placeLoc.getBlock().setType(soilDef.getMaterial(), false);
                    plugin.getDataManager().setSoilData(placeLoc, new SoilData(soilDef.getId()));
                    hand.setAmount(hand.getAmount() - 1);
                    event.setCancelled(true);
                    return;
                }
                return;
            }

            // 2. 施肥
            String fertId = matchFertilizer(hand);
            if (fertId != null) {
                FertilizerDefinition fert = plugin.getConfigManager().getFertilizer(fertId);
                if (fert != null) {
                    soilData.setFertilizerId(fertId);
                    soilData.setFertilizerRemaining(
                            fert.getDurationType() == FertilizerDefinition.DurationType.PERMANENT ? -1 : fert.getDurationCount());
                    hand.setAmount(hand.getAmount() - 1);
                    String msg = soilData.getFertilizerId() != null ?
                            plugin.getConfigManager().getMessage("fertilize-replace") :
                            plugin.getConfigManager().getMessage("fertilize-success");
                    sendMsg(player, msg.replace("{fertilizer}", fert.getName()));
                    event.setCancelled(true);
                    return;
                }
            }

            // 3. 种植
            if (!soilData.hasCrop() && !hand.getType().isAir()) {
                if (plugin.getCropManager().plantCrop(player, loc, hand)) {
                    event.setCancelled(true);
                    return;
                }
            }

            // 4. 右键收获
            if (soilData.hasCrop() && soilData.isCropMature()) {
                plugin.getCropManager().harvestCrop(player, loc, true);
                event.setCancelled(true);
                return;
            }

            // 5. 查看土壤信息
            if (hand.getType().isAir()) {
                showSoilInfo(player, soilData);
                event.setCancelled(true);
            }
        } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            // 左键收获
            if (soilData != null && soilData.hasCrop() && soilData.isCropMature()) {
                plugin.getCropManager().harvestCrop(player, loc, false);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        SoilData soilData = plugin.getDataManager().getSoilData(loc);
        if (soilData != null) {
            // 破坏土壤: 清除所有数据
            plugin.getDataManager().removeSoilData(loc);
            // 也清除上方作物
            Location above = loc.clone().add(0, 1, 0);
            if (!above.getBlock().getType().isAir()) {
                above.getBlock().setType(org.bukkit.Material.AIR, false);
            }
            event.setCancelled(true);
            event.getBlock().setType(org.bukkit.Material.AIR);
        }
    }

    private void showSoilInfo(Player player, SoilData data) {
        SoilDefinition soil = plugin.getConfigManager().getSoil(data.getSoilId());
        if (soil == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append(soil.getName())
                .append(" <gray>|</gray> 类型:").append(soil.getType().getDisplayName())
                .append(" <gray>|</gray> ").append(data.isMoist() ? "<aqua>已湿润</aqua>" : "<red>未湿润</red>");

        if (data.hasFertilizer()) {
            FertilizerDefinition fert = plugin.getConfigManager().getFertilizer(data.getFertilizerId());
            String fertName = fert != null ? fert.getName() : data.getFertilizerId();
            String remaining = data.isFertilizerPermanent() ? "永久" : data.getFertilizerRemaining() + "次";
            sb.append("\n").append(fertName).append(" <gray>|</gray> 剩余次数:").append(remaining);
        }

        if (data.hasCrop()) {
            CropDefinition crop = plugin.getConfigManager().getCrop(data.getCropId());
            String cropName = crop != null ? crop.getName() : data.getCropId();
            int pct = (int) (data.getCropProgress() * 100);
            String status = pct >= 100 ? "<green>可以收获</green>" : "<yellow>不可收获</yellow>";
            sb.append("\n").append(cropName).append(" <gray>|</gray> ").append(pct).append("% (").append(status).append(")");
        }

        player.sendActionBar(mm.deserialize(sb.toString()));
    }

    private String matchFertilizer(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        String spiritId = plugin.getItemFactory().getSpiritId(item);
        if (spiritId != null && plugin.getConfigManager().getFertilizer(spiritId) != null) return spiritId;
        for (var entry : plugin.getConfigManager().getFertilizers().entrySet()) {
            FertilizerDefinition f = entry.getValue();
            if (f.getMaterial() == item.getType()) {
                if (item.hasItemMeta() && item.getItemMeta().hasCustomModelData()
                        && item.getItemMeta().getCustomModelData() == f.getCustomModelData()) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    private void sendMsg(Player player, String msg) {
        String prefix = plugin.getConfigManager().getMessage("prefix");
        player.sendMessage(mm.deserialize(prefix + msg));
    }
}
