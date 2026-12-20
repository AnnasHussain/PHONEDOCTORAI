package com.example.phonedoctorai.fragments;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentBatteryBinding;

public class BatteryFragment extends Fragment {

    private FragmentBatteryBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBatteryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateBatteryInfo();
    }

    private void updateBatteryInfo() {
        if (!isAdded()) return;
        
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = requireContext().registerReceiver(null, ifilter);

        if (batteryStatus != null && binding != null) {
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int batteryPct = (int) ((level / (float) scale) * 100);
            binding.tvBatteryPercent.setText(batteryPct + "%");
            binding.pbBattery.setProgress(batteryPct);

            int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            String statusString;
            switch (status) {
                case BatteryManager.BATTERY_STATUS_CHARGING: statusString = getString(R.string.battery_status_charging); break;
                case BatteryManager.BATTERY_STATUS_DISCHARGING: statusString = getString(R.string.battery_status_discharging); break;
                case BatteryManager.BATTERY_STATUS_FULL: statusString = getString(R.string.battery_status_full); break;
                case BatteryManager.BATTERY_STATUS_NOT_CHARGING: statusString = getString(R.string.battery_status_not_charging); break;
                default: statusString = getString(R.string.sensor_data_na); break;
            }
            binding.tvBatteryStatus.setText(getString(R.string.battery_status_format, statusString));

            int temp = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            binding.layoutTemp.ivIcon.setImageResource(R.drawable.ic_thermal_stroke);
            binding.layoutTemp.tvLabel.setText(R.string.battery_label_temp);
            binding.layoutTemp.tvValue.setText(getString(R.string.vital_temp_format, temp / 10f));

            int voltage = batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
            binding.layoutVoltage.ivIcon.setImageResource(R.drawable.ic_flashlight_stroke); // Voltage/Flashlight icon proxy
            binding.layoutVoltage.tvLabel.setText(R.string.battery_label_voltage);
            binding.layoutVoltage.tvValue.setText(getString(R.string.vital_voltage_format, voltage));

            int health = batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, -1);
            String healthString;
            switch (health) {
                case BatteryManager.BATTERY_HEALTH_GOOD: healthString = getString(R.string.battery_health_good); break;
                case BatteryManager.BATTERY_HEALTH_OVERHEAT: healthString = getString(R.string.battery_health_overheat); break;
                case BatteryManager.BATTERY_HEALTH_DEAD: healthString = getString(R.string.battery_health_dead); break;
                case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: healthString = getString(R.string.battery_health_overvoltage); break;
                case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE: healthString = getString(R.string.battery_health_failure); break;
                case BatteryManager.BATTERY_HEALTH_COLD: healthString = getString(R.string.battery_health_cold); break;
                default: healthString = getString(R.string.sensor_data_na); break;
            }
            binding.layoutHealth.ivIcon.setImageResource(R.drawable.ic_battery_stroke);
            binding.layoutHealth.tvLabel.setText(R.string.battery_label_health);
            binding.layoutHealth.tvValue.setText(healthString);

            String technology = batteryStatus.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
            binding.layoutTech.ivIcon.setImageResource(R.drawable.ic_cpu_stroke);
            binding.layoutTech.tvLabel.setText(R.string.battery_label_tech);
            binding.layoutTech.tvValue.setText(technology != null ? technology : getString(R.string.sensor_data_na));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
