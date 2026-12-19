
package com.example.phonedoctorai.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.ItemDiagnosticReportBinding;
import com.example.phonedoctorai.utils.DiagnosticUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private List<DiagnosticReport> reports = new ArrayList<>();

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public interface OnReportClickListener {
        void onExportClick(DiagnosticReport report);
        void onAddNotesClick(DiagnosticReport report);
    }

    private OnReportClickListener listener;

    public void setOnReportClickListener(OnReportClickListener listener) {
        this.listener = listener;
    }

    public void setReports(List<DiagnosticReport> reports) {
        this.reports = reports != null ? reports : new ArrayList<>();
        notifyDataSetChanged();
    }

    public DiagnosticReport getReportAt(int position) {
        return reports.get(position);
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemDiagnosticReportBinding binding =
                ItemDiagnosticReportBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new ReportViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReportViewHolder holder, int position) {

        DiagnosticReport report = reports.get(position);

        holder.binding.tvTimestamp.setText(
                dateFormat.format(new Date(report.getTimestamp()))
        );

        holder.binding.tvHealthStatus.setText(report.getHealthStatus());

        holder.binding.tvHealthScore.setText(
                String.valueOf(report.getHealthScore())
        );

        int statusColor = DiagnosticUtils.getHealthColor(
                holder.itemView.getContext(),
                report.getHealthScore()
        );

        holder.binding.tvHealthStatus.setTextColor(statusColor);
        holder.binding.tvHealthScore.getBackground().setTint(statusColor);
        holder.binding.tvHealthScore.setTextColor(android.graphics.Color.WHITE);

        String cpuThermal = String.format(
                Locale.getDefault(),
                "%.0f%% • %.1f°C",
                report.getCpuUsage(),
                report.getBatteryTemp()
        );

        holder.binding.tvCpuThermal.setText(cpuThermal);

        holder.binding.tvBattery.setText(
                String.format(Locale.getDefault(), "%d%%", report.getBatteryLevel())
        );

        holder.binding.tvStorage.setText(
                DiagnosticUtils.formatSize(report.getAvailableStorage())
        );

        holder.binding.btnExport.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExportClick(report);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddNotesClick(report);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {

        final ItemDiagnosticReportBinding binding;

        ReportViewHolder(ItemDiagnosticReportBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
