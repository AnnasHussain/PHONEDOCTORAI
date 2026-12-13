package com.example.phonedoctorai.models;

public class AIResponse {
    private String status;
    private String message;
    private double anomaly_score;
    private boolean is_anomaly;

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public double getAnomalyScore() { return anomaly_score; }
    public boolean isAnomaly() { return is_anomaly; }
}
