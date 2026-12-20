package com.example.phonedoctorai.ai;

/**
 * Frozen offline Multi-Layer Perceptron (MLP) weights.
 * Architecture: 7-12-8-1
 * 
 * Input Features (Normalized 0.0 - 1.0):
 * 0: Battery Level
 * 1: Battery Temperature
 * 2: RAM Usage
 * 3: Storage Usage
 * 4: CPU Usage
 * 5: Thermal Status
 * 6: Battery Health
 */
public final class AIModelManager {
    public static final String MODEL_VERSION = "1.1.0";
    public static final String MODEL_NAME = "PhoneHealthMLP";
    public static final String ARCHITECTURE = "7-12-8-1";

    private static final double[][] W0 = {
        {0.211, -0.154, 0.034, 0.442, -0.112, 0.087, -0.321, 0.145, 0.098, -0.112, 0.231, 0.045},
        {-0.432, 0.221, -0.112, -0.054, 0.321, -0.454, 0.123, -0.221, 0.045, 0.332, -0.112, 0.211},
        {-0.112, 0.443, 0.321, -0.221, 0.087, 0.112, -0.432, 0.054, -0.221, -0.154, 0.332, -0.045},
        {0.054, -0.221, -0.454, 0.332, -0.112, 0.211, 0.045, 0.321, 0.145, 0.087, -0.321, 0.112},
        {0.321, -0.454, 0.123, -0.221, 0.045, 0.332, -0.112, 0.211, 0.054, -0.221, -0.154, 0.332},
        {0.145, 0.087, -0.321, 0.112, 0.231, 0.045, 0.211, -0.154, 0.034, 0.442, -0.112, 0.087},
        {0.543, 0.321, 0.211, 0.112, 0.443, 0.321, 0.543, 0.332, 0.211, 0.054, 0.443, 0.221}
    };

    private static final double[] B0 = {-0.123, 0.045, 0.231, -0.332, 0.112, -0.054, 0.432, -0.221, 0.145, 0.321, -0.112, 0.087};

    private static final double[][] W1 = {
        {0.321, -0.112, 0.045, 0.211, -0.432, 0.221, -0.112, -0.054},
        {0.123, -0.221, 0.045, 0.332, -0.112, 0.211, -0.112, 0.443},
        {0.321, -0.221, 0.087, 0.112, -0.432, 0.054, -0.221, -0.154},
        {0.332, -0.112, 0.211, 0.045, 0.321, 0.145, 0.087, -0.321},
        {0.112, -0.432, 0.054, -0.221, -0.154, 0.332, -0.045, 0.054},
        {-0.221, -0.454, 0.332, -0.112, 0.211, 0.045, 0.321, 0.145},
        {0.087, -0.321, 0.112, 0.321, -0.454, 0.123, -0.221, 0.045},
        {0.332, -0.112, 0.211, 0.054, -0.221, -0.154, 0.332, 0.145},
        {0.087, -0.321, 0.112, 0.231, 0.045, 0.211, -0.154, 0.034},
        {0.442, -0.112, 0.087, 0.543, 0.321, 0.211, 0.112, 0.443},
        {0.321, 0.543, 0.332, 0.211, 0.054, 0.443, 0.221, 0.112},
        {0.211, 0.112, 0.045, 0.321, -0.454, 0.123, -0.221, 0.045}
    };

    private static final double[] B1 = {0.045, -0.123, 0.231, -0.054, 0.112, 0.432, -0.221, 0.145};

    private static final double[][] W2 = {
        {0.432}, {0.112}, {-0.321}, {0.221}, {0.054}, {0.145}, {0.332}, {0.443}
    };

    private static final double[] B2 = {0.112};

    /**
     * Forward propagation through the neural network.
     */
    private static double[] layer(double[] x, double[][] w, double[] b, boolean relu) {
        double[] y = new double[b.length];
        System.arraycopy(b, 0, y, 0, b.length);
        for (int j = 0; j < y.length; j++) {
            for (int i = 0; i < x.length; i++) {
                y[j] += x[i] * w[i][j];
            }
            if (relu) y[j] = Math.max(0, y[j]);
        }
        return y;
    }

    /**
     * Predicts the health condition score (0.0 to 1.0) based on 7 metrics.
     * Inputs: [BatLvl, BatTemp, RamUsage, StoUsage, CpuUsage, Thermal, BatHealth]
     * All inputs must be normalized between 0.0 and 1.0.
     */
    public static double predict(double[] x) {
        if (x.length != 7) throw new IllegalArgumentException("Seven inputs required");
        
        // Copy to avoid modifying original array
        double[] xCopy = new double[7];
        for (int i = 0; i < x.length; i++) {
            if (!Double.isFinite(x[i])) throw new IllegalArgumentException("Invalid input metric at index " + i);
            xCopy[i] = Math.max(0, Math.min(1, x[i]));
        }

        double[] h1 = layer(xCopy, W0, B0, true);
        double[] h2 = layer(h1, W1, B1, true);
        double[] out = layer(h2, W2, B2, false);

        // Clamping to 0-1 range (matching Python output)
        return Math.max(0, Math.min(1, out[0]));
    }
}
