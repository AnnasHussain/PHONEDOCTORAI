package com.example.phonedoctorai.fragments;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.ai.OfflineSmartAdvisor;
import com.example.phonedoctorai.database.AppDatabase;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.FragmentAiAnalysisBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AIAnalysisFragment extends Fragment {

    private FragmentAiAnalysisBinding binding;
    private ExecutorService executorService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        executorService = Executors.newSingleThreadExecutor();
        binding = FragmentAiAnalysisBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up));
        binding.btnRunAI.setOnClickListener(v -> startOfflineAnalysis());
    }

    private void startOfflineAnalysis() {
        binding.pbAI.setVisibility(View.VISIBLE);
        binding.btnRunAI.setEnabled(false);
        binding.tvAIStatus.setText(R.string.ai_scanning_hardware);
        binding.tvHealthScore.setText(R.string.ai_health_score_empty);
        binding.pbHealthScore.setProgress(0);
        binding.llRecommendations.removeAllViews();
        binding.tvRecommendationsTitle.setVisibility(View.GONE);
        binding.tvAIMessage.setText(R.string.ai_analyzing);

        // Start Animations
        binding.flGaugeContainer.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.pulse));
        binding.vScanLine.setVisibility(View.VISIBLE);
        binding.vScanLine.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.scan_line));

        final Context context = requireContext().getApplicationContext();
        final FragmentAiAnalysisBinding active = binding;
        executorService.execute(() -> {
            try {
                DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(context);
                OfflineSmartAdvisor.AnalysisResult result = OfflineSmartAdvisor.analyze(context, metrics);
                saveReportToDatabase(context, result, metrics);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (binding != active) return;
                    stopLoading(); updateUI(result);
                });
            } catch (Exception | LinkageError e) {
                android.util.Log.e("PhoneDoctorAI", "Analysis failed", e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if(binding != active) return;
                    stopLoading(); binding.tvAIMessage.setText("Analysis failed. Please retry.");
                });
            }
        });
    }
    private void stopLoading(){
        binding.flGaugeContainer.clearAnimation(); binding.vScanLine.clearAnimation();
        binding.vScanLine.setVisibility(View.GONE); binding.pbAI.setVisibility(View.GONE); binding.btnRunAI.setEnabled(true);
    }

    private void updateUI(OfflineSmartAdvisor.AnalysisResult result) {
        binding.pbAI.setVisibility(View.GONE);
        binding.btnRunAI.setEnabled(true);
        binding.tvHealthScore.setText(getString(R.string.ai_health_score_format, result.healthScore));
        binding.pbHealthScore.setProgress(result.healthScore);
        binding.tvAIStatus.setText(result.grade);

        // Set status color and Gauge animation
        int statusColor = DiagnosticUtils.getHealthColor(requireContext(), result.healthScore);

        binding.pbHealthScore.setProgressTintList(ColorStateList.valueOf(statusColor));
        binding.tvAIStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor));
        binding.tvAIStatus.setTextColor(DiagnosticUtils.resolveThemeColor(requireContext(), com.google.android.material.R.attr.colorOnPrimary));
        binding.tvHealthScore.setTextColor(statusColor);

        if (result.advices != null && !result.advices.isEmpty()) {
            binding.tvRecommendationsTitle.setVisibility(View.VISIBLE);
            for (OfflineSmartAdvisor.Advice advice : result.advices) {
                addAdviceCard(advice);
            }
        }
        int findingsCount = (result.advices != null && !(result.advices.size() == 1 && "OPTIMAL".equalsIgnoreCase(result.advices.get(0).severity))) 
                ? result.advices.size() : 0;
        binding.tvAIMessage.setText(getString(R.string.ai_analysis_complete, findingsCount) + "\n" + (result.mlMetadata != null ? "Offline trained MLP prediction" : "Rules-only fallback") + " • Operating condition estimate");
    }

    private void addAdviceCard(OfflineSmartAdvisor.Advice advice) {
        View cardView = getLayoutInflater().inflate(R.layout.item_advice_card, binding.llRecommendations, false);
        TextView title = cardView.findViewById(R.id.tvAdviceTitle);
        TextView desc = cardView.findViewById(R.id.tvAdviceDesc);
        View indicator = cardView.findViewById(R.id.statusIndicator);
        View btnFix = cardView.findViewById(R.id.btnFix);

        title.setText(advice.title);
        desc.setText(advice.description);

        int color = ContextCompat.getColor(requireContext(), R.color.status_optimal);
        if ("WARNING".equalsIgnoreCase(advice.severity)) color = ContextCompat.getColor(requireContext(), R.color.status_warning);
        else if ("CRITICAL".equalsIgnoreCase(advice.severity)) color = ContextCompat.getColor(requireContext(), R.color.status_critical);
        
        indicator.setBackgroundColor(color);

        if (!"NONE".equals(advice.actionType)) {
            btnFix.setVisibility(View.VISIBLE);
            btnFix.setOnClickListener(v -> handleFixAction(advice.actionType));
        }

        binding.llRecommendations.addView(cardView);
    }

    private void handleFixAction(String actionType) {
        try { switch (actionType) {
            case "FIX_BATTERY":
                // Open Battery Settings
                startActivity(new android.content.Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS));
                break;
            case "FIX_STORAGE":
                // Open Storage Settings
                startActivity(new android.content.Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS));
                break;
            case "FIX_RAM":
                // Show a dialog or toast about clearing background apps
                android.widget.Toast.makeText(getContext(), "Please close background apps to free up RAM.", android.widget.Toast.LENGTH_LONG).show();
                break;
            case "FIX_THERMAL":
                // Advice on cooling down
                android.widget.Toast.makeText(getContext(), "Stop heavy tasks and remove case to cool down device.", android.widget.Toast.LENGTH_LONG).show();
                break;
        } } catch (android.content.ActivityNotFoundException e) { startActivity(new android.content.Intent(android.provider.Settings.ACTION_SETTINGS)); }
    }

    private void saveReportToDatabase(Context context, OfflineSmartAdvisor.AnalysisResult result, DeviceMetrics m) {
            
            DiagnosticReport report = new DiagnosticReport();
            report.setBatteryLevel(m.getBatteryLevel());
            report.setBatteryStatus(m.getBatteryStatus());
            report.setBatteryTemp(m.getBatteryTemp());
            report.setAvailableRam(m.getAvailableRam());
            report.setTotalRam(m.getTotalRam());
            report.setAvailableStorage(m.getAvailableStorage());
            report.setTotalStorage(m.getTotalStorage());
            report.setThermalStatus(m.getThermalStatus());
            report.setNetworkType(m.getNetworkType());
            
            int score = result.healthScore;
            report.setHealthStatus(result.grade);
            report.setHealthScore(score);
            report.setBatteryHealth(m.getBatteryHealth());
            report.setBatteryCycleCount(m.getBatteryCycleCount());
            report.setCpuUsage(m.getCpuUsage());
            report.setMlMetadata(result.mlMetadata);
            
            AppDatabase.getDatabase(context).diagnosticDao().insertReport(report);
    }

    @Override
    public void onDestroyView() {
        executorService.shutdownNow();
        super.onDestroyView();
        binding = null;
    }
}
