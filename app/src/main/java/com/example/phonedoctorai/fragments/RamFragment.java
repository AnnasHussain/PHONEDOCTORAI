package com.example.phonedoctorai.fragments;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentRamBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

public class RamFragment extends Fragment {

    private FragmentRamBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRamBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateRamInfo();
    }

    private void updateRamInfo() {
        if (!isAdded() || binding == null) return;
        
        DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(requireContext());

        long total = metrics.getTotalRam();
        long available = metrics.getAvailableRam();
        long used = total - available;
        int usedPercent = (int) ((used / (float) total) * 100);

        binding.tvRamUsagePercent.setText(usedPercent + "%");
        binding.progressRam.setProgress(usedPercent);

        binding.layoutTotal.tvLabel.setText(R.string.ram_label_total);
        binding.layoutTotal.tvValue.setText(DiagnosticUtils.formatSize(total));

        binding.layoutAvailable.tvLabel.setText(R.string.ram_label_available);
        binding.layoutAvailable.tvValue.setText(DiagnosticUtils.formatSize(available));

        binding.layoutUsed.tvLabel.setText(R.string.ram_label_used);
        binding.layoutUsed.tvValue.setText(DiagnosticUtils.formatSize(used));

        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) requireContext().getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            activityManager.getMemoryInfo(mi);
            binding.layoutThreshold.tvLabel.setText(R.string.ram_label_threshold);
            binding.layoutThreshold.tvValue.setText(DiagnosticUtils.formatSize(mi.threshold));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
