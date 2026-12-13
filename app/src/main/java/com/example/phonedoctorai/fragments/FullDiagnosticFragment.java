package com.example.phonedoctorai.fragments;

import android.content.Context;
import com.example.phonedoctorai.ai.OfflineSmartAdvisor;
import com.example.phonedoctorai.database.AppDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.FragmentFullDiagnosticBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import com.example.phonedoctorai.viewmodels.DiagnosticViewModel;

import com.example.phonedoctorai.R;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FullDiagnosticFragment extends Fragment {

    private FragmentFullDiagnosticBinding binding;
    private DiagnosticViewModel viewModel;
    private ExecutorService executorService;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFullDiagnosticBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DiagnosticViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up));
        executorService = Executors.newSingleThreadExecutor();
        
        binding.btnViewFullReport.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.nav_reports));
            
        startDiagnostic();
    }

    private void startDiagnostic() {
        Context context = getContext();
        if (context == null || binding == null) return;
        
        binding.progressBar.setProgress(0);
        binding.tvStatus.setText(R.string.diag_initializing);

        final FragmentFullDiagnosticBinding active = binding;
        executorService.execute(() -> {
            try {
                Context appContext = context.getApplicationContext();
                DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(appContext);
                OfflineSmartAdvisor.AnalysisResult result = OfflineSmartAdvisor.analyze(appContext, metrics);
                saveReport(metrics, appContext, result);
                mainHandler.post(() -> {
                    if(binding != active) return;
                    binding.progressBar.setProgress(100);
                    binding.tvStatus.setText("Complete • " + result.healthScore + "% • " + result.grade + "\n" + (result.mlMetadata != null ? "Offline trained MLP" : "Heuristic fallback"));
                    showResults(metrics);
                    binding.scanAdvice.removeAllViews();
                    for(OfflineSmartAdvisor.Advice advice:result.advices){
                        View card=getLayoutInflater().inflate(R.layout.item_advice_card,binding.scanAdvice,false);
                        ((android.widget.TextView)card.findViewById(R.id.tvAdviceTitle)).setText(advice.severity + " • " + advice.title);
                        ((android.widget.TextView)card.findViewById(R.id.tvAdviceDesc)).setText(advice.description);
                        card.findViewById(R.id.btnFix).setVisibility(View.GONE);
                        binding.scanAdvice.addView(card);
                    }
                });
            } catch(Exception | LinkageError e){
                android.util.Log.e("PhoneDoctorAI","Scan failed",e);
                mainHandler.post(() -> {if(binding != active)return; binding.progressBar.setProgress(0); binding.tvStatus.setText("Scan failed. Tap to retry."); binding.tvStatus.setOnClickListener(v->{binding.tvStatus.setOnClickListener(null);startDiagnostic();});});
            }
        });
    }

    private void saveReport(DeviceMetrics metrics, Context context, OfflineSmartAdvisor.AnalysisResult result) {
        DiagnosticReport report = new DiagnosticReport();
        report.setBatteryLevel(metrics.getBatteryLevel());
        report.setBatteryStatus(metrics.getBatteryStatus());
        report.setBatteryTemp(metrics.getBatteryTemp());
        report.setAvailableStorage(metrics.getAvailableStorage());
        report.setTotalStorage(metrics.getTotalStorage());
        report.setAvailableRam(metrics.getAvailableRam());
        report.setTotalRam(metrics.getTotalRam());
        report.setNetworkType(metrics.getNetworkType());
        report.setThermalStatus(metrics.getThermalStatus());
        
        int score = result.healthScore;
        report.setHealthScore(score);
        report.setHealthStatus(viewModel.getHealthStatusFromScore(score));
        
        report.setMlMetadata(result.mlMetadata);
        AppDatabase.getDatabase(context).diagnosticDao().insertReport(report);
    }

    private void showResults(DeviceMetrics metrics) {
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
    }

    @Override
    public void onDestroyView() {
        if (executorService != null) {
            executorService.shutdownNow();
        }
        super.onDestroyView();
        binding = null;
    }
}
