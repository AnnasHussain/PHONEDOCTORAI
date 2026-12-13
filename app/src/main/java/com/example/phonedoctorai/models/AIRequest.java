package com.example.phonedoctorai.models;

public class AIRequest {
    private int battery_level;
    private float battery_temp;
    private long available_storage;
    private long available_ram;
    private int thermal_status;

    public AIRequest(int battery_level, float battery_temp, long available_storage, long available_ram, int thermal_status) {
        this.battery_level = battery_level;
        this.battery_temp = battery_temp;
        this.available_storage = available_storage;
        this.available_ram = available_ram;
        this.thermal_status = thermal_status;
    }
}
