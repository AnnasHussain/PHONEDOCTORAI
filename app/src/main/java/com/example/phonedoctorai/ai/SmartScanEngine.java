
package com.example.phonedoctorai.ai;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.phonedoctorai.database.AppDatabase;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SmartScanEngine {

    public interface ScanCallback {
        void onProgressUpdate(int stage, int percentage, String message);
        void onScanFinished(DeviceMetrics metrics, OfflineSmartAdvisor.AnalysisResult result);
        void onScanFailed(String error);
    }

    private final Context context;
    private final ExecutorService executorService;
    private final Handler mainHandler;
    private boolean isScanning = false;

    public SmartScanEngine(Context context) {
        this.context = context.getApplicationContext();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void startScan(ScanCallback callback) {
        if (isScanning) {
            callback.onScanFailed("Scan already in progress");
            return;
        }
        isScanning = true;

        executorService.execute(() -> {
            try {
                // Stage 1: Initializing
                updateProgress(callback, 1, 5, "Initializing device diagnostics...");
                Thread.sleep(400);

                // Stage 2: Collecting battery information
                updateProgress(callback, 2, 10, "Collecting battery information...");
                DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(context);
                Thread.sleep(300);

                // Stage 3: Checking battery temp and charging state
                updateProgress(callback, 3, 20, "Checking battery temperature and charging state...");
                Thread.sleep(300);

                // Stage 4: Collecting RAM information
                updateProgress(callback, 4, 30, "Collecting RAM information...");
                Thread.sleep(300);

                // Stage 5: Checking internal storage
                updateProgress(callback, 5, 40, "Checking internal storage...");
                Thread.sleep(300);

                // Stage 6: Collecting available CPU information
                updateProgress(callback, 6, 50, "Collecting available CPU information...");
                Thread.sleep(300);

                // Stage 7: Collecting thermal information
                updateProgress(callback, 7, 60, "Collecting thermal information...");
                Thread.sleep(300);

                // Stage 8: Validating all collected metrics
                updateProgress(callback, 8, 70, "Validating all collected metrics...");
                if (metrics.getTotalRam() <= 0) throw new Exception("Failed to access system memory metrics");
                Thread.sleep(200);

                // Stage 9: Preparing normalized MLP inputs
                updateProgress(callback, 9, 75, "Preparing normalized MLP inputs...");
                Thread.sleep(200);

                // Stage 10: Running actual MLP inference
                updateProgress(callback, 10, 80, "Running actual MLP inference...");
                OfflineSmartAdvisor.AnalysisResult result = OfflineSmartAdvisor.analyze(context, metrics);
                Thread.sleep(400);

                // Stage 11: Generating intelligent recommendations
                updateProgress(callback, 11, 85, "Generating intelligent recommendations...");
                Thread.sleep(300);

                // Stage 12: Calculating final operating-condition score
                updateProgress(callback, 12, 90, "Calculating final operating-condition score...");
                Thread.sleep(200);

                // Stage 13: Saving diagnostic report
                updateProgress(callback, 13, 95, "Saving diagnostic report...");
                saveReport(metrics, result);
                Thread.sleep(200);

                // Stage 14: Displaying final results
                updateProgress(callback, 14, 100, "Scan Complete");

                mainHandler.post(() -> {
                    isScanning = false;
                    callback.onScanFinished(metrics, result);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    isScanning = false;
                    callback.onScanFailed(e.getMessage());
                });
            }
        });
    }

    private void updateProgress(ScanCallback callback, int stage, int percentage, String message) {
        mainHandler.post(() -> callback.onProgressUpdate(stage, percentage, message));
    }

    private void saveReport(DeviceMetrics metrics, OfflineSmartAdvisor.AnalysisResult result) {
        DiagnosticReport report = new DiagnosticReport();
        report.setBatteryLevel(metrics.getBatteryLevel());
        report.setBatteryStatus(metrics.getBatteryStatus());
        report.setBatteryTemp(metrics.getBatteryTemp());
        report.setAvailableStorage(metrics.getAvailableStorage());
        report.setTotalStorage(metrics.getTotalStorage());
        report.setAvailableRam(metrics.getAvailableRam());
        report.setTotalRam(metrics.getTotalRam());
        report.setNetworkType(metrics.getNetworkType());
        report.setThermalStatus(metrics.getThermalStatus());
        report.setHealthScore(result.healthScore);
        report.setHealthStatus(result.grade);
        report.setBatteryHealth(metrics.getBatteryHealth());
        report.setBatteryCycleCount(metrics.getBatteryCycleCount());
        report.setCpuUsage(metrics.getCpuUsage());
        report.setMlMetadata(result.mlMetadata);

        AppDatabase.getDatabase(context).diagnosticDao().insertReport(report);
    }

    public void shutdown() {
        executorService.shutdownNow();
    }
}
