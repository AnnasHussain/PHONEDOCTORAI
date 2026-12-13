package com.example.phonedoctorai.models;

public class DeviceMetrics {
    private int batteryLevel;
    private String batteryStatus;
    private float batteryTemp;
    private int batteryHealth;
    private int batteryCycleCount;
    private int batteryVoltage;
    private long totalStorage;
    private long availableStorage;
    private long totalRam;
    private long availableRam;
    private int thermalStatus;
    private String networkType;
    private boolean isNetworkConnected;
    private float cpuUsage;

    // Getters and Setters
    public int getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(int batteryLevel) { this.batteryLevel = batteryLevel; }

    public String getBatteryStatus() { return batteryStatus; }
    public void setBatteryStatus(String batteryStatus) { this.batteryStatus = batteryStatus; }

    public float getBatteryTemp() { return batteryTemp; }
    public void setBatteryTemp(float batteryTemp) { this.batteryTemp = batteryTemp; }

    public int getBatteryHealth() { return batteryHealth; }
    public void setBatteryHealth(int batteryHealth) { this.batteryHealth = batteryHealth; }

    public int getBatteryCycleCount() { return batteryCycleCount; }
    public void setBatteryCycleCount(int batteryCycleCount) { this.batteryCycleCount = batteryCycleCount; }

    public int getBatteryVoltage() { return batteryVoltage; }
    public void setBatteryVoltage(int batteryVoltage) { this.batteryVoltage = batteryVoltage; }

    public long getTotalStorage() { return totalStorage; }
    public void setTotalStorage(long totalStorage) { this.totalStorage = totalStorage; }

    public long getAvailableStorage() { return availableStorage; }
    public void setAvailableStorage(long availableStorage) { this.availableStorage = availableStorage; }

    public long getTotalRam() { return totalRam; }
    public void setTotalRam(long totalRam) { this.totalRam = totalRam; }

    public long getAvailableRam() { return availableRam; }
    public void setAvailableRam(long availableRam) { this.availableRam = availableRam; }

    public int getThermalStatus() { return thermalStatus; }
    public void setThermalStatus(int thermalStatus) { this.thermalStatus = thermalStatus; }

    public String getNetworkType() { return networkType; }
    public void setNetworkType(String networkType) { this.networkType = networkType; }

    public boolean isNetworkConnected() { return isNetworkConnected; }
    public void setNetworkConnected(boolean networkConnected) { isNetworkConnected = networkConnected; }

    public float getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(float cpuUsage) { this.cpuUsage = cpuUsage; }
}
