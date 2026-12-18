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
        public String component;
        public String observedMetric;
        public String referenceThreshold;
        public String severity;
        public String description;
        public String rootCause;
        public String action;
        public String benefit;
        public boolean isVerified;
        public String actionType;

        public Advice(String title, String component, String observedMetric,
                      String referenceThreshold, String severity, String description,
                      String rootCause, String action, String benefit,
                      boolean isVerified, String actionType) {
            this.title = title;
            this.component = component;
            this.observedMetric = observedMetric;
            this.referenceThreshold = referenceThreshold;
            this.severity = severity;
            this.description = description;
            this.rootCause = rootCause;
            this.action = action;
            this.benefit = benefit;
            this.isVerified = isVerified;
            this.actionType = actionType;
        }

        // Legacy constructor for compatibility during migration if needed
        public Advice(String title, String description, String severity) {
            this(title, "System", "N/A", "N/A", severity, description,
                    "General optimization", "No immediate action required",
                    "Improved stability", false, "NONE");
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

        public AnalysisResult(int healthScore, String grade,
                              List<Advice> advices, String mlMetadata) {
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
            mlMetadata = String.format(
                    java.util.Locale.US,
                    "{\"model\":\"%s\", \"version\":\"%s\", \"arch\":\"%s\", \"score\":%.2f}",
                    AIModelManager.MODEL_NAME,
                    AIModelManager.MODEL_VERSION,
                    AIModelManager.ARCHITECTURE,
                    mlScore
            );
        }

        if (advices.isEmpty()) {
            advices.add(new Advice(
                    context.getString(R.string.ai_advice_optimized_title),
                    context.getString(R.string.ai_advice_optimized_desc),
                    "OPTIMAL"
            ));
        }

        return new AnalysisResult(finalScore, grade, advices, mlMetadata);
    }

    private static float runInference(Context context, DeviceMetrics m) {
        try {
            // Metrics validation
            if (m.getTotalRam() <= 0 || m.getTotalStorage() <= 0) {
                return -1;
            }

            // Prepare 7 features for MLP
            // 0: Battery Level (0.0 - 1.0)
            double batLvl = Math.max(0, Math.min(100, m.getBatteryLevel())) / 100.0;

            // 1: Battery Temp (0.0 - 1.0, normalized where 60C is 1.0)
            double batTemp = Math.max(0, Math.min(60, m.getBatteryTemp())) / 60.0;

            // 2: RAM Usage (0.0 - 1.0)
            double ramUsage = 1.0 -
                    (m.getAvailableRam() / (double) m.getTotalRam());

            // 3: Storage Usage (0.0 - 1.0)
            double stoUsage = 1.0 -
                    (m.getAvailableStorage() / (double) m.getTotalStorage());

            // 4: CPU Usage (0.0 - 1.0)
            double cpuUsage = Math.max(0, Math.min(100, m.getCpuUsage())) / 100.0;

            // 5: Thermal Status (0.0 - 1.0, normalized where status 5+ is 1.0)
            double thermal = Math.max(0, Math.min(5, m.getThermalStatus())) / 5.0;

            // 6: Battery Health (0.0 - 1.0, based on Android constants)
            // BatteryManager.BATTERY_HEALTH_GOOD = 2
            double batHealth = (m.getBatteryHealth() == 2) ? 1.0 : 0.5;

            double[] inputs = {
                    batLvl,
                    batTemp,
                    ramUsage,
                    stoUsage,
                    cpuUsage,
                    thermal,
                    batHealth
            };

            double prediction = AIModelManager.predict(inputs);
            return (float) (prediction * 100.0);

        } catch (Exception e) {
            android.util.Log.e("PhoneDoctorAI", "ML Inference failed", e);
            return -1;
        }
    }

    public static List<Advice> getAdvicesForMetrics(
            Context context, DeviceMetrics metrics) {

        List<Advice> advices = new ArrayList<>();

        // --- 1. BATTERY ANALYSIS ---
        boolean isCharging =
                "Charging".equalsIgnoreCase(metrics.getBatteryStatus())
                        || "Full".equalsIgnoreCase(metrics.getBatteryStatus());

        int batLvl = metrics.getBatteryLevel();
        float batTemp = metrics.getBatteryTemp();

        if (batLvl >= 0 && batLvl < 20 && !isCharging) {
            advices.add(new Advice(
                    "Low Battery Warning",
                    "Battery",
                    batLvl + "%",
                    "> 20%",
                    "CRITICAL",
                    "Battery level is critically low and may lead to unexpected shutdown.",
                    "Active usage without power source.",
                    "Connect your device to a charger immediately.",
                    "Prevents data loss and system interruption.",
                    true,
                    "FIX_BATTERY"
            ));
        }

        if (batTemp > 45) {
            advices.add(new Advice(
                    "Critical Thermal Event",
                    "Battery/Processor",
                    batTemp + "°C",
                    "< 40°C",
                    "CRITICAL",
                    "Battery temperature has exceeded safe operating limits.",
                    "Heavy processing or high ambient temperature.",
                    "Stop all heavy apps, remove protective case, and move to a cooler environment.",
                    "Protects hardware from permanent damage.",
                    true,
                    "FIX_THERMAL"
            ));
        } else if (batTemp > 40) {
            advices.add(new Advice(
                    "Elevated Battery Temperature",
                    "Battery",
                    batTemp + "°C",
                    "< 40°C",
                    "WARNING",
                    "The battery is warmer than optimal operating conditions.",
                    "Background sync or high brightness usage.",
                    "Reduce screen brightness and close background processes.",
                    "Extends battery lifespan and prevents throttling.",
                    true,
                    "FIX_THERMAL"
            ));
        }

        if (metrics.getBatteryHealth()
                != android.os.BatteryManager.BATTERY_HEALTH_GOOD
                && metrics.getBatteryHealth()
                != android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN) {

            advices.add(new Advice(
                    "Hardware Health Alert",
                    "Battery Cell",
                    "Status: " + metrics.getBatteryHealth(),
                    "Status: 2 (GOOD)",
                    "WARNING",
                    "The Android system has reported a non-optimal hardware health status for the battery.",
                    "Chemical aging or internal cell resistance increase.",
                    "Consider professional battery replacement at an authorized service center.",
                    "Restores original device endurance.",
                    true,
                    "FIX_BATTERY"
            ));
        }

        // --- 2. RAM ANALYSIS ---
        if (metrics.getTotalRam() > 0) {
            long usedRam = metrics.getTotalRam() - metrics.getAvailableRam();
            float ramUsagePercent =
                    (float) usedRam / metrics.getTotalRam() * 100;

            if (ramUsagePercent > 90) {
                advices.add(new Advice(
                        "Critical Memory Pressure",
                        "RAM",
                        String.format(java.util.Locale.US, "%.1f%% Used", ramUsagePercent),
                        "< 80%",
                        "CRITICAL",
                        "System memory is almost completely exhausted, causing severe performance degradation.",
                        "Too many active applications or memory-heavy processes.",
                        "Close all unused applications from the recent apps menu.",
                        "Restores system responsiveness and prevents app crashes.",
                        true,
                        "FIX_RAM"
                ));
            } else if (ramUsagePercent > 75) {
                advices.add(new Advice(
                        "High Memory Utilization",
                        "RAM",
                        String.format(java.util.Locale.US, "%.1f%% Used", ramUsagePercent),
                        "< 75%",
                        "WARNING",
                        "Available memory is getting low, which might impact multitasking.",
                        "Multiple background services active.",
                        "Review and close background apps that you are not actively using.",
                        "Smoother multitasking and app switching.",
                        true,
                        "FIX_RAM"
                ));
            }
        }

        // --- 3. STORAGE ANALYSIS ---
        if (metrics.getTotalStorage() > 0) {
            long usedSto = metrics.getTotalStorage() - metrics.getAvailableStorage();
            float stoUsagePercent =
                    (float) usedSto / metrics.getTotalStorage() * 100;

            if (stoUsagePercent > 95) {
                advices.add(new Advice(
                        "Storage Critically Full",
                        "Internal Storage",
                        String.format(java.util.Locale.US, "%.1f%% Full", stoUsagePercent),
                        "< 90%",
                        "CRITICAL",
                        "Storage space is nearly exhausted. System updates and app stability are at risk.",
                        "Accumulation of large media files, downloads, or app cache.",
                        "Delete large files, clear app caches, or move media to cloud storage.",
                        "Ensures system updates can be installed and apps run reliably.",
                        true,
                        "FIX_STORAGE"
                ));
            } else if (stoUsagePercent > 85) {
                advices.add(new Advice(
                        "Low Storage Space",
                        "Internal Storage",
                        String.format(java.util.Locale.US, "%.1f%% Full", stoUsagePercent),
                        "< 85%",
                        "WARNING",
                        "Available storage space is running low.",
                        "Normal usage growth and media accumulation.",
                        "Identify and remove unnecessary files or rarely used applications.",
                        "Prevents 'Storage Full' warnings and keeps system snappy.",
                        true,
                        "FIX_STORAGE"
                ));
            }
        }

        // --- 4. THERMAL ANALYSIS ---
        int thermalStatus = metrics.getThermalStatus();

        if (thermalStatus >= 3) { // SEVERE or higher
            advices.add(new Advice(
                    "System Thermal Throttling",
                    "Processor/SoC",
                    "Status: " + thermalStatus,
                    "Status < 2",
                    "CRITICAL",
                    "The system is actively reducing CPU/GPU clock speeds to lower temperatures.",
                    "Sustained heavy load (gaming, video rendering) or high ambient heat.",
                    "Immediate rest required. Turn off the screen and let the device cool down.",
                    "Prevents hardware damage and restores full performance potential.",
                    true,
                    "FIX_THERMAL"
            ));
        } else if (thermalStatus >= 1) { // LIGHT/MODERATE
            advices.add(new Advice(
                    "Moderate Thermal Load",
                    "System Resources",
                    "Status: " + thermalStatus,
                    "Status: 0 (NONE)",
                    "WARNING",
                    "Device is experiencing increased thermal load. Performance might be adjusted.",
                    "Moderate multitasking or GPS usage.",
                    "Avoid resource-intensive tasks until the device cools down.",
                    "Maintains consistent performance and battery efficiency.",
                    true,
                    "FIX_THERMAL"
            ));
        }

        // --- 5. CPU ANALYSIS ---
        if (metrics.getCpuUsage() > 85) {
            advices.add(new Advice(
                    "Heavy CPU Load",
                    "CPU",
                    String.format(java.util.Locale.US, "%.1f%% Usage", metrics.getCpuUsage()),
                    "< 70%",
                    "WARNING",
                    "Sustained high CPU activity detected.",
                    "Misbehaving background app or complex processing task.",
                    "Identify high-usage apps in system settings and terminate if necessary.",
                    "Reduces heat generation and extends battery life.",
                    false,
                    "FIX_RAM"
            ));
        }

        if (advices.isEmpty()) {
            advices.add(new Advice(
                    "System Optimized",
                    "Overall System",
                    "All metrics within limits",
                    "Baseline",
                    "OPTIMAL",
                    "All monitored hardware components are operating within their optimal parameters.",
                    "Efficient resource management.",
                    "Continue current usage patterns.",
                    "Maximum device longevity and performance.",
                    true,
                    "NONE"
            ));
        }

        return advices;
    }
}
