package com.spiritcraft.data;

import com.spiritcraft.farming.ProgressionProfile;

import java.util.*;

public class PlayerData {
    private final UUID uuid;
    private final ProgressionProfile farming;
    private final ProgressionProfile alchemy;
    private boolean autoPickup;

    // 仓库: category -> list of StorageEntry(itemId, amount)
    private final Map<String, List<StorageEntry>> storage;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.farming = new ProgressionProfile();
        this.alchemy = new ProgressionProfile();
        this.autoPickup = true;
        this.storage = new LinkedHashMap<>();
    }

    public UUID getUuid() { return uuid; }
    public ProgressionProfile getFarming() { return farming; }
    public ProgressionProfile getAlchemy() { return alchemy; }

    public boolean isAutoPickup() { return autoPickup; }
    public void setAutoPickup(boolean autoPickup) { this.autoPickup = autoPickup; }

    public Map<String, List<StorageEntry>> getStorage() { return storage; }

    public List<StorageEntry> getStorageCategory(String category) {
        return storage.computeIfAbsent(category, k -> new ArrayList<>());
    }

    public void addToStorage(String category, String itemId, int amount) {
        List<StorageEntry> entries = getStorageCategory(category);
        for (StorageEntry e : entries) {
            if (e.getItemId().equals(itemId) && e.getAmount() < 64) {
                int canAdd = Math.min(amount, 64 - e.getAmount());
                e.setAmount(e.getAmount() + canAdd);
                amount -= canAdd;
                if (amount <= 0) return;
            }
        }
        while (amount > 0) {
            int add = Math.min(amount, 64);
            entries.add(new StorageEntry(itemId, add));
            amount -= add;
        }
    }

    public int removeFromStorage(String category, String itemId, int amount) {
        List<StorageEntry> entries = getStorageCategory(category);
        int removed = 0;
        Iterator<StorageEntry> it = entries.iterator();
        while (it.hasNext() && removed < amount) {
            StorageEntry e = it.next();
            if (e.getItemId().equals(itemId)) {
                int take = Math.min(amount - removed, e.getAmount());
                e.setAmount(e.getAmount() - take);
                removed += take;
                if (e.getAmount() <= 0) it.remove();
            }
        }
        return removed;
    }

    public static class StorageEntry {
        private final String itemId;
        private int amount;

        public StorageEntry(String itemId, int amount) {
            this.itemId = itemId; this.amount = amount;
        }

        public String getItemId() { return itemId; }
        public int getAmount() { return amount; }
        public void setAmount(int amount) { this.amount = amount; }
    }
}
