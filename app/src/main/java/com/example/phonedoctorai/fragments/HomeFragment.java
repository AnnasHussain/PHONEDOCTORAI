
package com.example.phonedoctorai.fragments;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentHomeBinding;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import com.example.phonedoctorai.viewmodels.DiagnosticViewModel;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private DiagnosticViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DiagnosticViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Add entry animation
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(
                getContext(), R.anim.fade_in_up));

        String deviceModel = Build.MANUFACTURER + " " + Build.MODEL;
        binding.tvDeviceModel.setText(deviceModel);

        observeLatestReport();
        updateLiveVitals();
        setupClickListeners();
    }

    private void observeLatestReport() {
        viewModel.getLatestReport().observe(getViewLifecycleOwner(), report -> {
            if (binding == null || !isAdded()) return;

            if (report != null) {
                updateHealthGauge(report.getHealthScore(), report.getHealthStatus());
            } else {
                // Reset to default state when history is cleared
                updateHealthGauge(-1, null);
            }
        });
    }

    private void updateHealthGauge(int score, String status) {
        if (!isAdded() || binding == null) return;

        if (score < 0) {
            binding.tvHealthScore.setText("--");
            binding.progressHealth.setProgress(0);
            binding.tvHealthStatus.setText(getString(R.string.status_insufficient));

            // When insufficient data, use onPrimary with alpha as the card background is primary
            int color = DiagnosticUtils.resolveThemeColor(
                    requireContext(),
                    com.google.android.material.R.attr.colorOnPrimary);

            binding.tvHealthStatus.setTextColor(color);
            binding.tvHealthScore.setTextColor(color);
            binding.progressHealth.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(color));

        } else {
            binding.tvHealthScore.setText(String.valueOf(score));
            binding.progressHealth.setProgress(score);

            String displayStatus = status != null
                    ? status
                    : DiagnosticUtils.getHealthGrade(requireContext(), score);

            binding.tvHealthStatus.setText(displayStatus);

            // In HomeFragment, the gauge is inside a Primary-colored card.
            // We should use colorOnPrimary for the text/progress to ensure it's visible.
            int color = DiagnosticUtils.resolveThemeColor(
                    requireContext(),
                    com.google.android.material.R.attr.colorOnPrimary);

            binding.tvHealthStatus.setTextColor(color);
            binding.tvHealthScore.setTextColor(color);
            binding.progressHealth.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(color));
        }
    }

    private void setupClickListeners() {
        binding.cardBattery.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.batteryFragment));

        binding.cardStorage.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.storageFragment));

        binding.cardRam.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.ramFragment));

        binding.cardTemp.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.thermalFragment));

        binding.btnFullDiagnostic.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.nav_ai_analysis));
    }

    private void updateLiveVitals() {
        if (!isAdded() || binding == null) return;

        // Use a background thread to avoid blocking UI with CPU calculation/IO
        new Thread(() -> {
            Context context = getContext();
            if (context == null) return;

            com.example.phonedoctorai.models.DeviceMetrics metrics =
                    com.example.phonedoctorai.utils.DiagnosticUtils.getDeviceMetrics(context);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding == null || !isAdded()) return;

                    binding.tvBatteryValue.setText(
                            getString(R.string.ai_health_score_format,
                                    metrics.getBatteryLevel()) + "%");

                    binding.tvStorageValue.setText(
                            getString(R.string.vital_free_format,
                                    com.example.phonedoctorai.utils.DiagnosticUtils
                                            .formatSize(metrics.getAvailableStorage())));

                    binding.tvRamValue.setText(
                            getString(R.string.vital_free_format,
                                    com.example.phonedoctorai.utils.DiagnosticUtils
                                            .formatSize(metrics.getAvailableRam())));

                    String tempText = metrics.getBatteryTemp() > 0
                            ? getString(R.string.vital_temp_format, metrics.getBatteryTemp())
                            : getString(R.string.sensor_data_na);

                    binding.tvTempValue.setText(tempText);
                });
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
