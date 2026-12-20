package com.example.phonedoctorai.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentStorageBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

public class StorageFragment extends Fragment {

    private FragmentStorageBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStorageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateStorageInfo();
    }

    private void updateStorageInfo() {
        if (!isAdded() || binding == null) return;

        new Thread(() -> {
            Context context = getContext();
            if (context == null) return;
            
            DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(context);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding == null || !isAdded()) return;
                    
                    long total = metrics.getTotalStorage();
                    long available = metrics.getAvailableStorage();
                    long used = total - available;
                    int usedPercent = total > 0 ? (int) ((used / (float) total) * 100) : 0;

                    binding.tvUsedPercent.setText(usedPercent + "%");
                    binding.progressStorage.setProgress(usedPercent);

                    binding.layoutTotal.ivIcon.setImageResource(R.drawable.ic_storage_stroke);
                    binding.layoutTotal.tvLabel.setText(R.string.storage_label_total);
                    binding.layoutTotal.tvValue.setText(DiagnosticUtils.formatSize(total));

                    binding.layoutAvailable.ivIcon.setImageResource(R.drawable.ic_nav_home_stroke);
                    binding.layoutAvailable.tvLabel.setText(R.string.storage_label_available);
                    binding.layoutAvailable.tvValue.setText(DiagnosticUtils.formatSize(available));

                    binding.layoutUsed.ivIcon.setImageResource(R.drawable.ic_delete_stroke);
                    binding.layoutUsed.tvLabel.setText(R.string.storage_label_used);
                    binding.layoutUsed.tvValue.setText(DiagnosticUtils.formatSize(used));

                    binding.layoutStatus.ivIcon.setImageResource(R.drawable.ic_screen_stroke);
                    binding.layoutStatus.tvLabel.setText(R.string.storage_label_status);
                    String status;
                    if (usedPercent > 98) status = getString(R.string.storage_status_critical);
                    else if (usedPercent > 90) status = getString(R.string.storage_status_low);
                    else status = getString(R.string.storage_status_good);
                    binding.layoutStatus.tvValue.setText(status);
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
