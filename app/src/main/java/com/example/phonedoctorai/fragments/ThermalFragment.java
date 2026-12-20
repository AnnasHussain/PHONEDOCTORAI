package com.example.phonedoctorai.fragments;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentThermalBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

public class ThermalFragment extends Fragment {

    private FragmentThermalBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentThermalBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            updateThermalInfo();
            handler.postDelayed(this, 2000); // Update every 2 seconds
        }
    };

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        handler.post(updateRunnable);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(updateRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        handler.post(updateRunnable);
    }

    private void updateThermalInfo() {
        if (!isAdded() || binding == null) return;
        
        new Thread(() -> {
            Context context = getContext();
            if (context == null) return;
            
            DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(context);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding == null || !isAdded()) return;
                    
                    binding.tvBatteryTemp.setText(getString(R.string.vital_temp_format, metrics.getBatteryTemp()));

                    String thermalStatus = getString(R.string.thermal_normal);
                    String recommendation = getString(R.string.thermal_advice_normal);
                    int statusColor = ContextCompat.getColor(requireContext(), R.color.status_optimal);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        int status = metrics.getThermalStatus();
                        switch (status) {
                            case PowerManager.THERMAL_STATUS_NONE:
                                thermalStatus = getString(R.string.thermal_normal);
                                statusColor = ContextCompat.getColor(requireContext(), R.color.status_optimal);
                                recommendation = getString(R.string.thermal_advice_normal);
                                break;
                            case PowerManager.THERMAL_STATUS_LIGHT:
                            case PowerManager.THERMAL_STATUS_MODERATE:
                                thermalStatus = getString(R.string.thermal_fair);
                                statusColor = ContextCompat.getColor(requireContext(), R.color.status_warning);
                                recommendation = getString(R.string.thermal_advice_warm);
                                break;
                            case PowerManager.THERMAL_STATUS_SEVERE:
                            case PowerManager.THERMAL_STATUS_CRITICAL:
                            case PowerManager.THERMAL_STATUS_EMERGENCY:
                            case PowerManager.THERMAL_STATUS_SHUTDOWN:
                                thermalStatus = getString(R.string.thermal_critical);
                                statusColor = ContextCompat.getColor(requireContext(), R.color.status_critical);
                                recommendation = getString(R.string.thermal_advice_critical);
                                break;
                        }
                    } else {
                        // Fallback for older devices using battery temp
                        float temp = metrics.getBatteryTemp();
                        if (temp > 45) {
                            thermalStatus = getString(R.string.thermal_critical);
                            statusColor = ContextCompat.getColor(requireContext(), R.color.status_critical);
                            recommendation = getString(R.string.thermal_advice_critical_legacy);
                        } else if (temp > 38) {
                            thermalStatus = getString(R.string.thermal_fair);
                            statusColor = ContextCompat.getColor(requireContext(), R.color.status_warning);
                            recommendation = getString(R.string.thermal_advice_warm_legacy);
                        } else {
                            thermalStatus = getString(R.string.thermal_normal);
                        }
                    }

                    binding.tvThermalStatus.setText(thermalStatus);
                    binding.tvThermalStatus.setTextColor(statusColor);
                    binding.tvRecommendation.setText(recommendation);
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
