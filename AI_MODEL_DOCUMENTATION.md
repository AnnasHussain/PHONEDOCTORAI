# PhoneDoctorAI Neural Engine Documentation

## Model Overview
- **Name**: PhoneHealthMLP
- **Version**: 1.1.0
- **Type**: Multi-Layer Perceptron (MLP) Regressor
- **Architecture**: 7 Inputs -> 12 Hidden (ReLU) -> 8 Hidden (ReLU) -> 1 Output (Sigmoid)
- **Deployment**: Local Java implementation (Frozen weights)

## Feature Schema
1. **Battery Level** (0.0 - 1.0): Percentage of charge.
2. **Battery Temperature** (0.0 - 1.0): Normalized where 60°C is 1.0.
3. **RAM Usage** (0.0 - 1.0): Proportion of total memory occupied.
4. **Storage Usage** (0.0 - 1.0): Proportion of total disk space occupied.
5. **CPU Usage** (0.0 - 1.0): Estimated system load.
6. **Thermal Status** (0.0 - 1.0): Android PowerManager thermal status (0-5 normalized).
7. **Battery Health** (0.0 - 1.0): Binary health flag (Good=1.0, Other=0.5).

## Score Interpretation
The model outputs a continuous value between 0 and 1, which is scaled to a 0–100 **Condition Score**.
- **90–100 (Excellent)**: System operating at optimal performance.
- **75–89 (Good)**: Normal operation, minor resource usage.
- **50–74 (Fair)**: Significant load or moderate heat; optimization recommended.
- **<50 (Critical)**: Severe resource exhaustion or overheating; immediate action required.

## Disclaimer
This score represents an **Estimated Operating Condition** based on software-accessible metrics. It is not a certified measurement of physical hardware degradation or mechanical failure.
