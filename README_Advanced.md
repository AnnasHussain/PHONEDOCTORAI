<div align="center">

# 🩺 Phone Doctor AI

### Your Android device. A clearer picture of its health.

**An offline-first Android diagnostics app powered by Java, Android system APIs, and a locally executed neural-network model.**

<br/>

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-orange?logo=openjdk&logoColor=white)
![Minimum SDK](https://img.shields.io/badge/Min%20SDK-24-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-informational)
![AI](https://img.shields.io/badge/AI-Offline%20MLP-8A2BE2)
![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)

<br/>

**Inspect · Analyze · Understand · Maintain**

</div>

---

## ✦ About the project

**Phone Doctor AI** is an Android device-diagnostics application designed to bring useful device information and maintenance guidance into one place.

Instead of relying on a remote AI endpoint for its analysis score, the current implementation runs a compact neural network directly inside the Android application. It combines that model output with transparent, threshold-based diagnostic rules to present an operating-condition estimate and practical recommendations.

The project is built with **Java and XML layouts**, uses Android platform APIs to read supported device metrics, and stores diagnostic reports locally with **Room**.

> **A transparent diagnostic assistant—not a repair guarantee.** The model is trained on synthetic operating-condition data. Its score is experimental and must not be interpreted as measured battery capacity, confirmed hardware health, or a prediction of component failure.

## ✦ What you can explore

<table>
<tr>
<td width="50%" valign="top">

### 📊 Device overview
- Home dashboard
- Battery information
- RAM usage information
- Storage usage information
- Thermal information where supported

</td>
<td width="50%" valign="top">

### 🧪 Device checks
- Sensor test interface
- Touch-screen test
- Diagnostic checks
- Full diagnostic flow
- Device-specific availability handling

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🧠 Offline smart analysis
- On-device MLP inference
- Operating-condition score
- Grade and diagnostic advice
- Rule-based fallback
- Explicit warning conditions

</td>
<td width="50%" valign="top">

### 🗂️ Local reports
- Diagnostic report history
- Room database persistence
- Report list interface
- Shared advisor for both analysis flows

</td>
</tr>
</table>

*The availability and accuracy of individual readings depend on the Android version, hardware, permissions, and manufacturer implementation.*

## ✦ How the app works

```mermaid
flowchart TD
    A["Android device"] --> B["Android system APIs"]
    B --> C["DeviceMetrics"]
    C --> D["OfflineSmartAdvisor"]
    D --> E["Rule-based checks"]
    D --> F["AIModelManager"]
    F --> G["Local MLP inference"]
    G --> H["Operating-condition score"]
    E --> I["Warnings and recommendations"]
    H --> J["Analysis result"]
    I --> J
    J --> K["AI Analysis / Full Diagnostic"]
    K --> L["Room database"]
    L --> M["Saved reports"]
```

### Analysis pipeline

1. **Read:** The app obtains supported battery, memory, storage, and thermal metrics through Android APIs and app utilities.
2. **Prepare:** Values are organized in the `DeviceMetrics` model and normalized for model input.
3. **Evaluate:** `OfflineSmartAdvisor` runs explicit diagnostic rules to identify conditions that may need attention.
4. **Infer:** `AIModelManager` performs local neural-network inference using weights bundled in the app.
5. **Fallback:** If model inference cannot run or required values are invalid, the advisor uses the existing heuristic score.
6. **Present:** The result, grade, and rule-based advice are shown in the analysis screens.
7. **Save:** Diagnostic reports can be persisted locally using Room.

Both **AI Analysis** and **Full Diagnostic** use the shared offline advisor.

## ✦ Inside the offline AI

The current implementation uses a small **Multilayer Perceptron (MLP) regressor**. It was trained with scikit-learn, then its learned weights were exported into Java source code for local inference.

<div align="center">

| Model detail | Current implementation |
|:--|:--|
| Model | Scikit-learn `MLPRegressor` |
| Network shape | `5 → 12 → 8 → 1` |
| Hidden-layer activation | ReLU |
| Training samples | 10,000 synthetic samples |
| Held-out samples | 2,000 synthetic samples |
| Random seed | `42` |
| Output | Bounded score from `0` to `1`, scaled to `0–100` |
| Android inference | Java matrix/layer calculations |
| Runtime training | No |
| Remote inference API | Not required |
| TensorFlow Lite | Not used |
| Generative chatbot | Not included |

</div>

### Model input signals

The model receives five normalized operating-condition inputs:

| Input | Meaning |
|:--|:--|
| Battery level | Current battery percentage |
| Battery temperature | Reported battery temperature, normalized |
| RAM usage | Estimated used RAM fraction |
| Storage usage | Estimated used storage fraction |
| Thermal status | Android thermal status, normalized |

The model's output is an **estimated operating-condition score**. It is not a direct measurement of physical battery capacity or a classifier trained on confirmed hardware faults.

### What makes the AI implementation offline?

- Model weights are bundled in `AIModelManager.java`.
- The Android app calculates the model output locally.
- No cloud model endpoint is needed for this inference path.
- No runtime model download or on-device training is required.
- The rule-based advisor remains available as a fallback and safety-oriented recommendation layer.

### Training data: an important distinction

The training script creates **synthetic data** using NumPy and generates target values from a formula based on the five input signals. The model learns to approximate that formula.

It was **not** trained on a verified collection of real damaged phones, laboratory battery-capacity measurements, or confirmed component failures. The held-out evaluation therefore measures agreement with the synthetic target formula—not real-world diagnostic accuracy.

## ✦ Recommendation logic

Alongside the model score, `OfflineSmartAdvisor` checks conditions and can produce advice with severity levels:

- `OPTIMAL`
- `WARNING`
- `CRITICAL`

Examples of conditions checked in the current source include:

| Signal | Example rule in source |
|:--|:--|
| Battery level | Below 20% while not charging |
| Battery temperature | Above 40°C warning; above 45°C critical |
| RAM usage | Above 75% warning; above 90% critical |
| Storage usage | Above 85% warning; above 95% critical |
| Android thermal status | Severe status (`3`) or higher |

These thresholds are application rules, not universal medical- or manufacturer-grade limits. Recommendations are rule-based; they are not generated by a conversational AI.

## ✦ Technology at a glance

| Layer | Technology |
|:--|:--|
| Android development | Android Studio |
| Main language | Java |
| Interface | XML layouts |
| UI binding | View Binding and Data Binding |
| App navigation | AndroidX Navigation |
| UI components | Material Components |
| Local persistence | Room |
| App architecture | ViewModel, LiveData, Repository |
| Model training | Python, NumPy, scikit-learn |
| On-device model execution | Plain Java |
| Build system | Gradle Kotlin DSL |

### Android configuration

| Setting | Value |
|:--|:--|
| Application ID / namespace | `com.example.phonedoctorai` |
| Compile SDK | 35 |
| Target SDK | 35 |
| Minimum SDK | 24 (Android 7.0) |
| Java source compatibility | 11 |
| Version name | `1.0` |
| Version code | `1` |

## ✦ Project architecture

```text
PHONEDOCTORAI/
│
├── app/
│   ├── schemas/                         # Room schema snapshots
│   └── src/
│       ├── main/
│       │   ├── java/com/example/phonedoctorai/
│       │   │   ├── activities/           # Splash and onboarding
│       │   │   ├── adapters/             # RecyclerView adapters
│       │   │   ├── ai/                   # OfflineSmartAdvisor, AIModelManager
│       │   │   ├── database/             # Room database, DAO, entities
│       │   │   ├── fragments/            # Main application screens
│       │   │   ├── models/               # Device and analysis models
│       │   │   ├── repository/           # Data access layer
│       │   │   ├── utils/                # Diagnostic utilities and touch test
│       │   │   ├── viewmodels/           # UI state and business logic
│       │   │   ├── MainActivity.java
│       │   │   └── PhoneDoctorApp.java
│       │   ├── res/
│       │   │   ├── layout/               # XML screen layouts
│       │   │   ├── drawable/             # Icons and visual resources
│       │   │   ├── navigation/           # Navigation graph
│       │   │   ├── values/               # Strings, colors, themes
│       │   │   └── ...
│       │   └── AndroidManifest.xml
│       ├── test/                         # Local unit tests
│       └── androidTest/                  # Instrumented test sources
│
├── model_training/
│   ├── train.py                          # Synthetic-data MLP training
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

### Key AI classes

| File | Responsibility |
|:--|:--|
| `DeviceMetrics.java` | Holds device measurements used by analysis |
| `OfflineSmartAdvisor.java` | Combines model inference, rules, score, and advice |
| `AIModelManager.java` | Executes the frozen neural network locally |
| `DiagnosticUtils.java` | Provides diagnostic scoring and grade utilities |
| `FullDiagnosticFragment.java` | Full diagnostic user flow |
| `AIAnalysisFragment.java` | AI analysis user flow |

## ✦ Get started

### Prerequisites

- Android Studio
- Android SDK Platform 35
- A compatible JDK for the installed Android Gradle Plugin
- Android device or emulator running **Android 7.0 / API 24 or later**
- Internet access during the initial Gradle dependency resolution, if dependencies are not already cached

### Clone the repository

```bash
git clone https://github.com/<your-username>/<your-repository>.git
cd <your-repository>
```

Replace the URL with your actual GitHub repository URL.

### Open in Android Studio

1. Open Android Studio.
2. Select **Open** and choose the project root—the directory containing `settings.gradle.kts`.
3. Allow Gradle sync to finish.
4. Install Android SDK Platform 35 if prompted.
5. Connect an Android device with USB debugging enabled, or start an emulator.
6. Select the `app` run configuration and press **Run**.

### Build a debug APK

**Windows**
```bat
gradlew.bat assembleDebug
```

**macOS / Linux**
```bash
./gradlew assembleDebug
```

Expected output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The command above is the standard project build command; a successful build must be confirmed in your own Android Studio environment.

## ✦ Reproduce the model

The model training script is in `model_training/train.py`.

Install the Python requirements:

```bash
python -m pip install -r model_training/requirements.txt
```

Train and export the model:

```bash
python model_training/train.py
```

The script generates synthetic samples, trains the MLP, evaluates it on the held-out synthetic split, and writes the frozen weights to:

```text
app/src/main/java/com/example/phonedoctorai/ai/AIModelManager.java
```

> **Before running:** This command overwrites `AIModelManager.java`. Commit or back up the existing file first. The generated model is reproducible with the script's seed and dependencies, but synthetic-data evaluation does not prove real-device diagnostic accuracy.

## ✦ Privacy and permissions

The model inference path is local and does not need a remote AI service. Diagnostic reports are stored with the local Room database.

The current Android manifest declares permissions including:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `VIBRATE`
- `CAMERA`
- `RECORD_AUDIO`
- `BODY_SENSORS`
- `ACTIVITY_RECOGNITION`

Some hardware features are marked optional in the manifest. Actual permission requests and feature usage should be reviewed in the source code and on-device behavior.

**Offline AI does not automatically mean the entire application is network-isolated.** The manifest includes Internet permission. Do not describe the app as having zero network access unless that has been separately audited and verified.

## ✦ Current verification status

This repository revision's accompanying project notes state:

| Check | Status |
|:--|:--|
| Frozen MLP weights included in Java | Implemented |
| Local Java inference smoke test | Reported as performed |
| Shared advisor used by both analysis flows | Implemented in source |
| Rule-based fallback | Implemented in source |
| Android Gradle build | Not verified in preparation environment |
| Physical-device testing | Not verified in preparation environment |
| Real-world hardware-fault model validation | Not performed |

Please update this table as additional tests are completed. A feature being present in source code is not the same as being verified on every Android device.

## ✦ Known limitations

- The ML model is trained on synthetic operating-condition data.
- The score is not a measured battery-health percentage.
- The model does not diagnose a specific defective hardware component.
- It has not been validated against a real-world dataset of hardware failures.
- Android metric availability and sensor support vary by device.
- Some permissions and hardware capabilities may be unavailable or restricted.
- Recommendations are threshold-based rules.
- The current project does not include a generative AI chatbot.
- The current model is not a TensorFlow Lite model.
- Full build and device testing remain to be independently verified.

## ✦ Roadmap

Potential next steps for future development:

- [ ] Validate analysis behavior across multiple Android devices.
- [ ] Build a documented real-device dataset with clear consent and measurement methodology.
- [ ] Evaluate model calibration and error against measured outcomes.
- [ ] Add automated tests for metric normalization and fallback behavior.
- [ ] Review permissions and remove any that are not needed.
- [ ] Add screenshots and a short demo recording to the repository.
- [ ] Add a project license after choosing suitable reuse terms.

These are proposed improvements, not claims that the features already exist.

## ✦ Contributing

Ideas, bug reports, and improvements are welcome.

1. Fork the repository.
2. Create a focused branch: `git checkout -b feature/your-feature`.
3. Make and document your changes.
4. Run the relevant tests and build where possible.
5. Open a pull request describing the change and how it was tested.

For changes to the AI pipeline, include the input order, normalization method, dataset origin, target definition, evaluation method, and known limitations.

## ✦ License

No license file was present in the supplied project archive. Until a license is selected and added, the repository should not imply that reuse, modification, or redistribution is automatically permitted.

---

<div align="center">

### Built to make device diagnostics easier to understand.

**Phone Doctor AI** · Android · Java · Offline MLP

<sub>If you find an issue, please open a GitHub Issue with your Android version, device model, steps to reproduce, and relevant logs—without sharing private device information.</sub>

</div>
