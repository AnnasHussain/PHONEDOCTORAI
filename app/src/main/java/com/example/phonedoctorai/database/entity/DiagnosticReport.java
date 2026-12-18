package com.example.phonedoctorai.database.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "diagnostic_reports", indices = {@Index("timestamp")})
public class DiagnosticReport {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private long timestamp;
    private int batteryLevel;
    private String batteryStatus;
    private float batteryTemp;
    private long availableStorage;
    private long totalStorage;
    private long availableRam;
    private long totalRam;
    private String networkType;
    private int thermalStatus;
    private String healthStatus; // In Step 6, this stores the grade code (e.g., EXCELLENT)
    private int healthScore;
    private int batteryHealth;
    private int batteryCycleCount;
    private float cpuUsage;
    private String mlMetadata; // JSON string with model versions and confidences
    private String userNotes; // Expert observation notes

    public DiagnosticReport() {
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(int batteryLevel) { this.batteryLevel = batteryLevel; }

    public String getBatteryStatus() { return batteryStatus; }
    public void setBatteryStatus(String batteryStatus) { this.batteryStatus = batteryStatus; }

    public float getBatteryTemp() { return batteryTemp; }
    public void setBatteryTemp(float batteryTemp) { this.batteryTemp = batteryTemp; }

    public long getAvailableStorage() { return availableStorage; }
    public void setAvailableStorage(long availableStorage) { this.availableStorage = availableStorage; }

    public long getTotalStorage() { return totalStorage; }
    public void setTotalStorage(long totalStorage) { this.totalStorage = totalStorage; }

    public long getAvailableRam() { return availableRam; }
    public void setAvailableRam(long availableRam) { this.availableRam = availableRam; }

    public long getTotalRam() { return totalRam; }
    public void setTotalRam(long totalRam) { this.totalRam = totalRam; }

    public String getNetworkType() { return networkType; }
    public void setNetworkType(String networkType) { this.networkType = networkType; }

    public int getThermalStatus() { return thermalStatus; }
    public void setThermalStatus(int thermalStatus) { this.thermalStatus = thermalStatus; }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }

    public int getHealthScore() { return healthScore; }
    public void setHealthScore(int healthScore) { this.healthScore = healthScore; }

    public int getBatteryHealth() { return batteryHealth; }
    public void setBatteryHealth(int batteryHealth) { this.batteryHealth = batteryHealth; }

    public int getBatteryCycleCount() { return batteryCycleCount; }
    public void setBatteryCycleCount(int batteryCycleCount) { this.batteryCycleCount = batteryCycleCount; }

    public float getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(float cpuUsage) { this.cpuUsage = cpuUsage; }

    public String getMlMetadata() { return mlMetadata; }
    public void setMlMetadata(String mlMetadata) { this.mlMetadata = mlMetadata; }

    public String getUserNotes() { return userNotes; }
    public void setUserNotes(String userNotes) { this.userNotes = userNotes; }
}


