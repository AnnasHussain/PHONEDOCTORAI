package com.example.phonedoctorai.ai;

import android.content.Context;
import com.example.phonedoctorai.R;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

import java.util.ArrayList;
import java.util.List;

public class OfflineSmartAdvisor {

    public static class Advice {
        public String title;
        public String description;
        public String severity; // OPTIMAL, WARNING, CRITICAL
        public String actionType; // FIX_BATTERY, FIX_STORAGE, FIX_RAM, FIX_THERMAL, NONE

        public Advice(String title, String description, String severity) {
            this(title, description, severity, "NONE");
        }

        public Advice(String title, String description, String severity, String actionType) {
            this.title = title;
            this.description = description;
            this.severity = severity;
            this.actionType = actionType;
        }
    }

    public static class AnalysisResult {
        public int healthScore;
        public String grade;
        public List<Advice> advices;
        public String mlMetadata;

        public AnalysisResult(int healthScore, String grade, List<Advice> advices) {
            this(healthScore, grade, advices, null);
        }

        public AnalysisResult(int healthScore, String grade, List<Advice> advices, String mlMetadata) {
            this.healthScore = healthScore;
            this.grade = grade;
            this.advices = advices;
            this.mlMetadata = mlMetadata;
        }
    }



    /**
     * Performs a full device health analysis using both ML and heuristic rules.
     */
    public static AnalysisResult analyze(Context context, DeviceMetrics metrics) {


        List<Advice> advices = getAdvicesForMetrics(context, metrics);
        
        // 1. ML Inference Score (if model available)
        float mlScore = runInference(context, metrics);
        
        // 2. Heuristic Engine Score
        int heuristicScore = DiagnosticUtils.calculateHealthScore(context, metrics);
        
        // 3. Primary ML score, rules fallback
        int finalScore;
        if (mlScore >= 0) {
            finalScore = Math.round(mlScore);
        } else {
            finalScore = heuristicScore;
        }
        
        
        finalScore = Math.max(0, Math.min(100, finalScore));
        String grade = DiagnosticUtils.getHealthGrade(context, finalScore);

        String mlMetadata = null;
        if (mlScore >= 0) {
            mlMetadata = String.format(java.util.Locale.US, "{\"model\":\"%s\", \"score\":%.2f}", "frozen_mlp_health_v1", mlScore);
        }

        if (advices.isEmpty()) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_optimized_title),
                    context.getString(R.string.ai_advice_optimized_desc),
                    "OPTIMAL"));
        }

        return new AnalysisResult(finalScore, grade, advices, mlMetadata);
    }

    private static float runInference(Context context, DeviceMetrics m) {
        try {
            if (m.getTotalRam() <= 0 || m.getTotalStorage() <= 0 || m.getBatteryLevel() < 0 || m.getThermalStatus() < 0 || !Float.isFinite(m.getBatteryTemp())) return -1;
            boolean charging = "Charging".equalsIgnoreCase(m.getBatteryStatus()) || "Full".equalsIgnoreCase(m.getBatteryStatus());
            return (float)(100 * AIModelManager.predict(new double[]{m.getBatteryLevel()/100.0, m.getBatteryTemp()/60.0, 1-m.getAvailableRam()/(double)m.getTotalRam(), 1-m.getAvailableStorage()/(double)m.getTotalStorage(), Math.max(0,m.getThermalStatus())/6.0}));
        } catch (RuntimeException | LinkageError e) { android.util.Log.w("PhoneDoctorAI", "ML unavailable", e); return -1; }
    }

    public static List<Advice> getAdvicesForMetrics(Context context, DeviceMetrics metrics) {
        List<Advice> advices = new ArrayList<>();
        
        // 1. Battery Analysis
        boolean isCharging = "Charging".equalsIgnoreCase(metrics.getBatteryStatus()) || "Full".equalsIgnoreCase(metrics.getBatteryStatus());
        if (metrics.getBatteryLevel() >= 0 && metrics.getBatteryLevel() < 20 && !isCharging) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_low_battery_title),
                    context.getString(R.string.ai_advice_low_battery_desc),
                    "CRITICAL", "FIX_BATTERY"));
        }
        if (metrics.getBatteryTemp() > 45) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_overheat_title),
                    context.getString(R.string.ai_advice_overheat_desc),
                    "CRITICAL", "FIX_THERMAL"));
        } else if (metrics.getBatteryTemp() > 40) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_warm_battery_title),
                    context.getString(R.string.ai_advice_warm_battery_desc),
                    "WARNING", "FIX_THERMAL"));
        }

        // 2. RAM Analysis
        if (metrics.getTotalRam() > 0) {
            float ramUsage = (float) (metrics.getTotalRam() - metrics.getAvailableRam()) / metrics.getTotalRam() * 100;
            if (ramUsage > 90) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_high_ram_title),
                        context.getString(R.string.ai_advice_high_ram_desc),
                        "CRITICAL", "FIX_RAM"));
            } else if (ramUsage > 75) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_mod_ram_title),
                        context.getString(R.string.ai_advice_mod_ram_desc),
                        "WARNING", "FIX_RAM"));
            }
        }

        // 3. Storage Analysis
        if (metrics.getTotalStorage() > 0) {
            float storageUsage = (float) (metrics.getTotalStorage() - metrics.getAvailableStorage()) / metrics.getTotalStorage() * 100;
            if (storageUsage > 95) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_storage_full_title),
                        context.getString(R.string.ai_advice_storage_full_desc),
                        "CRITICAL", "FIX_STORAGE"));
            } else if (storageUsage > 85) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_low_storage_title),
                        context.getString(R.string.ai_advice_low_storage_desc),
                        "WARNING", "FIX_STORAGE"));
            }
        }

        // 4. Thermal Analysis (Android Q+)
        if (metrics.getThermalStatus() >= 3) { // THERMAL_STATUS_SEVERE or higher
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_thermal_title),
                    context.getString(R.string.ai_advice_thermal_desc),
                    "CRITICAL", "FIX_THERMAL"));
        }
        
        return advices;
    }
}
