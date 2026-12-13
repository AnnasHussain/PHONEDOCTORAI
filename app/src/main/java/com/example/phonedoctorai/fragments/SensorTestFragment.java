package com.example.phonedoctorai.fragments;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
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
import java.util.Map;

public class SensorTestFragment extends Fragment implements SensorEventListener {

    private FragmentSensorTestBinding binding;
    private SensorManager sensorManager;
    private Sensor accelerometer, gyroscope, proximity, light, magnetometer, barometer, stepCounter, heartRate;
    private boolean isFlashlightOn = false;
    private String activeCameraId = null;
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable stopMicRunnable;
    private ToneGenerator toneGenerator;

    // Low-pass filter for smoothing sensor jitter
    private final float[] filteredAccel = new float[3];
    private final float[] filteredGyro = new float[3];
    private final float[] filteredMag = new float[3];
    private static final float ALPHA = 0.05f;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean audio = result.get(Manifest.permission.RECORD_AUDIO);
                if (audio != null && audio) {
                    startRecording();
                }
                updateSensorRegistration();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSensorTestBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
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

        checkSensorAvailability(accelerometer, binding.tvAccelData);
        checkSensorAvailability(gyroscope, binding.tvGyroData);
        checkSensorAvailability(proximity, binding.tvProximity);
        checkSensorAvailability(light, binding.tvLight);
        checkSensorAvailability(magnetometer, binding.tvMagData);
        checkSensorAvailability(barometer, binding.tvBaroData);
        
        checkPermissionSensor(stepCounter, binding.tvStepsData, Manifest.permission.ACTIVITY_RECOGNITION);
        checkPermissionSensor(heartRate, binding.tvHeartData, Manifest.permission.BODY_SENSORS);
    }

    private void checkSensorAvailability(Sensor sensor, TextView textView) {
        if (sensor == null) {
            textView.setText(R.string.sensor_not_supported);
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_critical));
        }
    }

    private void checkPermissionSensor(Sensor sensor, TextView textView, String permission) {
        if (sensor == null) {
            checkSensorAvailability(null, textView);
        } else if (ContextCompat.checkSelfPermission(requireContext(), permission) != PackageManager.PERMISSION_GRANTED) {
            textView.setText(R.string.sensor_permission_needed);
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_warning));
        }
    }

    private void testVibration() {
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) requireContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager != null ? vibratorManager.getDefaultVibrator() : null;
        } else {
            vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        }

        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(500);
            }
            Toast.makeText(getContext(), R.string.sensor_vibration_started, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), R.string.sensor_vibrate_none, Toast.LENGTH_SHORT).show();
        }
    }

    private void testSpeaker() {
        if (toneGenerator == null) {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
        }
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_PIP, 500);
        Toast.makeText(getContext(), R.string.sensor_speaker_playing, Toast.LENGTH_SHORT).show();
        mainHandler.postDelayed(() -> {
            if (toneGenerator != null) {
                toneGenerator.release();
                toneGenerator = null;
            }
        }, 600);
    }

    private void testScreen() {
        Dialog dialog = new Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        View view = new View(requireContext());
        final int[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.WHITE, Color.BLACK};
        final int[] index = {0};
        view.setBackgroundColor(colors[0]);
        view.setOnClickListener(v -> {
            index[0]++;
            if (index[0] < colors.length) {
                view.setBackgroundColor(colors[index[0]]);
            } else {
                dialog.dismiss();
            }
        });
        dialog.setContentView(view);
        dialog.show();
    }

    private void testFlashlight() {
        CameraManager camManager = (CameraManager) requireContext().getSystemService(Context.CAMERA_SERVICE);
        try {
            if (activeCameraId == null) {
                String[] ids = camManager.getCameraIdList();
                for (String id : ids) {
                    CameraCharacteristics chars = camManager.getCameraCharacteristics(id);
                    Boolean flash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
                    if (flash != null && flash && facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                        activeCameraId = id;
                        break;
                    }
                }
            }
            if (activeCameraId != null) {
                isFlashlightOn = !isFlashlightOn;
                camManager.setTorchMode(activeCameraId, isFlashlightOn);
                binding.btnFlashlight.setText(isFlashlightOn ? getString(R.string.sensor_flashlight_off) : getString(R.string.sensor_flashlight_test));
            } else {
                Toast.makeText(getContext(), R.string.sensor_flashlight_none, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.sensor_flashlight_none, Toast.LENGTH_SHORT).show();
        }
    }

    private void testMicrophone() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(new String[]{Manifest.permission.RECORD_AUDIO});
            return;
        }

        if (isRecording) {
            if (stopMicRunnable != null) mainHandler.removeCallbacks(stopMicRunnable);
            stopRecording();
        } else {
            startRecording();
        }
    }

    private void startRecording() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                mediaRecorder = new MediaRecorder(requireContext());
            } else {
                mediaRecorder = new MediaRecorder();
            }
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            
            File cacheDir = requireContext().getExternalCacheDir();
            if (cacheDir == null) cacheDir = requireContext().getCacheDir();
            mediaRecorder.setOutputFile(new File(cacheDir, "test.3gp").getAbsolutePath());
            
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            binding.btnMic.setText(R.string.sensor_mic_recording);
            Toast.makeText(getContext(), R.string.sensor_mic_start_desc, Toast.LENGTH_SHORT).show();

            stopMicRunnable = () -> {
                if (isRecording) stopRecording();
            };
            mainHandler.postDelayed(stopMicRunnable, 3000);
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.sensor_mic_failed, Toast.LENGTH_SHORT).show();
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
            } catch (Exception ignored) {}
            mediaRecorder.release();
            mediaRecorder = null;
        }
        isRecording = false;
        if (binding != null) {
            binding.btnMic.setText(R.string.sensor_mic_test);
            String result = maxAmp > 0 ? getString(R.string.sensor_mic_working) : getString(R.string.sensor_mic_no_audio);
            Toast.makeText(getContext(), result, Toast.LENGTH_SHORT).show();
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
        
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
            registerIfNotNull(stepCounter);
        }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BODY_SENSORS) == PackageManager.PERMISSION_GRANTED) {
            registerIfNotNull(heartRate);
        }
    }

    private void registerIfNotNull(Sensor sensor) {
        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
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
                try { mediaRecorder.stop(); } catch (Exception ignored) {}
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
            CameraManager camManager = (CameraManager) requireContext().getSystemService(Context.CAMERA_SERVICE);
            try {
                camManager.setTorchMode(activeCameraId, false);
                isFlashlightOn = false;
                if (binding != null) binding.btnFlashlight.setText(R.string.sensor_flashlight_test);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (binding == null) return;

        switch (event.sensor.getType()) {
            case Sensor.TYPE_ACCELEROMETER:
                applyLowPassFilter(event.values, filteredAccel);
                binding.tvAccelData.setText(formatSensorData(filteredAccel));
                updateSensorBadge(binding.tvAccelData, true);
                break;
            case Sensor.TYPE_GYROSCOPE:
                applyLowPassFilter(event.values, filteredGyro);
                binding.tvGyroData.setText(formatSensorData(filteredGyro));
                updateSensorBadge(binding.tvGyroData, true);
                break;
            case Sensor.TYPE_MAGNETIC_FIELD:
                applyLowPassFilter(event.values, filteredMag);
                binding.tvMagData.setText(formatSensorData(filteredMag));
                updateSensorBadge(binding.tvMagData, true);
                break;
            case Sensor.TYPE_PROXIMITY:
                binding.tvProximity.setText(String.format(Locale.getDefault(), getString(R.string.sensor_proximity_format), event.values[0]));
                updateSensorBadge(binding.tvProximity, true);
                break;
            case Sensor.TYPE_LIGHT:
                binding.tvLight.setText(String.format(Locale.getDefault(), getString(R.string.sensor_light_format), event.values[0]));
                updateSensorBadge(binding.tvLight, true);
                break;
            case Sensor.TYPE_PRESSURE:
                binding.tvBaroData.setText(String.format(Locale.getDefault(), getString(R.string.sensor_baro_format), event.values[0]));
                updateSensorBadge(binding.tvBaroData, true);
                break;
            case Sensor.TYPE_STEP_COUNTER:
                binding.tvStepsData.setText(String.format(Locale.getDefault(), getString(R.string.sensor_steps_format), event.values[0]));
                updateSensorBadge(binding.tvStepsData, true);
                break;
            case Sensor.TYPE_HEART_RATE:
                binding.tvHeartData.setText(String.format(Locale.getDefault(), getString(R.string.sensor_heart_format), event.values[0]));
                updateSensorBadge(binding.tvHeartData, true);
                break;
        }
    }

    private void updateSensorBadge(TextView textView, boolean working) {
        if (working) {
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_optimal));
        }
    }

    private void applyLowPassFilter(float[] input, float[] output) {
        for (int i = 0; i < input.length; i++) {
            output[i] = output[i] + ALPHA * (input[i] - output[i]);
        }
    }

    private String formatSensorData(float[] values) {
        if (values.length >= 3) {
            return String.format(Locale.getDefault(), getString(R.string.sensor_data_format), values[0], values[1], values[2]);
        } else if (values.length >= 1) {
            return String.format(Locale.getDefault(), getString(R.string.sensor_data_single_format), values[0]);
        }
        return getString(R.string.sensor_data_na);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (stopMicRunnable != null) mainHandler.removeCallbacks(stopMicRunnable);
        turnFlashlightOff();
        binding = null;
    }
}
