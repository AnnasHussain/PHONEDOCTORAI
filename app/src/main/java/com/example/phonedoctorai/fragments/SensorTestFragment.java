
package com.example.phonedoctorai.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraManager;
import android.media.MediaRecorder;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentSensorTestBinding;

import java.io.File;
import java.util.Locale;

public class SensorTestFragment extends Fragment implements SensorEventListener {

    private FragmentSensorTestBinding binding;
    private SensorManager sensorManager;

    private Sensor accelerometer, gyroscope, proximity, light,
            magnetometer, barometer, stepCounter, heartRate,
            rotationVector;

    private boolean isFlashlightOn = false;
    private String activeCameraId = null;

    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable stopMicRunnable;
    private ToneGenerator toneGenerator;

    private final float[] filteredAccel = new float[3];
    private final float[] filteredGyro = new float[3];
    private final float[] filteredMag = new float[3];

    private static final float ALPHA = 0.05f;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {

                        Boolean audio = result.get(Manifest.permission.RECORD_AUDIO);

                        if (audio != null && audio) {
                            startRecording();
                        }

                        updateSensorRegistration();
                    }
            );

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        binding = FragmentSensorTestBinding.inflate(
                inflater,
                container,
                false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        sensorManager = (SensorManager)
                requireContext().getSystemService(Context.SENSOR_SERVICE);

        initSensors();

        binding.btnVibrate.setOnClickListener(v -> testVibration());
        binding.btnSpeaker.setOnClickListener(v -> testSpeaker());
        binding.btnScreen.setOnClickListener(v -> testScreen());
        binding.btnFlashlight.setOnClickListener(v -> testFlashlight());
        binding.btnMic.setOnClickListener(v -> testMicrophone());
    }

    private void initSensors() {

        if (sensorManager == null) return;

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        barometer = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);
        stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        heartRate = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE);

        rotationVector = sensorManager.getDefaultSensor(
                Sensor.TYPE_ROTATION_VECTOR
        );

        checkSensorAvailability(accelerometer, binding.tvAccelData);
        checkSensorAvailability(gyroscope, binding.tvGyroData);
        checkSensorAvailability(proximity, binding.tvProximity);
        checkSensorAvailability(light, binding.tvLight);
        checkSensorAvailability(magnetometer, binding.tvMagData);
        checkSensorAvailability(barometer, binding.tvBaroData);
        checkSensorAvailability(rotationVector, binding.tvRotationData);

        checkPermissionSensor(
                stepCounter,
                binding.tvStepsData,
                Manifest.permission.ACTIVITY_RECOGNITION
        );

        checkPermissionSensor(
                heartRate,
                binding.tvHeartData,
                Manifest.permission.BODY_SENSORS
        );
    }

    private void checkSensorAvailability(
            Sensor sensor,
            TextView textView
    ) {

        if (sensor == null) {

            textView.setText(R.string.sensor_not_supported);

            textView.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.status_critical
                    )
            );

            updateBadgeStatus(getBadgeForTextView(textView), -1);
        }
    }

    private void checkPermissionSensor(
            Sensor sensor,
            TextView textView,
            String permission
    ) {

        if (sensor == null) {

            checkSensorAvailability(null, textView);

        } else if (
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        permission
                ) != PackageManager.PERMISSION_GRANTED
        ) {

            textView.setText(R.string.sensor_permission_needed);

            textView.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.status_warning
                    )
            );

            updateBadgeStatus(getBadgeForTextView(textView), -2);
        }
    }

    private TextView getBadgeForTextView(TextView dataView) {

        if (dataView == binding.tvAccelData) return binding.badgeAccel;
        if (dataView == binding.tvGyroData) return binding.badgeGyro;
        if (dataView == binding.tvProximity) return binding.badgeProximity;
        if (dataView == binding.tvLight) return binding.badgeLight;
        if (dataView == binding.tvMagData) return binding.badgeMag;
        if (dataView == binding.tvBaroData) return binding.badgeBaro;
        if (dataView == binding.tvStepsData) return binding.badgeSteps;
        if (dataView == binding.tvHeartData) return binding.badgeHeart;
        if (dataView == binding.tvRotationData) return binding.badgeRotation;

        return null;
    }

    private void updateBadgeStatus(TextView badge, int accuracy) {

        if (badge == null) return;

        int bgColor;
        String text;

        switch (accuracy) {

            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                text = "OPTIMAL";
                bgColor = ContextCompat.getColor(requireContext(), R.color.status_optimal);
                break;

            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                text = "STABLE";
                bgColor = ContextCompat.getColor(requireContext(), R.color.accent_blue);
                break;

            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                text = "LOW";
                bgColor = ContextCompat.getColor(requireContext(), R.color.status_warning);
                break;

            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                text = "UNSTABLE";
                bgColor = ContextCompat.getColor(requireContext(), R.color.status_critical);
                break;

            case -1:
                text = "MISSING";
                bgColor = ContextCompat.getColor(requireContext(), R.color.text_muted);
                break;

            case -2:
                text = "DENIED";
                bgColor = ContextCompat.getColor(requireContext(), R.color.status_warning);
                break;

            case 100:
                text = "LIVE";
                bgColor = ContextCompat.getColor(requireContext(), R.color.status_optimal);
                break;

            default:
                text = "PENDING";
                bgColor = ContextCompat.getColor(requireContext(), R.color.text_muted);
                break;
        }

        badge.setText(text);
        badge.getBackground().setTint(bgColor);
        badge.setTextColor(Color.WHITE);
    }

    private void testVibration() {

        Vibrator vibrator;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            VibratorManager vibratorManager =
                    (VibratorManager) requireContext().getSystemService(
                            Context.VIBRATOR_MANAGER_SERVICE
                    );

            vibrator = vibratorManager != null
                    ? vibratorManager.getDefaultVibrator()
                    : null;

        } else {

            vibrator = (Vibrator) requireContext().getSystemService(
                    Context.VIBRATOR_SERVICE
            );
        }

        if (vibrator != null && vibrator.hasVibrator()) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                vibrator.vibrate(
                        VibrationEffect.createOneShot(
                                500,
                                VibrationEffect.DEFAULT_AMPLITUDE
                        )
                );

            } else {

                vibrator.vibrate(500);
            }

            Toast.makeText(
                    getContext(),
                    R.string.sensor_vibration_started,
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    getContext(),
                    R.string.sensor_vibrate_none,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void testSpeaker() {

        try {

            if (toneGenerator != null) {
                toneGenerator.release();
            }

            toneGenerator = new ToneGenerator(
                    AudioManager.STREAM_MUSIC,
                    100
            );

            toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    500
            );

        } catch (Exception e) {

            Toast.makeText(
                    getContext(),
                    "Speaker test failed",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void testScreen() {

        if (binding == null) return;

        binding.getRoot().setBackgroundColor(Color.WHITE);

        mainHandler.postDelayed(() -> {

            if (binding != null) {

                binding.getRoot().setBackgroundColor(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.background
                        )
                );
            }

        }, 1000);
    }

    private void testFlashlight() {

        try {

            CameraManager camManager =
                    (CameraManager) requireContext().getSystemService(
                            Context.CAMERA_SERVICE
                    );

            if (camManager == null) return;

            if (activeCameraId == null) {

                for (String id : camManager.getCameraIdList()) {

                    Boolean flash = camManager.getCameraCharacteristics(id)
                            .get(
                                    android.hardware.camera2.CameraCharacteristics
                                            .FLASH_INFO_AVAILABLE
                            );

                    if (Boolean.TRUE.equals(flash)) {
                        activeCameraId = id;
                        break;
                    }
                }
            }

            if (activeCameraId != null) {

                isFlashlightOn = !isFlashlightOn;

                camManager.setTorchMode(
                        activeCameraId,
                        isFlashlightOn
                );

                binding.btnFlashlight.setText(
                        isFlashlightOn
                                ? "Turn Flashlight Off"
                                : getString(R.string.sensor_flashlight_test)
                );

            } else {

                Toast.makeText(
                        getContext(),
                        "Flashlight not available",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    getContext(),
                    "Flashlight test failed",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void testMicrophone() {

        if (
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
        ) {

            permissionLauncher.launch(
                    new String[]{Manifest.permission.RECORD_AUDIO}
            );

            return;
        }

        startRecording();
    }

    private void startRecording() {

        try {

            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                mediaRecorder = new MediaRecorder(requireContext());
            } else {
                mediaRecorder = new MediaRecorder();
            }

            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);

            mediaRecorder.setOutputFormat(
                    MediaRecorder.OutputFormat.THREE_GPP
            );

            mediaRecorder.setAudioEncoder(
                    MediaRecorder.AudioEncoder.AMR_NB
            );

            File cacheDir = requireContext().getExternalCacheDir();

            if (cacheDir == null) {
                cacheDir = requireContext().getCacheDir();
            }

            mediaRecorder.setOutputFile(
                    new File(cacheDir, "test.3gp").getAbsolutePath()
            );

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;

            binding.btnMic.setText(R.string.sensor_mic_recording);

            Toast.makeText(
                    getContext(),
                    R.string.sensor_mic_start_desc,
                    Toast.LENGTH_SHORT
            ).show();

            stopMicRunnable = () -> {

                if (isRecording) {
                    stopRecording();
                }
            };

            mainHandler.postDelayed(stopMicRunnable, 3000);

        } catch (Exception e) {

            Toast.makeText(
                    getContext(),
                    R.string.sensor_mic_failed,
                    Toast.LENGTH_SHORT
            ).show();

            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }

            isRecording = false;
        }
    }

    private void stopRecording() {

        int maxAmp = 0;

        if (mediaRecorder != null) {

            try {

                maxAmp = mediaRecorder.getMaxAmplitude();
                mediaRecorder.stop();

            } catch (Exception ignored) {
            }

            mediaRecorder.release();
            mediaRecorder = null;
        }

        isRecording = false;

        if (binding != null) {

            binding.btnMic.setText(R.string.sensor_mic_test);

            String result = maxAmp > 0
                    ? getString(R.string.sensor_mic_working)
                    : getString(R.string.sensor_mic_no_audio);

            Toast.makeText(
                    getContext(),
                    result,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateSensorRegistration();
    }

    private void updateSensorRegistration() {

        if (sensorManager == null) return;

        sensorManager.unregisterListener(this);

        registerIfNotNull(accelerometer);
        registerIfNotNull(gyroscope);
        registerIfNotNull(proximity);
        registerIfNotNull(light);
        registerIfNotNull(magnetometer);
        registerIfNotNull(barometer);
        registerIfNotNull(rotationVector);

        if (
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
        ) {
            registerIfNotNull(stepCounter);
        }

        if (
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.BODY_SENSORS
                ) == PackageManager.PERMISSION_GRANTED
        ) {
            registerIfNotNull(heartRate);
        }
    }

    private void registerIfNotNull(Sensor sensor) {

        if (sensor != null) {

            sensorManager.registerListener(
                    this,
                    sensor,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    public void onPause() {

        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }

        turnFlashlightOff();

        if (mediaRecorder != null) {

            if (isRecording) {

                try {
                    mediaRecorder.stop();
                } catch (Exception ignored) {
                }
            }

            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;
        }

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }

    private void turnFlashlightOff() {

        if (isFlashlightOn && activeCameraId != null) {

            CameraManager camManager =
                    (CameraManager) requireContext().getSystemService(
                            Context.CAMERA_SERVICE
                    );

            try {

                camManager.setTorchMode(activeCameraId, false);

                isFlashlightOn = false;

                if (binding != null) {
                    binding.btnFlashlight.setText(
                            R.string.sensor_flashlight_test
                    );
                }

            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (binding == null) return;

        TextView dataView = null;
        TextView badgeView = null;

        switch (event.sensor.getType()) {

            case Sensor.TYPE_ACCELEROMETER:

                applyLowPassFilter(event.values, filteredAccel);

                binding.tvAccelData.setText(
                        formatSensorData(filteredAccel)
                );

                dataView = binding.tvAccelData;
                badgeView = binding.badgeAccel;
                break;

            case Sensor.TYPE_GYROSCOPE:

                applyLowPassFilter(event.values, filteredGyro);

                binding.tvGyroData.setText(
                        formatSensorData(filteredGyro)
                );

                dataView = binding.tvGyroData;
                badgeView = binding.badgeGyro;
                break;

            case Sensor.TYPE_MAGNETIC_FIELD:

                applyLowPassFilter(event.values, filteredMag);

                binding.tvMagData.setText(
                        formatSensorData(filteredMag)
                );

                dataView = binding.tvMagData;
                badgeView = binding.badgeMag;
                break;

            case Sensor.TYPE_PROXIMITY:

                binding.tvProximity.setText(
                        String.format(
                                Locale.getDefault(),
                                getString(R.string.sensor_proximity_format),
                                event.values[0]
                        )
                );

                dataView = binding.tvProximity;
                badgeView = binding.badgeProximity;
                break;

            case Sensor.TYPE_LIGHT:

                binding.tvLight.setText(
                        String.format(
                                Locale.getDefault(),
                                getString(R.string.sensor_light_format),
                                event.values[0]
                        )
                );

                dataView = binding.tvLight;
                badgeView = binding.badgeLight;
                break;

            case Sensor.TYPE_PRESSURE:

                binding.tvBaroData.setText(
                        String.format(
                                Locale.getDefault(),
                                getString(R.string.sensor_baro_format),
                                event.values[0]
                        )
                );

                dataView = binding.tvBaroData;
                badgeView = binding.badgeBaro;
                break;

            case Sensor.TYPE_STEP_COUNTER:

                binding.tvStepsData.setText(
                        String.format(
                                Locale.getDefault(),
                                getString(R.string.sensor_steps_format),
                                event.values[0]
                        )
                );

                dataView = binding.tvStepsData;
                badgeView = binding.badgeSteps;
                break;

            case Sensor.TYPE_HEART_RATE:

                binding.tvHeartData.setText(
                        String.format(
                                Locale.getDefault(),
                                getString(R.string.sensor_heart_format),
                                event.values[0]
                        )
                );

                dataView = binding.tvHeartData;
                badgeView = binding.badgeHeart;
                break;

            case Sensor.TYPE_ROTATION_VECTOR:

                float[] rotationMatrix = new float[9];

                SensorManager.getRotationMatrixFromVector(
                        rotationMatrix,
                        event.values
                );

                float[] orientation = new float[3];

                SensorManager.getOrientation(
                        rotationMatrix,
                        orientation
                );

                binding.rotationView.updateRotation(
                        orientation[1],
                        orientation[2],
                        orientation[0]
                );

                binding.tvRotationData.setText(
                        String.format(
                                Locale.getDefault(),
                                "Pitch: %.1f°, Roll: %.1f°",
                                Math.toDegrees(orientation[1]),
                                Math.toDegrees(orientation[2])
                        )
                );

                dataView = binding.tvRotationData;
                badgeView = binding.badgeRotation;
                break;
        }

        if (dataView != null) {

            dataView.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.text_primary
                    )
            );
        }

        if (
                badgeView != null &&
                (
                        badgeView.getText().equals("PENDING") ||
                        badgeView.getText().equals("WAIT")
                )
        ) {

            updateBadgeStatus(badgeView, 100);
        }
    }

    private void applyLowPassFilter(float[] input, float[] output) {

        for (int i = 0; i < input.length; i++) {

            output[i] = output[i] +
                    ALPHA * (input[i] - output[i]);
        }
    }

    private String formatSensorData(float[] values) {

        if (values.length >= 3) {

            return String.format(
                    Locale.getDefault(),
                    getString(R.string.sensor_data_format),
                    values[0],
                    values[1],
                    values[2]
            );

        } else if (values.length >= 1) {

            return String.format(
                    Locale.getDefault(),
                    getString(R.string.sensor_data_single_format),
                    values[0]
            );
        }

        return getString(R.string.sensor_data_na);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

        if (binding == null || sensor == null) return;

        TextView badge = null;

        switch (sensor.getType()) {

            case Sensor.TYPE_ACCELEROMETER:
                badge = binding.badgeAccel;
                break;

            case Sensor.TYPE_GYROSCOPE:
                badge = binding.badgeGyro;
                break;

            case Sensor.TYPE_MAGNETIC_FIELD:
                badge = binding.badgeMag;
                break;

            case Sensor.TYPE_PROXIMITY:
                badge = binding.badgeProximity;
                break;

            case Sensor.TYPE_LIGHT:
                badge = binding.badgeLight;
                break;

            case Sensor.TYPE_PRESSURE:
                badge = binding.badgeBaro;
                break;

            case Sensor.TYPE_STEP_COUNTER:
                badge = binding.badgeSteps;
                break;

            case Sensor.TYPE_HEART_RATE:
                badge = binding.badgeHeart;
                break;

            case Sensor.TYPE_ROTATION_VECTOR:
                badge = binding.badgeRotation;
                break;
        }

        if (badge != null) {
            updateBadgeStatus(badge, accuracy);
        }
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        if (stopMicRunnable != null) {
            mainHandler.removeCallbacks(stopMicRunnable);
        }

        turnFlashlightOff();

        binding = null;
    }
}
