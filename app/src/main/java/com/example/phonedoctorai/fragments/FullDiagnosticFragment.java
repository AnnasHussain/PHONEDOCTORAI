

package com.example.phonedoctorai.fragments;

import android.content.Context;
import com.example.phonedoctorai.ai.OfflineSmartAdvisor;
import com.example.phonedoctorai.ai.SmartScanEngine;
import com.example.phonedoctorai.database.AppDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.phonedoctorai.databinding.FragmentFullDiagnosticBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import com.example.phonedoctorai.viewmodels.DiagnosticViewModel;

import com.example.phonedoctorai.R;

public class FullDiagnosticFragment extends Fragment {

    private FragmentFullDiagnosticBinding binding;
    private DiagnosticViewModel viewModel;
    private SmartScanEngine scanEngine;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFullDiagnosticBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DiagnosticViewModel.class);
        scanEngine = new SmartScanEngine(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up));
        
        binding.btnViewFullReport.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.nav_reports));
            
        startDiagnostic();
    }

    private void startDiagnostic() {
        if (binding == null) return;
        
        binding.progressBar.setProgress(0);
        binding.resultsContainer.setVisibility(View.GONE);

        scanEngine.startScan(new SmartScanEngine.ScanCallback() {
            @Override
            public void onProgressUpdate(int stage, int percentage, String message) {
                if (binding == null) return;
                binding.progressBar.setProgress(percentage);
                binding.tvStatus.setText(message);
                binding.tvProgressSubtext.setText("Stage " + stage + "/14");
            }

            @Override
            public void onScanFinished(DeviceMetrics metrics, OfflineSmartAdvisor.AnalysisResult result) {
                if (binding == null) return;
                binding.tvStatus.setText("Scan Complete • " + result.healthScore + "% • " + result.grade);
                binding.tvProgressSubtext.setText(result.mlMetadata != null ? "Offline trained MLP active" : "Heuristic fallback");
                showResults(metrics, result);
            }

            @Override
            public void onScanFailed(String error) {
                if (binding == null) return;
                binding.tvStatus.setText("Scan failed: " + error);
                binding.tvStatus.setOnClickListener(v -> {
                    binding.tvStatus.setOnClickListener(null);
                    startDiagnostic();
                });
            }
        });
    }

    private void showResults(DeviceMetrics metrics, OfflineSmartAdvisor.AnalysisResult result) {
        binding.resultsContainer.setVisibility(View.VISIBLE);
        
        String batteryText = getString(R.string.diag_result_battery) + ": " + metrics.getBatteryLevel() + "% (" + metrics.getBatteryStatus() + ")";
        binding.btnBatteryResult.setText(batteryText);
        
        String storageText = getString(R.string.diag_result_storage) + ": " + 
                DiagnosticUtils.formatSize(metrics.getAvailableStorage()) + " " + 
                getString(R.string.ram_label_available) + " / " + 
                DiagnosticUtils.formatSize(metrics.getTotalStorage());
        binding.btnStorageResult.setText(storageText);
        
        String ramText = getString(R.string.diag_result_ram) + ": " + 
                DiagnosticUtils.formatSize(metrics.getAvailableRam()) + " " + 
                getString(R.string.ram_label_available) + " / " + 
                DiagnosticUtils.formatSize(metrics.getTotalRam());
        binding.btnRamResult.setText(ramText);
        
        String networkText = getString(R.string.diag_result_network) + ": " +
                (metrics.isNetworkConnected() ? metrics.getNetworkType() : getString(R.string.sensor_data_na));
        binding.btnNetworkResult.setText(networkText);

        binding.scanAdvice.removeAllViews();
        for (OfflineSmartAdvisor.Advice advice : result.advices) {
            View card = getLayoutInflater().inflate(R.layout.item_advice_card, binding.scanAdvice, false);
            ((android.widget.TextView) card.findViewById(R.id.tvAdviceTitle)).setText(advice.title);
            ((android.widget.TextView) card.findViewById(R.id.tvAdviceDesc)).setText(advice.description);
            
            View indicator = card.findViewById(R.id.statusIndicator);
            int color = getContext().getColor(R.color.status_optimal);
            if ("WARNING".equalsIgnoreCase(advice.severity)) color = getContext().getColor(R.color.status_warning);
            else if ("CRITICAL".equalsIgnoreCase(advice.severity)) color = getContext().getColor(R.color.status_critical);
            indicator.setBackgroundColor(color);

            card.findViewById(R.id.btnFix).setVisibility(View.GONE);
            binding.scanAdvice.addView(card);
        }
    }

    @Override
    public void onDestroyView() {
        if (scanEngine != null) {
            scanEngine.shutdown();
        }
        super.onDestroyView();
        binding = null;
    }
}
