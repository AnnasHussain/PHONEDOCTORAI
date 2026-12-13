package com.example.phonedoctorai.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.database.AppDatabase;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.FragmentSettingsBinding;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import com.example.phonedoctorai.viewmodels.DiagnosticViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;
    private DiagnosticViewModel viewModel;
    private ExecutorService executorService;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(DiagnosticViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up));
        executorService = Executors.newSingleThreadExecutor();
        prefs = requireActivity().getSharedPreferences("settings", Context.MODE_PRIVATE);

        setupSettings();
    }

    private void setupSettings() {
        // Theme Selection
        String currentTheme = prefs.getString("app_theme", "light");
        updateThemeSummary(currentTheme);

        binding.switchDarkMode.setOnClickListener(v -> {
            showThemeDialog();
        });

        // Neural Monitoring (Auto-Scan)
        binding.switchAutoScan.setChecked(prefs.getBoolean("auto_scan", false));
        binding.switchAutoScan.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("auto_scan", isChecked).apply();
            String status = isChecked ? "Enabled" : "Disabled";
            Snackbar.make(binding.getRoot(), getString(R.string.settings_auto_scan) + ": " + status, Snackbar.LENGTH_SHORT).show();
        });

        binding.btnShareApp.setOnClickListener(v -> {
            shareApp();
        });

        // Add Clear History button click listener
        binding.btnClearHistory.setOnClickListener(v -> {
            showClearHistoryDialog();
        });
    }

    private void showThemeDialog() {
        String[] themes = {
                getString(R.string.settings_mode_system),
                getString(R.string.settings_mode_light),
                getString(R.string.settings_mode_dark)
        };
        String[] themeValues = {"system", "light", "dark"};
        int checkedItem = 0;
        String currentTheme = prefs.getString("app_theme", "light");
        for (int i = 0; i < themeValues.length; i++) {
            if (themeValues[i].equals(currentTheme)) {
                checkedItem = i;
                break;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_dark_mode)
                .setSingleChoiceItems(themes, checkedItem, (dialog, which) -> {
                    String selectedTheme = themeValues[which];
                    prefs.edit().putString("app_theme", selectedTheme).apply();
                    applyTheme(selectedTheme);
                    updateThemeSummary(selectedTheme);
                    dialog.dismiss();
                })
                .show();
    }

    private void applyTheme(String theme) {
        switch (theme) {
            case "light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    private void updateThemeSummary(String theme) {
        String summary;
        switch (theme) {
            case "light": summary = getString(R.string.settings_mode_light); break;
            case "dark": summary = getString(R.string.settings_mode_dark); break;
            default: summary = getString(R.string.settings_mode_system); break;
        }
        binding.switchDarkMode.setText(getString(R.string.settings_theme_format, getString(R.string.settings_dark_mode), summary));
    }

    private void showClearHistoryDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_clear_confirm_title)
                .setMessage(R.string.settings_clear_confirm_msg)
                .setPositiveButton(R.string.settings_clear_history, (dialog, which) -> {
                    viewModel.deleteAllReports();
                    Toast.makeText(getContext(), R.string.settings_clear_success, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void shareApp() {
        executorService.execute(() -> {
            Context context = getContext();
            if (context == null) return;

            AppDatabase db = AppDatabase.getDatabase(context);
            // Get latest report or fallback to live metrics
            DiagnosticReport report = null;
            try {
                // Since this is a simple query, we can use a blocking call in executor
                List<DiagnosticReport> reports = db.diagnosticDao().getAllReportsSync();
                if (reports != null && !reports.isEmpty()) {
                    report = reports.get(0);
                }
            } catch (Exception ignored) {}

            String shareMessage;
            if (report != null) {
                shareMessage = String.format(Locale.getDefault(),
                    "Phone Doctor AI - Diagnostic Report\n" +
                    "Device: %s %s\n" +
                    "Health Status: %s\n" +
                    "Battery: %d%%\n" +
                    "RAM Available: %s\n" +
                    "Storage Available: %s\n" +
                    "Thermal Status: %d\n" +
                    "Scan Date: %s",
                    android.os.Build.MANUFACTURER, android.os.Build.MODEL,
                    report.getHealthStatus(),
                    report.getBatteryLevel(),
                    DiagnosticUtils.formatSize(report.getAvailableRam()),
                    DiagnosticUtils.formatSize(report.getAvailableStorage()),
                    report.getThermalStatus(),
                    new java.util.Date(report.getTimestamp()).toString()
                );
            } else {
                DeviceMetrics metrics = DiagnosticUtils.getDeviceMetrics(context);
                shareMessage = String.format(Locale.getDefault(),
                    "Phone Doctor AI - Live Status\n" +
                    "Device: %s %s\n" +
                    "Battery: %d%%\n" +
                    "RAM: %s free\n" +
                    "Storage: %s free",
                    android.os.Build.MANUFACTURER, android.os.Build.MODEL,
                    metrics.getBatteryLevel(),
                    DiagnosticUtils.formatSize(metrics.getAvailableRam()),
                    DiagnosticUtils.formatSize(metrics.getAvailableStorage())
                );
            }

            mainHandler.post(() -> {
                if (!isAdded()) return;
                android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Phone Doctor AI Diagnostic");
                shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareMessage);
                startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.settings_share)));
            });
        });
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
