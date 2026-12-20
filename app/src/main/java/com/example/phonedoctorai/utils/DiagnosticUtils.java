package com.example.phonedoctorai.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;

import android.util.TypedValue;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import com.example.phonedoctorai.R;
import com.example.phonedoctorai.models.DeviceMetrics;

import java.io.File;

public class DiagnosticUtils {

    public static DeviceMetrics getDeviceMetrics(Context context) {
        DeviceMetrics metrics = new DeviceMetrics();

        // 1. Battery Information
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = context.registerReceiver(null, ifilter);
        if (batteryStatus != null) {
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (scale > 0 && level >= 0) {
                metrics.setBatteryLevel((int) ((level / (float) scale) * 100));
            } else {
                metrics.setBatteryLevel(-1);
            }

            int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            String statusString = "Unknown";
            switch (status) {
                case BatteryManager.BATTERY_STATUS_CHARGING: statusString = "Charging"; break;
                case BatteryManager.BATTERY_STATUS_DISCHARGING: statusString = "Discharging"; break;
                case BatteryManager.BATTERY_STATUS_FULL: statusString = "Full"; break;
                case BatteryManager.BATTERY_STATUS_NOT_CHARGING: statusString = "Not Charging"; break;
            }
            metrics.setBatteryStatus(statusString);

            int temp = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            metrics.setBatteryTemp(temp / 10f); // Battery temperature is in 10ths of a degree Celsius

            metrics.setBatteryHealth(batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN));
            metrics.setBatteryVoltage(batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0));
            
            if (Build.VERSION.SDK_INT >= 34) { // Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
                if (bm != null) {
                    try {
                        // BATTERY_PROPERTY_CYCLE_COUNT (value 7) was added in API 34 (Android 14)
                        // Note: On many devices, this requires BATTERY_STATS permission which is not available to 3rd party apps.
                        metrics.setBatteryCycleCount(bm.getIntProperty(7)); // 7 is BATTERY_PROPERTY_CYCLE_COUNT
                    } catch (SecurityException | UnsupportedOperationException e) {
                        metrics.setBatteryCycleCount(-1);
                    }
                }
            } else {
                metrics.setBatteryCycleCount(-1);
            }
        }

        // 1.5 CPU Usage (Simplified Approximation)
        float cpu = getAverageCpuUsage();
        if (cpu == 25.0f) {
            cpu = getCpuUsageFallback(context);
        }
        metrics.setCpuUsage(cpu);

        // 2. Storage Information
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        long availableBlocks = stat.getAvailableBlocksLong();

        metrics.setTotalStorage(totalBlocks * blockSize);
        metrics.setAvailableStorage(availableBlocks * blockSize);

        // 3. RAM Information
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            activityManager.getMemoryInfo(mi);
            metrics.setTotalRam(mi.totalMem);
            metrics.setAvailableRam(mi.availMem);
        }

        // 4. Thermal Information
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (pm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            metrics.setThermalStatus(pm.getCurrentThermalStatus());
        } else {
            metrics.setThermalStatus(-1); // Not supported or older version
        }

        // 5. Network Information
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (capabilities != null) {
                metrics.setNetworkConnected(true);
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    metrics.setNetworkType("Wi-Fi");
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    metrics.setNetworkType("Cellular");
                } else {
                    metrics.setNetworkType("Other");
                }
            } else {
                metrics.setNetworkConnected(false);
                metrics.setNetworkType("None");
            }
        }

        return metrics;
    }

    public static int getSupportedSensorsCount(Context context) {
        android.hardware.SensorManager sm = (android.hardware.SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sm == null) return 0;
        
        int count = 0;
        int[] sensorTypes = {
            android.hardware.Sensor.TYPE_ACCELEROMETER,
            android.hardware.Sensor.TYPE_GYROSCOPE,
            android.hardware.Sensor.TYPE_PROXIMITY,
            android.hardware.Sensor.TYPE_LIGHT,
            android.hardware.Sensor.TYPE_MAGNETIC_FIELD,
            android.hardware.Sensor.TYPE_PRESSURE
        };
        
        for (int type : sensorTypes) {
            if (sm.getDefaultSensor(type) != null) count++;
        }
        return count;
    }

    public static int calculateHealthScore(Context context, DeviceMetrics metrics) {
        int totalScore = 0;

        // 1. Battery (29%)
        // Level (20%) - Don't penalize low battery if charging
        int batteryLevel = metrics.getBatteryLevel();
        boolean isCharging = "Charging".equalsIgnoreCase(metrics.getBatteryStatus()) || "Full".equalsIgnoreCase(metrics.getBatteryStatus());
        
        if (isCharging || batteryLevel >= 80) totalScore += 20;
        else if (batteryLevel >= 50) totalScore += 15;
        else if (batteryLevel >= 20) totalScore += 10;
        else totalScore += 2;

        // Temperature (9%) - Warning at 40C
        float temp = metrics.getBatteryTemp();
        if (temp < 40) totalScore += 9;
        else if (temp < 42) totalScore += 6;
        else if (temp < 45) totalScore += 3;
        
        // 2. RAM (29%)
        if (metrics.getTotalRam() > 0) {
            float ramFreePercent = (float) metrics.getAvailableRam() / metrics.getTotalRam() * 100;
            if (ramFreePercent >= 30) totalScore += 29;
            else if (ramFreePercent >= 20) totalScore += 20;
            else if (ramFreePercent >= 10) totalScore += 10;
            else totalScore += 3;
        }

        // 3. Storage (23%)
        if (metrics.getTotalStorage() > 0) {
            float storageFreePercent = (float) metrics.getAvailableStorage() / metrics.getTotalStorage() * 100;
            if (storageFreePercent >= 20) totalScore += 23;
            else if (storageFreePercent >= 10) totalScore += 15;
            else if (storageFreePercent >= 5) totalScore += 8;
            else totalScore += 2;
        }

        // 4. Thermal (19%)
        int thermalStatus = metrics.getThermalStatus();
        if (thermalStatus <= 0) totalScore += 19; // THERMAL_STATUS_NONE
        else if (thermalStatus == 1) totalScore += 15; // THERMAL_STATUS_LIGHT
        else if (thermalStatus == 2) totalScore += 10; // THERMAL_STATUS_MODERATE
        else if (thermalStatus == 3) totalScore += 5; // THERMAL_STATUS_SEVERE
        
        return Math.max(0, Math.min(100, totalScore));
    }

    public static String getHealthGrade(Context context, int score) {
        if (score >= 90) return context.getString(R.string.ai_grade_excellent);
        if (score >= 75) return context.getString(R.string.ai_grade_good);
        if (score >= 50) return context.getString(R.string.ai_grade_fair);
        return context.getString(R.string.ai_grade_critical);
    }

    @ColorInt
    public static int getHealthColor(Context context, int score) {
        if (score >= 90) return context.getColor(R.color.status_optimal);
        if (score >= 75) return resolveThemeColor(context, com.google.android.material.R.attr.colorPrimary);
        if (score >= 50) return context.getColor(R.color.status_warning);
        return context.getColor(R.color.status_critical);
    }

    @ColorInt
    public static int resolveThemeColor(Context context, @AttrRes int attrRes) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attrRes, typedValue, true);
        return typedValue.data;
    }

    public static String formatSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        if (digitGroups >= units.length) digitGroups = units.length - 1;
        return String.format(java.util.Locale.getDefault(), "%.2f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    private static float getAverageCpuUsage() {
        // Note: Access to /proc/stat is restricted on Android 8.0+ (Oreo) for 3rd party apps.
        // We use a fallback estimation based on available processors and system load if possible.
        try {
            java.io.RandomAccessFile reader = new java.io.RandomAccessFile("/proc/stat", "r");
            String load = reader.readLine();
            if (load == null) return 25.0f; 
            
            String[] toks = load.split(" +");
            if (toks.length < 5) return 25.0f;

            long idle1 = Long.parseLong(toks[4]);
            long cpu1 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) + Long.parseLong(toks[5])
                    + Long.parseLong(toks[6]) + Long.parseLong(toks[7]) + Long.parseLong(toks[8]);
            
            try {
                Thread.sleep(200);
            } catch (Exception e) {}
            
            reader.seek(0);
            load = reader.readLine();
            reader.close();
            
            if (load == null) return 25.0f;
            toks = load.split(" +");
            long idle2 = Long.parseLong(toks[4]);
            long cpu2 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) + Long.parseLong(toks[5])
                    + Long.parseLong(toks[6]) + Long.parseLong(toks[7]) + Long.parseLong(toks[8]);
            
            float usage = (float) (cpu2 - cpu1) / ((cpu2 + idle2) - (cpu1 + idle1)) * 100;
            return Math.max(0, Math.min(100, usage));
        } catch (Exception ex) {
            // Modern Android fallback: use thread count or other available info as proxy for load
            // For now, return a safe neutral value
            return 25.0f;
        }
    }

    public static float getCpuUsageFallback(Context context) {
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            int processCount = am.getRunningAppProcesses().size();
            return Math.min(100, processCount * 2.0f); 
        } catch (Exception e) {
            return 25.0f;
        }
    }
}
