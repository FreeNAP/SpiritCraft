package com.spiritcraft.farming;

public class ProgressionProfile {
    private int level;
    private double exp;
    private int realmIndex; // -1 = no realm

    public ProgressionProfile() {
        this.level = 1;
        this.exp = 0;
        this.realmIndex = -1;
    }

    public ProgressionProfile(int level, double exp, int realmIndex) {
        this.level = level;
        this.exp = exp;
        this.realmIndex = realmIndex;
    }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public double getExp() { return exp; }
    public void setExp(double exp) { this.exp = exp; }
    public void addExp(double amount) { this.exp += amount; }

    public int getRealmIndex() { return realmIndex; }
    public void setRealmIndex(int realmIndex) { this.realmIndex = realmIndex; }

    public double getRequiredExp(int expBase, int expPerLevel) {
        return expBase + (double) level * expPerLevel;
    }

    public boolean tryLevelUp(int expBase, int expPerLevel, int maxLevel) {
        double required = getRequiredExp(expBase, expPerLevel);
        if (exp >= required && level < maxLevel) {
            exp -= required;
            level++;
            return true;
        }
        return false;
    }
}
