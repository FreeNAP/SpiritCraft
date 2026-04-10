package com.spiritcraft.soil;

public class SoilData {
    private String soilId;
    private boolean moist;
    private String fertilizerId;
    private int fertilizerRemaining; // -1 = permanent
    private String cropId;
    private long cropPlantTime;      // epoch millis
    private double cropProgress;     // 0.0 ~ 1.0

    public SoilData(String soilId) {
        this.soilId = soilId;
        this.moist = false;
        this.fertilizerId = null;
        this.fertilizerRemaining = 0;
        this.cropId = null;
        this.cropPlantTime = 0;
        this.cropProgress = 0.0;
    }

    public String getSoilId() { return soilId; }
    public void setSoilId(String soilId) { this.soilId = soilId; }

    public boolean isMoist() { return moist; }
    public void setMoist(boolean moist) { this.moist = moist; }

    public String getFertilizerId() { return fertilizerId; }
    public void setFertilizerId(String fertilizerId) { this.fertilizerId = fertilizerId; }

    public int getFertilizerRemaining() { return fertilizerRemaining; }
    public void setFertilizerRemaining(int fertilizerRemaining) { this.fertilizerRemaining = fertilizerRemaining; }

    public boolean hasFertilizer() { return fertilizerId != null; }
    public boolean isFertilizerPermanent() { return fertilizerRemaining == -1; }

    public String getCropId() { return cropId; }
    public void setCropId(String cropId) { this.cropId = cropId; }

    public long getCropPlantTime() { return cropPlantTime; }
    public void setCropPlantTime(long cropPlantTime) { this.cropPlantTime = cropPlantTime; }

    public double getCropProgress() { return cropProgress; }
    public void setCropProgress(double cropProgress) { this.cropProgress = Math.min(1.0, Math.max(0.0, cropProgress)); }

    public boolean hasCrop() { return cropId != null; }
    public boolean isCropMature() { return cropProgress >= 1.0; }

    public void clearCrop() {
        this.cropId = null;
        this.cropPlantTime = 0;
        this.cropProgress = 0.0;
    }

    public void consumeFertilizer() {
        if (fertilizerRemaining > 0) {
            fertilizerRemaining--;
            if (fertilizerRemaining <= 0) {
                fertilizerId = null;
                fertilizerRemaining = 0;
            }
        }
    }
}
