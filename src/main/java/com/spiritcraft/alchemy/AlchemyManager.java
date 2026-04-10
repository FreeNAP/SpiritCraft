package com.spiritcraft.alchemy;

import com.spiritcraft.SpiritCraftPlugin;
import com.spiritcraft.data.PlayerData;
import com.spiritcraft.farming.ProgressionProfile;
import com.spiritcraft.farming.RealmDefinition;
import com.spiritcraft.item.Quality;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class AlchemyManager {

    private final SpiritCraftPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public AlchemyManager(SpiritCraftPlugin plugin) {
        this.plugin = plugin;
    }

    public static class AlchemyResult {
        public final boolean success;
        public final Quality quality;
        public final int amount;
        public final int expGained;

        public AlchemyResult(boolean success, Quality quality, int amount, int expGained) {
            this.success = success; this.quality = quality; this.amount = amount; this.expGained = expGained;
        }
    }

    public AlchemyResult performAlchemy(Player player, String recipeId, String furnaceId, String fireId) {
        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        RecipeDefinition recipe = plugin.getConfigManager().getRecipe(recipeId);
        FurnaceDefinition furnace = furnaceId != null ? plugin.getConfigManager().getFurnace(furnaceId) : null;
        FireDefinition fire = fireId != null ? plugin.getConfigManager().getFire(fireId) : null;

        if (recipe == null) return null;

        // 检查炼丹境界
        int realmIdx = pd.getAlchemy().getRealmIndex();
        if (recipe.getRequiredAlchemyRealm() > 0 && realmIdx + 1 < recipe.getRequiredAlchemyRealm()) {
            sendMsg(player, "<red>炼丹境界不足!</red>");
            return null;
        }

        // 计算成丹率
        double successRate = recipe.getBaseSuccessRate();
        if (furnace != null) successRate += furnace.getSuccessRateBonus();
        if (fire != null) successRate += fire.getSuccessRateBonus();
        successRate += pd.getAlchemy().getLevel() * plugin.getConfigManager().getAlchSuccessPerLevel();
        if (realmIdx >= 0 && realmIdx < plugin.getConfigManager().getAlchemyRealms().size()) {
            successRate += plugin.getConfigManager().getAlchemyRealms().get(realmIdx).getSuccessRateBonus();
        }
        successRate = Math.min(successRate, plugin.getConfigManager().getMaxAlchemySuccessRate());

        boolean success = ThreadLocalRandom.current().nextDouble() < successRate;

        if (success) {
            // 品质
            Quality quality = rollPillQuality(fire, pd);
            int amount = ThreadLocalRandom.current().nextInt(recipe.getOutputMinAmount(), recipe.getOutputMaxAmount() + 1);
            int exp = recipe.getSuccessExp() + quality.getTier() * recipe.getPerQualityTierExp();

            // 创建丹药
            String pillName = recipe.getName() + " " + quality.getColor() + quality.getDisplayName();
            ItemStack pill = plugin.getItemFactory().createItem(
                    recipeId + "_pill", recipe.getOutputMaterial(), recipe.getOutputCustomModelData(),
                    recipe.getOutputItemSource(), "", pillName,
                    List.of("<gray>品质: " + quality.getColor() + quality.getDisplayName() + "</gray>"),
                    amount);

            // 自动拾取/背包
            if (pd.isAutoPickup() && player.hasPermission("spiritcraft.autopickup")) {
                String id = plugin.getItemFactory().getSpiritId(pill);
                if (id != null) pd.addToStorage("pills", id, amount);
                else giveItem(player, pill);
            } else {
                giveItem(player, pill);
            }

            addAlchemyExp(player, pd, exp);
            sendMsg(player, plugin.getConfigManager().getMessage("alchemy-success")
                    .replace("{amount}", String.valueOf(amount))
                    .replace("{pill}", recipe.getName())
                    .replace("{quality}", quality.getColor() + quality.getDisplayName()));
            return new AlchemyResult(true, quality, amount, exp);
        } else {
            int exp = recipe.getFailExp();
            // 给药渣
            ItemStack slag = plugin.getItemFactory().createItem("alchemy_slag",
                    org.bukkit.Material.GUNPOWDER, 0, "VANILLA", "",
                    "<gray>药渣</gray>", List.of("<gray>炼丹失败的产物</gray>"), 1);
            giveItem(player, slag);

            addAlchemyExp(player, pd, exp);
            sendMsg(player, plugin.getConfigManager().getMessage("alchemy-fail"));
            return new AlchemyResult(false, Quality.COMMON, 0, exp);
        }
    }

    private Quality rollPillQuality(FireDefinition fire, PlayerData pd) {
        double qualityBonus = (fire != null ? fire.getQualityBonus() : 0);
        int realmIdx = pd.getAlchemy().getRealmIndex();
        if (realmIdx >= 0 && realmIdx < plugin.getConfigManager().getAlchemyRealms().size()) {
            qualityBonus += plugin.getConfigManager().getAlchemyRealms().get(realmIdx).getQualityBonus();
        }

        double roll = ThreadLocalRandom.current().nextDouble();
        // 简化品质计算
        if (roll < 0.01 + qualityBonus * 0.5) return Quality.LEGENDARY;
        if (roll < 0.05 + qualityBonus * 1.0) return Quality.SUPREME;
        if (roll < 0.15 + qualityBonus * 1.5) return Quality.EXCELLENT;
        if (roll < 0.40 + qualityBonus * 2.0) return Quality.GOOD;
        return Quality.COMMON;
    }

    public void addAlchemyExp(Player player, PlayerData pd, double amount) {
        ProgressionProfile alchemy = pd.getAlchemy();
        double mult = 1.0 + alchemy.getLevel() * plugin.getConfigManager().getAlchExpGainPerLevel();
        int realmIdx = alchemy.getRealmIndex();
        if (realmIdx >= 0 && realmIdx < plugin.getConfigManager().getAlchemyRealms().size()) {
            mult += plugin.getConfigManager().getAlchemyRealms().get(realmIdx).getExpBonus();
        }
        amount *= mult;
        alchemy.addExp(amount);

        sendMsg(player, plugin.getConfigManager().getMessage("alchemy-exp-gain")
                .replace("{amount}", String.valueOf((int) amount)));

        while (alchemy.tryLevelUp(plugin.getConfigManager().getAlchExpBase(),
                plugin.getConfigManager().getAlchExpPerLevel(),
                plugin.getConfigManager().getAlchMaxLevel())) {
            sendMsg(player, plugin.getConfigManager().getMessage("alchemy-level-up")
                    .replace("{level}", String.valueOf(alchemy.getLevel())));
        }
    }

    public boolean attemptBreakthrough(Player player, boolean isFarming) {
        PlayerData pd = plugin.getDataManager().getPlayerData(player.getUniqueId());
        ProgressionProfile profile = isFarming ? pd.getFarming() : pd.getAlchemy();
        List<RealmDefinition> realms = isFarming ?
                plugin.getConfigManager().getFarmingRealms() : plugin.getConfigManager().getAlchemyRealms();

        int nextRealm = profile.getRealmIndex() + 1;
        if (nextRealm >= realms.size()) {
            sendMsg(player, "<red>已达到最高境界!</red>");
            return false;
        }

        RealmDefinition realm = realms.get(nextRealm);
        if (profile.getLevel() < realm.getRequiredLevel()) {
            sendMsg(player, "<red>等级不足! 需要 Lv." + realm.getRequiredLevel() + "</red>");
            return false;
        }

        // TODO: 消耗金币和物品 (需要 Vault 等经济接口)

        boolean success = ThreadLocalRandom.current().nextDouble() < realm.getBreakthroughChance();
        if (success) {
            profile.setRealmIndex(nextRealm);
            sendMsg(player, plugin.getConfigManager().getMessage("breakthrough-success")
                    .replace("{realm}", realm.getName()));
        } else {
            sendMsg(player, plugin.getConfigManager().getMessage("breakthrough-fail"));
        }
        return success;
    }

    private void giveItem(Player player, ItemStack item) {
        player.getInventory().addItem(item).values().forEach(
                leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    private void sendMsg(Player player, String msg) {
        String prefix = plugin.getConfigManager().getMessage("prefix");
        player.sendMessage(mm.deserialize(prefix + msg));
    }
}
