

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
            mlMetadata = String.format(java.util.Locale.US, "{\"model\":\"%s\", \"version\":\"%s\", \"arch\":\"%s\", \"score\":%.2f}",
                AIModelManager.MODEL_NAME, AIModelManager.MODEL_VERSION, AIModelManager.ARCHITECTURE, mlScore);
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
            // Metrics validation
            if (m.getTotalRam() <= 0 || m.getTotalStorage() <= 0) return -1;

            // Prepare 7 features for MLP
            // 0: Battery Level (0.0 - 1.0)
            double batLvl = Math.max(0, Math.min(100, m.getBatteryLevel())) / 100.0;

            // 1: Battery Temp (0.0 - 1.0, normalized where 60C is 1.0)
            double batTemp = Math.max(0, Math.min(60, m.getBatteryTemp())) / 60.0;

            // 2: RAM Usage (0.0 - 1.0)
            double ramUsage = 1.0 - (m.getAvailableRam() / (double) m.getTotalRam());

            // 3: Storage Usage (0.0 - 1.0)
            double stoUsage = 1.0 - (m.getAvailableStorage() / (double) m.getTotalStorage());

            // 4: CPU Usage (0.0 - 1.0)
            double cpuUsage = Math.max(0, Math.min(100, m.getCpuUsage())) / 100.0;

            // 5: Thermal Status (0.0 - 1.0, normalized where status 5+ is 1.0)
            double thermal = Math.max(0, Math.min(5, m.getThermalStatus())) / 5.0;

            // 6: Battery Health (0.0 - 1.0, based on Android constants)
            // BatteryManager.BATTERY_HEALTH_GOOD = 2
            double batHealth = (m.getBatteryHealth() == 2) ? 1.0 : 0.5;

            double[] inputs = {batLvl, batTemp, ramUsage, stoUsage, cpuUsage, thermal, batHealth};

            double prediction = AIModelManager.predict(inputs);
            return (float) (prediction * 100.0);

        } catch (Exception e) {
            android.util.Log.e("PhoneDoctorAI", "ML Inference failed", e);
            return -1;
        }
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
                    "Device temperature is critical (" + metrics.getBatteryTemp() + "°C). This can damage hardware and reduce performance.",
                    "CRITICAL", "FIX_THERMAL"));
        } else if (metrics.getBatteryTemp() > 40) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_warm_battery_title),
                    "Battery is warm (" + metrics.getBatteryTemp() + "°C). Consider closing heavy apps.",
                    "WARNING", "FIX_THERMAL"));
        }

        if (metrics.getBatteryHealth() != android.os.BatteryManager.BATTERY_HEALTH_GOOD &&
            metrics.getBatteryHealth() != android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN) {
             advices.add(new Advice(
                    "Battery Health Degraded",
                    "Android system reports non-optimal battery health status. Consider a battery replacement if performance is poor.",
                    "WARNING", "FIX_BATTERY"));
        }

        // 2. RAM Analysis
        if (metrics.getTotalRam() > 0) {
            float ramUsage = (float) (metrics.getTotalRam() - metrics.getAvailableRam()) / metrics.getTotalRam() * 100;
            if (ramUsage > 90) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_high_ram_title),
                        String.format(java.util.Locale.US, "Extremely high memory usage (%.1f%%). Device may lag or crash apps.", ramUsage),
                        "CRITICAL", "FIX_RAM"));
            } else if (ramUsage > 75) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_mod_ram_title),
                        String.format(java.util.Locale.US, "Memory usage is high (%.1f%%). Close background apps to improve responsiveness.", ramUsage),
                        "WARNING", "FIX_RAM"));
            }
        }

        // 3. Storage Analysis
        if (metrics.getTotalStorage() > 0) {
            float storageUsage = (float) (metrics.getTotalStorage() - metrics.getAvailableStorage()) / metrics.getTotalStorage() * 100;
            if (storageUsage > 95) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_storage_full_title),
                        String.format(java.util.Locale.US, "Storage is almost full (%.1f%%). System updates and app performance may be affected.", storageUsage),
                        "CRITICAL", "FIX_STORAGE"));
            } else if (storageUsage > 85) {
                advices.add(new Advice(
                        context.getString(R.string.ai_advice_low_storage_title),
                        String.format(java.util.Locale.US, "Storage is running low (%.1f%%). Consider deleting unused media or apps.", storageUsage),
                        "WARNING", "FIX_STORAGE"));
            }
        }

        // 4. Thermal Analysis (Android Q+)
        if (metrics.getThermalStatus() >= 3) { // THERMAL_STATUS_SEVERE or higher
            advices.add(new Advice(
                    "Severe Thermal Throttling",
                    "System is actively throttling performance to cool down. Stop all heavy activities immediately.",
                    "CRITICAL", "FIX_THERMAL"));
        } else if (metrics.getThermalStatus() >= 1) {
             advices.add(new Advice(
                    "Moderate Thermal Load",
                    "Device is starting to warm up. Performance might be slightly adjusted by the system.",
                    "WARNING", "FIX_THERMAL"));
        }

        // 5. CPU Analysis
        if (metrics.getCpuUsage() > 85) {
            advices.add(new Advice(
                    "High CPU Activity",
                    String.format(java.util.Locale.US, "CPU usage is at %.1f%%. This drains battery and increases heat.", metrics.getCpuUsage()),
                    "WARNING", "FIX_RAM"));
        }

        return advices;
    }
}
