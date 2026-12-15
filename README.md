# Phone Doctor AI
### Intelligent Android Device Diagnostics & Offline Machine Learning

<p align="center">
  <strong>Inspect. Analyze. Understand. Maintain.</strong>
</p>

<p align="center">
  An offline-first Android application that combines device diagnostics, hardware monitoring, and on-device Machine Learning to help users understand their smartphone's operating condition.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Language-Java-orange?style=flat-square&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/AI-Offline%20MLP-8250DF?style=flat-square" alt="Offline MLP">
  <img src="https://img.shields.io/badge/Minimum%20SDK-24-blue?style=flat-square" alt="Minimum SDK">
  <img src="https://img.shields.io/badge/Compile%20SDK-35-informational?style=flat-square" alt="Compile SDK">
</p>

---

## Table of Contents

1. [Overview](#1-overview)
2. [Key Features](#2-key-features)
3. [Application Modules](#3-application-modules)
4. [AI and Machine Learning](#4-ai-and-machine-learning)
5. [Diagnostic Engine](#5-diagnostic-engine)
6. [System Architecture](#6-system-architecture)
7. [Technology Stack](#7-technology-stack)
8. [Project Structure](#8-project-structure)
9. [Installation and Setup](#9-installation-and-setup)
10. [Build APK](#10-build-apk)
11. [AI Model Training](#11-ai-model-training)
12. [Privacy and Permissions](#12-privacy-and-permissions)
13. [Testing and Verification](#13-testing-and-verification)
14. [Known Limitations](#14-known-limitations)
15. [Future Improvements](#15-future-improvements)
16. [Contributing](#16-contributing)
17. [License](#17-license)

---

## 1. Overview

**Phone Doctor AI** is an Android-based device diagnostics and monitoring application developed to provide users with an accessible overview of their smartphone's operating conditions.

The application integrates native Android system APIs, an offline Machine Learning model, a rule-based diagnostic engine, and local database storage.

Unlike cloud-dependent AI solutions, Phone Doctor AI performs its neural-network inference directly on the Android device using Java.

### Project Objectives

- Monitor important smartphone operating metrics.
- Provide diagnostic interfaces for supported device features.
- Integrate an offline Machine Learning model.
- Generate operating-condition scores and recommendations.
- Store diagnostic reports locally.
- Demonstrate practical integration of Android development and Machine Learning.

> **Important:** The AI score is an experimental operating-condition estimate. It is not a certified battery-health percentage, confirmed hardware diagnosis, or prediction of component failure.

---

## 2. Key Features

| Feature | Description |
|---|---|
| Device Dashboard | Battery, RAM, storage, and thermal information |
| Smart Diagnostics | Device-condition evaluation |
| Offline AI Analysis | Locally executed MLP neural network |
| Sensor Testing | Sensor testing interface and hardware availability |
| Touch Testing | Touch-screen testing interface |
| Full Diagnostics | Combined diagnostic workflow |
| Recommendation Engine | Optimal, warning, and critical conditions |
| Diagnostic History | Previous diagnostic reports |
| Local Database | Room Database persistence |

---

## 3. Application Modules

### 3.1 Device Dashboard

Provides an overview of supported smartphone information.

- Battery percentage and temperature.
- RAM consumption.
- Internal storage utilization.
- Thermal information where supported.

### 3.2 Smart Diagnostics

Provides interfaces for evaluating device conditions.

- Diagnostic checks.
- Sensor testing interface.
- Touch-screen testing.
- Full diagnostic workflow.
- Device-specific hardware availability handling.

### 3.3 AI Analysis

Uses an offline neural network to estimate the device's operating condition.

- MLP-based inference.
- Operating-condition score.
- Diagnostic grade.
- Rule-based fallback.
- Recommendations and warning conditions.

### 3.4 Full Diagnostic

Combines supported device metrics, AI inference, and diagnostic rules through the shared offline advisor.

### 3.5 Diagnostic History

Uses Room Database to maintain diagnostic report history locally.

- Report persistence.
- Report listing.
- Previous diagnostic records.

---

## 4. AI and Machine Learning

Phone Doctor AI incorporates a **Multilayer Perceptron (MLP) Regressor** trained using Python and scikit-learn.

The trained model weights are exported into Java source code and executed locally inside the Android application.

### 4.1 Model Architecture

```text
             INPUT LAYER
              5 FEATURES
                  |
                  v
          HIDDEN LAYER 1
             12 Neurons
                ReLU
                  |
                  v
          HIDDEN LAYER 2
              8 Neurons
                ReLU
                  |
                  v
             OUTPUT LAYER
               1 Neuron
                  |
                  v
       Operating-Condition Score
                0-100
```

### 4.2 Model Specifications

| Parameter | Implementation |
|---|---|
| Algorithm | MLP Regressor |
| Training Framework | scikit-learn |
| Architecture | 5 → 12 → 8 → 1 |
| Hidden Activation | ReLU |
| Training Samples | 10,000 |
| Testing Samples | 2,000 |
| Random Seed | 42 |
| Output | Score between 0 and 100 |
| Execution Environment | Android / Java |
| Cloud Inference | Not required |
| Runtime Training | Not included |

### 4.3 Model Input Features

The model receives five normalized operating-condition parameters.

| Input | Description |
|---|---|
| Battery Level | Current battery percentage |
| Battery Temperature | Reported battery temperature |
| RAM Usage | Estimated used RAM fraction |
| Storage Usage | Estimated used storage fraction |
| Thermal Status | Android thermal status |

### 4.4 AI Processing Pipeline

```text
       Android System APIs
                |
                v
         DeviceMetrics
                |
                v
       Input Normalization
                |
                v
       OfflineSmartAdvisor
                |
          +-----+-----+
          |           |
          v           v
     AIModelManager  Diagnostic Rules
          |           |
          v           v
      MLP Inference  Rule Evaluation
          |           |
          +-----+-----+
                |
                v
        Diagnostic Result
                |
                v
         Score and Advice
                |
                v
          Room Database
```

### 4.5 Why Offline AI?

- Model weights are bundled within the application.
- Neural-network calculations execute locally.
- No remote AI inference endpoint is required.
- No runtime model download is necessary.
- Rule-based fallback is available.

### 4.6 Training Data Transparency

The training script generates synthetic data using NumPy. Target values are generated through a mathematical formula based on the five input signals.

Therefore, the model learns to approximate that synthetic target formula.

Its evaluation on held-out synthetic samples does not establish real-world hardware diagnostic accuracy. The model has not been validated against laboratory battery measurements or confirmed hardware failures.

**Implementation note:** The current model is a scikit-learn-trained MLP exported to Java. TensorFlow Lite and generative AI chatbot functionality are not included in the current implementation.

---

## 5. Diagnostic Engine

The `OfflineSmartAdvisor` combines neural-network inference with predefined diagnostic rules.

### Diagnostic Severity Levels

| Level | Meaning |
|---|---|
| OPTIMAL | No configured warning condition detected |
| WARNING | A condition requires attention |
| CRITICAL | A configured critical condition is detected |

### Example Diagnostic Thresholds

| Parameter | Warning | Critical |
|---|---|---|
| Battery | Below 20% while not charging | — |
| Battery Temperature | Above 40°C | Above 45°C |
| RAM Usage | Above 75% | Above 90% |
| Storage Usage | Above 85% | Above 95% |
| Thermal Status | — | Android status 3 or higher |

These are application-defined diagnostic thresholds, not universal hardware safety standards.

### Fallback Mechanism

If model inference cannot execute or required input values are invalid, the application can use its heuristic scoring mechanism as an alternative scoring path.

---

## 6. System Architecture

Phone Doctor AI follows a modular Android architecture that separates presentation, application logic, data management, and AI processing.

| Layer | Responsibility |
|---|---|
| Presentation | Activities, Fragments, XML layouts |
| ViewModel | UI state and business logic |
| Repository | Data access and management |
| Data | Models, entities, DAO, Room Database |
| AI | Neural-network inference and diagnostic advisor |
| Utilities | Device metrics and diagnostic utilities |

### Important Components

| Class | Responsibility |
|---|---|
| `DeviceMetrics.java` | Stores device measurements |
| `AIModelManager.java` | Executes the local neural network |
| `OfflineSmartAdvisor.java` | Combines inference, rules, and recommendations |
| `DiagnosticUtils.java` | Diagnostic scoring and grade utilities |
| `FullDiagnosticFragment.java` | Full diagnostic workflow |
| `AIAnalysisFragment.java` | AI analysis workflow |

---

## 7. Technology Stack

| Category | Technology |
|---|---|
| IDE | Android Studio |
| Programming Language | Java |
| User Interface | XML |
| UI Binding | View Binding, Data Binding |
| Navigation | AndroidX Navigation |
| UI Components | Material Components |
| Architecture | MVVM, Repository Pattern |
| Reactive Components | LiveData |
| Local Persistence | Room Database |
| Machine Learning | MLP Regressor |
| Model Training | Python, scikit-learn |
| Numerical Processing | NumPy |
| AI Execution | Plain Java |
| Build System | Gradle Kotlin DSL |

### Android Configuration

| Setting | Value |
|---|---|
| Application ID | `com.example.phonedoctorai` |
| Namespace | `com.example.phonedoctorai` |
| Compile SDK | 35 |
| Target SDK | 35 |
| Minimum SDK | 24 |
| Minimum Android | Android 7.0 |
| Java Compatibility | 11 |
| Version Name | 1.0 |
| Version Code | 1 |

---

## 8. Project Structure

```text
PHONEDOCTORAI/
│
├── app/
│   ├── schemas/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/phonedoctorai/
│       │   │   ├── activities/
│       │   │   ├── adapters/
│       │   │   ├── ai/
│       │   │   ├── database/
│       │   │   ├── fragments/
│       │   │   ├── models/
│       │   │   ├── repository/
│       │   │   ├── utils/
│       │   │   ├── viewmodels/
│       │   │   ├── MainActivity.java
│       │   │   └── PhoneDoctorApp.java
│       │   │
│       │   ├── res/
│       │   │   ├── layout/
│       │   │   ├── drawable/
│       │   │   ├── navigation/
│       │   │   └── values/
│       │   │
│       │   └── AndroidManifest.xml
│       │
│       ├── test/
│       └── androidTest/
│
├── model_training/
│   ├── train.py
│   └── requirements.txt
│
├── AI_MODEL_DOCUMENTATION.md
├── REPAIR_STATUS.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
├── gradlew
└── gradlew.bat
```

---

## 9. Installation and Setup

### Prerequisites

Before running the application, make sure you have:

- Android Studio.
- Android SDK Platform 35.
- Compatible JDK for the installed Android Gradle Plugin.
- Android device or emulator running API 24 or later.
- Internet access for initial Gradle dependency resolution, if dependencies are not cached.

### Step 1: Clone the Repository

```bash
git clone https://github.com/<your-username>/<your-repository>.git
```

### Step 2: Navigate to the Project

```bash
cd <your-repository>
```

Replace the placeholders with your actual GitHub repository details.

### Step 3: Open in Android Studio

1. Launch Android Studio.
2. Select **Open**.
3. Choose the project root directory containing `settings.gradle.kts`.
4. Wait for Gradle Sync to finish.
5. Install missing SDK components if requested.
6. Connect an Android device or launch an emulator.

### Step 4: Run the Application

1. Select the `app` run configuration.
2. Choose your Android device.
3. Click **Run**.
4. Grant the permissions required by supported features.

---

## 10. Build APK

To generate a debug APK, use the following commands.

**Windows:**

```bash
gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

### APK Output Location

```text
app/build/outputs/apk/debug/app-debug.apk
```

The generated debug APK can be installed on a compatible Android device.

A successful build must be confirmed in the actual development environment.

---

## 11. AI Model Training

The model training implementation is located in:

```text
model_training/train.py
```

### Install Python Dependencies

```bash
python -m pip install -r model_training/requirements.txt
```

### Train the Model

```bash
python model_training/train.py
```

The training script:

1. Generates synthetic training samples.
2. Trains the MLP Regressor.
3. Evaluates the model on held-out synthetic samples.
4. Exports the learned weights into the Java implementation.

**Export destination:**

```text
app/src/main/java/com/example/phonedoctorai/ai/AIModelManager.java
```

> **Warning:** Running the training script overwrites `AIModelManager.java`. Back up or commit the existing file before retraining.

---

## 12. Privacy and Permissions

The AI inference path runs locally, and diagnostic reports are stored using the local Room Database.

The current Android manifest declares permissions including:

| Permission | Purpose |
|---|---|
| `INTERNET` | Network permission |
| `ACCESS_NETWORK_STATE` | Network state information |
| `VIBRATE` | Vibration functionality |
| `CAMERA` | Camera-related functionality |
| `RECORD_AUDIO` | Audio-related functionality |
| `BODY_SENSORS` | Supported body sensor access |
| `ACTIVITY_RECOGNITION` | Activity recognition |

Actual feature usage and permission requests should be verified against the source code and on-device behavior.

**Privacy note:** Offline AI inference does not automatically mean the entire application is network-isolated. The manifest includes Internet permission.

---

## 13. Testing and Verification

The following table reflects the documented status of this project revision.

| Verification Item | Status |
|---|---|
| Frozen MLP weights included in Java | Implemented |
| Local Java inference smoke test | Reported as performed |
| Shared advisor for both analysis flows | Implemented in source |
| Rule-based fallback | Implemented in source |
| Android Gradle build | Not verified |
| Physical-device testing | Not verified |
| Real-world hardware fault validation | Not performed |

Implementation in source code should not be confused with independently verified functionality.

---

## 14. Known Limitations

- The ML model is trained on synthetic operating-condition data.
- The output score is not a measured battery-health percentage.
- The model cannot confirm a specific defective hardware component.
- Real-world diagnostic accuracy has not been established.
- Sensor availability varies between Android devices.
- Some permissions and hardware capabilities may be unavailable or restricted.
- Recommendations are based on predefined diagnostic thresholds.
- TensorFlow Lite is not used in the current implementation.
- Generative AI chatbot functionality is not included.
- Full build and physical-device verification remain outstanding.

---

## 15. Future Improvements

Potential improvements for future development:

- [ ] Validate diagnostics across multiple Android devices.
- [ ] Develop a documented real-device dataset with appropriate consent.
- [ ] Evaluate model calibration against measured outcomes.
- [ ] Add automated tests for metric normalization.
- [ ] Improve fallback and error-handling tests.
- [ ] Review and minimize application permissions.
- [ ] Add application screenshots and demonstration videos.
- [ ] Select and add an appropriate open-source license.

---

## 16. Contributing

Contributions, suggestions, and improvements are welcome.

To contribute:

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Run relevant tests.
5. Submit a Pull Request with a clear description.

```bash
git checkout -b feature/your-feature
```

For AI-related changes, document the input order, normalization method, dataset origin, target definition, evaluation methodology, and known limitations.

---

## 17. License

No license file was present in the supplied project archive.

A suitable license should be selected and added before granting permissions for reuse, modification, or redistribution.

---

<p align="center">
  <strong>Phone Doctor AI</strong><br>
  Intelligent Device Diagnostics Powered by Offline Machine Learning.
  <br><br>
  <em>Inspect. Analyze. Understand. Maintain.</em>
</p>
