package com.example.phonedoctorai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import android.content.Context;

import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ScoringTest {

    @Mock
    Context mockContext;

    @Before
    public void setUp() {
        // Initialize strings if needed, but calculateHealthScore currently doesn't use context for strings
    }

    @Test
    public void testPerfectScore() {
        DeviceMetrics metrics = new DeviceMetrics();
        metrics.setBatteryLevel(100);
        metrics.setBatteryStatus("Full");
        metrics.setBatteryTemp(30.0f);
        metrics.setTotalRam(8000000000L);
        metrics.setAvailableRam(4000000000L); // 50% free
        metrics.setTotalStorage(128000000000L);
        metrics.setAvailableStorage(64000000000L); // 50% free
        metrics.setThermalStatus(0); // NONE

        int score = DiagnosticUtils.calculateHealthScore(mockContext, metrics);
        assertEquals(100, score);
    }

    @Test
    public void testCriticalScore() {
        DeviceMetrics metrics = new DeviceMetrics();
        metrics.setBatteryLevel(5);
        metrics.setBatteryStatus("Discharging");
        metrics.setBatteryTemp(50.0f);
        metrics.setTotalRam(8000000000L);
        metrics.setAvailableRam(400000000L); // 5% free
        metrics.setTotalStorage(128000000000L);
        metrics.setAvailableStorage(1000000000L); // <1% free
        metrics.setThermalStatus(3); // SEVERE

        int score = DiagnosticUtils.calculateHealthScore(mockContext, metrics);
        // Battery: 2 (level) + 0 (temp) = 2
        // RAM: 3
        // Storage: 2
        // Thermal: 5
        // Expected: 12
        assertTrue(score < 30);
    }

    @Test
    public void testMidScore() {
        DeviceMetrics metrics = new DeviceMetrics();
        metrics.setBatteryLevel(50);
        metrics.setBatteryStatus("Discharging");
        metrics.setBatteryTemp(41.0f); // Warm
        metrics.setTotalRam(8000000000L);
        metrics.setAvailableRam(1200000000L); // 15% free
        metrics.setTotalStorage(128000000000L);
        metrics.setAvailableStorage(15000000000L); // ~11% free
        metrics.setThermalStatus(1); // LIGHT

        int score = DiagnosticUtils.calculateHealthScore(mockContext, metrics);
        // Battery: 15 (level) + 6 (temp) = 21
        // RAM: 10
        // Storage: 15
        // Thermal: 15
        // Expected: 61
        assertEquals(61, score);
    }
}
